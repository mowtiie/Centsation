package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;

import java.util.Objects;

/** One entry in a saving's history. Immutable. */
public final class Transaction {

    /** The ID of a transaction that has not been stored yet. */
    public static final int NEW_ID = -1;

    private final int id;
    private final String savingID;
    private final double amount;
    private final TransactionType type;
    private final long date;

    public Transaction(int id, String savingID, double amount, @NonNull TransactionType type, long date) {
        this.id = id;
        this.savingID = savingID;
        this.amount = amount;
        this.type = type;
        this.date = date;
    }

    public int getID() {
        return id;
    }

    public String getSavingID() {
        return savingID;
    }

    public double getAmount() {
        return amount;
    }

    @NonNull
    public TransactionType getType() {
        return type;
    }

    public long getDate() {
        return date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction)) return false;
        Transaction other = (Transaction) o;
        return id == other.id
                && Double.compare(amount, other.amount) == 0
                && date == other.date
                && type == other.type
                && Objects.equals(savingID, other.savingID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, savingID, amount, type, date);
    }
}
