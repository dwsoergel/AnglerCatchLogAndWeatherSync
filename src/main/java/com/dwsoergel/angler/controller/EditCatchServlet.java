package com.dwsoergel.angler.controller;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.persistence.GenericDao;
import com.dwsoergel.angler.service.CatchLogService;
import com.dwsoergel.angler.service.CatchLogService.CatchLogRequest;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet controller mapped to /editCatch that loads an existing catch log into
 * editCatch.jsp and submits updated catch attributes through CatchLogService,
 * verifying authentication and record ownership on both GET and POST requests.
 */
@WebServlet(urlPatterns = {"/editCatch"})
public class EditCatchServlet extends HttpServlet {
    private final GenericDao<CatchLog> catchDao = new GenericDao<>(CatchLog.class);
    private final CatchLogService catchLogService = new CatchLogService();

    /**
     * Loads the requested catch log for the authenticated owner and forwards to
     * editCatch.jsp, or returns 403 Forbidden if the record is missing or owned
     * by another user.
     *
     * @param req HTTP request containing the catch id query parameter
     * @param resp HTTP response used to forward to editCatch.jsp or return status codes
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            resp.sendRedirect("login");
            return;
        }

        int catchId = Integer.parseInt(req.getParameter("id"));
        CatchLog catchLog = catchDao.getById(catchId);

        // Ownership check: only allow the owner to edit
        if (catchLog == null || catchLog.getUser().getId() != currentUser.getId()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You cannot edit this catch log.");
            return;
        }

        req.setAttribute("catchLog", catchLog);
        RequestDispatcher dispatcher = req.getRequestDispatcher("/editCatch.jsp");
        dispatcher.forward(req, resp);
    }

    /**
     * Builds a CatchLogRequest from submitted form fields, delegates persistence
     * and conditional weather refresh to CatchLogService, and redirects back to
     * the catch details page.
     *
     * @param req HTTP POST request containing updated catch form fields and id
     * @param resp HTTP response used to return errors or redirect to catch-details
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            resp.sendRedirect("login");
            return;
        }

        int catchId = Integer.parseInt(req.getParameter("id"));
        CatchLog existing = catchDao.getById(catchId);

        if (existing == null || existing.getUser().getId() != currentUser.getId()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You cannot edit this catch log.");
            return;
        }

        // Reuse your existing CatchLogRequest + CatchLogService.updateCatchLog()
        CatchLogRequest updateReq = new CatchLogRequest();
        updateReq.userId = currentUser.getId();
        updateReq.species = req.getParameter("species");
        updateReq.weight = parseDoubleOrNull(req.getParameter("weight"));
        updateReq.lengthIn = parseDoubleOrNull(req.getParameter("lengthIn"));
        updateReq.lureUsed = req.getParameter("lureUsed");
        updateReq.latitude = parseDoubleOrNull(req.getParameter("latitude"));
        updateReq.longitude = parseDoubleOrNull(req.getParameter("longitude"));
        updateReq.caughtAt = req.getParameter("caughtAt");
        updateReq.notes = req.getParameter("notes");

        catchLogService.updateCatchLog(catchId, updateReq);

        // Redirect back to dashboard or details page
        resp.sendRedirect("catch-details?id=" + catchId);
    }

    /**
     * Converts a non-blank numeric form input into a Double, returning null when
     * the field is omitted or blank so optional numeric fields stay unset.
     *
     * @param value raw parameter value from the edit form
     * @return parsed Double value, or null if null or blank
     */
    private Double parseDoubleOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Double.parseDouble(value.trim());
    }
}