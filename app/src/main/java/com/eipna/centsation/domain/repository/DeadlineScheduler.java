package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.Saving;

/** Schedules the notification for a saving's deadline. */
public interface DeadlineScheduler {

    /** Replaces any earlier alarm for the saving. */
    void schedule(@NonNull Saving saving);

    /** Does nothing if the saving has no alarm. */
    void cancel(@NonNull Saving saving);
}
