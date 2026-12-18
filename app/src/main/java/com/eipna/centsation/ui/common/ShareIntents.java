package com.eipna.centsation.ui.common;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;

public final class ShareIntents {

    private ShareIntents() {
    }

    public static void shareText(@NonNull Context context, @NonNull String text) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(send, null));
    }
}
