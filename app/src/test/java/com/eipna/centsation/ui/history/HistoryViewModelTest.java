package com.eipna.centsation.ui.history;

import androidx.annotation.NonNull;
import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.TransactionRepository;
import com.eipna.centsation.domain.usecase.FakeSavingRepository;
import com.eipna.centsation.domain.usecase.GetSaving;
import com.eipna.centsation.ui.TestExecutors;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class HistoryViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final FakeSavingRepository savings = new FakeSavingRepository();
    private HistoryViewModel viewModel;

    @Before
    public void setUp() {
        TransactionRepository transactions = new TransactionRepository() {
            @NonNull
            @Override
            public List<Transaction> getForSaving(@NonNull String savingID) {
                List<Transaction> result = new ArrayList<>();
                for (Transaction t : savings.transactions) if (t.getSavingID().equals(savingID)) result.add(t);
                return result;
            }

            @NonNull
            @Override
            public List<Transaction> getAll() {
                return savings.transactions;
            }
        };
        viewModel = new HistoryViewModel(transactions, new GetSaving(savings), TestExecutors.DIRECT);
    }

    @Test
    public void load_showsOnlyTheChosenSavingsHistory() {
        savings.create(new Saving("a", "A", 10, 100, "", false, 0));
        savings.create(new Saving("b", "B", 20, 100, "", false, 0));
        savings.applyTransaction("a", 5, TransactionType.DEPOSIT);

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
}
