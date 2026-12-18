package com.eipna.centsation.ui.main;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.repository.SortSettings;

public class FakeSortSettings implements SortSettings {

    public SortCriteria criteria = SortCriteria.NAME;
    public boolean ascending = true;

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
}
