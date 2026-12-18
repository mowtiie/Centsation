package com.eipna.centsation.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.SetArchived;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ArchiveViewModel extends ViewModel {

    private final GetSavings getSavings;
    private final SetArchived setArchived;
    private final DeleteSaving deleteSaving;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<List<Saving>> savingsLiveData = new MutableLiveData<>();

    @Inject
    public ArchiveViewModel(GetSavings getSavings, SetArchived setArchived, DeleteSaving deleteSaving) {
        this.getSavings = getSavings;
        this.setArchived = setArchived;
        this.deleteSaving = deleteSaving;
    }

    public LiveData<List<Saving>> getSavings() {
        return savingsLiveData;
    }

    public void loadSavings() {
        executor.execute(this::loadSavingsBlocking);
    }

    private void loadSavingsBlocking() {
        savingsLiveData.postValue(getSavings.archived());
    }

    public void deleteSaving(Saving saving) {
        executor.execute(() -> {
            deleteSaving.execute(saving);
            loadSavingsBlocking();
        });
    }

    public void unarchiveSaving(Saving saving) {
        executor.execute(() -> {
            setArchived.execute(saving.getID(), false);
            loadSavingsBlocking();
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
