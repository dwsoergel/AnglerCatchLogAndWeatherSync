package com.dwsoergel.angler.entity;

import org.hibernate.annotations.GenericGenerator;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * The type Tackle item.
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
     * Instantiates a new Tackle item.
     */
    public TackleItem() {
    }

    /**
     * Instantiates a new Tackle item.
     *
     * @param itemName the item name
     * @param lureType the lure type
     * @param user     the user
     */
    public TackleItem(String itemName, String lureType, User user) {
        this.itemName = itemName;
        this.lureType = lureType;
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
     * Gets item name.
     *
     * @return the item name
     */
    public String getItemName() {
        return itemName;
    }

    /**
     * Sets item name.
     *
     * @param itemName the item name
     */
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    /**
     * Gets lure type.
     *
     * @return the lure type
     */
    public String getLureType() {
        return lureType;
    }

    /**
     * Sets lure type.
     *
     * @param lureType the lure type
     */
    public void setLureType(String lureType) {
        this.lureType = lureType;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TackleItem tackleItem = (TackleItem) o;
        return Objects.equals(itemName, tackleItem.itemName) &&
                Objects.equals(lureType, tackleItem.lureType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemName, lureType);
    }
}
