package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SetArchivedTest {

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
    private final SetArchived setArchived = new SetArchived(repo, scheduler, new FixedTimeSource());

    private void store(long deadline, boolean archived) {
        repo.create(new Saving("a", "Trip", 40, 100, "", archived, deadline));
    }

    @Test
    public void archiving_cancelsTheAlarmAndKeepsTheBalance() {
        store(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 10, false);

        assertTrue(setArchived.execute("a", true));

        assertTrue(repo.getSaving("a").isArchived());
        assertEquals(40, repo.getSaving("a").getCurrentSaving(), 0.0);
        assertEquals(1, scheduler.cancelled.size());
        assertTrue(scheduler.scheduled.isEmpty());
    }

    @Test
    public void unarchiving_reschedulesAFutureDeadline() {
        store(FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 10, true);

        setArchived.execute("a", false);

        assertFalse(repo.getSaving("a").isArchived());
        assertEquals(1, scheduler.scheduled.size());
    }

    @Test
    public void unarchiving_doesNotScheduleAPastDeadline() {
        store(FixedTimeSource.NOW - 2 * FixedTimeSource.DAY - 10, true);

        setArchived.execute("a", false);

        assertTrue(scheduler.scheduled.isEmpty());
    }

    @Test
    public void missingSaving_returnsFalse() {
        assertFalse(setArchived.execute("nope", true));
    }
}
