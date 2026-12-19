package com.dwsoergel.angler.entity;

import org.hibernate.annotations.GenericGenerator;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * JPA entity mapped to the tackle_items table representing a fishing lure or
 * tackle piece associated with a specific User account.
 */
@Entity(name = "TackleItem")
@Table(name = "tackle_items")
public class TackleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    private int id;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "lure_type")
    private String lureType;

    @ManyToOne
    private User user;

    /**
     * Creates an empty TackleItem instance for Hibernate.
     */
    public TackleItem() {
    }

    /**
     * Creates a TackleItem with a name, lure category, and owning angler.
     *
     * @param itemName tackle item or lure name
     * @param lureType lure category or style
     * @param user angler who owns the tackle item
     */
    public TackleItem(String itemName, String lureType, User user) {
        this.itemName = itemName;
        this.lureType = lureType;
        this.user = user;
    }

    /**
     * Returns the primary key ID of the tackle item.
     *
     * @return database identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the primary key ID of the tackle item.
     *
     * @param id database identifier
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the name of the tackle item or lure.
     *
     * @return tackle item name
     */
    public String getItemName() {
        return itemName;
    }

    /**
     * Sets the name of the tackle item or lure.
     *
     * @param itemName tackle item name
     */
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    /**
     * Returns the lure type or category.
     *
     * @return lure type
     */
    public String getLureType() {
        return lureType;
    }

    /**
     * Sets the lure type or category.
     *
     * @param lureType lure type
     */
    public void setLureType(String lureType) {
        this.lureType = lureType;
    }

    /**
     * Returns the User who owns this tackle item.
     *
     * @return owning User entity
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the User who owns this tackle item.
     *
     * @param user owning User entity
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Compares two TackleItem instances based on itemName and lureType.
     *
     * @param o object to compare against
     * @return true if itemName and lureType are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TackleItem tackleItem = (TackleItem) o;
        return Objects.equals(itemName, tackleItem.itemName) &&
                Objects.equals(lureType, tackleItem.lureType);
    }

    /**
     * Computes the hash code from itemName and lureType to match equals.
     *
     * @return hash code for this TackleItem
     */
    @Override
    public int hashCode() {
        return Objects.hash(itemName, lureType);
    }
}