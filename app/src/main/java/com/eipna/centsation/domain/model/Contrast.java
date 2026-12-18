package com.eipna.centsation.domain.model;

public enum Contrast {
    LOW("contrast_low"),
    MEDIUM("contrast_medium"),
    HIGH("contrast_high");

    public final String VALUE;

    Contrast(String value) {
        this.VALUE = value;
    }

    /** Returns {@link #LOW} for null or unrecognised input. */
    public static Contrast fromValue(String value) {
        for (Contrast contrast : values()) {
            if (contrast.VALUE.equals(value)) return contrast;
        }
        return LOW;
    }
}