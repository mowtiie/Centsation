package com.eipna.centsation.ui.main;

import androidx.annotation.NonNull;
import com.eipna.centsation.domain.model.HistorySort;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.repository.SortSettings;

public class FakeSortSettings implements SortSettings {

    public SortCriteria criteria = SortCriteria.NAME;
    public boolean ascending = true;
    public HistorySort historySort = HistorySort.DATE;
    public boolean historyAscending = false;

    @NonNull
    @Override
    public SortCriteria getSortCriteria() {
        return criteria;
    }

    @Override
    public void setSortCriteria(@NonNull SortCriteria criteria) {
        this.criteria = criteria;
    }

    @Override
    public boolean isSortAscending() {
        return ascending;
    }

    @Override
    public void setSortAscending(boolean ascending) {
        this.ascending = ascending;
    }

    @NonNull
    @Override
    public HistorySort getHistorySort() {
        return historySort;
    }

    @Override
    public void setHistorySort(@NonNull HistorySort sort) {
        this.historySort = sort;
    }

    @Override
    public boolean isHistoryAscending() {
        return historyAscending;
    }

    @Override
    public void setHistoryAscending(boolean ascending) {
        this.historyAscending = ascending;
    }
}
