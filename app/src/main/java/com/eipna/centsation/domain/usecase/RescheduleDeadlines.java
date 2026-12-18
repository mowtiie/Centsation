package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.DeadlineScheduler;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.time.TimeSource;

import java.util.List;

import javax.inject.Inject;

public class RescheduleDeadlines {

    private final SavingRepository savings;
    private final DeadlineScheduler scheduler;
    private final TimeSource time;

    @Inject
    public RescheduleDeadlines(SavingRepository savings, DeadlineScheduler scheduler, TimeSource time) {
        this.savings = savings;
        this.scheduler = scheduler;
        this.time = time;
    }

    /** Restores every reminder for active savings, for example after the device reboots. */
    public void execute() {
        scheduleUpcoming(savings.getSavings(false));
    }

    /** Schedules a reminder for each active saving in the list whose deadline is still ahead. */
    public void scheduleUpcoming(@NonNull List<Saving> candidates) {
        long now = time.now();
        for (Saving saving : candidates) {
            if (!saving.isArchived() && saving.hasUpcomingDeadline(now)) scheduler.schedule(saving);
        }
    }
}
