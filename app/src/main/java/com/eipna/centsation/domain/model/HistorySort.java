package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Comparator;

/** How a saving's history can be ordered. Each criterion carries its own comparator. */
public enum HistorySort {
    DATE("history_date", Comparator.comparingLong(Transaction::getDate).thenComparingInt(Transaction::getID)),
    /** Withdrawals count as negative amounts. */
    AMOUNT("history_amount",
            Comparator.comparingDouble(Transaction::getSignedAmount).thenComparingInt(Transaction::getID));

    private final String value;
    private final Comparator<Transaction> ascending;

    HistorySort(String value, Comparator<Transaction> ascending) {
        this.value = value;
        this.ascending = ascending;
    }

    /** The string stored in preferences. Never change an existing value. */
    @NonNull
    public String getValue() {
        return value;
    }

    @NonNull
    public Comparator<Transaction> comparator(boolean ascendingOrder) {
        return ascendingOrder ? ascending : ascending.reversed();
    }

    /** Returns {@link #DATE} for null or unrecognised input. */
    @NonNull
    public static HistorySort fromValue(@Nullable String value) {
        for (HistorySort sort : values()) {
            if (sort.value.equals(value)) return sort;
        }
        return DATE;
    }
}
