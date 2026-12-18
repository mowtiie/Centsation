package com.eipna.centsation.domain.model;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertEquals;

public class SortCriteriaTest {

    private static Saving saving(String name, double current, double goal, long deadline) {
        return new Saving("id-" + name, name, current, goal, "", false, deadline);
    }

    private static List<String> sorted(SortCriteria criteria, boolean ascending, Saving... savings) {
        List<Saving> list = new ArrayList<>(Arrays.asList(savings));
        list.sort(criteria.comparator(ascending));
        List<String> names = new ArrayList<>();
        for (Saving s : list) names.add(s.getName());
        return names;
    }

    @Test
    public void name_ignoresCase() {
        assertEquals(Arrays.asList("A", "b", "c"),
                sorted(SortCriteria.NAME, true, saving("b", 0, 0, 0), saving("A", 0, 0, 0), saving("c", 0, 0, 0)));
    }

    @Test
    public void name_isNotAffectedByTurkishLocale() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("tr", "TR"));
            assertEquals(Arrays.asList("Iris", "iron"),
                    sorted(SortCriteria.NAME, true, saving("iron", 0, 0, 0), saving("Iris", 0, 0, 0)));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void value_ordersByCurrentSaving() {
        assertEquals(Arrays.asList("y", "z", "x"),
                sorted(SortCriteria.VALUE, true, saving("x", 30, 0, 0), saving("y", 10, 0, 0), saving("z", 20, 0, 0)));
    }

    @Test
    public void goal_ordersByGoal() {
        assertEquals(Arrays.asList("y", "z", "x"),
                sorted(SortCriteria.GOAL, true, saving("x", 0, 300, 0), saving("y", 0, 100, 0), saving("z", 0, 200, 0)));
    }

    @Test
    public void deadline_ordersByDeadline() {
        assertEquals(Arrays.asList("y", "z", "x"),
                sorted(SortCriteria.DEADLINE, true, saving("x", 0, 0, 3), saving("y", 0, 0, 1), saving("z", 0, 0, 2)));
    }

    @Test
    public void descending_reversesTheOrder() {
        assertEquals(Arrays.asList("x", "z", "y"),
                sorted(SortCriteria.VALUE, false, saving("x", 30, 0, 0), saving("y", 10, 0, 0), saving("z", 20, 0, 0)));
    }

    @Test
    public void fromValue_roundTripsAndFallsBackToName() {
        for (SortCriteria criteria : SortCriteria.values()) {
            assertEquals(criteria, SortCriteria.fromValue(criteria.getValue()));
        }
        assertEquals(SortCriteria.NAME, SortCriteria.fromValue(null));
        assertEquals(SortCriteria.NAME, SortCriteria.fromValue("nonsense"));
    }

    @Test
    public void storedValues_matchWhatEarlierVersionsSaved() {
        assertEquals("sort_name", SortCriteria.NAME.getValue());
        assertEquals("sort_value", SortCriteria.VALUE.getValue());
        assertEquals("sort_goal", SortCriteria.GOAL.getValue());
        assertEquals("sort_deadline", SortCriteria.DEADLINE.getValue());
    }
}
