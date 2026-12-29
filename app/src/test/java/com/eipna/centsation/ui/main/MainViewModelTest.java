package com.eipna.centsation.ui.main;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.FakeDeadlineScheduler;
import com.eipna.centsation.domain.usecase.FakeSavingRepository;
import com.eipna.centsation.domain.usecase.FixedTimeSource;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.SetArchived;
import com.eipna.centsation.ui.TestExecutors;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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

    @Test
    public void load_picksUpASortChangedElsewhere() {
        store("1", "beta", 5);
        store("2", "Alpha", 9);
        viewModel.loadSavings();

        sortSettings.setSortAscending(false);
        viewModel.loadSavings();

        assertEquals(java.util.Arrays.asList("beta", "Alpha"), names());
    }

    @Test
    public void search_matchesNameOrNotesAndKeepsTheOrder() {
        store("1", "beta", 5);
        store("2", "Alpha", 9);
        repo.create(new Saving("3", "Car", 1, 100, "for the BEtter one", false, Saving.NO_DEADLINE));
        viewModel.loadSavings();

        viewModel.setSearchQuery(" bet ");

        assertEquals(java.util.Arrays.asList("beta", "Car"), names());
    }
}
