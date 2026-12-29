package com.eipna.centsation.ui.form;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.usecase.CreateSaving;
import com.eipna.centsation.domain.usecase.FakeDeadlineScheduler;
import com.eipna.centsation.domain.usecase.FakeSavingRepository;
import com.eipna.centsation.domain.usecase.FixedTimeSource;
import com.eipna.centsation.domain.usecase.GetSaving;
import com.eipna.centsation.domain.usecase.UpdateSaving;
import com.eipna.centsation.ui.QueuedExecutor;
import com.eipna.centsation.ui.TestExecutors;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SavingFormViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
    private SavingFormViewModel viewModel;

    @Before
    public void setUp() {
        FixedTimeSource time = new FixedTimeSource();
        viewModel = new SavingFormViewModel(
                new GetSaving(repo),
                new CreateSaving(repo, scheduler, time),
                new UpdateSaving(repo, scheduler, time),
                TestExecutors.DIRECT);
    }

    private SavingFormViewModel.Outcome outcome() {
        return viewModel.getOutcomes().getValue().getContentIfNotHandled();
    }

    // ---- create

    @Test
    public void create_withValidInput_storesTheSavingAndReportsSaved() {
        viewModel.start(null);

        viewModel.save("  Trip ", "25.50", "100", "notes");

        assertEquals(SavingFormViewModel.Outcome.SAVED, outcome());
        Saving stored = repo.stored.values().iterator().next();
        assertEquals("Trip", stored.getName());
        assertEquals(25.5, stored.getCurrentSaving(), 0.0);
        assertEquals(100, stored.getGoal(), 0.0);
        assertTrue(viewModel.getValidation().getValue().isValid());
    }

    @Test
    public void create_withEmptyForm_reportsEveryProblemAndStoresNothing() {
        viewModel.start(null);

        viewModel.save("", "", "", "");

        SavingFormViewModel.Validation validation = viewModel.getValidation().getValue();
        assertTrue(validation.nameRequired);
        assertEquals(AmountValidator.Error.REQUIRED, validation.currentSavingError);
        assertNull(validation.goalError);
        assertTrue(repo.stored.isEmpty());
        assertNull(viewModel.getOutcomes().getValue());
    }

    @Test
    public void create_rejectsNegativeBalanceAndZeroGoal() {
        viewModel.start(null);

        viewModel.save("Trip", "-1", "0", "");

        SavingFormViewModel.Validation validation = viewModel.getValidation().getValue();
        assertEquals(AmountValidator.Error.NEGATIVE, validation.currentSavingError);
        assertEquals(AmountValidator.Error.NOT_POSITIVE, validation.goalError);
        assertTrue(repo.stored.isEmpty());
    }

    @Test
    public void create_withABlankGoal_storesASavingWithoutOne() {
        viewModel.start(null);

        viewModel.save("Jar", "5", "  ", "");

        assertEquals(SavingFormViewModel.Outcome.SAVED, outcome());
        assertFalse(repo.stored.values().iterator().next().hasGoal());
    }

    @Test
    public void create_keepsTheChosenCurrency() {
        viewModel.start(null);
        viewModel.setCurrency("EUR");

        viewModel.save("Trip", "0", "100", "");

        assertEquals("EUR", repo.stored.values().iterator().next().getCurrencyCode());
    }

    @Test
    public void create_allowsAZeroOpeningBalance() {
        viewModel.start(null);

        viewModel.save("Trip", "0", "100", "");

        assertEquals(SavingFormViewModel.Outcome.SAVED, outcome());
    }

    @Test
    public void create_withFutureDeadline_storesAndSchedulesIt() {
        viewModel.start(null);
        viewModel.setDeadline(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 1000);

        viewModel.save("Trip", "0", "100", "");

        assertEquals(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 1000, repo.stored.values().iterator().next().getDeadline());
        assertEquals(1, scheduler.scheduled.size());
    }

    @Test
    public void create_afterClearingTheDeadline_storesNoDeadline() {
        viewModel.start(null);
        viewModel.setDeadline(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 1000);
        viewModel.setDeadline(Saving.NO_DEADLINE);

        viewModel.save("Trip", "0", "100", "");

        assertFalse(repo.stored.values().iterator().next().hasDeadline());
        assertTrue(scheduler.scheduled.isEmpty());
    }

    @Test
    public void savingTwice_createsOnlyOneSaving() {
        viewModel.start(null);

        viewModel.save("Trip", "0", "100", "");
        viewModel.save("Trip", "0", "100", "");

        assertEquals(1, repo.stored.size());
    }

    @Test
    public void fixingTheFormAfterAnError_savesOnTheNextAttempt() {
        viewModel.start(null);
        viewModel.save("Trip", "0", "0", "");
        assertTrue(repo.stored.isEmpty());

        viewModel.save("Trip", "0", "100", "");

        assertEquals(1, repo.stored.size());
    }

    @Test
    public void isEditing_isFalseWhenCreating() {
        viewModel.start(null);

        assertFalse(viewModel.isEditing());
    }

    // ---- edit

    private void storeSaving() {
        repo.create(new Saving("a", "Trip", 40, 100, "old", false, Saving.NO_DEADLINE));
    }

    @Test
    public void edit_loadsTheSavingOnceAndExposesItsDeadline() {
        storeSaving();
        repo.update(repo.getSaving("a").withEdits("Trip", 100, "old", FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 5, null));

        viewModel.start("a");

        assertTrue(viewModel.isEditing());
        assertEquals("Trip", viewModel.getLoaded().getValue().getContentIfNotHandled().getName());
        assertNull(viewModel.getLoaded().getValue().getContentIfNotHandled());
        assertEquals(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 5, (long) viewModel.getDeadline().getValue());
    }

    @Test
    public void edit_ofAMissingSaving_reportsNotFound() {
        viewModel.start("nope");

        assertEquals(SavingFormViewModel.Outcome.NOT_FOUND, outcome());
    }

    @Test
    public void edit_updatesTheFieldsAndKeepsTheBalanceWhateverTheOpeningBalanceText() {
        storeSaving();
        viewModel.start("a");

        viewModel.save("Holiday", null, "250", "new");

        assertEquals(SavingFormViewModel.Outcome.SAVED, outcome());
        Saving stored = repo.getSaving("a");
        assertEquals("Holiday", stored.getName());
        assertEquals(250, stored.getGoal(), 0.0);
        assertEquals("new", stored.getNotes());
        assertEquals(40, stored.getCurrentSaving(), 0.0);
    }

    @Test
    public void edit_ofAnOverdueSaving_doesNotScheduleAnAlarm() {
        storeSaving();
        repo.update(repo.getSaving("a").withEdits("Trip", 100, "old", FixedTimeSource.NOW - 2 * FixedTimeSource.DAY - 5, null));
        viewModel.start("a");

        viewModel.save("Trip", null, "100", "old");

        assertTrue(scheduler.scheduled.isEmpty());
    }

    @Test
    public void startingAgainAfterARotation_doesNotReloadOrReset() {
        storeSaving();
        viewModel.start("a");
        viewModel.getLoaded().getValue().getContentIfNotHandled();
        viewModel.setDeadline(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 9);

        viewModel.start("a");

        assertEquals(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 9, (long) viewModel.getDeadline().getValue());
        assertNull(viewModel.getLoaded().getValue().getContentIfNotHandled());
    }

    @Test
    public void edit_whenTheSavingDisappearsBeforeSaving_reportsAFailureAndAllowsRetry() {
        storeSaving();
        viewModel.start("a");
        repo.delete("a");

        viewModel.save("Trip", null, "100", "");

        assertEquals(SavingFormViewModel.Outcome.SAVE_FAILED, outcome());
        assertNotNull(viewModel.getValidation().getValue());
    }

    // ---- while the saving is still loading

    private SavingFormViewModel queuedViewModel(QueuedExecutor executor) {
        FixedTimeSource time = new FixedTimeSource();
        return new SavingFormViewModel(new GetSaving(repo), new CreateSaving(repo, scheduler, time), new UpdateSaving(repo, scheduler, time), executor);
    }

    @Test
    public void edit_aDeadlinePickedBeforeTheLoadFinishes_isNotOverwritten() {
        storeSaving();
        repo.update(repo.getSaving("a").withEdits("Trip", 100, "old", FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 5, null));
        QueuedExecutor executor = new QueuedExecutor();
        SavingFormViewModel queued = queuedViewModel(executor);
        queued.start("a");

        queued.setDeadline(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 99);
        executor.runAll();

        assertEquals(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 99, (long) queued.getDeadline().getValue());
        assertEquals("Trip", queued.getLoaded().getValue().getContentIfNotHandled().getName());
    }

    @Test
    public void edit_savingBeforeTheLoadFinishes_isIgnoredInsteadOfShowingFalseErrors() {
        storeSaving();
        QueuedExecutor executor = new QueuedExecutor();
        SavingFormViewModel queued = queuedViewModel(executor);
        queued.start("a");

        queued.save("", null, "", "");

        assertNull(queued.getValidation().getValue());
        assertEquals(1, executor.pending());

        executor.runAll();
        queued.save("Holiday", null, "250", "");
        executor.runAll();

        assertEquals("Holiday", repo.getSaving("a").getName());
    }

    @Test
    public void edit_ofAMissingSaving_stopsBlockingSaves() {
        QueuedExecutor executor = new QueuedExecutor();
        SavingFormViewModel queued = queuedViewModel(executor);
        queued.start("nope");
        executor.runAll();

        queued.save("x", null, "10", "");

        assertNotNull(queued.getValidation().getValue());
    }
}
