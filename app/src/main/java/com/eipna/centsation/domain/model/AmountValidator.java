package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Parses and checks money typed by the user. Accepts plain decimals only (no exponents, NaN or
 * Infinity), rounds to 2 decimal places and caps the size.
 */
public final class AmountValidator {

    public static final double MAX_AMOUNT = 1_000_000_000_000d;

    private static final Pattern PLAIN_DECIMAL = Pattern.compile("[+-]?(\\d+\\.?\\d*|\\.\\d+)");

    public enum Rule {
        /** Must be greater than zero (transactions, goals). */
        POSITIVE,
        /** Zero is allowed (opening balance). */
        NON_NEGATIVE
    }

    public enum Error {
        REQUIRED,
        INVALID_NUMBER,
        NOT_POSITIVE,
        NEGATIVE,
        TOO_LARGE
    }

    public static final class Result {
        private final double value;
        private final Error error;

        private Result(double value, Error error) {
            this.value = value;
            this.error = error;
        }

        public boolean isValid() {
            return error == null;
        }

        /** The rounded amount; only meaningful when {@link #isValid()}. */
        public double getValue() {
            return value;
        }

        /** Null when valid. */
        @Nullable
        public Error getError() {
            return error;
        }
    }

    private AmountValidator() {
    }

    @NonNull
    public static Result validate(@Nullable String input, @NonNull Rule rule) {
        if (input == null || input.trim().isEmpty()) return failure(Error.REQUIRED);

        String text = input.trim();
        if (!PLAIN_DECIMAL.matcher(text).matches()) return failure(Error.INVALID_NUMBER);

        BigDecimal rounded = new BigDecimal(text).setScale(2, RoundingMode.HALF_UP);
        return check(rounded, rule);
    }

    /** Same rules for an amount that is already a number (for example one read from storage). */
    @NonNull
    public static Result validate(double amount, @NonNull Rule rule) {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) return failure(Error.INVALID_NUMBER);
        return check(BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP), rule);
    }

    private static Result check(BigDecimal rounded, Rule rule) {
        if (rounded.abs().compareTo(BigDecimal.valueOf(MAX_AMOUNT)) > 0) return failure(Error.TOO_LARGE);
        int sign = rounded.signum();
        if (rule == Rule.POSITIVE && sign <= 0) return failure(Error.NOT_POSITIVE);
        if (rule == Rule.NON_NEGATIVE && sign < 0) return failure(Error.NEGATIVE);
        return new Result(rounded.doubleValue(), null);
    }

    private static Result failure(Error error) {
        return new Result(0, error);
    }
}
