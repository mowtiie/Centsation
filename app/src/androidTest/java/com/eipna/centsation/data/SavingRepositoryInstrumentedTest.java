package com.eipna.centsation.data;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.eipna.centsation.data.local.CentsationDatabase;
import com.eipna.centsation.data.local.SavingDao;
import com.eipna.centsation.data.local.TransactionDao;
import com.eipna.centsation.data.repository.SavingRepositoryImpl;
import com.eipna.centsation.data.repository.TransactionRepositoryImpl;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Runs against a real SQLite file; needs a device or emulator. */
@RunWith(AndroidJUnit4.class)
public class SavingRepositoryInstrumentedTest {

    private static final String TEST_DB = "repository_test.db";

    private Context context;
    private CentsationDatabase database;
    private SavingRepositoryImpl savings;
    private TransactionRepositoryImpl transactions;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(TEST_DB);
        open();
    }

    @After
    public void tearDown() {
        database.close();
        context.deleteDatabase(TEST_DB);
    }

    private void open() {
        database = new CentsationDatabase(context, TEST_DB);
        SavingDao savingDao = new SavingDao(database);
        TransactionDao transactionDao = new TransactionDao(database);
        savings = new SavingRepositoryImpl(database, savingDao, transactionDao);
        transactions = new TransactionRepositoryImpl(transactionDao);
    }

    private static Saving saving(String id, double current, double goal) {
        return new Saving(id, "Saving " + id, current, goal, "", false, Saving.NO_DEADLINE);
    }

    @Test
    public void create_storesSavingAndCreatedTransaction() {
        savings.create(saving("a", 25, 100));

        assertEquals(25, savings.getSaving("a").getCurrentSaving(), 0.0);
        List<Transaction> history = transactions.getForSaving("a");
        assertEquals(1, history.size());
        assertEquals(TransactionType.CREATED, history.get(0).getType());
    }

    @Test
    public void create_duplicateId_isRejectedAndKeepsOriginal() {
        assertTrue(savings.create(saving("a", 25, 100)));
        assertFalse(savings.create(saving("a", 99, 100)));

        assertEquals(25, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(1, transactions.getForSaving("a").size());
    }

    @Test
    public void dataSurvivesReopeningTheDatabase() {
        savings.create(saving("a", 25, 100));
        database.close();
        open();

        assertNotNull(savings.getSaving("a"));
        assertEquals(1, transactions.getForSaving("a").size());
    }

    @Test
    public void deposit_increasesBalanceAndRecordsTransaction() {
        savings.create(saving("a", 10, 100));

        assertTrue(savings.applyTransaction("a", 5, TransactionType.DEPOSIT, 1, ""));

        assertEquals(15, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(2, transactions.getForSaving("a").size());
    }

    @Test
    public void withdraw_beyondBalance_leavesItNegative() {
        savings.create(saving("a", 10, 100));

        assertTrue(savings.applyTransaction("a", 10.01, TransactionType.WITHDRAW, 1, ""));

        assertEquals(-0.01, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(2, transactions.getForSaving("a").size());
    }

    @Test
    public void withdraw_exactBalance_leavesZero() {
        savings.create(saving("a", 10, 100));

        assertTrue(savings.applyTransaction("a", 10, TransactionType.WITHDRAW, 1, ""));

        assertEquals(0, savings.getSaving("a").getCurrentSaving(), 0.0);
    }

    @Test
    public void invalidAmounts_areRejected() {
        savings.create(saving("a", 10, 100));

        assertFalse(savings.applyTransaction("a", -5, TransactionType.DEPOSIT, 1, ""));
        assertFalse(savings.applyTransaction("a", 0, TransactionType.DEPOSIT, 1, ""));
        assertFalse(savings.applyTransaction("a", Double.NaN, TransactionType.DEPOSIT, 1, ""));
        assertFalse(savings.applyTransaction("a", Double.POSITIVE_INFINITY, TransactionType.DEPOSIT, 1, ""));
        assertFalse(savings.applyTransaction("a", 5, TransactionType.CREATED, 1, ""));

        assertEquals(10, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(1, transactions.getForSaving("a").size());
    }

    @Test
    public void transactionOnMissingSaving_isRejected() {
        assertFalse(savings.applyTransaction("missing", 5, TransactionType.DEPOSIT, 1, ""));
    }

    @Test
    public void update_doesNotOverwriteTheBalance() {
        savings.create(saving("a", 10, 100));
        Saving stale = savings.getSaving("a");
        savings.applyTransaction("a", 5, TransactionType.DEPOSIT, 1, "");

        savings.update(stale.withArchived(true));

        Saving stored = savings.getSaving("a");
        assertEquals(15, stored.getCurrentSaving(), 0.0);
        assertTrue(stored.isArchived());
    }

    @Test
    public void delete_cascadesToTransactions() {
        savings.create(saving("a", 10, 100));
        savings.delete("a");

        assertNull(savings.getSaving("a"));
        assertTrue(transactions.getForSaving("a").isEmpty());
    }

    @Test
    public void importAll_twice_doesNotDuplicateAnything() {
        Transaction t = new Transaction(Transaction.NEW_ID, "a", 10, TransactionType.CREATED, 1L);
        List<Saving> incoming = Collections.singletonList(saving("a", 10, 100));
        List<Transaction> incomingTransactions = Arrays.asList(t);

        assertEquals(1, savings.importAll(incoming, incomingTransactions).size());
        assertEquals(0, savings.importAll(incoming, incomingTransactions).size());

        assertEquals(1, savings.getAllSavings().size());
        assertEquals(1, transactions.getAll().size());
    }

    @Test
    public void importAll_ignoresTransactionsOfUnknownSavings() {
        Transaction orphan = new Transaction(Transaction.NEW_ID, "ghost", 1, TransactionType.DEPOSIT, 1L);

        savings.importAll(Collections.<Saving>emptyList(), Collections.singletonList(orphan));

        assertTrue(transactions.getAll().isEmpty());
    }

    @Test
    public void decimalDeposits_doNotBuildUpRoundingErrorAndFullBalanceCanBeWithdrawn() {
        savings.create(saving("a", 0, 100));

        savings.applyTransaction("a", 0.7, TransactionType.DEPOSIT, 1, "");
        savings.applyTransaction("a", 0.1, TransactionType.DEPOSIT, 1, "");

        assertEquals(0.8, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertTrue(savings.applyTransaction("a", 0.8, TransactionType.WITHDRAW, 1, ""));
        assertEquals(0, savings.getSaving("a").getCurrentSaving(), 0.0);
    }

    @Test
    public void history_withEqualTimestamps_isNewestInsertedFirst() {
        List<Transaction> incoming = Arrays.asList(
                new Transaction(Transaction.NEW_ID, "a", 1, TransactionType.DEPOSIT, 5L),
                new Transaction(Transaction.NEW_ID, "a", 2, TransactionType.DEPOSIT, 5L),
                new Transaction(Transaction.NEW_ID, "a", 3, TransactionType.DEPOSIT, 5L));
        savings.importAll(Collections.singletonList(saving("a", 0, 100)), incoming);

        List<Transaction> history = transactions.getForSaving("a");

        assertEquals(3, history.get(0).getAmount(), 0.0);
        assertEquals(1, history.get(2).getAmount(), 0.0);
    }

    @Test
    public void hasSavings_isFalseWhenEmptyAndTrueOnceAnythingIsStored() {
        assertFalse(savings.hasSavings());

        savings.create(saving("a", 0, 100));

        assertTrue(savings.hasSavings());
    }

    @Test
    public void editTransaction_changesTheEntryAndTheBalanceTogether() {
        savings.create(saving("a", 10, 100));
        savings.applyTransaction("a", 5, TransactionType.DEPOSIT, 1, "");
        int id = transactions.getForSaving("a").get(1).getID();

        assertTrue(savings.editTransaction(new Transaction(id, "a", 2, TransactionType.WITHDRAW, 3, "bus")));

        assertEquals(8, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(new Transaction(id, "a", 2, TransactionType.WITHDRAW, 3, "bus"), transactions.get(id));
        assertFalse(savings.editTransaction(new Transaction(id, "other", 1, TransactionType.DEPOSIT, 3, "")));
        assertEquals(8, savings.getSaving("a").getCurrentSaving(), 0.0);
    }

    @Test
    public void deleteTransaction_removesTheEntryAndItsAmount() {
        savings.create(saving("a", 10, 100));
        savings.applyTransaction("a", 5, TransactionType.DEPOSIT, 1, "");
        int id = transactions.getForSaving("a").get(1).getID();

        assertFalse(savings.deleteTransaction("other", id));
        assertTrue(savings.deleteTransaction("a", id));

        assertEquals(10, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(1, transactions.getForSaving("a").size());
    }
}
