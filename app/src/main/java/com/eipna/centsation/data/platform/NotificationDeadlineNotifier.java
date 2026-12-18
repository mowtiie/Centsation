package com.eipna.centsation.data.platform;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.eipna.centsation.R;
import com.eipna.centsation.domain.repository.DeadlineNotifier;
import com.eipna.centsation.ui.activities.MainActivity;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class NotificationDeadlineNotifier implements DeadlineNotifier {

    private static final String CHANNEL_ID = "channel_deadline";

    private final Context context;

    @Inject
    public NotificationDeadlineNotifier(@ApplicationContext Context context) {
        this.context = context;
    }

    @Override
    public void createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        manager.createNotificationChannel(new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_deadline),
                NotificationManager.IMPORTANCE_HIGH));
    }

    @Override
    public void notifyDeadline(@NonNull String savingID, @NonNull String savingName) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        int requestCode = savingID.hashCode();
        Intent openApp = new Intent(context, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, requestCode, openApp, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_centsation)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentTitle(context.getString(R.string.notification_deadline_title, savingName))
                .setContentText(context.getString(R.string.notification_deadline_body, savingName))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        manager.notify(requestCode, builder.build());
    }
}
