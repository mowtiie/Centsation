package com.eipna.centsation.ui.common;

import android.content.Context;

import androidx.annotation.NonNull;

import com.eipna.centsation.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class SavingDialogs {

    private SavingDialogs() {
    }

    public static void confirmDelete(@NonNull Context context, @NonNull Runnable onConfirm) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialog_title_delete_saving)
                .setIcon(R.drawable.ic_delete_forever)
                .setMessage(R.string.dialog_message_delete_saving)
                .setNegativeButton(R.string.dialog_button_cancel, null)
                .setPositiveButton(R.string.dialog_button_delete, (dialog, which) -> onConfirm.run())
                .show();
    }
}
