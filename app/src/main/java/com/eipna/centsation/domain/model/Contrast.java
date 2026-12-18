package com.eipna.centsation.domain.model;

public enum Contrast {
    LOW("contrast_low"),
    MEDIUM("contrast_medium"),
    HIGH("contrast_high");

    public final String VALUE;

    Contrast(String value) {
        this.VALUE = value;
    }
}