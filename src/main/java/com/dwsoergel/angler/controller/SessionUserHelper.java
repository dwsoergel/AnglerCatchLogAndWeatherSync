package com.dwsoergel.angler.controller;

import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.persistence.GenericDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * Utility helper that resolves or initializes a session User, reusing an existing
 * session attribute or falling back to a seeded or newly created local user when
 * a local session user is needed.
 */
public final class SessionUserHelper {
    private static final Logger logger = LogManager.getLogger(SessionUserHelper.class);

    /**
     * Prevents instantiation because all helper methods are static.
     */
    private SessionUserHelper() {
    }

    /**
     * Returns the User stored under currentUser in the session, or otherwise selects
     * the first user in the database (or inserts a default user if none exist) and
     * caches it on the session.
     *
     * @param session active HTTP session used to cache the resolved User
     * @return existing or newly resolved User instance
     */
    public static User getOrCreateSessionUser(HttpSession session) {
        Object existing = session.getAttribute("currentUser");
        if (existing instanceof User) {
            return (User) existing;
        }

        GenericDao<User> userDao = new GenericDao<>(User.class);
        List<User> users = userDao.getAll();
        User activeUser;

        if (!users.isEmpty()) {
            activeUser = users.get(0);
        } else {
            activeUser = new User("dwsoergel", "dwsoergel@example.com");
            int newId = userDao.insert(activeUser);
            activeUser = userDao.getById(newId);
            logger.info("Created default local angler user with ID {}", newId);
        }

        session.setAttribute("currentUser", activeUser);
        session.setAttribute("userName", activeUser.getUsername());
        return activeUser;
    }
}