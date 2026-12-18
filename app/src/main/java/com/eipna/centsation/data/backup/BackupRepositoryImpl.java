package com.eipna.centsation.data.backup;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.BackupData;
import com.eipna.centsation.domain.model.BackupFormatException;
import com.eipna.centsation.domain.model.ImportResult;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.BackupRepository;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.repository.TransactionRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class BackupRepositoryImpl implements BackupRepository {

    /** A backup of thousands of savings is well under this; it stops a wrong file from filling memory. */
    static final int MAX_BACKUP_BYTES = 25 * 1024 * 1024;

    private final ContentResolver resolver;
    private final SavingRepository savings;
    private final TransactionRepository transactions;
    private final BackupJsonSerializer serializer;

    @Inject
    public BackupRepositoryImpl(@ApplicationContext Context context, SavingRepository savings,
                                TransactionRepository transactions, BackupJsonSerializer serializer) {
        this.resolver = context.getContentResolver();
        this.savings = savings;
        this.transactions = transactions;
        this.serializer = serializer;
    }

    @Override
    public void export(@NonNull Uri destination) throws IOException {
        BackupData data = new BackupData(savings.getAllSavings(), transactions.getAll(), 0);
        byte[] bytes = serializer.serialize(data).getBytes(StandardCharsets.UTF_8);

        try (OutputStream out = resolver.openOutputStream(destination, "wt")) {
            if (out == null) throw new IOException("Could not open " + destination);
            out.write(bytes);
        }
    }

    @NonNull
    @Override
    public ImportResult importFrom(@NonNull Uri source) throws IOException, BackupFormatException {
        BackupData data = serializer.parse(readText(source));
        List<Saving> inserted = new ArrayList<>(savings.importAll(data.getSavings(), data.getTransactions()));
        return new ImportResult(inserted, data.getSkippedTransactions());
    }

    private String readText(Uri source) throws IOException, BackupFormatException {
        try (InputStream in = resolver.openInputStream(source)) {
            if (in == null) throw new IOException("Could not open " + source);

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int read;
            while ((read = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
                if (buffer.size() > MAX_BACKUP_BYTES) throw new BackupFormatException("The file is too large to be a backup");
            }
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
