package com.dwsoergel.angler.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity mapped to the users table representing an angler account linked to
 * Cognito authentication and owning one-to-many collections of CatchLog and
 * TackleItem records.
 * Child collections cascade lifecycle operations and remove orphaned children,
 * while helper methods keep both sides of each bidirectional association in sync.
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
     * Creates an empty User instance for Hibernate.
     */
    public User() {

    }

    /**
     * Creates a User with required username and email address.
     *
     * @param username unique angler username
     * @param email contact or login email address
     */
    public User(String username, String email) {
        this.username = username;
        this.email = email;
    }

    /**
     * Adds a CatchLog to this user's collection and sets its back-reference to
     * this User so both sides of the relationship stay consistent.
     *
     * @param catchLog catch log to associate with this user
     */
    // Helper methods for Relationship 1 (CatchLogs)
    public void addCatchLog(CatchLog catchLog) {
        catchLogs.add(catchLog);
        catchLog.setUser(this);
    }

    /**
     * Removes a CatchLog from this user's collection and clears its back-reference
     * to this User.
     *
     * @param catchLog catch log to detach from this user
     */
    public void removeCatchLog(CatchLog catchLog) {
        catchLogs.remove(catchLog);
        catchLog.setUser(null);
    }

    /**
     * Adds a TackleItem to this user's collection and sets its back-reference to
     * this User so both sides of the relationship stay consistent.
     *
     * @param tackleItem tackle item to associate with this user
     */
    // Helper methods for Relationship 2 (TackleItems)
    public void addTackleItem(TackleItem tackleItem) {
        tackleItems.add(tackleItem);
        tackleItem.setUser(this);
    }

    /**
     * Removes a TackleItem from this user's collection and clears its back-reference
     * to this User.
     *
     * @param tackleItem tackle item to detach from this user
     */
    public void removeTackleItem(TackleItem tackleItem) {
        tackleItems.remove(tackleItem);
        tackleItem.setUser(null);
    }

    /**
     * Returns the primary key ID of the user.
     *
     * @return database identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the primary key ID of the user.
     *
     * @param id database identifier
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the unique Amazon Cognito subject identifier linked to this user.
     *
     * @return Cognito sub identifier, or null if unlinked
     */
    public String getCognitoSub() {
        return cognitoSub;
    }

    /**
     * Sets the unique Amazon Cognito subject identifier linked to this user.
     *
     * @param cognitoSub Cognito sub identifier
     */
    public void setCognitoSub(String cognitoSub) {
        this.cognitoSub = cognitoSub;
    }

    /**
     * Returns the unique username for this angler.
     *
     * @return username string
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the unique username for this angler.
     *
     * @param username username string
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the email address associated with this user.
     *
     * @return email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address associated with this user.
     *
     * @param email email address
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the list of catch logs belonging to this user.
     *
     * @return list of CatchLog entities
     */
    public List<CatchLog> getCatchLogs() {
        return catchLogs;
    }

    /**
     * Replaces the list of catch logs belonging to this user.
     *
     * @param catchLogs list of CatchLog entities
     */
    public void setCatchLogs(List<CatchLog> catchLogs) {
        this.catchLogs = catchLogs;
    }

    /**
     * Returns the list of tackle items belonging to this user.
     *
     * @return list of TackleItem entities
     */
    public List<TackleItem> getTackleItems() {
        return tackleItems;
    }

    /**
     * Replaces the list of tackle items belonging to this user.
     *
     * @param tackleItems list of TackleItem entities
     */
    public void setTackleItems(List<TackleItem> tackleItems) {
        this.tackleItems = tackleItems;
    }

    /**
     * Returns a readable summary containing the user ID, username, and email.
     *
     * @return string representation of the User
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}