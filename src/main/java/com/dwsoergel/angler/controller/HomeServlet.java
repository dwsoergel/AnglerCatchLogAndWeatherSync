package com.dwsoergel.angler.controller;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Displays the angler's catch dashboard with summary metrics and filtering.
 */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final CatchLogService catchLogService = new CatchLogService();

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

        Set<String> speciesOptions = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Set<String> lureOptions = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (CatchLog c : allCatches) {
            if (c.getSpecies() != null && !c.getSpecies().isBlank()) {
                speciesOptions.add(c.getSpecies());
            }
            if (c.getLureUsed() != null && !c.getLureUsed().isBlank()) {
                lureOptions.add(c.getLureUsed());
            }
        }

        CatchLog personalBest = filteredCatches.stream()
                .filter(c -> c.getWeight() != null)
                .max(Comparator.comparingDouble(CatchLog::getWeight))
                .orElse(null);

        String favoriteLure = calculateFavoriteLure(filteredCatches);

        req.setAttribute("angler", currentUser);
        req.setAttribute("catches", filteredCatches);
        req.setAttribute("totalCatches", filteredCatches.size());
        req.setAttribute("personalBest", personalBest);
        req.setAttribute("favoriteLure", favoriteLure);
        req.setAttribute("speciesOptions", speciesOptions);
        req.setAttribute("lureOptions", lureOptions);
        req.setAttribute("selectedSpecies", selectedSpecies);
        req.setAttribute("selectedLure", selectedLure);

        logger.debug("Loaded {} catches for user {}", filteredCatches.size(), currentUser.getUsername());
        req.getRequestDispatcher("/home.jsp").forward(req, resp);
    }

    private String calculateFavoriteLure(List<CatchLog> catches) {
        Map<String, Integer> lureCounts = new HashMap<>();
        String favorite = "N/A";
        int maxCount = 0;

        for (CatchLog c : catches) {
            String lure = c.getLureUsed();
            if (lure == null || lure.isBlank()) {
                continue;
            }
            int count = lureCounts.getOrDefault(lure, 0) + 1;
            lureCounts.put(lure, count);
            if (count > maxCount) {
                maxCount = count;
                favorite = lure;
            }
        }
        return favorite;
    }
}