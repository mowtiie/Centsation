package com.eipna.centsation.receiver;

import javax.inject.Inject;
import dagger.hilt.android.AndroidEntryPoint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.eipna.centsation.data.saving.Saving;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.util.AlarmSetter;
import com.eipna.centsation.util.NotificationHandler;

import java.util.ArrayList;

@AndroidEntryPoint
public class DeadlineReceiver extends HiltBroadcastReceiver {

    private static final String TAG = "DeadlineReceiver";

    @Inject
    SavingRepository savingRepository;

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            rescheduleDeadlines(context);
        } else {
            NotificationHandler.create(context, intent);
        }
    }

    private void rescheduleDeadlines(Context context) {
        try {
            ArrayList<Saving> savings = new ArrayList<>(savingRepository.getSavings(Saving.NOT_ARCHIVE));
            long now = System.currentTimeMillis();
            for (Saving saving : savings) {
                if (saving.getDeadline() != AlarmSetter.NO_ALARM
                        && saving.getDeadline() > now) {
                    AlarmSetter.set(context, saving);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while rescheduling deadlines", e);
        }
    }
}