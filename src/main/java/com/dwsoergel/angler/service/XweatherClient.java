package com.dwsoergel.angler.service;

import com.dwsoergel.angler.util.PropertiesLoader;
import com.fasterxml.jackson.databind.JsonNode;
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
 * Client service for consuming the external Xweather Conditions API.
 */
public class XweatherClient {
    private static final String BASE_URL = "https://data.api.xweather.com/conditions/";
    private static final String XWEATHER_PROPERTIES_PATH = "/xweather.properties";
    private static final DateTimeFormatter XWEATHER_FOR_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final Logger logger = LogManager.getLogger(XweatherClient.class);
    private static final String API_KEY = resolveApiKeyAtStartup();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Structured meteorological data returned from Xweather.
     */
    public static class WeatherData {
        public Double temperatureF;
        public String barometricPressure;
        public String windSpeedDir;
        public String humiditySky;
    }

    /**
     * Top-level JSON response wrapper returned by the Xweather Conditions API.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class XweatherResponse {
        /** Indicates whether the Xweather API request succeeded. */
        public boolean success;

        /** List of location weather results; accepts a single object or an array. */
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        public List<ResponseItem> response;
    }

    /**
     * Represents a single location result entry inside the Xweather response array.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ResponseItem {
        /** Time-period weather observations for the location; accepts a single object or an array. */
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        public List<Period> periods;
    }

    /**
     * Represents the meteorological measurements for a specific Xweather observation period.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Period {
        /** Ambient air temperature in degrees Fahrenheit. */
        public Double tempF;

        /** Barometric pressure in inches of mercury (inHg). */
        public Double pressureIN;

        /** Wind speed in miles per hour. */
        public Integer windSpeedMPH;

        /** Compass direction of the wind (for example, "NW" or "SSE"). */
        public String windDir;

        /** Relative humidity percentage (0-100). */
        public Integer humidity;

        /** Short textual summary of sky and weather conditions (for example, "Partly Cloudy"). */
        public String weather;
    }

    /**
     * Fetch current weather conditions for a coordinate pair or city/zip query.
     *
     * @param locationQuery latitude,longitude or city/zip string
     * @return populated WeatherData object, or null if unavailable
     */
    public WeatherData getCurrentConditions(String locationQuery) {
        return getConditionsForDateTime(locationQuery, null);
    }

    /**
     * Fetch weather conditions for a location at a specific catch date/time.
     *
     * @param locationQuery latitude,longitude or city/zip string
     * @param caughtAt      the catch timestamp (or null for current weather)
     * @return populated WeatherData object, or null if unavailable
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
     * Execute a single HTTP GET request against Xweather Conditions.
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
     * Resolve the Xweather API key once at startup from environment variables or xweather.properties.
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
     * Parse the Xweather JSON payload into a WeatherData DTO using Jackson POJO mapping.
     *
     * @param jsonBody raw JSON response body
     * @return parsed WeatherData, or null if parsing fails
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

            if (period.pressureIN != null) {
                data.barometricPressure = period.pressureIN + " inHg";
            }

            if (period.windSpeedMPH != null) {
                String windDir = period.windDir != null ? period.windDir : "";
                data.windSpeedDir = (period.windSpeedMPH + " mph " + windDir).trim();
            }

            if (period.humidity != null) {
                String humidityPart = period.humidity + "%";
                String weatherSummary = period.weather != null ? period.weather : "";
                data.humiditySky = weatherSummary.isEmpty()
                        ? humidityPart
                        : humidityPart + " / " + weatherSummary;
            } else if (period.weather != null) {
                data.humiditySky = period.weather;
            }

            return data;
        } catch (Exception ex) {
            logger.error("Error parsing Xweather JSON payload", ex);
            return null;
        }
    }
}