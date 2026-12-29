package com.eipna.centsation.domain.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class HistorySortTest {

    private final Transaction first = new Transaction(1, "a", 10, TransactionType.DEPOSIT, 100);
    private final Transaction second = new Transaction(2, "a", 10, TransactionType.DEPOSIT, 100);

    @Test
    public void equalDatesAndAmounts_fallBackToTheEntryOrder() {
        for (HistorySort sort : HistorySort.values()) {
            assertTrue(sort.comparator(true).compare(first, second) < 0);
            assertTrue(sort.comparator(false).compare(first, second) > 0);
        }
    }

    @Test
    public void storedValues_readBackAndUnknownOnesMeanDate() {
        assertEquals(HistorySort.AMOUNT, HistorySort.fromValue("history_amount"));
        assertEquals(HistorySort.DATE, HistorySort.fromValue("history_date"));
        assertEquals(HistorySort.DATE, HistorySort.fromValue("something else"));
        assertEquals(HistorySort.DATE, HistorySort.fromValue(null));
    }
}
