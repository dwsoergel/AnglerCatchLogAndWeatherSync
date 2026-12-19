package com.dwsoergel.angler.service;

import com.dwsoergel.angler.entity.CatchLog;
import com.dwsoergel.angler.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying DashboardCalculator summary metrics, personal-best
 * selection, favorite-lure frequency counting, and distinct sorted filter
 * option extraction across populated, empty, and null catch lists.
 */
class DashboardCalculatorTest {
    private DashboardCalculator calculator;
    private User testUser;

    /**
     * Initializes a fresh DashboardCalculator instance and a shared test User
     * before each test method runs.
     */
    @BeforeEach
    void setUp() {
        calculator = new DashboardCalculator();
        testUser = new User();
    }

    /**
     * Verifies that calculateTotalCatches returns the exact item count for a
     * non-empty list and safely returns 0 for an empty list or null input.
     */
    @Test
    void calculateTotalCatchesHandlesNormalAndEmptyLists() {
        CatchLog c1 = new CatchLog("Largemouth Bass", 3.5, testUser);
        CatchLog c2 = new CatchLog("Walleye", 5.2, testUser);

        assertEquals(2, calculator.calculateTotalCatches(Arrays.asList(c1, c2)));
        assertEquals(0, calculator.calculateTotalCatches(Collections.emptyList()));
        assertEquals(0, calculator.calculateTotalCatches(null));
    }

    /**
     * Verifies that findPersonalBest selects the CatchLog with the highest weight
     * from a list of multiple catches.
     */
    @Test
    void findPersonalBestReturnsHeaviestCatch() {
        CatchLog c1 = new CatchLog("Largemouth Bass", 3.5, testUser);
        CatchLog c2 = new CatchLog("Northern Pike", 8.4, testUser);
        CatchLog c3 = new CatchLog("Walleye", 5.2, testUser);

        CatchLog best = calculator.findPersonalBest(Arrays.asList(c1, c2, c3));

        assertNotNull(best);
        assertEquals("Northern Pike", best.getSpecies());
        assertEquals(8.4, best.getWeight());
    }

    /**
     * Verifies that findPersonalBest returns null rather than throwing when given
     * an empty list or null.
     */
    @Test
    void findPersonalBestReturnsNullWhenEmpty() {
        assertNull(calculator.findPersonalBest(Collections.emptyList()));
        assertNull(calculator.findPersonalBest(null));
    }

    /**
     * Verifies that findFavoriteLure picks the most frequently used non-blank
     * lure, ignores blank or whitespace-only entries, and falls back to N/A
     * when no lures are present.
     */
    @Test
    void findFavoriteLureReturnsMostFrequentNonBlankLure() {
        CatchLog c1 = new CatchLog("Bass", 3.0, testUser);
        c1.setLureUsed("Green Pumpkin Senko");
        CatchLog c2 = new CatchLog("Bass", 4.0, testUser);
        c2.setLureUsed("Chatterbait");
        CatchLog c3 = new CatchLog("Walleye", 2.5, testUser);
        c3.setLureUsed("Green Pumpkin Senko");
        CatchLog c4 = new CatchLog("Bluegill", 0.5, testUser);
        c4.setLureUsed("   ");

        assertEquals("Green Pumpkin Senko", calculator.findFavoriteLure(Arrays.asList(c1, c2, c3, c4)));
        assertEquals("N/A", calculator.findFavoriteLure(Collections.emptyList()));
    }

    /**
     * Verifies that getSpeciesOptions and getLureOptions deduplicate repeated
     * values and return them sorted alphabetically for dashboard filter dropdowns.
     */
    @Test
    void getSpeciesAndLureOptionsReturnSortedDistinctValues() {
        CatchLog c1 = new CatchLog("Walleye", 3.0, testUser);
        c1.setLureUsed("Jig");
        CatchLog c2 = new CatchLog("Bass", 4.0, testUser);
        c2.setLureUsed("Senko");
        CatchLog c3 = new CatchLog("Walleye", 2.0, testUser);
        c3.setLureUsed("Jig");

        List<CatchLog> catches = Arrays.asList(c1, c2, c3);

        assertEquals(Arrays.asList("Bass", "Walleye"), calculator.getSpeciesOptions(catches));
        assertEquals(Arrays.asList("Jig", "Senko"), calculator.getLureOptions(catches));
    }
}