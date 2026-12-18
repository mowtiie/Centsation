package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.DeadlineScheduler;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.time.TimeSource;

import javax.inject.Inject;

public class SetArchived {

    private final SavingRepository savings;
    private final DeadlineScheduler scheduler;
    private final TimeSource time;

    @Inject
    public SetArchived(SavingRepository savings, DeadlineScheduler scheduler, TimeSource time) {
        this.savings = savings;
        this.scheduler = scheduler;
        this.time = time;
    }

    /**
     * Archiving cancels the reminder; unarchiving brings it back if the deadline is still ahead.
     *
     * @return false if the saving no longer exists
     */
    public boolean execute(@NonNull String savingID, boolean archived) {
        Saving stored = savings.getSaving(savingID);
        if (stored == null) return false;

        Saving updated = stored.withArchived(archived);
        savings.update(updated);

        if (archived) {
            scheduler.cancel(updated);
        } else if (updated.hasUpcomingDeadline(time.now())) {
            scheduler.schedule(updated);
        }
        return true;
    }
}
