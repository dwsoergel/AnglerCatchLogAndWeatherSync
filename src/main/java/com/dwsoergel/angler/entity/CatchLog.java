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

    @Column(name = "barometric_pressure")
    private String barometricPressure;

    @Column(name = "wind_speed_dir")
    private String windSpeedDir;

    @Column(name = "humidity_sky")
    private String humiditySky;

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
     * Gets barometric pressure.
     *
     * @return the barometric pressure
     */
    public String getBarometricPressure() {
        return barometricPressure;
    }

    /**
     * Sets barometric pressure.
     *
     * @param barometricPressure the barometric pressure
     */
    public void setBarometricPressure(String barometricPressure) {
        this.barometricPressure = barometricPressure;
    }

    /**
     * Gets wind speed dir.
     *
     * @return the wind speed dir
     */
    public String getWindSpeedDir() {
        return windSpeedDir;
    }

    /**
     * Sets wind speed dir.
     *
     * @param windSpeedDir the wind speed dir
     */
    public void setWindSpeedDir(String windSpeedDir) {
        this.windSpeedDir = windSpeedDir;
    }

    /**
     * Gets humidity sky.
     *
     * @return the humidity sky
     */
    public String getHumiditySky() {
        return humiditySky;
    }

    /**
     * Sets humidity sky.
     *
     * @param humiditySky the humidity sky
     */
    public void setHumiditySky(String humiditySky) {
        this.humiditySky = humiditySky;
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