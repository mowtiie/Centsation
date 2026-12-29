package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.TransactionType;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DeleteTransactionTest {

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final DeleteTransaction delete = new DeleteTransaction(repo, new FakeTransactionRepository(repo));

    @Before
    public void setUp() {
        repo.create(new Saving("a", "Trip", 10, 100, "", false, Saving.NO_DEADLINE));
        repo.applyTransaction("a", 4, TransactionType.WITHDRAW, 1, "");
    }

    @Test
    public void deletingAWithdrawal_givesTheMoneyBack() {
        assertTrue(delete.execute(repo.transactions.get(1).getID()));

        assertEquals(10, repo.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(1, repo.transactions.size());
    }

    @Test
    public void theOpeningEntryAndMissingEntries_cannotBeDeleted() {
        assertFalse(delete.execute(repo.transactions.get(0).getID()));
        assertFalse(delete.execute(999));

        assertEquals(6, repo.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(2, repo.transactions.size());
    }
}
