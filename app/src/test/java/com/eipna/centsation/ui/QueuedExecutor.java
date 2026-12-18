package com.eipna.centsation.ui;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Executor;

/** Holds work until a test calls {@link #runAll()}, so the state in between can be observed. */
public class QueuedExecutor implements Executor {

    private final Queue<Runnable> queue = new ArrayDeque<>();

    @Override
    public void execute(Runnable command) {
        queue.add(command);
    }

    public int pending() {
        return queue.size();
    }

    public void runAll() {
        Runnable next;
        while ((next = queue.poll()) != null) next.run();
    }
}
