package com.eipna.centsation.domain.model;

import org.junit.Test;

import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class DeadlineDatesTest {

    /** What the Material date picker returns for a chosen day: midnight UTC. */
    private static long pickerResult(int year, int month, int day) {
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(year, month, day, 0, 0, 0);
        return utc.getTimeInMillis();
    }

    private static void assertLocalMidnightOf(long millis, TimeZone zone, int year, int month, int day) {
        Calendar local = Calendar.getInstance(zone);
        local.setTimeInMillis(millis);
        assertEquals(year, local.get(Calendar.YEAR));
        assertEquals(month, local.get(Calendar.MONTH));
        assertEquals(day, local.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, local.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, local.get(Calendar.MINUTE));
        assertEquals(0, local.get(Calendar.SECOND));
        assertEquals(0, local.get(Calendar.MILLISECOND));
    }

    @Test
    public void westOfUtc_keepsTheDayThatWasPicked() {
        TimeZone newYork = TimeZone.getTimeZone("America/New_York");

        long deadline = DeadlineDates.localMidnightOfPickedDay(pickerResult(2030, Calendar.JUNE, 15), newYork);

        // Reading the picker's UTC midnight in New York would give June 14.
        assertLocalMidnightOf(deadline, newYork, 2030, Calendar.JUNE, 15);
    }

    @Test
    public void farWest_keepsTheDayThatWasPicked() {
        TimeZone honolulu = TimeZone.getTimeZone("Pacific/Honolulu");

        long deadline = DeadlineDates.localMidnightOfPickedDay(pickerResult(2030, Calendar.JANUARY, 1), honolulu);

        assertLocalMidnightOf(deadline, honolulu, 2030, Calendar.JANUARY, 1);
    }

    @Test
    public void eastOfUtc_keepsTheDayThatWasPicked() {
        TimeZone auckland = TimeZone.getTimeZone("Pacific/Auckland");

        long deadline = DeadlineDates.localMidnightOfPickedDay(pickerResult(2030, Calendar.DECEMBER, 31), auckland);

        assertLocalMidnightOf(deadline, auckland, 2030, Calendar.DECEMBER, 31);
    }

    @Test
    public void utc_isUnchanged() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        long picked = pickerResult(2030, Calendar.MARCH, 9);

        assertEquals(picked, DeadlineDates.localMidnightOfPickedDay(picked, utc));
    }

    @Test
    public void leapDay_isKept() {
        TimeZone london = TimeZone.getTimeZone("Europe/London");

        long deadline = DeadlineDates.localMidnightOfPickedDay(pickerResult(2032, Calendar.FEBRUARY, 29), london);

        assertLocalMidnightOf(deadline, london, 2032, Calendar.FEBRUARY, 29);
    }

    private static long localMidnight(TimeZone zone, int year, int month, int day) {
        Calendar c = Calendar.getInstance(zone);
        c.clear();
        c.set(year, month, day, 0, 0, 0);
        return c.getTimeInMillis();
    }

    @Test
    public void reminderTime_isNineInTheMorningOfTheDeadlineDay() {
        for (String id : new String[]{"America/New_York", "Pacific/Honolulu", "Pacific/Auckland", "Asia/Manila", "UTC"}) {
            TimeZone zone = TimeZone.getTimeZone(id);

            long reminder = DeadlineDates.reminderTime(localMidnight(zone, 2030, Calendar.JUNE, 15), zone);

            Calendar local = Calendar.getInstance(zone);
            local.setTimeInMillis(reminder);
            assertEquals(id, 15, local.get(Calendar.DAY_OF_MONTH));
            assertEquals(id, 9, local.get(Calendar.HOUR_OF_DAY));
            assertEquals(id, 0, local.get(Calendar.MINUTE));
            assertEquals(id, 0, local.get(Calendar.MILLISECOND));
        }
    }

    @Test
    public void reminderTime_isStillNineOnADaylightSavingChangeDay() {
        TimeZone newYork = TimeZone.getTimeZone("America/New_York");

        long reminder = DeadlineDates.reminderTime(localMidnight(newYork, 2030, Calendar.MARCH, 10), newYork);

        Calendar local = Calendar.getInstance(newYork);
        local.setTimeInMillis(reminder);
        assertEquals(10, local.get(Calendar.DAY_OF_MONTH));
        assertEquals(9, local.get(Calendar.HOUR_OF_DAY));
    }
}
