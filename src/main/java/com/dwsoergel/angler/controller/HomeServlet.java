package com.dwsoergel.angler.controller;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.service.CatchLogService;
import com.dwsoergel.angler.service.DashboardCalculator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servlet controller mapped to /home that loads the signed-in angler's catch
 * history, applies optional species and lure filters to the displayed table and
 * summary cards while keeping dropdown filter options based on all user catches,
 * and forwards to home.jsp.
 */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final CatchLogService catchLogService = new CatchLogService();
    private final DashboardCalculator dashboardCalculator = new DashboardCalculator();

    /**
     * Retrieves catches for the authenticated user, filters them by optional
     * species and lure query parameters, computes dashboard metrics via
     * DashboardCalculator, and forwards to home.jsp.
     *
     * @param req HTTP request with optional species and lure filter parameters
     * @param resp HTTP response used to redirect unauthenticated users or render home.jsp
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        List<CatchLog> allCatches = catchLogService.getCatchesForUser(currentUser.getId());

        String selectedSpecies = req.getParameter("species");
        String selectedLure = req.getParameter("lure");

        List<CatchLog> filteredCatches = allCatches.stream()
                .filter(c -> selectedSpecies == null || selectedSpecies.isBlank()
                        || selectedSpecies.equalsIgnoreCase(c.getSpecies()))
                .filter(c -> selectedLure == null || selectedLure.isBlank()
                        || selectedLure.equalsIgnoreCase(c.getLureUsed()))
                .collect(Collectors.toList());

        req.setAttribute("angler", currentUser);
        req.setAttribute("catches", filteredCatches);
        req.setAttribute("totalCatches", dashboardCalculator.calculateTotalCatches(filteredCatches));
        req.setAttribute("personalBest", dashboardCalculator.findPersonalBest(filteredCatches));
        req.setAttribute("favoriteLure", dashboardCalculator.findFavoriteLure(filteredCatches));
        req.setAttribute("speciesOptions", dashboardCalculator.getSpeciesOptions(allCatches));
        req.setAttribute("lureOptions", dashboardCalculator.getLureOptions(allCatches));
        req.setAttribute("selectedSpecies", selectedSpecies);
        req.setAttribute("selectedLure", selectedLure);

        logger.debug("Loaded {} catches for user {}", filteredCatches.size(), currentUser.getUsername());
        req.getRequestDispatcher("/home.jsp").forward(req, resp);
    }
}