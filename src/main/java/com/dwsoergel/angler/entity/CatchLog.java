package com.dwsoergel.angler.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.Objects;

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

    public CatchLog() {
    }

    public CatchLog(String species, double weight, User user) {
        this.species = species;
        this.weight = weight;
        this.user = user;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getLengthIn() {
        return lengthIn;
    }

    public void setLengthIn(double lengthIn) {
        this.lengthIn = lengthIn;
    }

    public String getLureUsed() {
        return lureUsed;
    }

    public void setLureUsed(String lureUsed) {
        this.lureUsed = lureUsed;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public LocalDateTime getCaughtAt() {
        return caughtAt;
    }

    public void setCaughtAt(LocalDateTime caughtAt) {
        this.caughtAt = caughtAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Double getTemperatureF() {
        return temperatureF;
    }

    public void setTemperatureF(Double temperatureF) {
        this.temperatureF = temperatureF;
    }

    public String getBarometricPressure() {
        return barometricPressure;
    }

    public void setBarometricPressure(String barometricPressure) {
        this.barometricPressure = barometricPressure;
    }

    public String getWindSpeedDir() {
        return windSpeedDir;
    }

    public void setWindSpeedDir(String windSpeedDir) {
        this.windSpeedDir = windSpeedDir;
    }

    public String getHumiditySky() {
        return humiditySky;
    }

    public void setHumiditySky(String humiditySky) {
        this.humiditySky = humiditySky;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CatchLog catchLog = (CatchLog) o;
        return Double.compare(catchLog.weight, weight) == 0 &&
                Objects.equals(species, catchLog.species);
    }

    @Override
    public int hashCode() {
        return Objects.hash(species, weight);
    }
}