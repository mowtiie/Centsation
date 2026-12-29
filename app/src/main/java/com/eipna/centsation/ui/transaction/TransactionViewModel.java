package com.eipna.centsation.ui.transaction;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionDates;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.TransactionRepository;
import com.eipna.centsation.domain.time.TimeSource;
import com.eipna.centsation.domain.usecase.DeleteTransaction;
import com.eipna.centsation.domain.usecase.EditTransaction;
import com.eipna.centsation.domain.usecase.GetSaving;
import com.eipna.centsation.domain.usecase.MakeTransaction;
import com.eipna.centsation.ui.common.Event;

import java.util.TimeZone;
import java.util.concurrent.Executor;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/** Drives the sheet that adds a deposit or withdrawal, or corrects a history entry. */
@HiltViewModel
public class TransactionViewModel extends ViewModel {

    public enum Outcome {DONE, FAILED, NOT_FOUND}

    /** What the sheet is about; a null entry means a new one is being added. */
    public static final class Loaded {
        @NonNull
        public final Saving saving;
        @Nullable
        public final Transaction entry;

        Loaded(@NonNull Saving saving, @Nullable Transaction entry) {
            this.saving = saving;
            this.entry = entry;
        }
    }

    private static final String STATE_DATE = "date";
    private static final String STATE_WITHDRAW = "withdraw";

    private final GetSaving getSaving;
    private final TransactionRepository transactions;
    private final MakeTransaction makeTransaction;
    private final EditTransaction editTransaction;
    private final DeleteTransaction deleteTransaction;
    private final TimeSource time;
    private final Executor ioExecutor;

    // Saved state, so a chosen date is not lost when the process is killed.
    private final MutableLiveData<Long> date;
    private final MutableLiveData<Boolean> withdraw;
    private final MutableLiveData<Loaded> loaded = new MutableLiveData<>();
    private final MutableLiveData<AmountValidator.Error> amountError = new MutableLiveData<>();
    private final MutableLiveData<Event<Outcome>> outcomes = new MutableLiveData<>();

    private boolean started;
    private boolean busy;
    private String savingID;
    private int transactionID;

    @Inject
    public TransactionViewModel(GetSaving getSaving, TransactionRepository transactions,
                                MakeTransaction makeTransaction, EditTransaction editTransaction,
                                DeleteTransaction deleteTransaction, TimeSource time,
                                SavedStateHandle state, @IoExecutor Executor ioExecutor) {
        this.getSaving = getSaving;
        this.transactions = transactions;
        this.makeTransaction = makeTransaction;
        this.editTransaction = editTransaction;
        this.deleteTransaction = deleteTransaction;
        this.time = time;
        this.date = state.getLiveData(STATE_DATE);
        this.withdraw = state.getLiveData(STATE_WITHDRAW);
        this.ioExecutor = ioExecutor;
    }

    /** Call once per sheet; later calls do nothing. Pass {@link Transaction#NEW_ID} to add an entry. */
    public void start(@NonNull String savingID, int transactionID) {
        if (started) return;
        started = true;
        this.savingID = savingID;
        this.transactionID = transactionID;
        boolean adding = transactionID == Transaction.NEW_ID;
        if (adding && date.getValue() == null) date.setValue(time.now());

        ioExecutor.execute(() -> {
            Saving saving = getSaving.execute(savingID);
            Transaction entry = adding ? null : transactions.get(transactionID);
            if (saving == null || (!adding && entry == null)) {
                outcomes.postValue(new Event<>(Outcome.NOT_FOUND));
                return;
            }
            if (entry != null && date.getValue() == null) date.postValue(entry.getDate());
            if (entry != null && withdraw.getValue() == null) {
                withdraw.postValue(entry.getType() == TransactionType.WITHDRAW);
            }
            loaded.postValue(new Loaded(saving, entry));
        });
    }

    public LiveData<Loaded> getLoaded() {
        return loaded;
    }

    /** When the money moved. */
    public LiveData<Long> getDate() {
        return date;
    }

    /** The chosen type; null means the default, a deposit. */
    public LiveData<Boolean> getWithdraw() {
        return withdraw;
    }

    public void setWithdraw(boolean chosen) {
        withdraw.setValue(chosen);
    }

    /** Null when the amount is fine. */
    public LiveData<AmountValidator.Error> getAmountError() {
        return amountError;
    }

    public LiveData<Event<Outcome>> getOutcomes() {
        return outcomes;
    }

    /** The chosen day and today, as the UTC midnights the date picker works with. */
    public long selectedDay() {
        Long chosen = date.getValue();
        return TransactionDates.utcMidnightOfDay(chosen == null ? time.now() : chosen, TimeZone.getDefault());
    }

    public long today() {
        return TransactionDates.utcMidnightOfDay(time.now(), TimeZone.getDefault());
    }

    /** @param pickedDay what the date picker returned */
    public void pickDate(long pickedDay) {
        Long current = date.getValue();
        date.setValue(TransactionDates.onPickedDay(pickedDay, current == null ? time.now() : current,
                time.now(), TimeZone.getDefault()));
    }

    /**
     * Adds or corrects the entry. Does nothing while the sheet is still loading or saving.
     *
     * @return true if the input was accepted and is being stored
     */
    public boolean save(@Nullable String amountText, @Nullable String note) {
        Loaded current = loaded.getValue();
        Long when = date.getValue();
        if (busy || current == null || when == null) return false;

        Transaction entry = current.entry;
        boolean opening = entry != null && entry.getType() == TransactionType.CREATED;
        AmountValidator.Result amount = AmountValidator.validate(amountText,
                opening ? AmountValidator.Rule.NON_NEGATIVE : AmountValidator.Rule.POSITIVE);
        amountError.setValue(amount.getError());
        if (!amount.isValid()) return false;

        TransactionType type = opening ? TransactionType.CREATED
                : Boolean.TRUE.equals(withdraw.getValue()) ? TransactionType.WITHDRAW : TransactionType.DEPOSIT;
        busy = true;
        ioExecutor.execute(() -> report(entry == null
                ? makeTransaction.execute(savingID, amount.getValue(), type, when, note)
                : editTransaction.execute(transactionID, amount.getValue(), type, when, note)));
        return true;
    }

    public void delete() {
        if (busy || loaded.getValue() == null) return;
        busy = true;
        ioExecutor.execute(() -> report(deleteTransaction.execute(transactionID)));
    }

    private void report(boolean stored) {
        outcomes.postValue(new Event<>(stored ? Outcome.DONE : Outcome.FAILED));
    }
}
