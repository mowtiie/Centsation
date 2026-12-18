package com.eipna.centsation.domain.usecase;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.BackupFormatException;
import com.eipna.centsation.domain.model.ImportResult;
import com.eipna.centsation.domain.repository.BackupRepository;

import java.io.IOException;
import java.util.Collections;

public class FakeBackupRepository implements BackupRepository {

    public int exportCalls;
    public ImportResult nextImport = new ImportResult(Collections.emptyList(), 0);
    public BackupFormatException importFailure;
    public IOException exportFailure;

    @Override
    public void export(@NonNull Uri destination) throws IOException {
        if (exportFailure != null) throw exportFailure;
        exportCalls++;
    }

    @NonNull
    @Override
    public ImportResult importFrom(@NonNull Uri source) throws IOException, BackupFormatException {
        if (importFailure != null) throw importFailure;
        return nextImport;
    }
}
