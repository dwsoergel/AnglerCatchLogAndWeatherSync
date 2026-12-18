package com.dwsoergel.angler.persistence;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.testUtils.Database;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Catch dao test.
 */
class CatchDaoTest {

    private GenericDao<CatchLog> catchDao;
    private GenericDao<User> userDao;
    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");
        catchDao = new GenericDao<>(CatchLog.class);
        userDao = new GenericDao<>(User.class);
    }

    /**
     * Gets all catches success.
     */
    @Test
    void getAllCatchesSuccess() {
        List<CatchLog> catches = catchDao.getAll();
        assertNotNull(catches);
    }

    /**
     * Gets catch by id success.
     */
    @Test
    void getCatchByIdSuccess() {
        User user = new User("catchUser", "catch@example.com");
        userDao.insert(user);

        CatchLog catchLog = new CatchLog("Smallmouth Bass", 3.2, user);
        int id = catchDao.insert(catchLog);

        CatchLog retrieved = catchDao.getById(id);
        assertNotNull(retrieved);
        assertEquals("Smallmouth Bass", retrieved.getSpecies());
    }

    /**
     * Update catch success.
     */
    @Test
    void updateCatchSuccess() {
        User user = new User("updateCatchUser", "uc@example.com");
        userDao.insert(user);

        CatchLog catchLog = new CatchLog("Perch", 1.0, user);
        int id = catchDao.insert(catchLog);

        CatchLog retrieved = catchDao.getById(id);
        retrieved.setSpecies("Yellow Perch");
        catchDao.update(retrieved);

        CatchLog updated = catchDao.getById(id);
        assertEquals("Yellow Perch", updated.getSpecies());
    }

    /**
     * Delete catch success.
     */
    @Test
    void deleteCatchSuccess() {
        User user = new User("deleteCatchUser", "dc@example.com");
        userDao.insert(user);

        CatchLog catchLog = new CatchLog("Bluegill", 0.8, user);
        int id = catchDao.insert(catchLog);

        CatchLog retrieved = catchDao.getById(id);
        catchDao.delete(retrieved);
        assertNull(catchDao.getById(id));
    }

    /**
     * Verifies that querying by exact user returns catch logs belonging to that angler.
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
     * Verifies that querying by a partial species name finds matching catch logs case-insensitively.
     */
    @Test
    void getCatchByPropertyLikeSuccess() {
        List<CatchLog> catches = catchDao.getByPropertyLike("species", "Bass");
        assertEquals(1, catches.size());
        assertEquals("Largemouth Bass", catches.get(0).getSpecies());
    }
}