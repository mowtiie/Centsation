package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import com.eipna.centsation.domain.repository.DisplaySettings;

import javax.inject.Inject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DateFormatter {

    private static final String TIMESTAMP_PATTERN = "MM/dd/yyyy hh:mm a";

    private final DisplaySettings settings;
    // Cached per pattern; main thread only. The locale is fixed for the life of a screen.
    private final Map<String, SimpleDateFormat> formats = new HashMap<>();

    @Inject
    public DateFormatter(DisplaySettings settings) {
        this.settings = settings;
    }

    /** A deadline, in the date format the user picked in settings. */
    @NonNull
    public String formatDeadline(long millis) {
        return format(settings.getDateFormat().PATTERN, millis);
    }

    /** A moment in history, with the time of day. */
    @NonNull
    public String formatTimestamp(long millis) {
        return format(TIMESTAMP_PATTERN, millis);
    }

    private String format(String pattern, long millis) {
        SimpleDateFormat format = formats.get(pattern);
        if (format == null) {
            format = new SimpleDateFormat(pattern, Locale.getDefault());
            formats.put(pattern, format);
        }
        return format.format(new Date(millis));
    }
}
