package com.eipna.centsation.domain.model;

import org.junit.Test;

import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class TransactionDatesTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final TimeZone MANILA = TimeZone.getTimeZone("Asia/Manila");
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    private static long time(TimeZone zone, int year, int month, int day, int hour, int minute) {
        Calendar c = Calendar.getInstance(zone);
        c.clear();
        c.set(year, month, day, hour, minute, 0);
        return c.getTimeInMillis();
    }

    private static final long FAR_FUTURE = time(UTC, 2100, Calendar.JANUARY, 1, 0, 0);

    @Test
    public void utcMidnightOfDay_usesTheLocalCalendarDay() {
        long expected = time(UTC, 2030, Calendar.MARCH, 5, 0, 0);

        assertEquals(expected, TransactionDates.utcMidnightOfDay(time(MANILA, 2030, Calendar.MARCH, 5, 1, 0), MANILA));
        assertEquals(expected, TransactionDates.utcMidnightOfDay(time(NEW_YORK, 2030, Calendar.MARCH, 5, 23, 0), NEW_YORK));
    }

    @Test
    public void onPickedDay_keepsTheTimeOfDayEastAndWestOfUtc() {
        long picked = time(UTC, 2030, Calendar.MARCH, 2, 0, 0);

        for (TimeZone zone : new TimeZone[]{MANILA, NEW_YORK}) {
            long original = time(zone, 2030, Calendar.MARCH, 5, 14, 30);
            assertEquals(time(zone, 2030, Calendar.MARCH, 2, 14, 30),
                    TransactionDates.onPickedDay(picked, original, FAR_FUTURE, zone));
        }
    }

    @Test
    public void onPickedDay_keepsTheClockTimeAcrossDaylightSaving() {
        long original = time(NEW_YORK, 2030, Calendar.MARCH, 20, 9, 15);

        long moved = TransactionDates.onPickedDay(time(UTC, 2030, Calendar.MARCH, 1, 0, 0), original, FAR_FUTURE, NEW_YORK);

        assertEquals(time(NEW_YORK, 2030, Calendar.MARCH, 1, 9, 15), moved);
    }

    @Test
    public void onPickedDay_neverLandsInTheFuture() {
        long now = time(MANILA, 2030, Calendar.MARCH, 5, 8, 0);
        long lateEntry = time(MANILA, 2030, Calendar.MARCH, 1, 22, 0);

        assertEquals(now, TransactionDates.onPickedDay(time(UTC, 2030, Calendar.MARCH, 5, 0, 0), lateEntry, now, MANILA));
    }
}
