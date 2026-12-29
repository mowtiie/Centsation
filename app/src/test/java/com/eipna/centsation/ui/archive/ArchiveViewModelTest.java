package com.eipna.centsation.ui.archive;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.FakeDeadlineScheduler;
import com.eipna.centsation.domain.usecase.FakeSavingRepository;
import com.eipna.centsation.domain.usecase.FixedTimeSource;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.SetArchived;
import com.eipna.centsation.ui.TestExecutors;
import com.eipna.centsation.ui.main.FakeSortSettings;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ArchiveViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
    private final FakeSortSettings sortSettings = new FakeSortSettings();
    private ArchiveViewModel viewModel;

    @Before
    public void setUp() {
        viewModel = new ArchiveViewModel(
                new GetSavings(repo),
                new SetArchived(repo, scheduler, new FixedTimeSource()),
                new DeleteSaving(repo, scheduler),
                sortSettings,
                TestExecutors.DIRECT);
        repo.create(new Saving("a", "Old", 10, 100, "", true, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 10));
        repo.create(new Saving("b", "Active", 10, 100, "", false, Saving.NO_DEADLINE));
    }

    @Test
    public void load_showsOnlyArchivedSavings() {
        viewModel.loadSavings();

        assertEquals(1, viewModel.getSavings().getValue().size());
        assertEquals("Old", viewModel.getSavings().getValue().get(0).getName());
    }

    @Test
    public void unarchive_movesItOutOfTheListAndRestoresTheAlarm() {
        viewModel.loadSavings();

        viewModel.unarchiveSaving(viewModel.getSavings().getValue().get(0));

        assertTrue(viewModel.getSavings().getValue().isEmpty());
        assertFalse(repo.getSaving("a").isArchived());
        assertEquals(1, scheduler.scheduled.size());
    }

    @Test
    public void load_usesTheSharedSortOrder() {
        repo.create(new Saving("c", "Zebra", 10, 100, "", true, Saving.NO_DEADLINE));
        sortSettings.setSortAscending(false);

        viewModel.loadSavings();

        assertEquals("Zebra", viewModel.getSavings().getValue().get(0).getName());
    }

    @Test
    public void search_filtersAndClearingShowsEverything() {
        viewModel.loadSavings();

        viewModel.setSearchQuery("nothing");
        assertTrue(viewModel.getSavings().getValue().isEmpty());

        viewModel.setSearchQuery("");
        assertEquals(1, viewModel.getSavings().getValue().size());
    }

    @Test
    public void delete_removesIt() {
        viewModel.loadSavings();

        viewModel.deleteSaving(viewModel.getSavings().getValue().get(0));

        assertTrue(viewModel.getSavings().getValue().isEmpty());
        assertEquals(null, repo.getSaving("a"));
    }
}
