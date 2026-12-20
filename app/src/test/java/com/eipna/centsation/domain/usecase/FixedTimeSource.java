package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.time.TimeSource;

public class FixedTimeSource implements TimeSource {

    public static final long NOW = 1_000_000L;

    /** Deadlines in tests are whole days away from NOW so the reminder hour (09:00 local) never decides the result. */
    public static final long DAY = 24L * 60 * 60 * 1000;

    @Override
    public long now() {
        return NOW;
    }
}
