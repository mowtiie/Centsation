package com.eipna.centsation.ui.transaction;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;
import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.usecase.DeleteTransaction;
import com.eipna.centsation.domain.usecase.EditTransaction;
import com.eipna.centsation.domain.usecase.FakeSavingRepository;
import com.eipna.centsation.domain.usecase.FakeTransactionRepository;
import com.eipna.centsation.domain.usecase.FixedTimeSource;
import com.eipna.centsation.domain.usecase.GetSaving;
import com.eipna.centsation.domain.usecase.MakeTransaction;
import com.eipna.centsation.ui.TestExecutors;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class TransactionViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeTransactionRepository history = new FakeTransactionRepository(repo);
    private TransactionViewModel viewModel;

    @Before
    public void setUp() {
        repo.create(new Saving("a", "Trip", 10, 100, "", false, Saving.NO_DEADLINE));
        FixedTimeSource time = new FixedTimeSource();
        viewModel = new TransactionViewModel(new GetSaving(repo), history,
                new MakeTransaction(repo, time), new EditTransaction(repo, history, time),
                new DeleteTransaction(repo, history), time, new SavedStateHandle(), TestExecutors.DIRECT);
    }

    private double balance() {
        return repo.getSaving("a").getCurrentSaving();
    }

    private TransactionViewModel.Outcome outcome() {
        return viewModel.getOutcomes().getValue().getContentIfNotHandled();
    }

    @Test
    public void adding_aWithdrawalWithANote() {
        viewModel.start("a", Transaction.NEW_ID);

        viewModel.setWithdraw(true);

        assertTrue(viewModel.save("12.5", "rent"));

        assertEquals(-2.5, balance(), 0.0);
        assertEquals("rent", repo.transactions.get(1).getNote());
        assertEquals(FixedTimeSource.NOW, repo.transactions.get(1).getDate());
        assertEquals(TransactionViewModel.Outcome.DONE, outcome());
    }

    @Test
    public void anInvalidAmount_showsAnErrorAndStoresNothing() {
        viewModel.start("a", Transaction.NEW_ID);

        assertFalse(viewModel.save("0", ""));

        assertEquals(AmountValidator.Error.NOT_POSITIVE, viewModel.getAmountError().getValue());
        assertEquals(1, repo.transactions.size());
        assertNull(viewModel.getOutcomes().getValue());
    }

    @Test
    public void editing_theOpeningEntry_keepsItsTypeAndAllowsZero() {
        viewModel.start("a", repo.transactions.get(0).getID());

        viewModel.setWithdraw(true);

        assertTrue(viewModel.save("0", ""));

        assertEquals(TransactionType.CREATED, repo.transactions.get(0).getType());
        assertEquals(0, balance(), 0.0);
    }

    @Test
    public void editing_aWithdrawal_preselectsWithdraw() {
        repo.applyTransaction("a", 5, TransactionType.WITHDRAW, 1, "");
        viewModel.start("a", repo.transactions.get(1).getID());

        assertTrue(viewModel.getWithdraw().getValue());
        assertTrue(viewModel.save("4", ""));
        assertEquals(TransactionType.WITHDRAW, repo.transactions.get(1).getType());
    }

    @Test
    public void deleting_removesTheEntry() {
        repo.applyTransaction("a", 5, TransactionType.DEPOSIT, 1, "");
        viewModel.start("a", repo.transactions.get(1).getID());

        viewModel.delete();

        assertEquals(10, balance(), 0.0);
        assertEquals(TransactionViewModel.Outcome.DONE, outcome());
    }

    @Test
    public void aMissingSaving_isReported() {
        viewModel.start("nope", Transaction.NEW_ID);

        assertEquals(TransactionViewModel.Outcome.NOT_FOUND, outcome());
    }

    @Test
    public void aSavingDeletedWhileTheDialogIsOpen_reportsAFailure() {
        viewModel.start("a", Transaction.NEW_ID);
        repo.delete("a");

        viewModel.save("1", "");

        assertEquals(TransactionViewModel.Outcome.FAILED, outcome());
    }
}
