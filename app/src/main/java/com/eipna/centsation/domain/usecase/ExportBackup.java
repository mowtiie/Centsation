package com.eipna.centsation.domain.usecase;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.repository.BackupRepository;
import com.eipna.centsation.domain.repository.SavingRepository;

import java.io.IOException;

import javax.inject.Inject;

public class ExportBackup {

    private final SavingRepository savings;
    private final BackupRepository backups;

    @Inject
    public ExportBackup(SavingRepository savings, BackupRepository backups) {
        this.savings = savings;
        this.backups = backups;
    }

    /** False when there is nothing to back up, so the app can say so instead of writing an empty file. */
    public boolean canExport() {
        return !savings.getAllSavings().isEmpty();
    }

    public void execute(@NonNull Uri destination) throws IOException {
        backups.export(destination);
    }
}
