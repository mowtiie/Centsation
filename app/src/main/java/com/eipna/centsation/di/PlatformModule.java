package com.eipna.centsation.di;

import com.eipna.centsation.data.platform.AlarmManagerDeadlineScheduler;
import com.eipna.centsation.data.platform.NotificationDeadlineNotifier;
import com.eipna.centsation.data.platform.SystemTimeSource;
import com.eipna.centsation.domain.repository.DeadlineNotifier;
import com.eipna.centsation.domain.repository.DeadlineScheduler;
import com.eipna.centsation.domain.time.TimeSource;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class PlatformModule {

    @Binds
    abstract DeadlineScheduler bindDeadlineScheduler(AlarmManagerDeadlineScheduler impl);

    @Binds
    abstract DeadlineNotifier bindDeadlineNotifier(NotificationDeadlineNotifier impl);

    @Binds
    abstract TimeSource bindTimeSource(SystemTimeSource impl);
}
