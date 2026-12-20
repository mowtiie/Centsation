package com.eipna.centsation;

import android.app.Application;
import android.util.Log;

import com.eipna.centsation.data.platform.CrashHandler;
import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.repository.DeadlineNotifier;
import com.eipna.centsation.domain.usecase.RescheduleDeadlines;

import dagger.hilt.android.HiltAndroidApp;

import java.util.concurrent.Executor;

import javax.inject.Inject;

@HiltAndroidApp
public class CentsationApp extends Application {

    @Inject
    DeadlineNotifier deadlineNotifier;

    @Inject
    RescheduleDeadlines rescheduleDeadlines;

    @Inject
    @IoExecutor
    Executor ioExecutor;

    @Override
    public void onCreate() {
        super.onCreate();
        deadlineNotifier.createChannel();
        CrashHandler.install(this);
        restoreReminders();
    }

    /**
     * Android removes a stopped app's alarms (force-stop, some battery savers) and only tells us
     * about reboots, so set them again whenever the app starts. Scheduling replaces an existing alarm.
     */
    private void restoreReminders() {
        ioExecutor.execute(() -> {
            try {
                rescheduleDeadlines.execute();
            } catch (Exception e) {
                Log.e("CentsationApp", "Could not restore deadline reminders", e);
            }
        });
    }
}
