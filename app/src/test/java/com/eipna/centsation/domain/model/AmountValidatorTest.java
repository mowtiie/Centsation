package com.eipna.centsation.domain.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AmountValidatorTest {

    private static AmountValidator.Result positive(String input) {
        return AmountValidator.validate(input, AmountValidator.Rule.POSITIVE);
    }

    private static AmountValidator.Result nonNegative(String input) {
        return AmountValidator.validate(input, AmountValidator.Rule.NON_NEGATIVE);
    }

    @Test
    public void validAmounts_areAccepted() {
        assertTrue(positive("10").isValid());
        assertEquals(10.5, positive("10.5").getValue(), 0.0);
        assertEquals(0.5, positive(".5").getValue(), 0.0);
        assertEquals(12, positive(" 12. ").getValue(), 0.0);
        assertNull(positive("1").getError());
    }

    @Test
    public void blankAndNull_areRequired() {
        assertEquals(AmountValidator.Error.REQUIRED, positive(null).getError());
        assertEquals(AmountValidator.Error.REQUIRED, positive("").getError());
        assertEquals(AmountValidator.Error.REQUIRED, positive("   ").getError());
    }

    @Test
    public void nonNumbers_areInvalid() {
        String[] bad = {"abc", "NaN", "Infinity", "-Infinity", "1e3", "1,5", "5d", "0x10", "1.2.3", "--1", "."};
        for (String input : bad) {
            assertEquals(input, AmountValidator.Error.INVALID_NUMBER, positive(input).getError());
        }
    }

    @Test
    public void zeroAndNegative_failThePositiveRule() {
        assertEquals(AmountValidator.Error.NOT_POSITIVE, positive("0").getError());
        assertEquals(AmountValidator.Error.NOT_POSITIVE, positive("-5").getError());
        assertEquals(AmountValidator.Error.NOT_POSITIVE, positive("0.004").getError());
    }

    @Test
    public void nonNegativeRule_allowsZeroButNotNegatives() {
        assertTrue(nonNegative("0").isValid());
        assertEquals(AmountValidator.Error.NEGATIVE, nonNegative("-0.01").getError());
    }

    @Test
    public void amounts_areRoundedToTwoDecimals() {
        assertEquals(10.46, positive("10.456").getValue(), 0.0);
        assertEquals(10.45, positive("10.454").getValue(), 0.0);
        assertEquals(0.3, positive("0.3").getValue(), 0.0);
    }

    @Test
    public void hugeAmounts_areRejected() {
        assertEquals(AmountValidator.Error.TOO_LARGE, positive("1000000000000.01").getError());
        assertTrue(positive("1000000000000").isValid());
    }

    @Test
    public void numericOverload_appliesTheSameRules() {
        assertEquals(AmountValidator.Error.INVALID_NUMBER, AmountValidator.validate(Double.NaN, AmountValidator.Rule.POSITIVE).getError());
        assertEquals(AmountValidator.Error.INVALID_NUMBER, AmountValidator.validate(Double.POSITIVE_INFINITY, AmountValidator.Rule.POSITIVE).getError());
        assertEquals(AmountValidator.Error.NOT_POSITIVE, AmountValidator.validate(-1, AmountValidator.Rule.POSITIVE).getError());
        assertEquals(2.5, AmountValidator.validate(2.5, AmountValidator.Rule.POSITIVE).getValue(), 0.0);
    }
}
