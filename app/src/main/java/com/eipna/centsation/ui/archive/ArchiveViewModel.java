package com.eipna.centsation.ui.archive;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.SetArchived;

import java.util.List;
import java.util.concurrent.Executor;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ArchiveViewModel extends ViewModel {

    private final GetSavings getSavings;
    private final SetArchived setArchived;
    private final DeleteSaving deleteSaving;
    private final Executor ioExecutor;

    private final MutableLiveData<List<Saving>> savingsLiveData = new MutableLiveData<>();

    @Inject
    public ArchiveViewModel(GetSavings getSavings, SetArchived setArchived, DeleteSaving deleteSaving,
                            @IoExecutor Executor ioExecutor) {
        this.getSavings = getSavings;
        this.setArchived = setArchived;
        this.deleteSaving = deleteSaving;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<List<Saving>> getSavings() {
        return savingsLiveData;
    }

    public void loadSavings() {
        ioExecutor.execute(this::loadSavingsBlocking);
    }

    private void loadSavingsBlocking() {
        savingsLiveData.postValue(getSavings.archived());
    }

    public void deleteSaving(Saving saving) {
        ioExecutor.execute(() -> {
            deleteSaving.execute(saving);
            loadSavingsBlocking();
        });
    }

    public void unarchiveSaving(Saving saving) {
        ioExecutor.execute(() -> {
            setArchived.execute(saving.getID(), false);
            loadSavingsBlocking();
        });
    }
}
