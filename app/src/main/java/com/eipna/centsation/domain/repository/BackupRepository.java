package com.eipna.centsation.domain.repository;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.BackupFormatException;
import com.eipna.centsation.domain.model.ImportResult;

import java.io.IOException;

/** Reads and writes backup files chosen by the user. Blocking; call from a background thread. */
public interface BackupRepository {

    /** Writes every saving and transaction to the file at the location. */
    void export(@NonNull Uri destination) throws IOException;

    /**
     * Adds the savings in the file that are not stored yet, all or nothing. Importing the same file
     * twice changes nothing the second time.
     *
     * @throws BackupFormatException if the file is not a readable backup; nothing is imported
     */
    @NonNull
    ImportResult importFrom(@NonNull Uri source) throws IOException, BackupFormatException;
}
