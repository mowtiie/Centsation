package com.eipna.centsation.ui.main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.FakeDeadlineScheduler;
import com.eipna.centsation.domain.usecase.FakeSavingRepository;
import com.eipna.centsation.domain.usecase.FixedTimeSource;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.MakeTransaction;
import com.eipna.centsation.domain.usecase.SetArchived;
import com.eipna.centsation.ui.TestExecutors;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class MainViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
    private final FakeSortSettings sortSettings = new FakeSortSettings();
    private MainViewModel viewModel;

    @Before
    public void setUp() {
        FixedTimeSource time = new FixedTimeSource();
        viewModel = newViewModel(time);
    }

    private MainViewModel newViewModel(FixedTimeSource time) {
        return new MainViewModel(
                new GetSavings(repo),
                new SetArchived(repo, scheduler, time),
                new DeleteSaving(repo, scheduler),
                new MakeTransaction(repo),
                sortSettings,
                TestExecutors.DIRECT);
    }

    private void store(String id, String name, double current) {
        repo.create(new Saving(id, name, current, 100, "", false, Saving.NO_DEADLINE));
    }

    private List<String> names() {
        List<String> names = new ArrayList<>();
        for (Saving saving : viewModel.getSavings().getValue()) names.add(saving.getName());
        return names;
    }

    @Test
    public void load_showsActiveSavingsInTheSavedOrder() {
        store("1", "beta", 5);
        store("2", "Alpha", 9);
        repo.create(new Saving("3", "gone", 1, 100, "", true, Saving.NO_DEADLINE));

        viewModel.loadSavings();

        assertEquals(java.util.Arrays.asList("Alpha", "beta"), names());
    }

    @Test
    public void startsWithTheSortStoredInSettings() {
        sortSettings.criteria = SortCriteria.VALUE;
        sortSettings.ascending = false;
        store("1", "low", 1);
        store("2", "high", 50);

        MainViewModel restored = newViewModel(new FixedTimeSource());

        assertEquals(SortCriteria.VALUE, restored.getSortCriteria());
        assertFalse(restored.isSortAscending());
        restored.loadSavings();
        assertEquals("high", restored.getSavings().getValue().get(0).getName());
    }

    @Test
    public void changingTheSort_resortsTheListAndRemembersTheChoice() {
        store("1", "beta", 50);
        store("2", "Alpha", 5);
        viewModel.loadSavings();

        viewModel.setSortCriteria(SortCriteria.VALUE);
        assertEquals(java.util.Arrays.asList("Alpha", "beta"), names());
        assertEquals(SortCriteria.VALUE, sortSettings.criteria);

        viewModel.setSortAscending(false);
        assertEquals(java.util.Arrays.asList("beta", "Alpha"), names());
        assertFalse(sortSettings.ascending);
    }

    @Test
    public void deposit_updatesTheListedBalance() {
        store("1", "Trip", 10);
        viewModel.loadSavings();

        viewModel.deposit(viewModel.getSavings().getValue().get(0), 5);

        assertEquals(15, viewModel.getSavings().getValue().get(0).getCurrentSaving(), 0.0);
        assertNull(viewModel.getMessages().getValue());
    }

    @Test
    public void withdraw_withinTheBalance_updatesTheListedBalance() {
        store("1", "Trip", 10);
        viewModel.loadSavings();

        assertTrue(viewModel.withdraw(viewModel.getSavings().getValue().get(0), 4));

        assertEquals(6, viewModel.getSavings().getValue().get(0).getCurrentSaving(), 0.0);
    }

    @Test
    public void withdraw_beyondTheBalanceOnScreen_isRefusedAtOnce() {
        store("1", "Trip", 10);
        viewModel.loadSavings();

        assertFalse(viewModel.withdraw(viewModel.getSavings().getValue().get(0), 10.01));

        assertEquals(10, repo.getSaving("1").getCurrentSaving(), 0.0);
    }

    @Test
    public void withdraw_thatTheStoredBalanceCannotCover_tellsTheUser() {
        store("1", "Trip", 100);
        viewModel.loadSavings();
        Saving staleSnapshot = viewModel.getSavings().getValue().get(0);
        repo.applyTransaction("1", 95, com.eipna.centsation.domain.model.TransactionType.WITHDRAW);

        assertTrue(viewModel.withdraw(staleSnapshot, 50));

        assertEquals(MainViewModel.Message.TRANSACTION_FAILED, viewModel.getMessages().getValue().getContentIfNotHandled());
        assertEquals(5, repo.getSaving("1").getCurrentSaving(), 0.0);
    }

    @Test
    public void archive_removesTheSavingFromTheList() {
        store("1", "Trip", 10);
        viewModel.loadSavings();

        viewModel.archiveSaving(viewModel.getSavings().getValue().get(0));

        assertTrue(viewModel.getSavings().getValue().isEmpty());
        assertTrue(repo.getSaving("1").isArchived());
    }

    @Test
    public void delete_removesTheSavingAndItsAlarm() {
        store("1", "Trip", 10);
        viewModel.loadSavings();

        viewModel.deleteSaving(viewModel.getSavings().getValue().get(0));

        assertTrue(viewModel.getSavings().getValue().isEmpty());
        assertEquals(1, scheduler.cancelled.size());
    }
}
