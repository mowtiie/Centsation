package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.time.TimeSource;

class FixedTimeSource implements TimeSource {

    static final long NOW = 1_000_000L;

    @Override
    public long now() {
        return NOW;
    }
}
