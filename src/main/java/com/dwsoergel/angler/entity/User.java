package com.dwsoergel.angler.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;
import java.util.ArrayList;
import java.util.List;

/**
 * The type User.
 */
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private int id;

    @Column(name = "cognito_sub", unique = true)
    private String cognitoSub;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "email", nullable = false)
    private String email;

    // Relationship 1: User has many catch logs
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CatchLog> catchLogs = new ArrayList<>();

    // Relationship 2: User has many tackle items
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<TackleItem> tackleItems = new ArrayList<>();

    /**
     * Instantiates a new User.
     */
    public User() {

    }

    /**
     * Instantiates a new User.
     *
     * @param username the username
     * @param email    the email
     */
    public User(String username, String email) {
        this.username = username;
        this.email = email;
    }

    /**
     * Add catch log.
     *
     * @param catchLog the catch log
     */
// Helper methods for Relationship 1 (CatchLogs)
    public void addCatchLog(CatchLog catchLog) {
        catchLogs.add(catchLog);
        catchLog.setUser(this);
    }

    /**
     * Remove catch log.
     *
     * @param catchLog the catch log
     */
    public void removeCatchLog(CatchLog catchLog) {
        catchLogs.remove(catchLog);
        catchLog.setUser(null);
    }

    /**
     * Add tackle item.
     *
     * @param tackleItem the tackle item
     */
// Helper methods for Relationship 2 (TackleItems)
    public void addTackleItem(TackleItem tackleItem) {
        tackleItems.add(tackleItem);
        tackleItem.setUser(this);
    }

    /**
     * Remove tackle item.
     *
     * @param tackleItem the tackle item
     */
    public void removeTackleItem(TackleItem tackleItem) {
        tackleItems.remove(tackleItem);
        tackleItem.setUser(null);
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
     * Gets cognito sub.
     *
     * @return the cognito sub
     */
    public String getCognitoSub() {
        return cognitoSub;
    }

    /**
     * Sets cognito sub.
     *
     * @param cognitoSub the cognito sub
     */
    public void setCognitoSub(String cognitoSub) {
        this.cognitoSub = cognitoSub;
    }

    /**
     * Gets username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets username.
     *
     * @param username the username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets email.
     *
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets email.
     *
     * @param email the email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets catch logs.
     *
     * @return the catch logs
     */
    public List<CatchLog> getCatchLogs() {
        return catchLogs;
    }

    /**
     * Sets catch logs.
     *
     * @param catchLogs the catch logs
     */
    public void setCatchLogs(List<CatchLog> catchLogs) {
        this.catchLogs = catchLogs;
    }

    /**
     * Gets tackle items.
     *
     * @return the tackle items
     */
    public List<TackleItem> getTackleItems() {
        return tackleItems;
    }

    /**
     * Sets tackle items.
     *
     * @param tackleItems the tackle items
     */
    public void setTackleItems(List<TackleItem> tackleItems) {
        this.tackleItems = tackleItems;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
