package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;

import java.util.ArrayList;
import java.util.List;

/** What a savings list holds and searches for, and so what it should show. */
public class SavingListState {

    @Nullable
    private volatile List<Saving> loaded;
    // Set on the main thread, read on the background one.
    private volatile String query = "";

    public void setLoaded(@NonNull List<Saving> savings) {
        loaded = savings;
    }

    @NonNull
    public String getQuery() {
        return query;
    }

    public void setQuery(@NonNull String query) {
        this.query = query;
    }

    /** The matching savings in order, or null if nothing has been loaded yet. */
    @Nullable
    public List<Saving> visible(@NonNull SortCriteria criteria, boolean ascending) {
        List<Saving> all = loaded;
        if (all == null) return null;
        String wanted = query;
        List<Saving> result = new ArrayList<>();
        for (Saving saving : all) {
            if (saving.matches(wanted)) result.add(saving);
        }
        result.sort(criteria.comparator(ascending));
        return result;
    }
}
