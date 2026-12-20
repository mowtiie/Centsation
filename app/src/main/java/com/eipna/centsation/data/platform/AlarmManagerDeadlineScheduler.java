package com.eipna.centsation.data.platform;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.repository.DeadlineScheduler;
import com.eipna.centsation.receiver.DeadlineReceiver;
import dagger.hilt.android.qualifiers.ApplicationContext;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class AlarmManagerDeadlineScheduler implements DeadlineScheduler {

    // These keys and the request code match what earlier versions used, so alarms that were
    // already scheduled keep working and can still be cancelled after an update.
    public static final String EXTRA_SAVING_ID = "id";
    public static final String EXTRA_SAVING_NAME = "name";
    public static final String EXTRA_SAVING_DEADLINE = "deadline";

    private final Context context;

    @Inject
    public AlarmManagerDeadlineScheduler(@ApplicationContext Context context) {
        this.context = context;
    }

    @Override
    public void schedule(@NonNull Saving saving) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null || saving.getID() == null) return;

        Intent intent = new Intent(context, DeadlineReceiver.class);
        intent.putExtra(EXTRA_SAVING_ID, saving.getID());
        intent.putExtra(EXTRA_SAVING_NAME, saving.getName());
        intent.putExtra(EXTRA_SAVING_DEADLINE, saving.getDeadline());

        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, saving.getReminderTime(), pendingIntent(saving, intent));
    }

    @Override
    public void cancel(@NonNull Saving saving) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null || saving.getID() == null) return;

        alarmManager.cancel(pendingIntent(saving, new Intent(context, DeadlineReceiver.class)));
    }

    private PendingIntent pendingIntent(Saving saving, Intent intent) {
        return PendingIntent.getBroadcast(
                context,
                saving.getID().hashCode(),
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
