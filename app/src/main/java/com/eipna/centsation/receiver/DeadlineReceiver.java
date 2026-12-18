package com.eipna.centsation.receiver;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.eipna.centsation.data.platform.AlarmManagerDeadlineScheduler;
import com.eipna.centsation.domain.repository.DeadlineNotifier;
import com.eipna.centsation.domain.usecase.RescheduleDeadlines;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class DeadlineReceiver extends HiltBroadcastReceiver {

    private static final String TAG = "DeadlineReceiver";

    @Inject
    RescheduleDeadlines rescheduleDeadlines;

    @Inject
    DeadlineNotifier deadlineNotifier;

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            try {
                rescheduleDeadlines.execute();
            } catch (Exception e) {
                Log.e(TAG, "Error while rescheduling deadlines", e);
            }
            return;
        }

        String savingID = intent.getStringExtra(AlarmManagerDeadlineScheduler.EXTRA_SAVING_ID);
        String savingName = intent.getStringExtra(AlarmManagerDeadlineScheduler.EXTRA_SAVING_NAME);
        if (savingID == null) return;
        deadlineNotifier.notifyDeadline(savingID, savingName == null ? "" : savingName);
    }
}
