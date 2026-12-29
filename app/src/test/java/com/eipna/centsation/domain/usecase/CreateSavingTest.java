package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.TransactionType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CreateSavingTest {

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
    private final CreateSaving createSaving = new CreateSaving(repo, scheduler, new FixedTimeSource());

    @Test
    public void storesTheSavingWithAGeneratedIdAndTrimmedName() {
        assertTrue(createSaving.execute("  Trip ", 20, 100, null, Saving.NO_DEADLINE, null));

        assertEquals(1, repo.stored.size());
        Saving saving = repo.stored.values().iterator().next();
        assertEquals("Trip", saving.getName());
        assertEquals(36, saving.getID().length());
        assertEquals(TransactionType.CREATED, repo.transactions.get(0).getType());
    }

    @Test
    public void futureDeadline_isScheduled() {
        createSaving.execute("Trip", 0, 100, "", FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 1, null);

        assertEquals(1, scheduler.scheduled.size());
    }

    @Test
    public void pastDeadline_isStoredButNeverScheduled() {
        createSaving.execute("Trip", 0, 100, "", FixedTimeSource.NOW - 2 * FixedTimeSource.DAY - 1, null);

        assertEquals(1, repo.stored.size());
        assertTrue(scheduler.scheduled.isEmpty());
    }

    @Test
    public void noDeadline_isNotScheduled() {
        createSaving.execute("Trip", 0, 100, "", Saving.NO_DEADLINE, null);

        assertTrue(scheduler.scheduled.isEmpty());
    }
}
