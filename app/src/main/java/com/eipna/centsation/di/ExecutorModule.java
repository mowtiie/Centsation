package com.eipna.centsation.di;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class ExecutorModule {

    /**
     * One thread for everything: SQLite allows one writer at a time anyway, and it keeps
     * operations in the order the user triggered them. ViewModels must not shut it down.
     */
    @Provides
    @Singleton
    @IoExecutor
    static Executor provideIoExecutor() {
        return Executors.newSingleThreadExecutor(runnable -> new Thread(runnable, "centsation-io"));
    }
}
