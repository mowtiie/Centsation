package com.eipna.centsation.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.repository.SortSettings;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.SetArchived;
import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

@HiltViewModel
public class MainViewModel extends ViewModel {

    private final GetSavings getSavings;
    private final SetArchived setArchived;
    private final DeleteSaving deleteSaving;
    private final SortSettings sortSettings;
    private final Executor ioExecutor;

    private final MutableLiveData<List<Saving>> savingsLiveData = new MutableLiveData<>();

    // The newest list this ViewModel produced; LiveData.getValue() can lag behind postValue.
    private volatile List<Saving> latest;
    private volatile SortCriteria sortCriteria;
    private volatile boolean isSortAscending;

    @Inject
    public MainViewModel(GetSavings getSavings, SetArchived setArchived, DeleteSaving deleteSaving,
                         SortSettings sortSettings,
                         @IoExecutor Executor ioExecutor) {
        this.getSavings = getSavings;
        this.setArchived = setArchived;
        this.deleteSaving = deleteSaving;
        this.sortSettings = sortSettings;
        this.ioExecutor = ioExecutor;
        this.sortCriteria = sortSettings.getSortCriteria();
        this.isSortAscending = sortSettings.isSortAscending();
    }

    public LiveData<List<Saving>> getSavings() {
        return savingsLiveData;
    }

    @NonNull
    public SortCriteria getSortCriteria() {
        return sortCriteria;
    }

    public boolean isSortAscending() {
        return isSortAscending;
    }

    public void loadSavings() {
        ioExecutor.execute(this::loadSavingsBlocking);
    }

    private void loadSavingsBlocking() {
        publish(getSavings.active(sortCriteria, isSortAscending));
    }

    public void setSortCriteria(@NonNull SortCriteria criteria) {
        this.sortCriteria = criteria;
        ioExecutor.execute(() -> {
            sortSettings.setSortCriteria(criteria);
            resortCurrentList();
        });
    }

    public void setSortAscending(boolean ascending) {
        this.isSortAscending = ascending;
        ioExecutor.execute(() -> {
            sortSettings.setSortAscending(ascending);
            resortCurrentList();
        });
    }

    private void resortCurrentList() {
        List<Saving> current = latest;
        if (current == null) return;
        List<Saving> sorted = new ArrayList<>(current);
        sorted.sort(sortCriteria.comparator(isSortAscending));
        publish(sorted);
    }

    private void publish(List<Saving> list) {
        latest = list;
        savingsLiveData.postValue(list);
    }

    public void deleteSaving(Saving saving) {
        ioExecutor.execute(() -> {
            deleteSaving.execute(saving);
            loadSavingsBlocking();
        });
    }

    public void archiveSaving(Saving saving) {
        ioExecutor.execute(() -> {
            setArchived.execute(saving.getID(), true);
            loadSavingsBlocking();
        });
    }
}
