package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;

import java.util.Calendar;
import java.util.TimeZone;

/** Converts between history timestamps and the Material date picker, which works in UTC days. */
public final class TransactionDates {

    private TransactionDates() {
    }

    /** UTC midnight of the local calendar day of the moment, which is how the picker names a day. */
    public static long utcMidnightOfDay(long millis, @NonNull TimeZone zone) {
        Calendar local = Calendar.getInstance(zone);
        local.setTimeInMillis(millis);
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        return utc.getTimeInMillis();
    }

    /**
     * The picked day at the local time of day of {@code timeOfDayFrom}, so changing only the day
     * keeps the order of entries made on it. Never later than {@code now}.
     *
     * @param pickedUtcMillis what the date picker returned
     */
    public static long onPickedDay(long pickedUtcMillis, long timeOfDayFrom, long now, @NonNull TimeZone zone) {
        Calendar picked = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        picked.setTimeInMillis(pickedUtcMillis);
        Calendar result = Calendar.getInstance(zone);
        result.setTimeInMillis(timeOfDayFrom);
        result.set(picked.get(Calendar.YEAR), picked.get(Calendar.MONTH), picked.get(Calendar.DAY_OF_MONTH));
        return Math.min(result.getTimeInMillis(), now);
    }
}
