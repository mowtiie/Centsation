package com.eipna.centsation.ui.viewmodel;

import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;
import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.eipna.centsation.data.transaction.Transaction;
import com.eipna.centsation.domain.repository.TransactionRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@HiltViewModel
public class HistoryViewModel extends AndroidViewModel {

    private final TransactionRepository transactionRepository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<List<Transaction>> transactionsLiveData = new MutableLiveData<>();

    private String savingID;

    @Inject
    public HistoryViewModel(@NonNull Application application, TransactionRepository transactionRepository) {
        super(application);
        this.transactionRepository = transactionRepository;
    }

    public LiveData<List<Transaction>> getTransactions() {
        return transactionsLiveData;
    }

    public void setSavingID(String savingID) {
        this.savingID = savingID;
    }

    public void loadTransactions() {
        if (savingID == null) return;
        final String id = savingID;
        executor.execute(() -> transactionsLiveData.postValue(transactionRepository.getForSaving(id)));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}