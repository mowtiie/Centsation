package com.eipna.centsation.ui.history;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.HistorySort;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.repository.SortSettings;
import com.eipna.centsation.domain.repository.TransactionRepository;
import com.eipna.centsation.domain.usecase.GetSaving;
import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

@HiltViewModel
public class HistoryViewModel extends ViewModel {

    private final TransactionRepository transactionRepository;
    private final GetSaving getSaving;
    private final SortSettings sortSettings;
    private final Executor ioExecutor;
    private final MutableLiveData<Saving> savingLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Transaction>> transactionsLiveData = new MutableLiveData<>();

    private String savingID;
    // Touched only on the background thread.
    private List<Transaction> loaded;

    @Inject
    public HistoryViewModel(TransactionRepository transactionRepository, GetSaving getSaving,
                            SortSettings sortSettings, @IoExecutor Executor ioExecutor) {
        this.transactionRepository = transactionRepository;
        this.getSaving = getSaving;
        this.sortSettings = sortSettings;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<List<Transaction>> getTransactions() {
        return transactionsLiveData;
    }

    /** The saving whose history is shown; delivered before its entries. */
    public LiveData<Saving> getSaving() {
        return savingLiveData;
    }

    public void setSavingID(String savingID) {
        this.savingID = savingID;
    }

    public void loadTransactions() {
        if (savingID == null) return;
        final String id = savingID;
        ioExecutor.execute(() -> {
            Saving saving = getSaving.execute(id);
            if (saving != null) savingLiveData.postValue(saving);
            loaded = transactionRepository.getForSaving(id);
            publish();
        });
    }

    @NonNull
    public HistorySort getSort() {
        return sortSettings.getHistorySort();
    }

    public boolean isAscending() {
        return sortSettings.isHistoryAscending();
    }

    public void setSort(@NonNull HistorySort sort) {
        sortSettings.setHistorySort(sort);
        ioExecutor.execute(this::publish);
    }

    public void setAscending(boolean ascending) {
        sortSettings.setHistoryAscending(ascending);
        ioExecutor.execute(this::publish);
    }

    private void publish() {
        if (loaded == null) return;
        List<Transaction> sorted = new ArrayList<>(loaded);
        sorted.sort(getSort().comparator(isAscending()));
        transactionsLiveData.postValue(sorted);
    }
}
