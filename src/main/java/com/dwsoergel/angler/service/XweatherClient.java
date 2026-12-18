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
     * Parse the Xweather JSON payload into a WeatherData DTO.
     *
     * @param jsonBody raw JSON response body
     * @return parsed WeatherData, or null if parsing fails
     */
    private WeatherData parseWeatherResponse(String jsonBody) {
        try {
            JsonNode root = objectMapper.readTree(jsonBody);
            if (!root.path("success").asBoolean(false)) {
                logger.warn("Xweather response indicated success=false: {}", jsonBody);
                return null;
            }

            JsonNode firstResult = root.path("response").isArray() && root.path("response").size() > 0
                    ? root.path("response").get(0)
                    : root.path("response");
            JsonNode period = firstResult.path("periods").isArray() && firstResult.path("periods").size() > 0
                    ? firstResult.path("periods").get(0)
                    : firstResult.path("periods");

            WeatherData data = new WeatherData();
            if (period.has("tempF") && !period.path("tempF").isNull()) {
                data.temperatureF = period.path("tempF").asDouble();
            }

            if (period.has("pressureIN") && !period.path("pressureIN").isNull()) {
                data.barometricPressure = period.path("pressureIN").asDouble() + " inHg";
            }

            if (period.has("windSpeedMPH") && !period.path("windSpeedMPH").isNull()) {
                int windMph = period.path("windSpeedMPH").asInt();
                String windDir = period.has("windDir") && !period.path("windDir").isNull()
                        ? period.path("windDir").asText("")
                        : "";
                data.windSpeedDir = (windMph + " mph " + windDir).trim();
            }

            if (period.has("humidity") && !period.path("humidity").isNull()) {
                String humidityPart = period.path("humidity").asInt() + "%";
                String weatherSummary = period.has("weather") && !period.path("weather").isNull()
                        ? period.path("weather").asText("")
                        : "";
                data.humiditySky = weatherSummary.isEmpty()
                        ? humidityPart
                        : humidityPart + " / " + weatherSummary;
            } else if (period.has("weather") && !period.path("weather").isNull()) {
                data.humiditySky = period.path("weather").asText();
            }

            return data;
        } catch (Exception ex) {
            logger.error("Error parsing Xweather JSON payload", ex);
            return null;
        }
    }
}