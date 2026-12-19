package com.dwsoergel.angler.controller;

import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.service.CatchLogService;
import com.dwsoergel.angler.service.CatchLogService.CatchLogRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Servlet controller mapped to /log-catch that prepares the catch creation form
 * with a default local timestamp and submits new catch entries through
 * CatchLogService so weather conditions are fetched and persisted.
 */
@WebServlet("/log-catch")
public class LogCatchServlet extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final CatchLogService catchLogService = new CatchLogService();

    /**
     * Verifies the user is authenticated, formats the current local date and time
     * for the datetime-local input default, and forwards to logCatches.jsp.
     *
     * @param req HTTP request from the signed-in angler
     * @param resp HTTP response used to redirect to /login or forward to logCatches.jsp
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User currentUser = getLoggedInUser(req);
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String defaultDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        req.setAttribute("defaultDateTime", defaultDateTime);
        req.getRequestDispatcher("/logCatches.jsp").forward(req, resp);
    }

    /**
     * Parses submitted catch form parameters into a CatchLogRequest for the
     * logged-in angler, forwards back to logCatches.jsp with an error message if
     * creation fails, or redirects to /home on success.
     *
     * @param req HTTP POST request containing catch details and optional coordinates
     * @param resp HTTP response used to re-display the form on validation failure or redirect to /home
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User currentUser = getLoggedInUser(req);
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        CatchLogRequest payload = new CatchLogRequest();
        payload.userId = currentUser.getId();
        payload.species = req.getParameter("species");
        payload.weight = parseDoubleOrNull(req.getParameter("weight"));
        payload.lengthIn = parseDoubleOrNull(req.getParameter("lengthIn"));
        payload.lureUsed = req.getParameter("lureUsed");
        payload.latitude = parseDoubleOrNull(req.getParameter("latitude"));
        payload.longitude = parseDoubleOrNull(req.getParameter("longitude"));
        payload.caughtAt = req.getParameter("caughtAt");
        payload.notes = req.getParameter("notes");

        Response serviceResponse = catchLogService.createCatchLog(payload);
        if (serviceResponse.getStatus() != Response.Status.CREATED.getStatusCode()) {
            logger.warn("Invalid catch form submission by user {}", currentUser.getUsername());
            req.setAttribute("errorMessage", "Please enter a valid species and weight.");
            req.getRequestDispatcher("/logCatches.jsp").forward(req, resp);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/home");
    }

    /**
     * Reads the authenticated User from an existing HTTP session without creating
     * a new session for unauthenticated requests.
     *
     * @param req incoming HTTP servlet request
     * @return authenticated User from session, or null if not logged in
     */
    private User getLoggedInUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }

    /**
     * Parses a numeric form parameter into a Double, returning null if blank or
     * unparseable so invalid or empty optional fields do not throw unhandled exceptions.
     *
     * @param value raw parameter string from the form
     * @return parsed Double, or null if blank or invalid
     */
    private Double parseDoubleOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}