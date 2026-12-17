package com.dwsoergel.angler.controller;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.persistence.GenericDao;
import com.dwsoergel.angler.service.CatchLogService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Displays catch and weather details for a single CatchLog and handles deletion.
 */
@WebServlet("/catch-details")
public class CatchDetailsServlet extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<CatchLog> catchDao = new GenericDao<>(CatchLog.class);
    private final CatchLogService catchLogService = new CatchLogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User currentUser = getLoggedInUser(req);
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int id = parseId(req.getParameter("id"));
        CatchLog catchLog = id > 0 ? catchDao.getById(id) : null;
        if (catchLog == null) {
            logger.warn("Catch log not found for ID {}", id);
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        if (!isOwner(catchLog, currentUser)) {
            logger.warn("Unauthorized view attempt on catch ID {} by user {}", id, currentUser.getUsername());
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You cannot view this catch log.");
            return;
        }

        req.setAttribute("angler", currentUser);
        req.setAttribute("catchLog", catchLog);
        req.getRequestDispatcher("/catchDetails.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User currentUser = getLoggedInUser(req);
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        int id = parseId(req.getParameter("id"));

        if ("delete".equalsIgnoreCase(action) && id > 0) {
            CatchLog catchLog = catchDao.getById(id);
            if (catchLog == null) {
                logger.warn("Delete attempted for missing catch log ID {}", id);
                resp.sendRedirect(req.getContextPath() + "/home");
                return;
            }

            if (!isOwner(catchLog, currentUser)) {
                logger.warn("Unauthorized delete attempt on catch ID {} by user {}", id, currentUser.getUsername());
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You cannot delete this catch log.");
                return;
            }

            catchLogService.deleteCatchLog(id);
            logger.info("Deleted catch log ID {} from details view for user {}", id, currentUser.getUsername());
        }

        resp.sendRedirect(req.getContextPath() + "/home");
    }

    private User getLoggedInUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }

    private boolean isOwner(CatchLog catchLog, User user) {
        return catchLog != null
                && catchLog.getUser() != null
                && user != null
                && catchLog.getUser().getId() == user.getId();
    }

    private int parseId(String idParam) {
        if (idParam == null || idParam.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(idParam.trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}