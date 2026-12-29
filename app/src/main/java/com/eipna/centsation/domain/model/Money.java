package com.eipna.centsation.domain.model;

/** Amounts are stored as doubles; comparing them in whole cents avoids binary rounding errors. */
public final class Money {

    private Money() {
    }

    public static long toCents(double amount) {
        return Math.round(amount * 100);
    }
}
