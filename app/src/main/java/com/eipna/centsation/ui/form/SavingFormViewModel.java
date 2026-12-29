package com.eipna.centsation.ui.form;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.usecase.CreateSaving;
import com.eipna.centsation.domain.usecase.GetSaving;
import com.eipna.centsation.domain.usecase.UpdateSaving;
import com.eipna.centsation.ui.common.Event;
import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;
import java.util.concurrent.Executor;

/** Drives the screen that creates a saving, or edits one when started with its ID. */
@HiltViewModel
public class SavingFormViewModel extends ViewModel {

    public enum Outcome {SAVED, SAVE_FAILED, NOT_FOUND}

    /** What is wrong with the form; a null error means that field is fine. */
    public static final class Validation {
        public final boolean nameRequired;
        @Nullable
        public final AmountValidator.Error currentSavingError;
        @Nullable
        public final AmountValidator.Error goalError;

        Validation(boolean nameRequired, @Nullable AmountValidator.Error currentSavingError, @Nullable AmountValidator.Error goalError) {
            this.nameRequired = nameRequired;
            this.currentSavingError = currentSavingError;
            this.goalError = goalError;
        }

        public boolean isValid() {
            return !nameRequired && currentSavingError == null && goalError == null;
        }
    }

    private final GetSaving getSaving;
    private final CreateSaving createSaving;
    private final UpdateSaving updateSaving;
    private final Executor ioExecutor;

    private final MutableLiveData<Long> deadline = new MutableLiveData<>(Saving.NO_DEADLINE);
    private final MutableLiveData<String> currency = new MutableLiveData<>(null);
    private final MutableLiveData<Event<Saving>> loaded = new MutableLiveData<>();
    private final MutableLiveData<Validation> validation = new MutableLiveData<>();
    private final MutableLiveData<Event<Outcome>> outcomes = new MutableLiveData<>();

    private boolean started;
    // Written on the IO thread and read on the main thread, so they must be volatile.
    private volatile boolean saving;
    private volatile boolean loading;
    private volatile boolean deadlineChosen;
    private volatile boolean currencyChosen;
    @Nullable
    private String savingID;

    @Inject
    public SavingFormViewModel(GetSaving getSaving, CreateSaving createSaving, UpdateSaving updateSaving,
                               @IoExecutor Executor ioExecutor) {
        this.getSaving = getSaving;
        this.createSaving = createSaving;
        this.updateSaving = updateSaving;
        this.ioExecutor = ioExecutor;
    }

    /** Call once from onCreate; later calls (after rotation) do nothing. Null means "create". */
    public void start(@Nullable String savingID) {
        if (started) return;
        started = true;
        this.savingID = savingID;
        if (savingID == null) return;

        loading = true;
        ioExecutor.execute(() -> {
            Saving stored = getSaving.execute(savingID);
            if (stored == null) {
                loading = false;
                outcomes.postValue(new Event<>(Outcome.NOT_FOUND));
                return;
            }
            // A deadline the user already picked while the saving was loading wins over the stored one.
            if (!deadlineChosen) deadline.postValue(stored.getDeadline());
            if (!currencyChosen) currency.postValue(stored.getCurrencyCode());
            loaded.postValue(new Event<>(stored));
            loading = false;
        });
    }

    public boolean isEditing() {
        return savingID != null;
    }

    /** The chosen deadline, or {@link Saving#NO_DEADLINE}. */
    public LiveData<Long> getDeadline() {
        return deadline;
    }

    public void setDeadline(long millis) {
        deadlineChosen = true;
        deadline.setValue(millis);
    }

    /** The chosen currency code, or null to follow the app setting. */
    public LiveData<String> getCurrency() {
        return currency;
    }

    public void setCurrency(@Nullable String currencyCode) {
        currencyChosen = true;
        currency.setValue(currencyCode);
    }

    /** The saving to fill the fields with, delivered once when editing. */
    public LiveData<Event<Saving>> getLoaded() {
        return loaded;
    }

    public LiveData<Validation> getValidation() {
        return validation;
    }

    public LiveData<Event<Outcome>> getOutcomes() {
        return outcomes;
    }

    /**
     * Checks the fields and stores the saving. The opening balance is only read when creating.
     */
    public void save(String name, @Nullable String currentSavingText, String goalText, @Nullable String notes) {
        // While an edited saving is still loading, the empty fields would only show false "required" errors.
        if (saving || loading) return;

        String trimmedName = name == null ? "" : name.trim();
        boolean editing = isEditing();
        AmountValidator.Result current = editing ? null : AmountValidator.validate(currentSavingText, AmountValidator.Rule.NON_NEGATIVE);
        // A blank goal means "just track the balance"; anything typed still has to be a positive amount.
        AmountValidator.Result goal = goalText == null || goalText.trim().isEmpty()
                ? null
                : AmountValidator.validate(goalText, AmountValidator.Rule.POSITIVE);

        Validation result = new Validation(
                trimmedName.isEmpty(),
                current == null ? null : current.getError(),
                goal == null ? null : goal.getError());
        validation.setValue(result);
        if (!result.isValid()) return;

        saving = true;
        double goalAmount = goal == null ? Saving.NO_GOAL : goal.getValue();
        Long picked = deadline.getValue();
        long deadlineMillis = picked == null ? Saving.NO_DEADLINE : picked;
        String currencyCode = currency.getValue();
        ioExecutor.execute(() -> {
            boolean stored = editing
                    ? updateSaving.execute(savingID, trimmedName, goalAmount, notes, deadlineMillis, currencyCode)
                    : createSaving.execute(trimmedName, current.getValue(), goalAmount, notes, deadlineMillis, currencyCode);
            if (!stored) saving = false;
            outcomes.postValue(new Event<>(stored ? Outcome.SAVED : Outcome.SAVE_FAILED));
        });
    }
}
