package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public enum TransactionType {

    CREATED("Created", true),
    DEPOSIT("Deposit", true),
    WITHDRAW("Withdraw", false);

    private final String value;
    private final boolean credit;

    TransactionType(String value, boolean credit) {
        this.value = value;
        this.credit = credit;
    }

    /** The string stored in the database and in backup files. Never change an existing value. */
    @NonNull
    public String getValue() {
        return value;
    }

    /** True when the transaction adds money to the saving. */
    public boolean isCredit() {
        return credit;
    }

    /** Returns null for a string that is not a known type, so callers can skip such rows. */
    @Nullable
    public static TransactionType fromValueOrNull(String value) {
        for (TransactionType type : values()) {
            if (type.value.equals(value)) return type;
        }
        return null;
    }

    /** @throws IllegalArgumentException if the value is not a known type */
    @NonNull
    public static TransactionType fromValue(String value) {
        TransactionType type = fromValueOrNull(value);
        if (type == null) throw new IllegalArgumentException("Unknown transaction type: " + value);
        return type;
    }
}
