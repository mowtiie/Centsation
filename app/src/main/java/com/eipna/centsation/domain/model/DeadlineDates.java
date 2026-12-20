package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;

import java.util.Calendar;
import java.util.TimeZone;

public final class DeadlineDates {

    /** The hour of day, in the device's time zone, at which a deadline reminder is shown. */
    public static final int REMINDER_HOUR = 9;

    private DeadlineDates() {
    }

    /**
     * When to remind the user about a deadline: {@link #REMINDER_HOUR}:00 on the deadline's day.
     * Deadlines are stored as local midnight, which would wake the user at 00:00.
     */
    public static long reminderTime(long deadlineMillis, @NonNull TimeZone zone) {
        Calendar day = Calendar.getInstance(zone);
        day.setTimeInMillis(deadlineMillis);
        day.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        return day.getTimeInMillis();
    }

    /**
     * Turns what the Material date picker returns into the stored deadline.
     *
     * <p>The picker returns midnight UTC of the chosen calendar day. Reading that instant in the
     * device's own time zone gives the previous day anywhere west of UTC, so the year, month and
     * day are read in UTC and rebuilt as local midnight of the same calendar day.
     */
    public static long localMidnightOfPickedDay(long pickedUtcMillis, @NonNull TimeZone zone) {
        Calendar picked = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        picked.setTimeInMillis(pickedUtcMillis);

        Calendar local = Calendar.getInstance(zone);
        local.clear();
        local.set(picked.get(Calendar.YEAR), picked.get(Calendar.MONTH), picked.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        return local.getTimeInMillis();
    }
}
