package com.dwsoergel.angler.service;

import com.dwsoergel.angler.entity.CatchLog;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Pure calculation helper for computing dashboard summary statistics and filter options
 * from a list of catch logs.
 */
public class DashboardCalculator {

    /**
     * Returns the total number of catches in the given list.
     *
     * @param catches the list of catch logs to count
     * @return total count, or 0 if the list is null or empty
     */
    public int calculateTotalCatches(List<CatchLog> catches) {
        return catches == null ? 0 : catches.size();
    }

    /**
     * Finds the heaviest catch in the given list.
     *
     * @param catches the list of catch logs to evaluate
     * @return the CatchLog with the highest weight, or null if none exist
     */
    public CatchLog findPersonalBest(List<CatchLog> catches) {
        if (catches == null || catches.isEmpty()) {
            return null;
        }
        return catches.stream()
                .filter(Objects::nonNull)
                .max(Comparator.comparingDouble(CatchLog::getWeight))
                .orElse(null);
    }

    /**
     * Determines the most frequently used lure across the given catches.
     *
     * @param catches the list of catch logs to evaluate
     * @return the most common lure name, or "N/A" if no lures are recorded
     */
    public String findFavoriteLure(List<CatchLog> catches) {
        if (catches == null || catches.isEmpty()) {
            return "N/A";
        }
        return catches.stream()
                .filter(Objects::nonNull)
                .map(CatchLog::getLureUsed)
                .filter(lure -> lure != null && !lure.isBlank())
                .map(String::trim)
                .collect(Collectors.groupingBy(lure -> lure, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    /**
     * Builds a sorted, distinct list of species names for the dashboard filter dropdown.
     *
     * @param catches the list of catch logs
     * @return sorted list of non-blank species names
     */
    public List<String> getSpeciesOptions(List<CatchLog> catches) {
        return extractDistinctSortedOptions(catches, CatchLog::getSpecies);
    }

    /**
     * Builds a sorted, distinct list of lure names for the dashboard filter dropdown.
     *
     * @param catches the list of catch logs
     * @return sorted list of non-blank lure names
     */
    public List<String> getLureOptions(List<CatchLog> catches) {
        return extractDistinctSortedOptions(catches, CatchLog::getLureUsed);
    }

    /**
     * Extracts non-blank, trimmed, distinct, alphabetically sorted values from a list of catches.
     */
    private List<String> extractDistinctSortedOptions(List<CatchLog> catches, Function<CatchLog, String> extractor) {
        if (catches == null || catches.isEmpty()) {
            return Collections.emptyList();
        }
        return catches.stream()
                .filter(Objects::nonNull)
                .map(extractor)
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}