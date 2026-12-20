package com.dwsoergel.angler.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA entity mapped to the catch_logs table representing a recorded fish catch,
 * its location and timestamp, optional notes, typed weather measurements synced
 * from Xweather, and its owning User account.
 */
@Entity(name = "CatchLog")
@Table(name = "catch_logs")
public class CatchLog {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private int id;

    // TODO (V2): Replace free-form species string with a normalized species lookup table
    // to keep species naming consistent across dashboard filters and statistics.
    private String species;

    private double weight;

    @Column(name = "length_in")
    private double lengthIn;

    // TODO (V2): Replace free-form lureUsed text with a relationship to TackleItem
    // so catch logs reuse the angler's tackle box entries consistently.
    @Column(name = "lure_used")
    private String lureUsed;

    private Double latitude;

    private Double longitude;

    @Column(name = "caught_at")
    private LocalDateTime caughtAt;

    private String notes;

    @Column(name = "temperature_f")
    private Double temperatureF;

    @Column(name = "pressure_in_hg")
    private Double pressureInHg;

    @Column(name = "wind_speed_mph")
    private Integer windSpeedMph;

    @Column(name = "wind_direction")
    private String windDirection;

    @Column(name = "humidity_percent")
    private Integer humidityPercent;

    @Column(name = "weather_condition")
    private String weatherCondition;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * Creates an empty CatchLog instance for Hibernate and request mapping.
     */
    public CatchLog() {
    }

    /**
     * Creates a CatchLog with the core required fields and owning angler.
     *
     * @param species caught fish species name
     * @param weight catch weight in pounds
     * @param user angler who recorded the catch
     */
    public CatchLog(String species, double weight, User user) {
        this.species = species;
        this.weight = weight;
        this.user = user;
    }

    /**
     * Returns the primary key ID of the catch log.
     *
     * @return database identifier, or 0 before persistence
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the primary key ID of the catch log.
     *
     * @param id database identifier
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the recorded fish species.
     *
     * @return species name
     */
    public String getSpecies() {
        return species;
    }

    /**
     * Sets the recorded fish species.
     *
     * @param species species name
     */
    public void setSpecies(String species) {
        this.species = species;
    }

    /**
     * Returns the recorded catch weight in pounds.
     *
     * @return weight in pounds
     */
    public double getWeight() {
        return weight;
    }

    /**
     * Sets the recorded catch weight in pounds.
     *
     * @param weight weight in pounds
     */
    public void setWeight(double weight) {
        this.weight = weight;
    }

    /**
     * Returns the recorded fish length in inches.
     *
     * @return length in inches
     */
    public double getLengthIn() {
        return lengthIn;
    }

    /**
     * Sets the recorded fish length in inches.
     *
     * @param lengthIn length in inches
     */
    public void setLengthIn(double lengthIn) {
        this.lengthIn = lengthIn;
    }

    /**
     * Returns the lure or tackle used for the catch.
     *
     * @return lure description, or null if unspecified
     */
    public String getLureUsed() {
        return lureUsed;
    }

    /**
     * Sets the lure or tackle used for the catch.
     *
     * @param lureUsed lure description
     */
    public void setLureUsed(String lureUsed) {
        this.lureUsed = lureUsed;
    }

    /**
     * Returns the latitude coordinate where the catch occurred.
     *
     * @return latitude in decimal degrees, or null if not recorded
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Sets the latitude coordinate where the catch occurred.
     *
     * @param latitude latitude in decimal degrees
     */
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    /**
     * Returns the longitude coordinate where the catch occurred.
     *
     * @return longitude in decimal degrees, or null if not recorded
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Sets the longitude coordinate where the catch occurred.
     *
     * @param longitude longitude in decimal degrees
     */
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    /**
     * Returns the date and time when the catch was recorded.
     *
     * @return catch timestamp, or null if unset
     */
    public LocalDateTime getCaughtAt() {
        return caughtAt;
    }

