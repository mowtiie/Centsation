package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.SavingRepository;

import javax.inject.Inject;

public class GetSaving {

    private final SavingRepository savings;

    @Inject
    public GetSaving(SavingRepository savings) {
        this.savings = savings;
    }

    /** Null if there is no saving with this ID. */
    @Nullable
    public Saving execute(@NonNull String savingID) {
        return savings.getSaving(savingID);
    }
}
