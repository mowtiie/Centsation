package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.DeadlineScheduler;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.time.TimeSource;

import javax.inject.Inject;

public class UpdateSaving {

    private final SavingRepository savings;
    private final DeadlineScheduler scheduler;
    private final TimeSource time;

    @Inject
    public UpdateSaving(SavingRepository savings, DeadlineScheduler scheduler, TimeSource time) {
        this.savings = savings;
        this.scheduler = scheduler;
        this.time = time;
    }

    /**
     * Applies the edited fields to the stored saving. The balance and archive state are kept as
     * stored, and the reminder is rescheduled only for an active saving whose deadline is ahead.
     *
     * @return false if the saving no longer exists
     */
    public boolean execute(@NonNull String savingID, @NonNull String name, double goal, @Nullable String notes, long deadline,
                           @Nullable String currencyCode) {
        Saving stored = savings.getSaving(savingID);
        if (stored == null) return false;

        Saving updated = stored.withEdits(name.trim(), goal, notes, deadline, currencyCode);
        savings.update(updated);

        scheduler.cancel(updated);
        if (!updated.isArchived() && updated.hasUpcomingDeadline(time.now())) scheduler.schedule(updated);
        return true;
    }
}
