package com.eipna.centsation.ui.common;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.eipna.centsation.R;
import com.eipna.centsation.data.platform.CrashReportStore;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** The dialog offered on the first launch after a crash: email the report, save it, or dismiss it. */
public final class CrashDialog {

    private CrashDialog() {
    }

    public static void showIfPending(@NonNull Activity activity, @NonNull CrashReportStore store,
                                     @NonNull ActivityResultLauncher<Intent> saveLauncher) {
        if (!store.hasReport()) return;

        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_crash, null, false);
        MaterialButton actionEmail = content.findViewById(R.id.crash_action_email);
        MaterialButton actionSave = content.findViewById(R.id.crash_action_save);
        MaterialButton actionDismiss = content.findViewById(R.id.crash_action_dismiss);

        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.dialog_title_crash)
                .setMessage(R.string.dialog_message_crash)
                .setIcon(R.drawable.ic_crash_error)
                .setCancelable(false)
                .setView(content)
                .create();

        dialog.setOnShowListener(shown -> {
            actionEmail.setOnClickListener(view -> {
                String report = store.readReport();
                if (report == null) return;
                if (sendEmail(activity, report)) store.deleteReport();
                dialog.dismiss();
            });

            actionSave.setOnClickListener(view -> {
                launchSavePicker(saveLauncher);
                dialog.dismiss();
            });

            actionDismiss.setOnClickListener(view -> {
                store.deleteReport();
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    /** Call from the save launcher's result callback with the file the user picked. */
    public static void onSavePicked(@NonNull Activity activity, @NonNull CrashReportStore store, @NonNull Uri destination) {
        if (store.copyReportTo(destination)) {
            Toast.makeText(activity, R.string.crash_save_toast_success, Toast.LENGTH_SHORT).show();
            store.deleteReport();
        } else {
            Toast.makeText(activity, R.string.crash_save_toast_failure, Toast.LENGTH_SHORT).show();
        }
    }

    private static boolean sendEmail(Activity activity, String report) {
        Intent email = new Intent(Intent.ACTION_SENDTO);
        email.setData(Uri.parse("mailto:"));
        email.putExtra(Intent.EXTRA_EMAIL, new String[]{activity.getString(R.string.developer_email)});
        email.putExtra(Intent.EXTRA_SUBJECT, activity.getString(R.string.crash_email_subject));
        email.putExtra(Intent.EXTRA_TEXT, report);

        try {
            activity.startActivity(Intent.createChooser(email, activity.getString(R.string.crash_email_chooser_title)));
            return true;
        } catch (ActivityNotFoundException e) {
            Toast.makeText(activity, R.string.crash_no_email_app_toast, Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private static void launchSavePicker(ActivityResultLauncher<Intent> launcher) {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TITLE, "centsation_crash_"
                + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".txt");
        launcher.launch(intent);
    }
}
