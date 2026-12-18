package com.eipna.centsation.domain.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TransactionTypeTest {

    @Test
    public void storedValues_matchWhatEarlierVersionsSaved() {
        assertEquals("Created", TransactionType.CREATED.getValue());
        assertEquals("Deposit", TransactionType.DEPOSIT.getValue());
        assertEquals("Withdraw", TransactionType.WITHDRAW.getValue());
    }

    @Test
    public void fromValue_roundTrips() {
        for (TransactionType type : TransactionType.values()) {
            assertEquals(type, TransactionType.fromValue(type.getValue()));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void fromValue_rejectsUnknown() {
        TransactionType.fromValue("Refund");
    }

    @Test
    public void fromValueOrNull_returnsNullForUnknownAndNull() {
        assertNull(TransactionType.fromValueOrNull("Refund"));
        assertNull(TransactionType.fromValueOrNull(null));
        assertEquals(TransactionType.DEPOSIT, TransactionType.fromValueOrNull("Deposit"));
    }

    @Test
    public void onlyWithdrawIsADebit() {
        assertTrue(TransactionType.CREATED.isCredit());
        assertTrue(TransactionType.DEPOSIT.isCredit());
        assertFalse(TransactionType.WITHDRAW.isCredit());
    }
}