    /**
     * Sets the date and time when the catch was recorded.
     *
     * @param caughtAt catch timestamp
     */
    public void setCaughtAt(LocalDateTime caughtAt) {
        this.caughtAt = caughtAt;
    }

    /**
     * Returns free-form angler notes for the catch.
     *
     * @return catch notes, or null if none
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets free-form angler notes for the catch.
     *
     * @param notes catch notes
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Returns the air temperature in degrees Fahrenheit at catch time.
     *
     * @return temperature in Fahrenheit, or null if unavailable
     */
    public Double getTemperatureF() {
        return temperatureF;
    }

    /**
     * Sets the air temperature in degrees Fahrenheit at catch time.
     *
     * @param temperatureF temperature in Fahrenheit
     */
    public void setTemperatureF(Double temperatureF) {
        this.temperatureF = temperatureF;
    }

    /**
     * Returns the barometric pressure in inches of mercury.
     *
     * @return pressure in inHg, or null if unavailable
     */
    public Double getPressureInHg() {
        return pressureInHg;
    }

    /**
     * Sets the barometric pressure in inches of mercury.
     *
     * @param pressureInHg pressure in inHg
     */
    public void setPressureInHg(Double pressureInHg) {
        this.pressureInHg = pressureInHg;
    }

    /**
     * Returns the sustained wind speed in miles per hour.
     *
     * @return wind speed in mph, or null if unavailable
     */
    public Integer getWindSpeedMph() {
        return windSpeedMph;
    }

    /**
     * Sets the sustained wind speed in miles per hour.
     *
     * @param windSpeedMph wind speed in mph
     */
    public void setWindSpeedMph(Integer windSpeedMph) {
        this.windSpeedMph = windSpeedMph;
    }

    /**
     * Returns the cardinal or ordinal wind direction label.
     *
     * @return wind direction string, or null if unavailable
     */
    public String getWindDirection() {
        return windDirection;
    }

    /**
     * Sets the cardinal or ordinal wind direction label.
     *
     * @param windDirection wind direction string
     */
    public void setWindDirection(String windDirection) {
        this.windDirection = windDirection;
    }

    /**
     * Returns the relative humidity as a whole percentage.
     *
     * @return humidity percentage, or null if unavailable
     */
    public Integer getHumidityPercent() {
        return humidityPercent;
    }

    /**
     * Sets the relative humidity as a whole percentage.
     *
     * @param humidityPercent humidity percentage
     */
    public void setHumidityPercent(Integer humidityPercent) {
        this.humidityPercent = humidityPercent;
    }

    /**
     * Returns the sky or weather condition summary text.
     *
     * @return weather condition text, or null if unavailable
     */
    public String getWeatherCondition() {
        return weatherCondition;
    }

    /**
     * Sets the sky or weather condition summary text.
     *
     * @param weatherCondition weather condition text
     */
    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    /**
     * Returns the User who owns this catch log.
     *
     * @return owning User entity
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the User who owns this catch log.
     *
     * @param user owning User entity
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Formats the catch timestamp for JSP display, returning N/A when caughtAt is null.
     *
     * @return formatted date and time string, or N/A if unset
     */
    public String getFormattedCaughtAt() {
        if (caughtAt == null) {
            return "N/A";
        }
        return caughtAt.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy h:mm a"));
    }

    /**
     * Compares two CatchLog entities by primary key ID, returning false if either
     * entity is transient (ID equal to 0) so unsaved instances do not falsely match.
     *
     * @param o object to compare against
     * @return true if both are CatchLog instances with matching non-zero IDs
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CatchLog catchLog = (CatchLog) o;
        if (id == 0 || catchLog.id == 0) {
            return false;
        }
        return id == catchLog.id;
    }

    /**
     * Generates a hash consistent with equals using the non-zero ID or class hash
     * for transient entities.
     *
     * @return hash code for this CatchLog
     */
    @Override
    public int hashCode() {
        return id != 0 ? Objects.hash(id) : getClass().hashCode();
    }
}