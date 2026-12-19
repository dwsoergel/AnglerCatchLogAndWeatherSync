package com.dwsoergel.angler.persistence;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.testUtils.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests verifying Hibernate CRUD operations, property-based queries,
 * and typed weather column mappings for CatchLog via GenericDao.
 * Each test resets the database with cleandb.sql before running so tests
 * operate on predictable seeded records rather than calling DAO insert methods
 * to set up preconditions for read, update, or delete tests.
 */
class CatchDaoTest {

    private GenericDao<CatchLog> catchDao;
    private GenericDao<User> userDao;

    /**
     * Resets the test database to its baseline seeded state and initializes fresh
     * DAOs prior to each test method to guarantee test isolation.
     */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");
        catchDao = new GenericDao<>(CatchLog.class);
        userDao = new GenericDao<>(User.class);
    }

    /**
     * Verifies that retrieving all catch logs returns the exact number of rows
     * seeded by cleandb.sql.
     */
    @Test
    void getAllCatchesSuccess() {
        List<CatchLog> catches = catchDao.getAll();

        assertNotNull(catches);
        assertEquals(1, catches.size());
        assertEquals("Largemouth Bass", catches.get(0).getSpecies());
    }

    /**
     * Verifies that fetching the seeded catch log by primary key returns the expected
     * catch attributes along with all separately typed weather measurement columns.
     */
    @Test
    void getCatchByIdSuccess() {
        CatchLog retrieved = catchDao.getById(1);

        assertNotNull(retrieved);
        assertEquals("Largemouth Bass", retrieved.getSpecies());
        assertEquals(3.5, retrieved.getWeight());
        assertEquals(18.0, retrieved.getLengthIn());
        assertEquals("Wacky Worm", retrieved.getLureUsed());
        assertEquals(Double.valueOf(68.5), retrieved.getTemperatureF());
        assertEquals(Double.valueOf(29.92), retrieved.getPressureInHg());
        assertEquals(Integer.valueOf(12), retrieved.getWindSpeedMph());
        assertEquals("NW", retrieved.getWindDirection());
        assertEquals(Integer.valueOf(55), retrieved.getHumidityPercent());
        assertEquals("Partly Cloudy", retrieved.getWeatherCondition());
    }

    /**
     * Verifies that inserting a new catch log linked to an existing seeded user persists
     * both the catch details and typed weather fields, and that the record can be
     * reloaded with its generated primary key.
     */
    @Test
    void insertCatchSuccess() {
        User seededUser = userDao.getById(1);
        assertNotNull(seededUser);

        CatchLog newCatch = new CatchLog("Smallmouth Bass", 3.2, seededUser);
        newCatch.setTemperatureF(62.0);
        newCatch.setPressureInHg(30.05);
        newCatch.setWindSpeedMph(7);
        newCatch.setWindDirection("SW");
        newCatch.setHumidityPercent(60);
        newCatch.setWeatherCondition("Clear");

        int id = catchDao.insert(newCatch);
        CatchLog retrieved = catchDao.getById(id);

        assertTrue(id > 0);
        assertNotNull(retrieved);
        assertEquals("Smallmouth Bass", retrieved.getSpecies());
        assertEquals(seededUser.getId(), retrieved.getUser().getId());
        assertEquals(Double.valueOf(62.0), retrieved.getTemperatureF());
        assertEquals(Double.valueOf(30.05), retrieved.getPressureInHg());
        assertEquals(Integer.valueOf(7), retrieved.getWindSpeedMph());
        assertEquals("SW", retrieved.getWindDirection());
        assertEquals(Integer.valueOf(60), retrieved.getHumidityPercent());
        assertEquals("Clear", retrieved.getWeatherCondition());
    }

    /**
     * Verifies that modifying fields on the seeded catch log and calling update
     * persists the changes in the database without altering unrelated fields.
     */
    @Test
    void updateCatchSuccess() {
        CatchLog retrieved = catchDao.getById(1);
        assertNotNull(retrieved);

        retrieved.setSpecies("Yellow Perch");
        retrieved.setPressureInHg(30.12);
        catchDao.update(retrieved);

        CatchLog updated = catchDao.getById(1);
        assertNotNull(updated);
        assertEquals("Yellow Perch", updated.getSpecies());
        assertEquals(Double.valueOf(30.12), updated.getPressureInHg());
    }

    /**
     * Verifies that deleting the seeded catch log removes only that catch record and
     * leaves its associated owning User intact in the database.
     */
    @Test
    void deleteCatchSuccess() {
        CatchLog retrieved = catchDao.getById(1);
        assertNotNull(retrieved);
        int ownerId = retrieved.getUser().getId();

        catchDao.delete(retrieved);

        assertNull(catchDao.getById(1));
        assertNotNull(userDao.getById(ownerId));
    }

    /**
     * Verifies that querying by exact user property returns only catch logs
     * belonging to the seeded angler account.
     */
    @Test
    void getCatchByPropertyEqualSuccess() {
        User user = userDao.getById(1);
        assertNotNull(user);

        List<CatchLog> catches = catchDao.getByPropertyEqual("user", user);
        assertEquals(1, catches.size());
        assertEquals("Largemouth Bass", catches.get(0).getSpecies());
    }

    /**
     * Verifies that querying by a partial species name matches seeded catch records
     * without requiring the full species string.
     */
    @Test
    void getCatchByPropertyLikeSuccess() {
        List<CatchLog> catches = catchDao.getByPropertyLike("species", "Bass");
        assertEquals(1, catches.size());
        assertEquals("Largemouth Bass", catches.get(0).getSpecies());
    }
}