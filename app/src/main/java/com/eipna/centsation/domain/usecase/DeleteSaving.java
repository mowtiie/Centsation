package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.DeadlineScheduler;
import com.eipna.centsation.domain.repository.SavingRepository;

import javax.inject.Inject;

public class DeleteSaving {

    private final SavingRepository savings;
    private final DeadlineScheduler scheduler;

    @Inject
    public DeleteSaving(SavingRepository savings, DeadlineScheduler scheduler) {
        this.savings = savings;
        this.scheduler = scheduler;
    }

    public void execute(@NonNull Saving saving) {
        scheduler.cancel(saving);
        savings.delete(saving.getID());
    }
}
