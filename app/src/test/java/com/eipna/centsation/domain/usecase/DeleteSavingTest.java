package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class DeleteSavingTest {

    @Test
    public void cancelsTheAlarmAndRemovesTheSavingWithItsHistory() {
        FakeSavingRepository repo = new FakeSavingRepository();
        FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
        Saving saving = new Saving("a", "Trip", 40, 100, "", false, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 10);
        repo.create(saving);

        new DeleteSaving(repo, scheduler).execute(saving);

        assertNull(repo.getSaving("a"));
        assertTrue(repo.transactions.isEmpty());
        assertEquals(1, scheduler.cancelled.size());
    }
}
