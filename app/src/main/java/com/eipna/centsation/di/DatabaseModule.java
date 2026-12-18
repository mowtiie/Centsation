package com.eipna.centsation.di;

import android.content.Context;

import com.eipna.centsation.data.local.CentsationDatabase;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class DatabaseModule {

    @Provides
    @Singleton
    static CentsationDatabase provideDatabase(@ApplicationContext Context context) {
        return new CentsationDatabase(context);
    }
}
