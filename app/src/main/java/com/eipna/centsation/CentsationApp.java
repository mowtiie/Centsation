package com.eipna.centsation;

import android.app.Application;
import com.eipna.centsation.data.platform.CrashHandler;
import com.eipna.centsation.domain.repository.DeadlineNotifier;
import dagger.hilt.android.HiltAndroidApp;

import javax.inject.Inject;

@HiltAndroidApp
public class CentsationApp extends Application {

    @Inject
    DeadlineNotifier deadlineNotifier;

    @Override
    public void onCreate() {
        super.onCreate();
        deadlineNotifier.createChannel();
        CrashHandler.install(this);
    }
}
