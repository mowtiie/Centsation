package com.eipna.centsation.ui.history;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import com.eipna.centsation.domain.model.HistorySort;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.usecase.FakeSavingRepository;
import com.eipna.centsation.domain.usecase.FakeTransactionRepository;
import com.eipna.centsation.domain.usecase.GetSaving;
import com.eipna.centsation.ui.TestExecutors;
import com.eipna.centsation.ui.main.FakeSortSettings;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HistoryViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final FakeSavingRepository savings = new FakeSavingRepository();
    private final FakeSortSettings sortSettings = new FakeSortSettings();
    private HistoryViewModel viewModel;

    @Before
    public void setUp() {
        viewModel = new HistoryViewModel(new FakeTransactionRepository(savings), new GetSaving(savings),
                sortSettings, TestExecutors.DIRECT);
    }

    @Test
    public void load_showsOnlyTheChosenSavingsHistory() {
        savings.create(new Saving("a", "A", 10, 100, "", false, 0));
        savings.create(new Saving("b", "B", 20, 100, "", false, 0));
        savings.applyTransaction("a", 5, TransactionType.DEPOSIT, 1, "");

        viewModel.setSavingID("a");
        viewModel.loadTransactions();

        assertEquals(2, viewModel.getTransactions().getValue().size());
    }

    @Test
    public void load_exposesTheSavingForItsCurrency() {
        savings.create(new Saving("a", "A", 10, 100, "", false, 0, "EUR"));

        viewModel.setSavingID("a");
        viewModel.loadTransactions();

        assertEquals("EUR", viewModel.getSaving().getValue().getCurrencyCode());
    }

    @Test
    public void load_withoutASavingID_doesNothing() {
        viewModel.loadTransactions();

        assertNull(viewModel.getTransactions().getValue());
    }

    /** A 10 opening balance, then a 5 withdrawal and a 30 deposit, in that order of date. */
    private void storeMixedHistory() {
        savings.create(new Saving("a", "A", 10, 100, "", false, 0));
        long later = System.currentTimeMillis();
        savings.applyTransaction("a", 5, TransactionType.WITHDRAW, later + 1000, "");
        savings.applyTransaction("a", 30, TransactionType.DEPOSIT, later + 2000, "");
        viewModel.setSavingID("a");
        viewModel.loadTransactions();
    }

    private List<Double> signedAmounts() {
        List<Double> amounts = new ArrayList<>();
        for (Transaction entry : viewModel.getTransactions().getValue()) amounts.add(entry.getSignedAmount());
        return amounts;
    }

    @Test
    public void load_showsTheNewestFirstByDefault() {
        storeMixedHistory();

        assertEquals(Arrays.asList(30d, -5d, 10d), signedAmounts());
    }

    @Test
    public void sortingByAmount_countsWithdrawalsAsNegativeAndIsRemembered() {
        storeMixedHistory();

        viewModel.setSort(HistorySort.AMOUNT);
        viewModel.setAscending(true);

        assertEquals(Arrays.asList(-5d, 10d, 30d), signedAmounts());
        assertEquals(HistorySort.AMOUNT, sortSettings.historySort);
        assertTrue(sortSettings.historyAscending);
    }

    @Test
    public void load_usesTheRememberedOrder() {
        sortSettings.historyAscending = true;

        storeMixedHistory();

        assertEquals(Arrays.asList(10d, -5d, 30d), signedAmounts());
    }
}
