package com.eipna.centsation.ui.common;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.eipna.centsation.R;
import com.google.android.material.snackbar.Snackbar;

/**
 * Makes sure the app may post notifications before something that depends on them runs
 * (choosing a deadline). Create it while the activity is being created, before it starts.
 */
public class NotificationPermissionHelper {

    private final ComponentActivity activity;
    private final Runnable onGranted;
    private final ActivityResultLauncher<String> permissionLauncher;

    public NotificationPermissionHelper(@NonNull ComponentActivity activity, @NonNull Runnable onGranted) {
        this.activity = activity;
        this.onGranted = onGranted;
        this.permissionLauncher = activity.registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) {
                onGranted.run();
            } else {
                Toast.makeText(activity, R.string.toast_notification_permission_denied, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Runs the action now if notifications are allowed, otherwise asks first. */
    public void runWithPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            onGranted.run();
        } else if (ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)) {
            Snackbar.make(activity.findViewById(android.R.id.content), R.string.snack_bar_permission_notifications, Snackbar.LENGTH_SHORT)
                    .setAction(R.string.dialog_button_grant, v -> {
                        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                        intent.putExtra(Settings.EXTRA_APP_PACKAGE, activity.getPackageName());
                        activity.startActivity(intent);
                    }).show();
        } else {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
