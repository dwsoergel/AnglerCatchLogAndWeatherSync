package com.dwsoergel.angler.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * The type Catch log.
 */
@Entity(name = "CatchLog")
@Table(name = "catch_logs")
public class CatchLog {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private int id;

    private String species;

    private double weight;

    @Column(name = "length_in")
    private double lengthIn;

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
     * Instantiates a new Catch log.
     */
    public CatchLog() {
    }

    /**
     * Instantiates a new Catch log.
     *
     * @param species the species
     * @param weight  the weight
     * @param user    the user
     */
    public CatchLog(String species, double weight, User user) {
        this.species = species;
        this.weight = weight;
        this.user = user;
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets species.
     *
     * @return the species
     */
    public String getSpecies() {
        return species;
    }

    /**
     * Sets species.
     *
     * @param species the species
     */
    public void setSpecies(String species) {
        this.species = species;
    }

    /**
     * Gets weight.
     *
     * @return the weight
     */
    public double getWeight() {
        return weight;
    }

    /**
     * Sets weight.
     *
     * @param weight the weight
     */
    public void setWeight(double weight) {
        this.weight = weight;
    }

    /**
     * Gets length in.
     *
     * @return the length in
     */
    public double getLengthIn() {
        return lengthIn;
    }

    /**
     * Sets length in.
     *
     * @param lengthIn the length in
     */
    public void setLengthIn(double lengthIn) {
        this.lengthIn = lengthIn;
    }

    /**
     * Gets lure used.
     *
     * @return the lure used
     */
    public String getLureUsed() {
        return lureUsed;
    }

    /**
     * Sets lure used.
     *
     * @param lureUsed the lure used
     */
    public void setLureUsed(String lureUsed) {
        this.lureUsed = lureUsed;
    }

    /**
     * Gets latitude.
     *
     * @return the latitude
     */
    public Double getLatitude() {
        return latitude;
    }

    /**
     * Sets latitude.
     *
     * @param latitude the latitude
     */
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    /**
     * Gets longitude.
     *
     * @return the longitude
     */
    public Double getLongitude() {
        return longitude;
    }

    /**
     * Sets longitude.
     *
     * @param longitude the longitude
     */
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    /**
     * Gets caught at.
     *
     * @return the caught at
     */
    public LocalDateTime getCaughtAt() {
        return caughtAt;
    }

    /**
     * Sets caught at.
     *
     * @param caughtAt the caught at
     */
    public void setCaughtAt(LocalDateTime caughtAt) {
        this.caughtAt = caughtAt;
    }

    /**
     * Gets notes.
     *
     * @return the notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets notes.
     *
     * @param notes the notes
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Gets temperature f.
     *
     * @return the temperature f
     */
    public Double getTemperatureF() {
        return temperatureF;
    }

    /**
     * Sets temperature f.
     *
     * @param temperatureF the temperature f
     */
    public void setTemperatureF(Double temperatureF) {
        this.temperatureF = temperatureF;
    }

    /**
     * Gets pressure in hg.
     *
     * @return the pressure in hg
     */
    public Double getPressureInHg() {
        return pressureInHg;
    }

    /**
     * Sets pressure in hg.
     *
     * @param pressureInHg the pressure in hg
     */
    public void setPressureInHg(Double pressureInHg) {
        this.pressureInHg = pressureInHg;
    }

    /**
     * Gets wind speed mph.
     *
     * @return the wind speed mph
     */
    public Integer getWindSpeedMph() {
        return windSpeedMph;
    }

    /**
     * Sets wind speed mph.
     *
     * @param windSpeedMph the wind speed mph
     */
    public void setWindSpeedMph(Integer windSpeedMph) {
        this.windSpeedMph = windSpeedMph;
    }

    /**
     * Gets wind direction.
     *
     * @return the wind direction
     */
    public String getWindDirection() {
        return windDirection;
    }

    /**
     * Sets wind direction.
     *
     * @param windDirection the wind direction
     */
    public void setWindDirection(String windDirection) {
        this.windDirection = windDirection;
    }

    /**
     * Gets humidity percent.
     *
     * @return the humidity percent
     */
    public Integer getHumidityPercent() {
        return humidityPercent;
    }

    /**
     * Sets humidity percent.
     *
     * @param humidityPercent the humidity percent
     */
    public void setHumidityPercent(Integer humidityPercent) {
        this.humidityPercent = humidityPercent;
    }

    /**
     * Gets weather condition.
     *
     * @return the weather condition
     */
    public String getWeatherCondition() {
        return weatherCondition;
    }

    /**
     * Sets weather condition.
     *
     * @param weatherCondition the weather condition
     */
    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
    }

    /**
     * Gets user.
     *
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets user.
     *
     * @param user the user
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Gets formatted caught at.
     *
     * @return the formatted caught at
     */
    public String getFormattedCaughtAt() {
        if (caughtAt == null) {
            return "N/A";
        }
        return caughtAt.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy h:mm a"));
    }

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

    @Override
    public int hashCode() {
        return id != 0 ? Objects.hash(id) : getClass().hashCode();
    }
}