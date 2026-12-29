package com.eipna.centsation.domain.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SavingTest {

    private static Saving saving(double current, double goal, long deadline) {
        return new Saving("id", "Trip", current, goal, null, false, deadline);
    }

    @Test
    public void nullNameAndNotes_becomeEmpty() {
        Saving s = new Saving("id", null, 0, 0, null, false, 0);
        assertEquals("", s.getName());
        assertEquals("", s.getNotes());
    }

    @Test(expected = NullPointerException.class)
    public void nullId_isRejected() {
        new Saving(null, "x", 0, 0, "", false, 0);
    }

    @Test
    public void progressPercent_isWholePercentAndMayExceed100() {
        assertEquals(25, saving(25, 100, 0).getProgressPercent());
        assertEquals(150, saving(150, 100, 0).getProgressPercent());
    }

    @Test
    public void progressPercent_isZeroWhenGoalIsNotPositive() {
        assertEquals(0, saving(10, 0, 0).getProgressPercent());
        assertEquals(0, saving(10, -5, 0).getProgressPercent());
    }

    @Test
    public void progressPercent_isZeroForANegativeBalance() {
        assertEquals(0, saving(-50, 100, 0).getProgressPercent());
    }

    @Test
    public void progressPercent_isCappedInsteadOfOverflowing() {
        assertEquals(998, saving(998, 100, 0).getProgressPercent());
        assertEquals(999, saving(999, 100, 0).getProgressPercent());
        assertEquals(999, saving(999_999_999, 1, 0).getProgressPercent());
        assertEquals(999, saving(1e300, 0.01, 0).getProgressPercent());
    }

    @Test
    public void goalReached_whenBalanceMeetsGoal() {
        assertTrue(saving(100, 100, 0).isGoalReached());
        assertFalse(saving(99.99, 100, 0).isGoalReached());
    }

    @Test
    public void withoutAGoal_theSavingIsNeverReached() {
        assertFalse(saving(10, 0, 0).hasGoal());
        assertFalse(saving(10, 0, 0).isGoalReached());
        assertFalse(saving(0, 0, 0).isGoalReached());
    }

    private static long localTime(java.util.TimeZone zone, int year, int month, int day, int hour, int minute) {
        java.util.Calendar c = java.util.Calendar.getInstance(zone);
        c.clear();
        c.set(year, month, day, hour, minute, 0);
        return c.getTimeInMillis();
    }

    @Test
    public void upcomingDeadline_isTrueUntilTheMorningReminderOfTheDeadlineDay() {
        java.util.TimeZone previous = java.util.TimeZone.getDefault();
        java.util.TimeZone zone = java.util.TimeZone.getTimeZone("America/New_York");
        try {
            java.util.TimeZone.setDefault(zone);
            Saving dueJune15 = saving(0, 1, localTime(zone, 2030, java.util.Calendar.JUNE, 15, 0, 0));

            assertTrue(dueJune15.hasUpcomingDeadline(localTime(zone, 2030, java.util.Calendar.JUNE, 14, 12, 0)));
            // Created or reloaded on the deadline day before 09:00: the reminder is still to come.
            assertTrue(dueJune15.hasUpcomingDeadline(localTime(zone, 2030, java.util.Calendar.JUNE, 15, 8, 59)));
            assertFalse(dueJune15.hasUpcomingDeadline(localTime(zone, 2030, java.util.Calendar.JUNE, 15, 9, 0)));
            assertFalse(dueJune15.hasUpcomingDeadline(localTime(zone, 2030, java.util.Calendar.JUNE, 16, 0, 0)));
        } finally {
            java.util.TimeZone.setDefault(previous);
        }
    }

    @Test
    public void upcomingDeadline_isFalseWithoutADeadline() {
        assertFalse(saving(0, 1, Saving.NO_DEADLINE).hasUpcomingDeadline(0));
    }

    @Test
    public void withMethods_returnChangedCopiesAndLeaveTheOriginalAlone() {
        Saving original = saving(10, 100, 0);

        Saving archived = original.withArchived(true);
        Saving edited = original.withEdits("New", 200, "n", 5, null);
        Saving funded = original.withCurrentSaving(40);

        assertFalse(original.isArchived());
        assertTrue(archived.isArchived());
        assertEquals("New", edited.getName());
        assertEquals(10, edited.getCurrentSaving(), 0.0);
        assertEquals(200, edited.getGoal(), 0.0);
        assertEquals(5, edited.getDeadline());
        assertEquals(40, funded.getCurrentSaving(), 0.0);
        assertEquals("Trip", original.getName());
    }

    @Test
    public void equality_isByValue() {
        assertEquals(saving(1, 2, 3), saving(1, 2, 3));
        assertEquals(saving(1, 2, 3).hashCode(), saving(1, 2, 3).hashCode());
        assertFalse(saving(1, 2, 3).equals(saving(1, 2, 4)));
    }
}
