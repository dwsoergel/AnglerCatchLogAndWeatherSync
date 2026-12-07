package com.dwsoergel.angler.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Client service for consuming the external Xweather Conditions API.
 */
public class XweatherClient {
    private static final String BASE_URL = "https://data.api.xweather.com/conditions/";
    private final Logger logger = LogManager.getLogger(this.getClass());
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
     * Fetch current weather conditions for a coordinate pair (e.g., "43.0731,-89.4012")
     * or city/zip query.
     *
     * @param locationQuery latitude,longitude or city/zip string
     * @return populated WeatherData object, or null if unavailable
     */
    public WeatherData getCurrentConditions(String locationQuery) {
        String clientId = System.getenv("XWEATHER_CLIENT_ID");
        String clientSecret = System.getenv("XWEATHER_CLIENT_SECRET");

        if (!isValidQuery(locationQuery, clientId, clientSecret)) {
            logger.warn("Missing location query or Xweather API credentials.");
            return null;
        }

        String encodedLocation = URLEncoder.encode(locationQuery.trim(), StandardCharsets.UTF_8);
        String targetUrl = BASE_URL + encodedLocation;

        Client client = ClientBuilder.newClient();
        try {
            Response response = client.target(targetUrl)
                    .queryParam("client_id", clientId)
                    .queryParam("client_secret", clientSecret)
                    .queryParam("format", "json")
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if (response.getStatus() != Response.Status.OK.getStatusCode()) {
                logger.warn("Xweather API returned HTTP {} for query: {}", response.getStatus(), locationQuery);
                return null;
            }

            String jsonBody = response.readEntity(String.class);
            return parseWeatherResponse(jsonBody);
        } catch (Exception ex) {
            logger.error("Failed to retrieve weather conditions from Xweather for {}", locationQuery, ex);
            return null;
        } finally {
            client.close();
        }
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
                logger.warn("Xweather response indicated success=false");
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

            double pressureIn = period.path("pressureIN").asDouble(0.0);
            data.barometricPressure = pressureIn > 0 ? pressureIn + " inHg" : "N/A";

            int windMph = period.path("windSpeedMPH").asInt(0);
            String windDir = period.path("windDir").asText("");
            data.windSpeedDir = (windMph + " mph " + windDir).trim();

            int humidity = period.path("humidity").asInt(0);
            String weatherSummary = period.path("weather").asText("Clear");
            data.humiditySky = humidity + "% / " + weatherSummary;

            return data;
        } catch (Exception ex) {
            logger.error("Error parsing Xweather JSON payload", ex);
            return null;
        }
    }

    /**
     * Validate location and API credentials before making an external request.
     */
    private boolean isValidQuery(String locationQuery, String clientId, String clientSecret) {
        return locationQuery != null && !locationQuery.isBlank()
                && clientId != null && !clientId.isBlank()
                && clientSecret != null && !clientSecret.isBlank();
    }
}