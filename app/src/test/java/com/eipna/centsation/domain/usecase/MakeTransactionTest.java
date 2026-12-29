package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.TransactionType;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MakeTransactionTest {

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final MakeTransaction makeTransaction = new MakeTransaction(repo);

    @Before
    public void setUp() {
        repo.create(new Saving("a", "Trip", 10, 100, "", false, Saving.NO_DEADLINE));
    }

    private double balance() {
        return repo.getSaving("a").getCurrentSaving();
    }

    @Test
    public void deposit_addsToTheBalance() {
        assertTrue(makeTransaction.execute("a", 5, TransactionType.DEPOSIT));
        assertEquals(15, balance(), 0.0);
    }

    @Test
    public void withdraw_subtractsFromTheBalance() {
        assertTrue(makeTransaction.execute("a", 4, TransactionType.WITHDRAW));
        assertEquals(6, balance(), 0.0);
    }

    @Test
    public void withdrawingMoreThanTheBalance_leavesItNegative() {
        assertTrue(makeTransaction.execute("a", 10.01, TransactionType.WITHDRAW));
        assertEquals(-0.01, balance(), 0.0);
    }

    @Test
    public void negativeZeroAndNonFiniteAmounts_areRefused() {
        assertFalse(makeTransaction.execute("a", -5, TransactionType.DEPOSIT));
        assertFalse(makeTransaction.execute("a", -5, TransactionType.WITHDRAW));
        assertFalse(makeTransaction.execute("a", 0, TransactionType.DEPOSIT));
        assertFalse(makeTransaction.execute("a", Double.NaN, TransactionType.DEPOSIT));
        assertFalse(makeTransaction.execute("a", Double.POSITIVE_INFINITY, TransactionType.DEPOSIT));
        assertEquals(10, balance(), 0.0);
        assertEquals(1, repo.transactions.size());
    }

    @Test
    public void createdIsNotAMoneyMovement() {
        assertFalse(makeTransaction.execute("a", 5, TransactionType.CREATED));
    }

    @Test
    public void amountsAreRoundedToCents() {
        makeTransaction.execute("a", 0.1 + 0.2, TransactionType.DEPOSIT);
        assertEquals(10.3, balance(), 0.0);
    }

    @Test
    public void balanceEqualsOpeningBalancePlusTheRecordedMovements() {
        makeTransaction.execute("a", 5, TransactionType.DEPOSIT);
        makeTransaction.execute("a", 3, TransactionType.WITHDRAW);

        double sum = 0;
        for (com.eipna.centsation.domain.model.Transaction t : repo.transactions) {
            sum += t.getType().isCredit() ? t.getAmount() : -t.getAmount();
        }
        assertEquals(sum, balance(), 0.0);
    }

    @Test
    public void withdrawingTheFullBalanceAfterDecimalDeposits_works() {
        makeTransaction.execute("a", 0.7, TransactionType.DEPOSIT);
        makeTransaction.execute("a", 0.1, TransactionType.DEPOSIT);

        assertTrue(makeTransaction.execute("a", 10.8, TransactionType.WITHDRAW));
        assertEquals(0, balance(), 0.0);
    }
}
