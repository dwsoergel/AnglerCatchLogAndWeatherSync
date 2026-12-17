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
 * The type Edit catch servlet.
 */
@WebServlet(urlPatterns = {"/editCatch"})
public class EditCatchServlet extends HttpServlet {
    private final GenericDao<CatchLog> catchDao = new GenericDao<>(CatchLog.class);
    private final CatchLogService catchLogService = new CatchLogService();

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

    private Double parseDoubleOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Double.parseDouble(value.trim());
    }
}