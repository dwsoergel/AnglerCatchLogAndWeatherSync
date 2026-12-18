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

class UserDaoTest {

    private GenericDao<User> userDao;
    private GenericDao<CatchLog> catchLogDao;
    private GenericDao<TackleItem> tackleDao;
    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * Resets the database with cleandb.sql and initializes DAOs before each test.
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
     * Verifies that all seeded users are retrieved from the database.
     */
    @Test
    void getAllUsersSuccess() {
        List<User> users = userDao.getAll();
        logger.debug("Retrieved {} users.", users.size());

        assertEquals(2, users.size());
    }

    /**
     * Verifies that a seeded user can be retrieved accurately by their unique ID.
     */
    @Test
    void getByIdSuccess() {
        User retrievedUser = userDao.getById(1);

        assertNotNull(retrievedUser);
        assertEquals("angler1", retrievedUser.getUsername());
        assertEquals("angler1@example.com", retrievedUser.getEmail());
    }

    /**
     * Verifies that an existing seeded user's details can be updated and persisted.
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
     * Verifies that a user along with associated One-to-Many entities (CatchLogs and TackleItems)
     * can be inserted via cascading and retrieved successfully.
     */
    @Test
    void insertUserWithRelationshipsSuccess() {
        User user = new User("bassmaster99", "bass@example.com");
        CatchLog catchLog = new CatchLog("Largemouth Bass", 4.5, user);
        TackleItem tackleItem = new TackleItem("Senko Worm", "Soft Plastic", user);

        user.getCatchLogs().add(catchLog);
        user.getTackleItems().add(tackleItem);

        int insertedId = userDao.insert(user);
        logger.debug("Inserted user ID: {}", insertedId);
        assertTrue(insertedId > 0);

        User retrievedUser = userDao.getById(insertedId);
        assertNotNull(retrievedUser);
        assertEquals("bassmaster99", retrievedUser.getUsername());

        assertFalse(retrievedUser.getCatchLogs().isEmpty());
        assertEquals("Largemouth Bass", retrievedUser.getCatchLogs().get(0).getSpecies());

        assertFalse(retrievedUser.getTackleItems().isEmpty());
        assertEquals("Senko Worm", retrievedUser.getTackleItems().get(0).getItemName());
    }

    /**
     * Verifies that deleting a seeded user removes the user and cascades to their catches and tackle.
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
     * Verifies that deleting a tackle item removes only that item
     * and leaves the parent user and their catch logs intact.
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
     * Verifies that deleting a catch log removes only that catch log
     * and leaves the parent user and their tackle items intact.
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
     * Verifies that querying by an exact username locates the seeded user record.
     */
    @Test
    void getUserByPropertyEqualSuccess() {
        List<User> users = userDao.getByPropertyEqual("username", "angler1");
        assertEquals(1, users.size());
        assertEquals("angler1@example.com", users.get(0).getEmail());
    }

    /**
     * Verifies that querying by a partial email pattern returns all matching seeded users.
     */
    @Test
    void getUserByPropertyLikeSuccess() {
        List<User> users = userDao.getByPropertyLike("email", "example.com");
        assertEquals(2, users.size());
    }
}