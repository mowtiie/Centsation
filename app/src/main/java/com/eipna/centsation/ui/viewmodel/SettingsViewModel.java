package com.eipna.centsation.ui.viewmodel;

import android.net.Uri;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eipna.centsation.domain.model.ImportResult;
import com.eipna.centsation.domain.model.UnsupportedBackupVersionException;
import com.eipna.centsation.domain.usecase.ExportBackup;
import com.eipna.centsation.domain.usecase.ImportBackup;
import com.eipna.centsation.ui.common.Event;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class SettingsViewModel extends ViewModel {

    private static final String TAG = "SettingsViewModel";

    public enum Operation {EXPORTING, IMPORTING}

    public enum Outcome {
        PICK_EXPORT_FILE,
        NOTHING_TO_EXPORT,
        EXPORT_SUCCEEDED,
        EXPORT_FAILED,
        IMPORT_SUCCEEDED,
        IMPORT_SUCCEEDED_WITH_SKIPPED_HISTORY,
        IMPORT_FAILED,
        IMPORT_UNSUPPORTED_VERSION
    }

    private final ExportBackup exportBackup;
    private final ImportBackup importBackup;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<Operation> running = new MutableLiveData<>(null);
    private final MutableLiveData<Event<Outcome>> outcomes = new MutableLiveData<>();

    @Inject
    public SettingsViewModel(ExportBackup exportBackup, ImportBackup importBackup) {
        this.exportBackup = exportBackup;
        this.importBackup = importBackup;
    }

    /** The backup in progress, or null. The screen shows a progress dialog while this is set. */
    public LiveData<Operation> getRunning() {
        return running;
    }

    public LiveData<Event<Outcome>> getOutcomes() {
        return outcomes;
    }

    /** Checks there is something to export, then asks the screen to let the user pick a file. */
    public void requestExport() {
        if (running.getValue() != null) return;
        executor.execute(() -> {
            Outcome outcome;
            try {
                outcome = exportBackup.canExport() ? Outcome.PICK_EXPORT_FILE : Outcome.NOTHING_TO_EXPORT;
            } catch (Exception e) {
                Log.e(TAG, "Could not check for savings to export", e);
                outcome = Outcome.EXPORT_FAILED;
            }
            outcomes.postValue(new Event<>(outcome));
        });
    }

    public void export(Uri destination) {
        if (running.getValue() != null) return;
        running.setValue(Operation.EXPORTING);
        executor.execute(() -> {
            Outcome outcome;
            try {
                exportBackup.execute(destination);
                outcome = Outcome.EXPORT_SUCCEEDED;
            } catch (Exception e) {
                Log.e(TAG, "Export failed", e);
                outcome = Outcome.EXPORT_FAILED;
            }
            finish(outcome);
        });
    }

    public void importBackup(Uri source) {
        if (running.getValue() != null) return;
        running.setValue(Operation.IMPORTING);
        executor.execute(() -> {
            Outcome outcome;
            try {
                ImportResult result = importBackup.execute(source);
                outcome = result.getSkippedTransactions() > 0
                        ? Outcome.IMPORT_SUCCEEDED_WITH_SKIPPED_HISTORY
                        : Outcome.IMPORT_SUCCEEDED;
            } catch (UnsupportedBackupVersionException e) {
                Log.e(TAG, "Import failed: backup version " + e.getVersion(), e);
                outcome = Outcome.IMPORT_UNSUPPORTED_VERSION;
            } catch (Exception e) {
                Log.e(TAG, "Import failed", e);
                outcome = Outcome.IMPORT_FAILED;
            }
            finish(outcome);
        });
    }

    private void finish(Outcome outcome) {
        outcomes.postValue(new Event<>(outcome));
        running.postValue(null);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
