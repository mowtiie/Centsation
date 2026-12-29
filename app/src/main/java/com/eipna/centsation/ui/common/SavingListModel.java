package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.SortCriteria;

/** The sorting and searching a savings list screen offers through {@link SavingListMenu}. */
public interface SavingListModel {

    @NonNull
    SortCriteria getSortCriteria();

    void setSortCriteria(@NonNull SortCriteria criteria);

    boolean isSortAscending();

    void setSortAscending(boolean ascending);

    @NonNull
    String getSearchQuery();

    void setSearchQuery(@NonNull String query);
}
