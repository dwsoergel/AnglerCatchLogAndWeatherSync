package com.dwsoergel.angler.service;

import com.dwsoergel.angler.service.XweatherClient.WeatherData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying XweatherClient JSON parsing into separate typed
 * WeatherData fields across array and single-object response shapes, partial
 * observation payloads, unsuccessful API responses, and malformed JSON.
 */
class XweatherClientTest {
    private XweatherClient client;

    /**
     * Creates a fresh XweatherClient instance before each parsing test runs.
     */
    @BeforeEach
    void setUp() {
        client = new XweatherClient();
    }

    /**
     * Verifies that standard array-based Xweather responses map all typed weather
     * measurements into WeatherData and ignore unrecognized extra fields.
     */
    @Test
    void parseWeatherResponseMapsArrayPayloadSuccessfully() {
        String sampleJson = "{"
                + "\"success\": true,"
                + "\"response\": [{"
                + "  \"periods\": [{"
                + "    \"tempF\": 68.5,"
                + "    \"pressureIN\": 29.92,"
                + "    \"windSpeedMPH\": 12,"
                + "    \"windDir\": \"NW\","
                + "    \"humidity\": 55,"
                + "    \"weather\": \"Partly Cloudy\","
                + "    \"unknownExtraField\": \"ignored\""
                + "  }]"
                + "}]"
                + "}";

        WeatherData data = client.parseWeatherResponse(sampleJson);

        assertNotNull(data);
        assertEquals(Double.valueOf(68.5), data.temperatureF);
        assertEquals(Double.valueOf(29.92), data.pressureInHg);
        assertEquals(Integer.valueOf(12), data.windSpeedMph);
        assertEquals("NW", data.windDirection);
        assertEquals(Integer.valueOf(55), data.humidityPercent);
        assertEquals("Partly Cloudy", data.weatherCondition);
    }

    /**
     * Verifies that single-object response and period structures map populated
     * fields accurately while leaving omitted fields as null rather than inventing
     * defaults or placeholders.
     */
    @Test
    void parseWeatherResponseMapsSingleObjectPayloadSuccessfully() {
        String sampleJson = "{"
                + "\"success\": true,"
                + "\"response\": {"
                + "  \"periods\": {"
                + "    \"tempF\": 54.0,"
                + "    \"pressureIN\": 30.1,"
                + "    \"windSpeedMPH\": 5,"
                + "    \"humidity\": 70"
                + "  }"
                + "}"
                + "}";

        WeatherData data = client.parseWeatherResponse(sampleJson);

        assertNotNull(data);
        assertEquals(Double.valueOf(54.0), data.temperatureF);
        assertEquals(Double.valueOf(30.1), data.pressureInHg);
        assertEquals(Integer.valueOf(5), data.windSpeedMph);
        assertNull(data.windDirection);
        assertEquals(Integer.valueOf(70), data.humidityPercent);
        assertNull(data.weatherCondition);
    }

    /**
     * Verifies that parseWeatherResponse returns null when Xweather indicates the
     * request was unsuccessful or returned no response entries.
     */
    @Test
    void parseWeatherResponseReturnsNullWhenUnsuccessful() {
        String sampleJson = "{\"success\": false, \"response\": []}";

        assertNull(client.parseWeatherResponse(sampleJson));
    }

    /**
     * Verifies that parseWeatherResponse catches malformed JSON input and returns
     * null instead of throwing a parsing exception.
     */
    @Test
    void parseWeatherResponseReturnsNullOnMalformedJson() {
        assertNull(client.parseWeatherResponse("{ not valid json"));
    }
}