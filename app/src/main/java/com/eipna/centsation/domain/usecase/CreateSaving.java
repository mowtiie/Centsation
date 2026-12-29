package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.DeadlineScheduler;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.time.TimeSource;

import javax.inject.Inject;
import java.util.UUID;

public class CreateSaving {

    private final SavingRepository savings;
    private final DeadlineScheduler scheduler;
    private final TimeSource time;

    @Inject
    public CreateSaving(SavingRepository savings, DeadlineScheduler scheduler, TimeSource time) {
        this.savings = savings;
        this.scheduler = scheduler;
        this.time = time;
    }

    /**
     * Stores a new saving and, if its deadline is still ahead, schedules the reminder.
     * Amounts must already be validated.
     *
     * @return false if the saving could not be stored
     */
    public boolean execute(@NonNull String name, double currentSaving, double goal, @Nullable String notes, long deadline,
                           @Nullable String currencyCode) {
        Saving saving = new Saving(UUID.randomUUID().toString(), name.trim(), currentSaving, goal, notes, false, deadline, currencyCode);
        if (!savings.create(saving)) return false;
        if (saving.hasUpcomingDeadline(time.now())) scheduler.schedule(saving);
        return true;
    }
}
