package com.eipna.centsation;

import android.app.Application;
import android.content.pm.ApplicationInfo;
import android.os.StrictMode;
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
        enableStrictModeInDebugBuilds();
        deadlineNotifier.createChannel();
        CrashHandler.install(this);
        restoreReminders();
    }

    /** Logs (never crashes on) disk access on the main thread and leaked resources, in debug builds only. */
    private void enableStrictModeInDebugBuilds() {
        if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) == 0) return;
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build());
        StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build());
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
