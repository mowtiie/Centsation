package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;

public final class ImportResult {

    private final List<Saving> insertedSavings;
    private final int skippedTransactions;

    public ImportResult(@NonNull List<Saving> insertedSavings, int skippedTransactions) {
        this.insertedSavings = Collections.unmodifiableList(insertedSavings);
        this.skippedTransactions = skippedTransactions;
    }

    /** Savings that were new to this device; ones already stored are left untouched. */
    @NonNull
    public List<Saving> getInsertedSavings() {
        return insertedSavings;
    }

    public int getSkippedTransactions() {
        return skippedTransactions;
    }
}
