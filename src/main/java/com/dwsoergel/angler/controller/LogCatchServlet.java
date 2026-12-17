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
 * Displays the catch entry form and processes new catches with Xweather synchronization.
 */
@WebServlet("/log-catch")
public class LogCatchServlet extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final CatchLogService catchLogService = new CatchLogService();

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

    private User getLoggedInUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }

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