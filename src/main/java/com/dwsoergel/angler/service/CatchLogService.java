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
 * REST and application service for managing catch logs with Xweather synchronization.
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
     * Request payload for creating or updating a catch log.
     */
    public static class CatchLogRequest {
        /**
         * The User id.
         */
        public Integer userId;
        /**
         * The Species.
         */
        public String species;
        /**
         * The Weight.
         */
        public Double weight;
        /**
         * The Length in.
         */
        public Double lengthIn;
        /**
         * The Lure used.
         */
        public String lureUsed;
        /**
         * The Latitude.
         */
        public Double latitude;
        /**
         * The Longitude.
         */
        public Double longitude;
        /**
         * The Caught at.
         */
        public String caughtAt;
        /**
         * The Notes.
         */
        public String notes;
    }

    /**
     * Retrieve all catch logs.
     *
     * @return list of catch logs
     */
    @GET
    public List<CatchLog> getAllCatchLogs() {
        return dao.getAll();
    }

    /**
     * Retrieve a catch log by ID.
     *
     * @param id the catch log ID
     * @return HTTP response containing the catch log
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
     * Create a new catch log and automatically attach Xweather conditions.
     *
     * @param req the catch log request payload
     * @return HTTP response containing the newly created catch log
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
     * Update an existing catch log.
     *
     * @param id  the catch log ID
     * @param req the updated catch log payload
     * @return HTTP response containing the updated catch log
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
     * Parses the catch timestamp, returning null and logging a warning if the format is invalid.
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
     * Delete an existing catch log.
     *
     * @param id the catch log ID
     * @return HTTP response indicating deletion result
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
     * Fetch weather conditions from Xweather for the given coordinates and catch timestamp.
     */
    private WeatherData fetchWeatherForCoordinates(Double latitude, Double longitude, LocalDateTime caughtAt) {
        if (latitude == null || longitude == null) {
            return null;
        }
        String coords = latitude + "," + longitude;
        return weatherClient.getConditionsForDateTime(coords, caughtAt);
    }

    /**
     * Parses the HTML datetime-local string into a LocalDateTime.
     * Blank or missing values default to the current time; invalid formats throw an exception.
     */
    private LocalDateTime parseCaughtAt(String caughtAtStr) {
        if (caughtAtStr == null || caughtAtStr.isBlank()) {
            return LocalDateTime.now();
        }
        return LocalDateTime.parse(caughtAtStr.trim());
    }

    /**
     * Builds the standard 400 Bad Request response for invalid catch date formats.
     */
    private Response invalidDateResponse() {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity("Invalid catch date format. Please provide a valid date and time (e.g., YYYY-MM-DDTHH:MM).")
                .build();
    }

    /**
     * Map optional catch and weather fields onto CatchLog.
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
     * Gets catches for user using a Hibernate property query instead of loading all catches.
     *
     * @param userId the user id
     * @return the catches for user
     */
    public List<CatchLog> getCatchesForUser(int userId) {
        User angler = userDao.getById(userId);
        if (angler == null) {
            return List.of();
        }
        return dao.getByPropertyEqual("user", angler);
    }

    /**
     * Determines whether the catch date/time or coordinates changed compared to the saved record.
     *
     * @param existing    the currently saved catch log
     * @param newLat      the incoming latitude
     * @param newLon      the incoming longitude
     * @param newCaughtAt the incoming catch timestamp
     * @return true if caughtAt, latitude, or longitude changed; false otherwise
     */
    private boolean shouldRefreshWeather(CatchLog existing, Double newLat, Double newLon, LocalDateTime newCaughtAt) {
        return !Objects.equals(existing.getCaughtAt(), newCaughtAt)
                || !Objects.equals(existing.getLatitude(), newLat)
                || !Objects.equals(existing.getLongitude(), newLon);
    }

    /**
     * Validates required fields, numeric bounds, and coordinate ranges for a catch log request.
     *
     * @param req the incoming request payload
     * @return a validation error message if invalid, or null if the request is valid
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