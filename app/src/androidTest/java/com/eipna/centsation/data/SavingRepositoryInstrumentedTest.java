package com.eipna.centsation.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.eipna.centsation.data.local.CentsationDatabase;
import com.eipna.centsation.data.local.SavingDao;
import com.eipna.centsation.data.local.TransactionDao;
import com.eipna.centsation.data.repository.SavingRepositoryImpl;
import com.eipna.centsation.data.repository.TransactionRepositoryImpl;
import com.eipna.centsation.data.saving.Saving;
import com.eipna.centsation.data.transaction.Transaction;
import com.eipna.centsation.data.transaction.TransactionType;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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
        Saving s = new Saving();
        s.setID(id);
        s.setName("Saving " + id);
        s.setCurrentSaving(current);
        s.setGoal(goal);
        s.setNotes("");
        s.setIsArchived(Saving.NOT_ARCHIVE);
        s.setDeadline(0);
        return s;
    }

    @Test
    public void create_storesSavingAndCreatedTransaction() {
        savings.create(saving("a", 25, 100));

        assertEquals(25, savings.getSaving("a").getCurrentSaving(), 0.0);
        List<Transaction> history = transactions.getForSaving("a");
        assertEquals(1, history.size());
        assertEquals(TransactionType.CREATED.VALUE, history.get(0).getType());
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

        assertTrue(savings.applyTransaction("a", 5, TransactionType.DEPOSIT));

        assertEquals(15, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(2, transactions.getForSaving("a").size());
    }

    @Test
    public void withdraw_beyondBalance_isRejectedAndChangesNothing() {
        savings.create(saving("a", 10, 100));

        assertFalse(savings.applyTransaction("a", 10.01, TransactionType.WITHDRAW));

        assertEquals(10, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(1, transactions.getForSaving("a").size());
    }

    @Test
    public void withdraw_exactBalance_leavesZero() {
        savings.create(saving("a", 10, 100));

        assertTrue(savings.applyTransaction("a", 10, TransactionType.WITHDRAW));

        assertEquals(0, savings.getSaving("a").getCurrentSaving(), 0.0);
    }

    @Test
    public void invalidAmounts_areRejected() {
        savings.create(saving("a", 10, 100));

        assertFalse(savings.applyTransaction("a", -5, TransactionType.DEPOSIT));
        assertFalse(savings.applyTransaction("a", 0, TransactionType.DEPOSIT));
        assertFalse(savings.applyTransaction("a", Double.NaN, TransactionType.DEPOSIT));
        assertFalse(savings.applyTransaction("a", Double.POSITIVE_INFINITY, TransactionType.DEPOSIT));
        assertFalse(savings.applyTransaction("a", 5, TransactionType.CREATED));

        assertEquals(10, savings.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(1, transactions.getForSaving("a").size());
    }

    @Test
    public void transactionOnMissingSaving_isRejected() {
        assertFalse(savings.applyTransaction("missing", 5, TransactionType.DEPOSIT));
    }

    @Test
    public void update_doesNotOverwriteTheBalance() {
        savings.create(saving("a", 10, 100));
        Saving stale = savings.getSaving("a");
        savings.applyTransaction("a", 5, TransactionType.DEPOSIT);

        stale.setIsArchived(Saving.IS_ARCHIVE);
        savings.update(stale);

        Saving stored = savings.getSaving("a");
        assertEquals(15, stored.getCurrentSaving(), 0.0);
        assertEquals(Saving.IS_ARCHIVE, stored.getIsArchived());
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
        Transaction t = new Transaction();
        t.setSavingID("a");
        t.setAmount(10);
        t.setType(TransactionType.CREATED.VALUE);
        t.setDate(1L);
        List<Saving> incoming = Collections.singletonList(saving("a", 10, 100));
        List<Transaction> incomingTransactions = Arrays.asList(t);

        assertEquals(1, savings.importAll(incoming, incomingTransactions).size());
        assertEquals(0, savings.importAll(incoming, incomingTransactions).size());

        assertEquals(1, savings.getAllSavings().size());
        assertEquals(1, transactions.getAll().size());
    }

    @Test
    public void importAll_ignoresTransactionsOfUnknownSavings() {
        Transaction orphan = new Transaction();
        orphan.setSavingID("ghost");
        orphan.setAmount(1);
        orphan.setType(TransactionType.DEPOSIT.VALUE);
        orphan.setDate(1L);

        savings.importAll(Collections.<Saving>emptyList(), Collections.singletonList(orphan));

        assertTrue(transactions.getAll().isEmpty());
    }
}
