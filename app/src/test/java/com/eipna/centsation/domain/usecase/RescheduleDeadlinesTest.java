package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class RescheduleDeadlinesTest {

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
    private final RescheduleDeadlines reschedule = new RescheduleDeadlines(repo, scheduler, new FixedTimeSource());

    private static Saving saving(String id, boolean archived, long deadline) {
        return new Saving(id, id, 0, 100, "", archived, deadline);
    }

    @Test
    public void execute_schedulesOnlyActiveSavingsWithFutureDeadlines() {
        repo.create(saving("future", false, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 1));
        repo.create(saving("past", false, FixedTimeSource.NOW - 2 * FixedTimeSource.DAY - 1));
        repo.create(saving("none", false, Saving.NO_DEADLINE));
        repo.create(saving("archived", true, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 1));

        reschedule.execute();

        assertEquals(Arrays.asList("future"), scheduler.scheduled);
    }

    @Test
    public void scheduleUpcoming_appliesTheSameRulesToAGivenList() {
        reschedule.scheduleUpcoming(Arrays.asList(
                saving("future", false, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 1),
                saving("archived", true, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 1)));

        assertEquals(Arrays.asList("future"), scheduler.scheduled);
    }
}
