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
 * Stateless calculation helper used by HomeServlet to compute catch summary
 * metrics and sorted distinct filter dropdown options from a collection of
 * CatchLog entries without mutating data or accessing the database directly.
 */
public class DashboardCalculator {

    /**
     * Counts the total number of catch logs in the supplied list.
     *
     * @param catches catch logs to count
     * @return number of entries in catches, or 0 if null or empty
     */
    public int calculateTotalCatches(List<CatchLog> catches) {
        return catches == null ? 0 : catches.size();
    }

    /**
     * Identifies the catch log with the greatest weight in pounds.
     *
     * @param catches catch logs to evaluate
     * @return heaviest CatchLog entry, or null if the list is null or empty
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
     * Finds the most frequently recorded non-blank lure name across the supplied
     * catch logs, returning N/A when no lures are present.
     *
     * @param catches catch logs to inspect for lure usage
     * @return most common trimmed lure name, or N/A if none exist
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
     * Builds a deduplicated, alphabetically sorted list of non-blank species names
     * from the provided catch logs for the dashboard species filter.
     *
     * @param catches catch logs from which species names are extracted
     * @return sorted list of distinct species names
     */
    public List<String> getSpeciesOptions(List<CatchLog> catches) {
        return extractDistinctSortedOptions(catches, CatchLog::getSpecies);
    }

    /**
     * Builds a deduplicated, alphabetically sorted list of non-blank lure names
     * from the provided catch logs for the dashboard lure filter.
     *
     * @param catches catch logs from which lure names are extracted
     * @return sorted list of distinct lure names
     */
    public List<String> getLureOptions(List<CatchLog> catches) {
        return extractDistinctSortedOptions(catches, CatchLog::getLureUsed);
    }

    /**
     * Extracts trimmed, non-blank string values using the given field extractor,
     * removes duplicates, and sorts them alphabetically.
     *
     * @param catches catch logs to scan
     * @param extractor function reading a string field from each CatchLog
     * @return sorted list of distinct non-blank strings, or an empty list if none exist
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