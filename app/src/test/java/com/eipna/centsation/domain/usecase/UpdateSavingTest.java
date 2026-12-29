package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UpdateSavingTest {

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
    private final UpdateSaving updateSaving = new UpdateSaving(repo, scheduler, new FixedTimeSource());

    @Before
    public void setUp() {
        repo.create(new Saving("a", "Trip", 40, 100, "", false, Saving.NO_DEADLINE));
    }

    @Test
    public void appliesEditsAndKeepsTheBalance() {
        assertTrue(updateSaving.execute("a", " Holiday ", 250, "notes", Saving.NO_DEADLINE, null));

        Saving stored = repo.getSaving("a");
        assertEquals("Holiday", stored.getName());
        assertEquals(250, stored.getGoal(), 0.0);
        assertEquals("notes", stored.getNotes());
        assertEquals(40, stored.getCurrentSaving(), 0.0);
    }

    @Test
    public void missingSaving_returnsFalse() {
        assertFalse(updateSaving.execute("nope", "x", 1, "", Saving.NO_DEADLINE, null));
        assertTrue(scheduler.scheduled.isEmpty());
    }

    @Test
    public void futureDeadline_isScheduled() {
        updateSaving.execute("a", "Trip", 100, "", FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 10, null);

        assertEquals(1, scheduler.scheduled.size());
    }

    @Test
    public void pastDeadline_isNotScheduledSoEditingAnOverdueSavingStaysQuiet() {
        updateSaving.execute("a", "Trip", 100, "", FixedTimeSource.NOW - 2 * FixedTimeSource.DAY - 10, null);

        assertTrue(scheduler.scheduled.isEmpty());
        assertEquals(1, scheduler.cancelled.size());
    }

    @Test
    public void clearingTheDeadline_cancelsTheAlarm() {
        updateSaving.execute("a", "Trip", 100, "", Saving.NO_DEADLINE, null);

        assertEquals(1, scheduler.cancelled.size());
        assertTrue(scheduler.scheduled.isEmpty());
    }

    @Test
    public void archivedSaving_isNeverScheduled() {
        repo.update(repo.getSaving("a").withArchived(true));

        updateSaving.execute("a", "Trip", 100, "", FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 10, null);

        assertTrue(scheduler.scheduled.isEmpty());
    }
}
