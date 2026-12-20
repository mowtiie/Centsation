package com.eipna.centsation.domain.model;

/** Amounts are stored as doubles; comparing them in whole cents avoids binary rounding errors. */
public final class Money {

    private Money() {
    }

    public static long toCents(double amount) {
        return Math.round(amount * 100);
    }

    /** True if the balance covers the amount, comparing in cents (0.7 + 0.1 covers 0.8). */
    public static boolean covers(double balance, double amount) {
        return toCents(balance) >= toCents(amount);
    }
}
