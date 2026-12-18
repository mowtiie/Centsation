package com.eipna.centsation.ui.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.MakeTransaction;
import com.eipna.centsation.domain.usecase.SetArchived;
import com.eipna.centsation.util.PreferenceUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class MainViewModel extends ViewModel {

    private final GetSavings getSavings;
    private final SetArchived setArchived;
    private final DeleteSaving deleteSaving;
    private final MakeTransaction makeTransaction;
    private final PreferenceUtil preferences;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<Saving>> savingsLiveData = new MutableLiveData<>();

    private volatile SortCriteria sortCriteria;
    private volatile boolean isSortAscending;

    @Inject
    public MainViewModel(GetSavings getSavings, SetArchived setArchived, DeleteSaving deleteSaving,
                         MakeTransaction makeTransaction, PreferenceUtil preferences) {
        this.getSavings = getSavings;
        this.setArchived = setArchived;
        this.deleteSaving = deleteSaving;
        this.makeTransaction = makeTransaction;
        this.preferences = preferences;
        this.sortCriteria = SortCriteria.fromValue(preferences.getSortCriteria());
        this.isSortAscending = preferences.getSortOrder();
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
        executor.execute(this::loadSavingsBlocking);
    }

    private void loadSavingsBlocking() {
        savingsLiveData.postValue(getSavings.active(sortCriteria, isSortAscending));
    }

    public void setSortCriteria(@NonNull SortCriteria criteria) {
        this.sortCriteria = criteria;
        executor.execute(() -> {
            preferences.setSortCriteria(criteria.getValue());
            resortCurrentList();
        });
    }

    public void setSortAscending(boolean ascending) {
        this.isSortAscending = ascending;
        executor.execute(() -> {
            preferences.setSortOrder(ascending);
            resortCurrentList();
        });
    }

    private void resortCurrentList() {
        List<Saving> current = savingsLiveData.getValue();
        if (current == null) return;
        List<Saving> sorted = new ArrayList<>(current);
        sorted.sort(sortCriteria.comparator(isSortAscending));
        savingsLiveData.postValue(sorted);
    }

    public void deleteSaving(Saving saving) {
        executor.execute(() -> {
            deleteSaving.execute(saving);
            loadSavingsBlocking();
        });
    }

    public void archiveSaving(Saving saving) {
        executor.execute(() -> {
            setArchived.execute(saving.getID(), true);
            loadSavingsBlocking();
        });
    }

    public void deposit(Saving saving, double amount) {
        executor.execute(() -> {
            makeTransaction.execute(saving.getID(), amount, TransactionType.DEPOSIT);
            loadSavingsBlocking();
        });
    }

    /** @return false right away if the (possibly stale) balance on screen cannot cover the amount */
    public boolean withdraw(Saving saving, double amount) {
        if (saving.getCurrentSaving() - amount < 0) return false;
        executor.execute(() -> {
            makeTransaction.execute(saving.getID(), amount, TransactionType.WITHDRAW);
            loadSavingsBlocking();
        });
        return true;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
