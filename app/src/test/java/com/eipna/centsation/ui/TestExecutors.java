package com.eipna.centsation.ui;

import java.util.concurrent.Executor;

public final class TestExecutors {

    private TestExecutors() {
    }

    /** Runs work on the calling thread, so ViewModel tests can assert right after each call. */
    public static final Executor DIRECT = Runnable::run;
}
