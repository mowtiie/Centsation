package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;

import java.util.Calendar;
import java.util.TimeZone;

public final class DeadlineDates {

    private DeadlineDates() {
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
