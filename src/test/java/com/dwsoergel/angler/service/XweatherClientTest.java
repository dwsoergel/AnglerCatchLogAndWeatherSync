package com.dwsoergel.angler.service;

import com.dwsoergel.angler.service.XweatherClient.WeatherData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for verifying Jackson POJO mapping in XweatherClient.
 */
class XweatherClientTest {
    private XweatherClient client;

    @BeforeEach
    void setUp() {
        client = new XweatherClient();
    }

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
        assertEquals("29.92 inHg", data.barometricPressure);
        assertEquals("12 mph NW", data.windSpeedDir);
        assertEquals("55% / Partly Cloudy", data.humiditySky);
    }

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
        assertEquals("30.1 inHg", data.barometricPressure);
        assertEquals("5 mph", data.windSpeedDir);
        assertEquals("70%", data.humiditySky);
    }

    @Test
    void parseWeatherResponseReturnsNullWhenUnsuccessful() {
        String sampleJson = "{\"success\": false, \"response\": []}";

        assertNull(client.parseWeatherResponse(sampleJson));
    }

    @Test
    void parseWeatherResponseReturnsNullOnMalformedJson() {
        assertNull(client.parseWeatherResponse("{ not valid json"));
    }
}