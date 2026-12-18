package com.eipna.centsation.di;

import com.eipna.centsation.data.preferences.SharedPreferencesSettings;
import com.eipna.centsation.domain.repository.AppearanceSettings;
import com.eipna.centsation.domain.repository.DisplaySettings;
import com.eipna.centsation.domain.repository.SortSettings;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class SettingsModule {

    @Binds
    abstract AppearanceSettings bindAppearanceSettings(SharedPreferencesSettings impl);

    @Binds
    abstract DisplaySettings bindDisplaySettings(SharedPreferencesSettings impl);

    @Binds
    abstract SortSettings bindSortSettings(SharedPreferencesSettings impl);
}
