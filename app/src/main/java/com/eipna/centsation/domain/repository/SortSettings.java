package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.SortCriteria;

/** The order the savings list was last shown in. */
public interface SortSettings {

    @NonNull
    SortCriteria getSortCriteria();

    void setSortCriteria(@NonNull SortCriteria criteria);

    boolean isSortAscending();

    void setSortAscending(boolean ascending);
}
