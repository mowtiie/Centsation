package com.eipna.centsation.data.platform;

import com.eipna.centsation.domain.time.TimeSource;

import javax.inject.Inject;

public class SystemTimeSource implements TimeSource {

    @Inject
    public SystemTimeSource() {
    }

    @Override
    public long now() {
        return System.currentTimeMillis();
    }
}
