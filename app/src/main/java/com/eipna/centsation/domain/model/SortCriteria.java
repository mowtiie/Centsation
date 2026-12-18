package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;

import java.util.Comparator;

/** How the savings list can be ordered. Each criterion carries its own comparator. */
public enum SortCriteria {

    NAME("sort_name", Comparator.comparing(Saving::getName, String.CASE_INSENSITIVE_ORDER)),
    VALUE("sort_value", Comparator.comparingDouble(Saving::getCurrentSaving)),
    GOAL("sort_goal", Comparator.comparingDouble(Saving::getGoal)),
    DEADLINE("sort_deadline", Comparator.comparingLong(Saving::getDeadline));

    private final String value;
    private final Comparator<Saving> ascending;

    SortCriteria(String value, Comparator<Saving> ascending) {
        this.value = value;
        this.ascending = ascending;
    }

    /** The string stored in preferences. Never change an existing value. */
    @NonNull
    public String getValue() {
        return value;
    }

    @NonNull
    public Comparator<Saving> comparator(boolean ascendingOrder) {
        return ascendingOrder ? ascending : ascending.reversed();
    }

    /** Returns {@link #NAME} for null or unrecognised input. */
    @NonNull
    public static SortCriteria fromValue(String value) {
        for (SortCriteria criteria : values()) {
            if (criteria.value.equals(value)) return criteria;
        }
        return NAME;
    }
}
