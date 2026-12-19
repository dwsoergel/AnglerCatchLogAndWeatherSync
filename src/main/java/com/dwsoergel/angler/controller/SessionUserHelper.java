package com.dwsoergel.angler.controller;

import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.persistence.GenericDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * Resolves the active angler from the HTTP session (with a local fallback prior to Cognito login).
 */
public final class SessionUserHelper {
    private static final Logger logger = LogManager.getLogger(SessionUserHelper.class);

    private SessionUserHelper() {
    }

    /**
     * Gets or create session user.
     *
     * @param session the session
     * @return the or create session user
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