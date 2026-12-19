package com.dwsoergel.angler.service;

import com.dwsoergel.angler.util.PropertiesLoader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * Client service that queries the external Xweather Conditions API for current
 * or timestamp-specific weather observations and maps them into separate typed
 * weather fields rather than combined display strings.
 * Credentials are resolved once at class startup from the XWEATHER_API_KEY
 * environment variable or xweather.properties, and missing JSON fields stay null.
 */
public class XweatherClient {
    private static final String BASE_URL = "https://data.api.xweather.com/conditions/";
    private static final String XWEATHER_PROPERTIES_PATH = "/xweather.properties";
    private static final DateTimeFormatter XWEATHER_FOR_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final Logger logger = LogManager.getLogger(XweatherClient.class);
    private static final String API_KEY = resolveApiKeyAtStartup();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Data transfer object holding individual typed meteorological values parsed
     * from an Xweather observation period so downstream code can format or store
     * each measurement independently.
     */
    public static class WeatherData {
        /** Air temperature in degrees Fahrenheit. */
        public Double temperatureF;
        /** Barometric pressure in inches of mercury. */
        public Double pressureInHg;
        /** Wind speed in miles per hour. */
        public Integer windSpeedMph;
        /** Wind direction label, such as NW or SSE. */
        public String windDirection;
        /** Relative humidity as a whole percentage. */
        public Integer humidityPercent;
        /** Short weather or sky condition description. */
        public String weatherCondition;
    }

    /**
     * Top-level JSON structure returned by the Xweather Conditions API, supporting
     * both array and single-object representations for response entries.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class XweatherResponse {
        /** True when Xweather reports the request succeeded. */
        public boolean success;

