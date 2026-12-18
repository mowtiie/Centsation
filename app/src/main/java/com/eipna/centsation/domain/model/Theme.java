package com.eipna.centsation.domain.model;

public enum Theme {
    LIGHT("Light"),
    DARK("Dark"),
    BATTERY("Battery Saving"),
    SYSTEM("System Default");

    public final String VALUE;

    Theme(String value) {
        this.VALUE = value;
    }

    /** Returns {@link #SYSTEM} for null or unrecognised input. */
    public static Theme fromValue(String value) {
        for (Theme theme : values()) {
            if (theme.VALUE.equals(value)) return theme;
        }
        return SYSTEM;
    }
}