package com.dwsoergel.angler.persistence;

import com.dwsoergel.angler.entity.CatchLog;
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
 * Integration tests verifying User persistence, property lookups, one-to-many
 * cascading inserts and deletes with CatchLog and TackleItem, and independent
 * child deletion behavior against cleandb.sql.
 */
class UserDaoTest {

    private GenericDao<User> userDao;
    private GenericDao<CatchLog> catchLogDao;
    private GenericDao<TackleItem> tackleDao;
    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * Resets the database to the seeded state in cleandb.sql and initializes DAOs
     * for User, CatchLog, and TackleItem before each test runs.
     */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");
        userDao = new GenericDao<>(User.class);
        catchLogDao = new GenericDao<>(CatchLog.class);
        tackleDao = new GenericDao<>(TackleItem.class);
    }

    /**
     * Verifies that getAll returns both seeded user accounts from cleandb.sql.
     */
    @Test
    void getAllUsersSuccess() {
        List<User> users = userDao.getAll();
        logger.debug("Retrieved {} users.", users.size());

        assertEquals(2, users.size());
    }

    /**
     * Verifies that fetching seeded user ID 1 returns the expected username and
     * email address.
     */
    @Test
    void getByIdSuccess() {
        User retrievedUser = userDao.getById(1);

        assertNotNull(retrievedUser);
        assertEquals("angler1", retrievedUser.getUsername());
        assertEquals("angler1@example.com", retrievedUser.getEmail());
    }

    /**
     * Verifies that updating a seeded user's email and calling update persists
     * the new email address across reloads.
     */
    @Test
    void updateUserSuccess() {
        User retrieved = userDao.getById(1);
        assertNotNull(retrieved);

        retrieved.setEmail("updated@example.com");
        userDao.update(retrieved);

        User updated = userDao.getById(1);
        assertEquals("updated@example.com", updated.getEmail());
    }

    /**
     * Verifies that attaching new CatchLog and TackleItem entities to a seeded
     * User and updating the user cascades persistence to both child collections
     * and reloads them from the database.
     */
    @Test
    void insertUserWithRelationshipsSuccess() {
        User user = userDao.getById(1);
        assertNotNull(user);
        int initialCatchCount = user.getCatchLogs().size();
        int initialTackleCount = user.getTackleItems().size();

        CatchLog catchLog = new CatchLog("Smallmouth Bass", 4.5, user);
        TackleItem tackleItem = new TackleItem("Senko Worm", "Soft Plastic", user);

        user.addCatchLog(catchLog);
        user.addTackleItem(tackleItem);

        userDao.update(user);

        User retrievedUser = userDao.getById(1);
        assertNotNull(retrievedUser);
        assertEquals(initialCatchCount + 1, retrievedUser.getCatchLogs().size());
        assertEquals(initialTackleCount + 1, retrievedUser.getTackleItems().size());

        boolean hasNewCatch = retrievedUser.getCatchLogs().stream()
                .anyMatch(c -> "Smallmouth Bass".equals(c.getSpecies()) && c.getWeight() == 4.5);
        boolean hasNewTackle = retrievedUser.getTackleItems().stream()
                .anyMatch(t -> "Senko Worm".equals(t.getItemName()) && "Soft Plastic".equals(t.getLureType()));

        assertTrue(hasNewCatch);
        assertTrue(hasNewTackle);
    }

    /**
     * Verifies that deleting a seeded User cascades deletion to that user's
     * associated CatchLog and TackleItem records so none remain in the database.
     */
    @Test
    void deleteUserSuccess() {
        User retrieved = userDao.getById(1);
        assertNotNull(retrieved);

        userDao.delete(retrieved);

        assertNull(userDao.getById(1));
        assertNull(catchLogDao.getById(1));
        assertNull(tackleDao.getById(1));
    }

    /**
     * Verifies that deleting a TackleItem removes only that item while keeping the
     * parent User and their CatchLog records intact.
     */
    @Test
    void deleteTackleItemKeepsUserSuccess() {
        TackleItem tackle = tackleDao.getById(1);
        assertNotNull(tackle);

        tackleDao.delete(tackle);

        assertNull(tackleDao.getById(1));
        assertNotNull(userDao.getById(1));
        assertNotNull(catchLogDao.getById(1));
    }

    /**
     * Verifies that deleting a CatchLog removes only that catch log while keeping
     * the parent User and their TackleItem records intact.
     */
    @Test
    void deleteCatchLogKeepsUserSuccess() {
        CatchLog catchLog = catchLogDao.getById(1);
        assertNotNull(catchLog);

        catchLogDao.delete(catchLog);

        assertNull(catchLogDao.getById(1));
        assertNotNull(userDao.getById(1));
        assertNotNull(tackleDao.getById(1));
    }

    /**
     * Verifies that querying by exact username finds the matching seeded user.
     */
    @Test
    void getUserByPropertyEqualSuccess() {
        List<User> users = userDao.getByPropertyEqual("username", "angler1");
        assertEquals(1, users.size());
        assertEquals("angler1@example.com", users.get(0).getEmail());
    }

    /**
     * Verifies that querying by a partial email match returns all seeded users
     * whose email contains the search substring.
     */
    @Test
    void getUserByPropertyLikeSuccess() {
        List<User> users = userDao.getByPropertyLike("email", "example.com");
        assertEquals(2, users.size());
    }
}