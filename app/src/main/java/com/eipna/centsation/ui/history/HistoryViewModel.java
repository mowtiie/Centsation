package com.eipna.centsation.ui.history;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.repository.TransactionRepository;
import com.eipna.centsation.domain.usecase.GetSaving;
import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;
import java.util.List;
import java.util.concurrent.Executor;

@HiltViewModel
public class HistoryViewModel extends ViewModel {

    private final TransactionRepository transactionRepository;
    private final GetSaving getSaving;
    private final Executor ioExecutor;
    private final MutableLiveData<Saving> savingLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Transaction>> transactionsLiveData = new MutableLiveData<>();

    private String savingID;

    @Inject
    public HistoryViewModel(TransactionRepository transactionRepository, GetSaving getSaving,
                            @IoExecutor Executor ioExecutor) {
        this.transactionRepository = transactionRepository;
        this.getSaving = getSaving;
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
            transactionsLiveData.postValue(transactionRepository.getForSaving(id));
        });
    }
}
