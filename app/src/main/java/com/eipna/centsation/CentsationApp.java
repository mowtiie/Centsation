package com.eipna.centsation;

import dagger.hilt.android.HiltAndroidApp;
import android.app.Application;

import com.eipna.centsation.util.CrashHandler;

@HiltAndroidApp
public class CentsationApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        CrashHandler.install(this);
    }
}
