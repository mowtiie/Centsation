package com.eipna.centsation.domain.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MoneyTest {

    @Test
    public void toCents_roundsToTheNearestCent() {
        assertEquals(80, Money.toCents(0.7999999999999999));
        assertEquals(1030, Money.toCents(10.3));
    }

    @Test
    public void goalReached_afterDecimalDeposits() {
        Saving saving = new Saving("a", "x", 0.7 + 0.1, 0.8, "", false, 0);

        assertTrue(saving.isGoalReached());
        assertEquals(100, saving.getProgressPercent());
    }
}
