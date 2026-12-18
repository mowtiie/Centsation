package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;

/** Everything a backup file holds. Immutable. */
public final class BackupData {

    private final List<Saving> savings;
    private final List<Transaction> transactions;
    private final int skippedTransactions;

    public BackupData(@NonNull List<Saving> savings, @NonNull List<Transaction> transactions, int skippedTransactions) {
        this.savings = Collections.unmodifiableList(savings);
        this.transactions = Collections.unmodifiableList(transactions);
        this.skippedTransactions = skippedTransactions;
    }

    @NonNull
    public List<Saving> getSavings() {
        return savings;
    }

    @NonNull
    public List<Transaction> getTransactions() {
        return transactions;
    }

    /** History entries in the file that were left out because they were unreadable. */
    public int getSkippedTransactions() {
        return skippedTransactions;
    }
}
