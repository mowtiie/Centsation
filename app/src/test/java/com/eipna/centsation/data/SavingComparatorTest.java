package com.eipna.centsation.data;

import static org.junit.Assert.assertEquals;

import com.eipna.centsation.data.saving.Saving;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SavingComparatorTest {

    private static Saving saving(String name, double current, double goal, long deadline) {
        Saving s = new Saving();
        s.setName(name);
        s.setCurrentSaving(current);
        s.setGoal(goal);
        s.setDeadline(deadline);
        return s;
    }

    private static List<String> names(List<Saving> list) {
        List<String> out = new ArrayList<>();
        for (Saving s : list) out.add(s.getName());
        return out;
    }

    @Test
    public void sortName_ignoresCase() {
        List<Saving> list = new ArrayList<>(Arrays.asList(saving("b", 0, 0, 0), saving("A", 0, 0, 0), saving("c", 0, 0, 0)));
        list.sort(Saving.SORT_NAME);
        assertEquals(Arrays.asList("A", "b", "c"), names(list));
    }

    @Test
    public void sortValue_ordersByCurrentSavingAscending() {
        List<Saving> list = new ArrayList<>(Arrays.asList(saving("x", 30, 0, 0), saving("y", 10, 0, 0), saving("z", 20, 0, 0)));
        list.sort(Saving.SORT_VALUE);
        assertEquals(Arrays.asList("y", "z", "x"), names(list));
    }

    @Test
    public void sortGoal_ordersByGoalAscending() {
        List<Saving> list = new ArrayList<>(Arrays.asList(saving("x", 0, 300, 0), saving("y", 0, 100, 0), saving("z", 0, 200, 0)));
        list.sort(Saving.SORT_GOAL);
        assertEquals(Arrays.asList("y", "z", "x"), names(list));
    }

    @Test
    public void sortDeadline_ordersByDeadlineAscending() {
        List<Saving> list = new ArrayList<>(Arrays.asList(saving("x", 0, 0, 3), saving("y", 0, 0, 1), saving("z", 0, 0, 2)));
        list.sort(Saving.SORT_DEADLINE);
        assertEquals(Arrays.asList("y", "z", "x"), names(list));
    }

    @Test
    public void copyConstructor_copiesEveryField() {
        Saving original = saving("n", 1.5, 9.5, 42L);
        original.setID("id");
        original.setNotes("notes");
        original.setIsArchived(Saving.IS_ARCHIVE);
        Saving copy = new Saving(original);
        assertEquals("id", copy.getID());
        assertEquals("n", copy.getName());
        assertEquals(1.5, copy.getCurrentSaving(), 0.0);
        assertEquals(9.5, copy.getGoal(), 0.0);
        assertEquals("notes", copy.getNotes());
        assertEquals(Saving.IS_ARCHIVE, copy.getIsArchived());
        assertEquals(42L, copy.getDeadline());
    }
}
