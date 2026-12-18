package com.eipna.centsation.domain.time;

/** The current time, injectable so deadline rules can be tested. */
public interface TimeSource {
    long now();
}
