package com.dwsoergel.angler.service;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.persistence.GenericDao;
import com.dwsoergel.angler.service.XweatherClient.WeatherData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/**
 * REST resource and application service mapped to /catches that validates catch
 * log payloads, synchronizes weather conditions from Xweather when coordinates
 * and timestamps warrant it, and persists CatchLog records through GenericDao.
 */
@Path("/catches")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CatchLogService {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<CatchLog> dao = new GenericDao<>(CatchLog.class);
    private final GenericDao<User> userDao = new GenericDao<>(User.class);
    private final XweatherClient weatherClient = new XweatherClient();

    /**
     * Request payload DTO carrying submitted catch fields for creation or update
     * operations from servlets or REST clients.
     */
    public static class CatchLogRequest {
        /** Identifier of the User who owns the catch log. */
        public Integer userId;
        /** Caught fish species name. */
        public String species;
        /** Catch weight in pounds. */
        public Double weight;
        /** Catch length in inches. */
        public Double lengthIn;
        /** Lure or tackle used to land the catch. */
        public String lureUsed;
        /** Latitude coordinate in decimal degrees. */
        public Double latitude;
        /** Longitude coordinate in decimal degrees. */
        public Double longitude;
        /** ISO-style date-time string from form or API input, or blank for current time. */
        public String caughtAt;
        /** Optional angler notes for the catch. */
        public String notes;
    }

    /**
     * Returns all persisted CatchLog records across the application.
     *
     * @return list of all CatchLog entities
     */
    @GET
    public List<CatchLog> getAllCatchLogs() {
        return dao.getAll();
    }

    /**
     * Retrieves a single CatchLog by primary key ID, returning HTTP 404 Not Found
     * when no matching record exists.
     *
     * @param id primary key ID of the requested catch log
     * @return HTTP 200 response with the CatchLog entity, or HTTP 404 if not found
     */
    @GET
    @Path("/{id}")
    public Response getCatchLogById(@PathParam("id") int id) {
        CatchLog catchLog = dao.getById(id);

        if (catchLog == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(catchLog).build();
    }

    /**
     * Validates a new catch request, verifies the referenced angler exists, fetches
     * weather data when coordinates are provided, inserts the CatchLog, and returns
     * HTTP 201 Created with the saved entity.
     *
     * @param req incoming catch log payload
     * @return HTTP 201 response with created CatchLog, or HTTP 400 or 404 on invalid input or missing user
     */
    @POST
    public Response createCatchLog(CatchLogRequest req) {
        String validationError = validateCatchRequest(req);
        if (validationError != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validationError)
                    .build();
        }

        User angler = userDao.getById(req.userId);
        if (angler == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        LocalDateTime parsedCaughtAt = resolveCaughtAt(req.caughtAt);
        if (parsedCaughtAt == null) {
            return invalidDateResponse();
        }

        WeatherData weather = fetchWeatherForCoordinates(req.latitude, req.longitude, parsedCaughtAt);

        CatchLog catchLog = new CatchLog(req.species.trim(), req.weight, angler);
        applyExtraFields(catchLog, req, parsedCaughtAt, weather);

        int id = dao.insert(catchLog);
        CatchLog created = dao.getById(id);
        logger.info("Created catch log ID {} for user {}", id, angler.getUsername());

        return Response.status(Response.Status.CREATED)
                .entity(created != null ? created : catchLog)
                .build();
    }

    /**
     * Updates an existing CatchLog after validating input fields and date format,
     * refreshing Xweather conditions only when coordinates or catch timestamp changed.
     *
     * @param id primary key ID of the catch log to update
     * @param req updated catch log fields
     * @return HTTP 200 response with updated CatchLog, or HTTP 400 or 404 if invalid or missing
     */
    @PUT
    @Path("/{id}")
    public Response updateCatchLog(@PathParam("id") int id, CatchLogRequest req) {
        CatchLog existingCatch = dao.getById(id);

        if (existingCatch == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        String validationError = validateCatchRequest(req);
        if (validationError != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(validationError)
                    .build();
        }

        LocalDateTime parsedCaughtAt = resolveCaughtAt(req.caughtAt);
        if (parsedCaughtAt == null) {
            return invalidDateResponse();
        }

        WeatherData weather = null;
        if (shouldRefreshWeather(existingCatch, req.latitude, req.longitude, parsedCaughtAt)) {
            weather = fetchWeatherForCoordinates(req.latitude, req.longitude, parsedCaughtAt);
        }

        existingCatch.setSpecies(req.species.trim());
        existingCatch.setWeight(req.weight);
        applyExtraFields(existingCatch, req, parsedCaughtAt, weather);

        dao.update(existingCatch);
        CatchLog saved = dao.getById(id);
        logger.info("Updated catch log ID {}", id);

        return Response.ok(saved != null ? saved : existingCatch).build();
    }

    /**
     * Parses a catch timestamp string safely, returning null and logging a warning
     * when the string cannot be parsed as a valid date-time.
     *
     * @param caughtAtStr raw date-time string or blank input
     * @return resolved LocalDateTime (defaulting to current time when blank), or null if invalid
     */
    private LocalDateTime resolveCaughtAt(String caughtAtStr) {
        try {
            return parseCaughtAt(caughtAtStr);
        } catch (DateTimeParseException ex) {
            logger.warn("Invalid caughtAt format received: {}", caughtAtStr);
            return null;
        }
    }

    /**
     * Deletes an existing CatchLog by ID without deleting its owning User,
     * returning HTTP 404 Not Found if the catch log does not exist.
     *
     * @param id primary key ID of the catch log to delete
     * @return HTTP 204 No Content on success, or HTTP 404 if not found
     */
    @DELETE
    @Path("/{id}")
    public Response deleteCatchLog(@PathParam("id") int id) {
        CatchLog catchLog = dao.getById(id);

        if (catchLog == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        dao.delete(catchLog);
        logger.info("Deleted catch log ID {}", id);

        return Response.noContent().build();
    }

    /**
     * Requests Xweather conditions for the specified coordinates and timestamp,
     * returning null when either latitude or longitude is missing.
     *
     * @param latitude catch latitude in decimal degrees
     * @param longitude catch longitude in decimal degrees
     * @param caughtAt timestamp used for weather lookup
     * @return WeatherData returned by XweatherClient, or null if coordinates are incomplete
     */
    private WeatherData fetchWeatherForCoordinates(Double latitude, Double longitude, LocalDateTime caughtAt) {
        if (latitude == null || longitude == null) {
            return null;
        }
        String coords = latitude + "," + longitude;
        return weatherClient.getConditionsForDateTime(coords, caughtAt);
    }

    /**
     * Converts a datetime-local string into a LocalDateTime, defaulting blank or
     * null input to the current date-time and throwing DateTimeParseException on
     * malformed strings.
     *
     * @param caughtAtStr date-time string to parse
     * @return parsed LocalDateTime or current local time if blank
     */
    private LocalDateTime parseCaughtAt(String caughtAtStr) {
        if (caughtAtStr == null || caughtAtStr.isBlank()) {
            return LocalDateTime.now();
        }
        return LocalDateTime.parse(caughtAtStr.trim());
    }

    /**
     * Creates a consistent HTTP 400 Bad Request response explaining the expected
     * catch date-time format.
     *
     * @return HTTP 400 response with formatting guidance
     */
    private Response invalidDateResponse() {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity("Invalid catch date format. Please provide a valid date and time (e.g., YYYY-MM-DDTHH:MM).")
                .build();
    }

    /**
     * Copies optional catch attributes onto CatchLog and applies fetched weather
     * measurements whenever a non-null WeatherData result is supplied.
     *
     * @param catchLog target CatchLog entity being populated
     * @param req source request payload
     * @param parsedCaughtAt resolved catch timestamp
     * @param weather fetched weather measurements, or null if skipped or unavailable
     */
    private void applyExtraFields(CatchLog catchLog, CatchLogRequest req, LocalDateTime parsedCaughtAt, WeatherData weather) {
        catchLog.setLengthIn(req.lengthIn != null ? req.lengthIn : 0.0);
        catchLog.setLureUsed(req.lureUsed != null && !req.lureUsed.isBlank() ? req.lureUsed.trim() : null);
        catchLog.setLatitude(req.latitude);
        catchLog.setLongitude(req.longitude);
        catchLog.setCaughtAt(parsedCaughtAt);
        catchLog.setNotes(req.notes != null && !req.notes.isBlank() ? req.notes.trim() : null);

        if (weather != null) {
            catchLog.setTemperatureF(weather.temperatureF);
            catchLog.setPressureInHg(weather.pressureInHg);
            catchLog.setWindSpeedMph(weather.windSpeedMph);
            catchLog.setWindDirection(weather.windDirection);
            catchLog.setHumidityPercent(weather.humidityPercent);
            catchLog.setWeatherCondition(weather.weatherCondition);
        }
    }

    /**
     * Fetches all CatchLog records belonging to a specific user via a property
     * equality query on GenericDao, returning an empty list if the user ID does
     * not match an existing User.
     *
     * @param userId primary key ID of the target angler
     * @return list of CatchLog records owned by the user, or an empty list
     */
    public List<CatchLog> getCatchesForUser(int userId) {
        User angler = userDao.getById(userId);
        if (angler == null) {
            return List.of();
        }
        return dao.getByPropertyEqual("user", angler);
    }

    /**
     * Checks whether catch timestamp, latitude, or longitude changed from the
     * existing saved record so redundant external weather calls are avoided on edits
     * that only change notes, species, weight, length, or lure.
     *
     * @param existing persisted CatchLog prior to update
     * @param newLat updated latitude value
     * @param newLon updated longitude value
     * @param newCaughtAt updated catch timestamp
     * @return true if location or catch timestamp changed, false otherwise
     */
    private boolean shouldRefreshWeather(CatchLog existing, Double newLat, Double newLon, LocalDateTime newCaughtAt) {
        return !Objects.equals(existing.getCaughtAt(), newCaughtAt)
                || !Objects.equals(existing.getLatitude(), newLat)
                || !Objects.equals(existing.getLongitude(), newLon);
    }

    /**
     * Validates required angler ID, species, non-negative finite measurements, and
     * paired latitude/longitude bounds for a catch creation or update request.
     *
     * @param req incoming catch log request payload
     * @return error message describing the first invalid field, or null if valid
     */
    private String validateCatchRequest(CatchLogRequest req) {
        if (req == null) {
            return "Request body is required.";
        }
        if (req.userId == null || req.userId <= 0) {
            return "A valid userId greater than 0 is required.";
        }
        if (req.species == null || req.species.isBlank()) {
            return "Species is required.";
        }
        if (req.species.trim().length() > 255) {
            return "Species must be 255 characters or fewer.";
        }
        if (req.weight == null || !Double.isFinite(req.weight) || req.weight < 0) {
            return "Weight must be a valid number greater than or equal to 0.";
        }
        if (req.lengthIn != null && (!Double.isFinite(req.lengthIn) || req.lengthIn < 0)) {
            return "Length must be a valid number greater than or equal to 0.";
        }

        boolean hasLat = req.latitude != null;
        boolean hasLon = req.longitude != null;
        if (hasLat != hasLon) {
            return "Both latitude and longitude must be provided together.";
        }
        if (hasLat) {
            if (!Double.isFinite(req.latitude) || req.latitude < -90 || req.latitude > 90) {
                return "Latitude must be between -90 and 90.";
            }
            if (!Double.isFinite(req.longitude) || req.longitude < -180 || req.longitude > 180) {
                return "Longitude must be between -180 and 180.";
            }
        }

        return null;
    }
}