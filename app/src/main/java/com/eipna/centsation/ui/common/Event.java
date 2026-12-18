package com.eipna.centsation.ui.common;

import androidx.annotation.Nullable;

/**
 * Wraps a one-time UI message sent through LiveData so it is not shown again when the screen is
 * recreated or the observer is re-attached.
 */
public class Event<T> {

    private final T content;
    private boolean handled;

    public Event(T content) {
        this.content = content;
    }

    /** Returns the content the first time it is asked for, and null afterwards. */
    @Nullable
    public T getContentIfNotHandled() {
        if (handled) return null;
        handled = true;
        return content;
    }
}
