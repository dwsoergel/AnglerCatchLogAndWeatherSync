package com.dwsoergel.angler.persistence;

import com.dwsoergel.angler.entity.TackleItem;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.testUtils.Database;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests verifying Hibernate CRUD operations and property queries for
 * TackleItem entities through GenericDao.
 * Resets the database with cleandb.sql before each test method so database
 * state starts from a known baseline.
 */
class TackleDaoTest {

    private GenericDao<TackleItem> tackleDao;
    private GenericDao<User> userDao;
    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * Resets the database using cleandb.sql and initializes GenericDao instances
     * for TackleItem and User prior to each test.
     */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");
        tackleDao = new GenericDao<>(TackleItem.class);
        userDao = new GenericDao<>(User.class);
    }

    /**
     * Verifies that querying all tackle items returns a non-null list from the database.
     */
    @Test
    void getAllTackleSuccess() {
        List<TackleItem> tackleItems = tackleDao.getAll();
        assertNotNull(tackleItems);
    }

    /**
     * Verifies that inserting a new TackleItem for a user and looking it up by ID
     * returns the persisted item with its expected name.
     */
    @Test
    void getTackleByIdSuccess() {
        User user = new User("tackleUser", "tackle@example.com");
        userDao.insert(user);

        TackleItem tackleItem = new TackleItem("Spinnerbait", "Hard Bait", user);
        int id = tackleDao.insert(tackleItem);

        TackleItem retrieved = tackleDao.getById(id);
        assertNotNull(retrieved);
        assertEquals("Spinnerbait", retrieved.getItemName());
    }

    /**
     * Verifies that updating an existing TackleItem's itemName persists the change
     * when reloaded from the database.
     */
    @Test
    void updateTackleSuccess() {
        User user = new User("updateTackleUser", "ut@example.com");
        userDao.insert(user);

        TackleItem tackleItem = new TackleItem("Jig", "Metal", user);
        int id = tackleDao.insert(tackleItem);

        TackleItem retrieved = tackleDao.getById(id);
        retrieved.setItemName("Football Jig");
        tackleDao.update(retrieved);

        TackleItem updated = tackleDao.getById(id);
        assertEquals("Football Jig", updated.getItemName());
    }

    /**
     * Verifies that deleting a TackleItem removes the record so subsequent lookups
     * by ID return null.
     */
    @Test
    void deleteTackleSuccess() {
        User user = new User("deleteTackleUser", "dt@example.com");
        userDao.insert(user);

        TackleItem tackleItem = new TackleItem("Frog", "Topwater", user);
        int id = tackleDao.insert(tackleItem);

        TackleItem retrieved = tackleDao.getById(id);
        tackleDao.delete(retrieved);
        assertNull(tackleDao.getById(id));
    }

    /**
     * Verifies that searching by an exact lureType property value returns matching
     * seeded tackle items such as Wacky Worm under Soft Plastic.
     */
    @Test
    void getTackleByPropertyEqualSuccess() {
        List<TackleItem> tackleItems = tackleDao.getByPropertyEqual("lureType", "Soft Plastic");
        assertEquals(1, tackleItems.size());
        assertEquals("Wacky Worm", tackleItems.get(0).getItemName());
    }

    /**
     * Verifies that searching by a partial itemName substring returns matching
     * tackle items without requiring the full item name.
     */
    @Test
    void getTackleByPropertyLikeSuccess() {
        List<TackleItem> tackleItems = tackleDao.getByPropertyLike("itemName", "Worm");
        assertEquals(1, tackleItems.size());
        assertEquals("Wacky Worm", tackleItems.get(0).getItemName());
    }
}