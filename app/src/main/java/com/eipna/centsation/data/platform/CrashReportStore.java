package com.eipna.centsation.data.platform;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

import javax.inject.Inject;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Keeps the last crash report in the app's private files. Plain Java so the crash handler can use
 * it before dependency injection is available: {@code new CrashReportStore(context)}.
 */
public class CrashReportStore {

    private static final String REPORT_FILENAME = "last_crash.txt";

    private final Context context;

    @Inject
    public CrashReportStore(@ApplicationContext Context context) {
        this.context = context.getApplicationContext();
    }

    public File getReportFile() {
        return new File(context.getFilesDir(), REPORT_FILENAME);
    }

    public boolean hasReport() {
        return getReportFile().exists();
    }

    public void writeReport(@NonNull String report) throws IOException {
        File file = getReportFile();
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write(report);
        }
    }

    @Nullable
    public String readReport() {
        File file = getReportFile();
        if (!file.exists()) return null;

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        } catch (IOException e) {
            return null;
        }
    }

    public void deleteReport() {
        File file = getReportFile();
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    /** Copies the stored report to a file the user chose. */
    public boolean copyReportTo(@NonNull Uri destination) {
        String report = readReport();
        if (report == null) return false;

        try (OutputStream out = context.getContentResolver().openOutputStream(destination)) {
            if (out == null) return false;
            out.write(report.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