        /** Location weather entries returned by Xweather. */
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        public List<ResponseItem> response;
    }

    /**
     * Represents a single location result within the Xweather response payload,
     * allowing periods to be deserialized from either a JSON array or object.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ResponseItem {
        /** Observation periods for the matched location. */
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        public List<Period> periods;
    }

    /**
     * Maps raw weather measurement fields from a single Xweather observation period,
     * ignoring unrecognized fields from the API payload.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Period {
        /** Ambient temperature in degrees Fahrenheit. */
        public Double tempF;

        /** Barometric pressure in inches of mercury. */
        public Double pressureIN;

        /** Wind speed in miles per hour. */
        public Integer windSpeedMPH;

        /** Compass wind direction string. */
        public String windDir;

        /** Relative humidity percentage. */
        public Integer humidity;

        /** Weather condition summary text. */
        public String weather;
    }

    /**
     * Fetches current weather conditions for a coordinate pair or location query
     * without specifying a historical or target timestamp.
     *
     * @param locationQuery latitude and longitude pair or place/postal query
     * @return populated WeatherData object, or null if unavailable or invalid
     */
    public WeatherData getCurrentConditions(String locationQuery) {
        return getConditionsForDateTime(locationQuery, null);
    }

    /**
     * Fetches weather conditions for a location query at an optional catch
     * timestamp, returning null if the query is blank or the startup API key is
     * missing or malformed.
     *
     * @param locationQuery latitude and longitude pair or place/postal query
     * @param caughtAt catch timestamp formatted for the Xweather for parameter, or null for current weather
     * @return populated WeatherData object, or null if the call fails or returns no data
     */
    public WeatherData getConditionsForDateTime(String locationQuery, LocalDateTime caughtAt) {
        if (locationQuery == null || locationQuery.isBlank() || API_KEY == null || !API_KEY.contains("_")) {
            logger.warn("Missing locationQuery ('{}') or invalid Xweather API key format (expected clientId_clientSecret).", locationQuery);
            return null;
        }

        int separatorIndex = API_KEY.indexOf('_');
        String clientId = API_KEY.substring(0, separatorIndex).trim();
        String clientSecret = API_KEY.substring(separatorIndex + 1).trim();

        String encodedLocation = URLEncoder.encode(locationQuery.trim(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        String targetUrl = BASE_URL + encodedLocation;

        Client client = ClientBuilder.newClient();
        try {
            return executeRequest(client, targetUrl, clientId, clientSecret, caughtAt);

        } finally {
            client.close();
        }
    }

    /**
     * Sends the HTTP GET request to Xweather with client credentials and optional
     * timestamp, parsing the JSON response body when HTTP status is 200 OK.
     *
     * @param client JAX-RS HTTP client used for the request
     * @param targetUrl encoded Xweather conditions endpoint URL
     * @param clientId Xweather client ID extracted from API_KEY
     * @param clientSecret Xweather client secret extracted from API_KEY
     * @param targetTime optional observation timestamp
     * @return parsed WeatherData, or null if the HTTP request or JSON parsing fails
     */
    private WeatherData executeRequest(Client client, String targetUrl, String clientId,
                                       String clientSecret, LocalDateTime targetTime) {
        try {
            WebTarget target = client.target(targetUrl)
                    .queryParam("client_id", clientId)
                    .queryParam("client_secret", clientSecret)
                    .queryParam("format", "json");

            if (targetTime != null) {
                target = target.queryParam("for", targetTime.format(XWEATHER_FOR_FORMAT));
            }

            Response response = target.request(MediaType.APPLICATION_JSON).get();
            String jsonBody = response.readEntity(String.class);
            logger.info("Xweather HTTP {} response: {}", response.getStatus(), jsonBody);

            if (response.getStatus() != Response.Status.OK.getStatusCode()) {
                return null;
            }

            return parseWeatherResponse(jsonBody);
        } catch (Exception ex) {
            logger.error("Failed to retrieve weather conditions from Xweather at {}", targetUrl, ex);
            return null;
        }
    }

    /**
     * Reads the Xweather clientId_clientSecret key once during class initialization
     * from the XWEATHER_API_KEY environment variable or xweather.properties on the classpath.
     *
     * @return trimmed API key string, or null if unconfigured
     */
    private static String resolveApiKeyAtStartup() {
        String envKey = System.getenv("XWEATHER_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }

        PropertiesLoader loader = new PropertiesLoader() {};
        try {
            Properties props = loader.loadProperties(XWEATHER_PROPERTIES_PATH);
            String propKey = props.getProperty("xweather.api.key");
            if (propKey != null && !propKey.isBlank()) {
                return propKey.trim();
            }
        } catch (Exception ex) {
            logger.warn("Could not load {} at startup", XWEATHER_PROPERTIES_PATH, ex);
        }
        return null;
    }

    /**
     * Parses raw Xweather JSON into a WeatherData DTO using Jackson, leaving any
     * omitted observation fields as null and returning null if the API reported
     * failure, lacked period entries, or sent malformed JSON.
     *
     * @param jsonBody raw JSON string returned by Xweather
     * @return populated WeatherData DTO, or null if unsuccessful or unparseable
     */
    WeatherData parseWeatherResponse(String jsonBody) {
        // Removed private keyword here so that XweatherClientTest can call it directly
        try {
            XweatherResponse apiResponse = objectMapper.readValue(jsonBody, XweatherResponse.class);
            if (!apiResponse.success
                    || apiResponse.response == null || apiResponse.response.isEmpty()
                    || apiResponse.response.get(0).periods == null || apiResponse.response.get(0).periods.isEmpty()) {
                logger.warn("Xweather response indicated failure or missing periods: {}", jsonBody);
                return null;
            }

            Period period = apiResponse.response.get(0).periods.get(0);
            WeatherData data = new WeatherData();
            data.temperatureF = period.tempF;
            data.pressureInHg = period.pressureIN;
            data.windSpeedMph = period.windSpeedMPH;
            data.windDirection = period.windDir;
            data.humidityPercent = period.humidity;
            data.weatherCondition = period.weather;

            return data;
        } catch (Exception ex) {
            logger.error("Error parsing Xweather JSON payload", ex);
            return null;
        }
    }
}