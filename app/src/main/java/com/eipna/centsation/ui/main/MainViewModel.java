package com.eipna.centsation.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.Money;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.SortSettings;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.MakeTransaction;
import com.eipna.centsation.domain.usecase.SetArchived;
import com.eipna.centsation.ui.common.Event;
import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

@HiltViewModel
public class MainViewModel extends ViewModel {

    public enum Message {TRANSACTION_FAILED}

    private final GetSavings getSavings;
    private final SetArchived setArchived;
    private final DeleteSaving deleteSaving;
    private final MakeTransaction makeTransaction;
    private final SortSettings sortSettings;
    private final Executor ioExecutor;

    private final MutableLiveData<List<Saving>> savingsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Event<Message>> messages = new MutableLiveData<>();

    // The newest list this ViewModel produced; LiveData.getValue() can lag behind postValue.
    private volatile List<Saving> latest;
    private volatile SortCriteria sortCriteria;
    private volatile boolean isSortAscending;

    @Inject
    public MainViewModel(GetSavings getSavings, SetArchived setArchived, DeleteSaving deleteSaving,
                         MakeTransaction makeTransaction, SortSettings sortSettings,
                         @IoExecutor Executor ioExecutor) {
        this.getSavings = getSavings;
        this.setArchived = setArchived;
        this.deleteSaving = deleteSaving;
        this.makeTransaction = makeTransaction;
        this.sortSettings = sortSettings;
        this.ioExecutor = ioExecutor;
        this.sortCriteria = sortSettings.getSortCriteria();
        this.isSortAscending = sortSettings.isSortAscending();
    }

    public LiveData<List<Saving>> getSavings() {
        return savingsLiveData;
    }

    /** One-time messages for the screen to show, such as a refused transaction. */
    public LiveData<Event<Message>> getMessages() {
        return messages;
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

    public void deposit(Saving saving, double amount) {
        runTransaction(saving, amount, TransactionType.DEPOSIT);
    }

    /** @return false right away if the (possibly stale) balance on screen cannot cover the amount */
    public boolean withdraw(Saving saving, double amount) {
        if (!Money.covers(saving.getCurrentSaving(), amount)) return false;
        runTransaction(saving, amount, TransactionType.WITHDRAW);
        return true;
    }

    private void runTransaction(Saving saving, double amount, TransactionType type) {
        ioExecutor.execute(() -> {
            if (!makeTransaction.execute(saving.getID(), amount, type)) {
                messages.postValue(new Event<>(Message.TRANSACTION_FAILED));
            }
            loadSavingsBlocking();
        });
    }
}
