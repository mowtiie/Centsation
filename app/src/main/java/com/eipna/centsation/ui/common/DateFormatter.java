package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.repository.DisplaySettings;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import javax.inject.Inject;

public class DateFormatter {

    private static final String TIMESTAMP_PATTERN = "MM/dd/yyyy hh:mm a";

    private final DisplaySettings settings;

    @Inject
    public DateFormatter(DisplaySettings settings) {
        this.settings = settings;
    }

    /** A deadline, in the date format the user picked in settings. */
    @NonNull
    public String formatDeadline(long millis) {
        return new SimpleDateFormat(settings.getDateFormat().PATTERN, Locale.getDefault()).format(new Date(millis));
    }

    /** A moment in history, with the time of day. */
    @NonNull
    public String formatTimestamp(long millis) {
        return new SimpleDateFormat(TIMESTAMP_PATTERN, Locale.getDefault()).format(new Date(millis));
    }
}
