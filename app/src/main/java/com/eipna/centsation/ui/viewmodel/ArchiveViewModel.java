package com.eipna.centsation.ui.viewmodel;

import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;
import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.eipna.centsation.data.saving.Saving;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.util.AlarmSetter;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@HiltViewModel
public class ArchiveViewModel extends AndroidViewModel {

    private final SavingRepository savingRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<List<Saving>> savingsLiveData = new MutableLiveData<>();

    @Inject
    public ArchiveViewModel(@NonNull Application application, SavingRepository savingRepository) {
        super(application);
        this.savingRepository = savingRepository;
    }

    public LiveData<List<Saving>> getSavings() {
        return savingsLiveData;
    }

    public void loadSavings() {
        executor.execute(this::loadSavingsBlocking);
    }

    private void loadSavingsBlocking() {
        savingsLiveData.postValue(savingRepository.getSavings(Saving.IS_ARCHIVE));
    }

    public void deleteSaving(Saving saving) {
        executor.execute(() -> {
            AlarmSetter.cancel(getApplication(), saving);
            savingRepository.delete(saving.getID());
            loadSavingsBlocking();
        });
    }

    public void unarchiveSaving(Saving saving) {
        Saving unarchived = new Saving(saving);
        unarchived.setIsArchived(Saving.NOT_ARCHIVE);
        executor.execute(() -> {
            savingRepository.update(unarchived);
            loadSavingsBlocking();
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}