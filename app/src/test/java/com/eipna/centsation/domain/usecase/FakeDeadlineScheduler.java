package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.DeadlineScheduler;

import java.util.ArrayList;
import java.util.List;

/** Records which alarms would be scheduled or cancelled. */
class FakeDeadlineScheduler implements DeadlineScheduler {

    final List<String> scheduled = new ArrayList<>();
    final List<String> cancelled = new ArrayList<>();
    boolean failOnSchedule;

    @Override
    public void schedule(@NonNull Saving saving) {
        if (failOnSchedule) throw new IllegalStateException("alarm service unavailable");
        scheduled.add(saving.getID());
    }

    @Override
    public void cancel(@NonNull Saving saving) {
        cancelled.add(saving.getID());
    }
}
