package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;
import com.eipna.centsation.domain.model.HistorySort;
import com.eipna.centsation.domain.model.SortCriteria;

/** The orders the savings lists and the history were last shown in. */
public interface SortSettings {

    @NonNull
    SortCriteria getSortCriteria();

    void setSortCriteria(@NonNull SortCriteria criteria);

    boolean isSortAscending();

    void setSortAscending(boolean ascending);

    @NonNull
    HistorySort getHistorySort();

    void setHistorySort(@NonNull HistorySort sort);

    /** False by default: the newest entry comes first. */
    boolean isHistoryAscending();

    void setHistoryAscending(boolean ascending);
}
