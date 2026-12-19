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
 * Servlet controller mapped to /catch-details that renders a single catch log
 * along with its synced weather conditions and processes catch deletion requests,
 * enforcing authentication and record ownership before viewing or deleting.
 */
@WebServlet("/catch-details")
public class CatchDetailsServlet extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<CatchLog> catchDao = new GenericDao<>(CatchLog.class);
    private final CatchLogService catchLogService = new CatchLogService();

    /**
     * Validates the signed-in session and catch ownership, then forwards the
     * requested CatchLog to catchDetails.jsp or redirects to /home if missing.
     *
     * @param req HTTP request containing the target catch id query parameter
     * @param resp HTTP response used to forward to the view or redirect
     */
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

    /**
     * Handles POST requests from the details view, deleting the catch log only
     * when action is delete, the record exists, and the logged-in user owns it,
     * before redirecting back to /home.
     *
     * @param req HTTP request carrying action and id parameters
     * @param resp HTTP response used to send errors or redirect to /home
     */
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

    /**
     * Reads the authenticated User stored in the existing HTTP session without
     * creating a new session when the visitor is unauthenticated.
     *
     * @param req incoming HTTP servlet request
     * @return logged-in User from session, or null if not authenticated
     */
    private User getLoggedInUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }

    /**
     * Checks whether the catch log belongs to the currently authenticated user.
     *
     * @param catchLog catch log being accessed or deleted
     * @param user currently authenticated user
     * @return true if both objects are non-null and share the same user ID
     */
    private boolean isOwner(CatchLog catchLog, User user) {
        return catchLog != null
                && catchLog.getUser() != null
                && user != null
                && catchLog.getUser().getId() == user.getId();
    }

    /**
     * Parses a catch ID string safely into a positive integer, returning -1 when
     * the parameter is blank or not a valid integer.
     *
     * @param idParam raw id parameter from the request
     * @return parsed integer ID, or -1 if invalid
     */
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