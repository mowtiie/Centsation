package com.eipna.centsation.domain.usecase;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.BackupFormatException;
import com.eipna.centsation.domain.model.ImportResult;
import com.eipna.centsation.domain.repository.BackupRepository;

import java.io.IOException;

import javax.inject.Inject;

public class ImportBackup {

    private final BackupRepository backups;
    private final RescheduleDeadlines rescheduleDeadlines;

    @Inject
    public ImportBackup(BackupRepository backups, RescheduleDeadlines rescheduleDeadlines) {
        this.backups = backups;
        this.rescheduleDeadlines = rescheduleDeadlines;
    }

    /** Imports the file and sets reminders for the new savings whose deadline is still ahead. */
    @NonNull
    public ImportResult execute(@NonNull Uri source) throws IOException, BackupFormatException {
        ImportResult result = backups.importFrom(source);
        try {
            rescheduleDeadlines.scheduleUpcoming(result.getInsertedSavings());
        } catch (RuntimeException e) {
            // The data is already stored; a reminder that cannot be set must not turn this into a failed import.
        }
        return result;
    }
}
