package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class EditTransactionTest {

    private static final long NOW = FixedTimeSource.NOW;

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeTransactionRepository history = new FakeTransactionRepository(repo);
    private final EditTransaction edit = new EditTransaction(repo, history, new FixedTimeSource());
    private int opening;
    private int deposit;

    @Before
    public void setUp() {
        repo.create(new Saving("a", "Trip", 10, 100, "", false, Saving.NO_DEADLINE));
        repo.applyTransaction("a", 5, TransactionType.DEPOSIT, 1, "");
        opening = repo.transactions.get(0).getID();
        deposit = repo.transactions.get(1).getID();
    }

    private double balance() {
        return repo.getSaving("a").getCurrentSaving();
    }

    @Test
    public void changingTheAmount_changesTheBalanceByTheDifference() {
        assertTrue(edit.execute(deposit, 8, TransactionType.DEPOSIT, 2, " fixed "));

        assertEquals(18, balance(), 0.0);
        Transaction stored = history.get(deposit);
        assertEquals(8, stored.getAmount(), 0.0);
        assertEquals(2, stored.getDate());
        assertEquals("fixed", stored.getNote());
    }

    @Test
    public void turningADepositIntoAWithdrawal_movesTheBalanceTwice() {
        assertTrue(edit.execute(deposit, 5, TransactionType.WITHDRAW, 1, ""));

        assertEquals(5, balance(), 0.0);
    }

    @Test
    public void theBalanceIsAdjusted_notRecomputedFromHistory() {
        // Imported data may hold a balance its history does not add up to.
        repo.stored.put("a", repo.getSaving("a").withCurrentSaving(100));

        assertTrue(edit.execute(deposit, 6, TransactionType.DEPOSIT, 1, ""));

        assertEquals(101, balance(), 0.0);
    }

    @Test
    public void theOpeningEntry_canBeCorrectedToZero() {
        assertTrue(edit.execute(opening, 0, TransactionType.CREATED, 1, ""));

        assertEquals(5, balance(), 0.0);
    }

    @Test
    public void theOpeningEntry_cannotChangeType_andNoOtherCanBecomeIt() {
        assertFalse(edit.execute(opening, 10, TransactionType.DEPOSIT, 1, ""));
        assertFalse(edit.execute(deposit, 5, TransactionType.CREATED, 1, ""));

        assertEquals(15, balance(), 0.0);
    }

    @Test
    public void anEntryAlreadyDatedAhead_canStillBeCorrected() {
        repo.applyTransaction("a", 1, TransactionType.DEPOSIT, NOW + 10, "");
        int ahead = repo.transactions.get(2).getID();

        assertTrue(edit.execute(ahead, 2, TransactionType.DEPOSIT, NOW + 10, ""));
        assertFalse(edit.execute(ahead, 2, TransactionType.DEPOSIT, NOW + 11, ""));

        assertEquals(17, balance(), 0.0);
    }

    @Test
    public void invalidAmountsFutureDatesAndMissingEntries_areRefused() {
        assertFalse(edit.execute(deposit, 0, TransactionType.DEPOSIT, 1, ""));
        assertFalse(edit.execute(deposit, -1, TransactionType.DEPOSIT, 1, ""));
        assertFalse(edit.execute(opening, -1, TransactionType.CREATED, 1, ""));
        assertFalse(edit.execute(deposit, 1, TransactionType.DEPOSIT, NOW + 1, ""));
        assertFalse(edit.execute(999, 1, TransactionType.DEPOSIT, 1, ""));

        assertEquals(15, balance(), 0.0);
    }
}
