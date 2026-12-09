package com.dwsoergel.angler.controller;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.persistence.GenericDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Loads the angler's dashboard summary metrics, filter options, and catch history.
 */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<User> userDao = new GenericDao<>(User.class);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User sessionUser = SessionUserHelper.getOrCreateSessionUser(req.getSession());
        User freshUser = userDao.getById(sessionUser.getId());
        List<CatchLog> allCatches = freshUser != null ? freshUser.getCatchLogs() : new ArrayList<>();

        String selectedSpecies = req.getParameter("species") != null ? req.getParameter("species").trim() : "";
        String selectedLure = req.getParameter("lure") != null ? req.getParameter("lure").trim() : "";

        Set<String> speciesOptions = allCatches.stream()
                .map(CatchLog::getSpecies)
                .filter(s -> s != null && !s.isBlank())
                .map(String::trim)
                .collect(Collectors.toCollection(TreeSet::new));

        Set<String> lureOptions = allCatches.stream()
                .map(CatchLog::getLureUsed)
                .filter(l -> l != null && !l.isBlank())
                .map(String::trim)
                .collect(Collectors.toCollection(TreeSet::new));

        List<CatchLog> filteredCatches = allCatches.stream()
                .filter(c -> selectedSpecies.isEmpty()
                        || (c.getSpecies() != null && selectedSpecies.equalsIgnoreCase(c.getSpecies().trim())))
                .filter(c -> selectedLure.isEmpty()
                        || (c.getLureUsed() != null && selectedLure.equalsIgnoreCase(c.getLureUsed().trim())))
                .collect(Collectors.toList());

        CatchLog personalBest = allCatches.stream()
                .max(Comparator.comparingDouble(CatchLog::getWeight))
                .orElse(null);

        String favoriteLure = allCatches.stream()
                .map(CatchLog::getLureUsed)
                .filter(l -> l != null && !l.isBlank())
                .map(String::trim)
                .collect(Collectors.groupingBy(l -> l, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");

        logger.debug("Rendering dashboard for user {} with {} catches (species='{}', lure='{}').",
                sessionUser.getUsername(), filteredCatches.size(), selectedSpecies, selectedLure);

        req.setAttribute("angler", freshUser != null ? freshUser : sessionUser);
        req.setAttribute("catches", filteredCatches);
        req.setAttribute("totalCatches", allCatches.size());
        req.setAttribute("personalBest", personalBest);
        req.setAttribute("favoriteLure", favoriteLure);
        req.setAttribute("speciesOptions", speciesOptions);
        req.setAttribute("lureOptions", lureOptions);
        req.setAttribute("selectedSpecies", selectedSpecies);
        req.setAttribute("selectedLure", selectedLure);

        req.getRequestDispatcher("/home.jsp").forward(req, resp);
    }
}