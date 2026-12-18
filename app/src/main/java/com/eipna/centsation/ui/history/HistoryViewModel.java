package com.eipna.centsation.ui.history;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.repository.TransactionRepository;

import java.util.List;
import java.util.concurrent.Executor;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class HistoryViewModel extends ViewModel {

    private final TransactionRepository transactionRepository;
    private final Executor ioExecutor;
    private final MutableLiveData<List<Transaction>> transactionsLiveData = new MutableLiveData<>();

    private String savingID;

    @Inject
    public HistoryViewModel(TransactionRepository transactionRepository, @IoExecutor Executor ioExecutor) {
        this.transactionRepository = transactionRepository;
        this.ioExecutor = ioExecutor;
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
        ioExecutor.execute(() -> transactionsLiveData.postValue(transactionRepository.getForSaving(id)));
    }
}
