package com.eipna.centsation.ui.archive;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.eipna.centsation.di.IoExecutor;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.repository.SortSettings;
import com.eipna.centsation.domain.usecase.DeleteSaving;
import com.eipna.centsation.domain.usecase.GetSavings;
import com.eipna.centsation.domain.usecase.SetArchived;
import com.eipna.centsation.ui.common.SavingListModel;
import com.eipna.centsation.ui.common.SavingListState;
import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;
import java.util.List;
import java.util.concurrent.Executor;

@HiltViewModel
public class ArchiveViewModel extends ViewModel implements SavingListModel {

    private final GetSavings getSavings;
    private final SetArchived setArchived;
    private final DeleteSaving deleteSaving;
    private final SortSettings sortSettings;
    private final Executor ioExecutor;

    private final MutableLiveData<List<Saving>> savingsLiveData = new MutableLiveData<>();
    private final SavingListState state = new SavingListState();

    @Inject
    public ArchiveViewModel(GetSavings getSavings, SetArchived setArchived, DeleteSaving deleteSaving,
                            SortSettings sortSettings,
                            @IoExecutor Executor ioExecutor) {
        this.getSavings = getSavings;
        this.setArchived = setArchived;
        this.deleteSaving = deleteSaving;
        this.sortSettings = sortSettings;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<List<Saving>> getSavings() {
        return savingsLiveData;
    }

    // Read from the settings every time: the other savings list changes them too.
    @NonNull
    @Override
    public SortCriteria getSortCriteria() {
        return sortSettings.getSortCriteria();
    }

    @Override
    public boolean isSortAscending() {
        return sortSettings.isSortAscending();
    }

    @NonNull
    @Override
    public String getSearchQuery() {
        return state.getQuery();
    }

    public void loadSavings() {
        ioExecutor.execute(this::loadSavingsBlocking);
    }

    private void loadSavingsBlocking() {
        state.setLoaded(getSavings.archived(getSortCriteria(), isSortAscending()));
        publish();
    }

    @Override
    public void setSortCriteria(@NonNull SortCriteria criteria) {
        sortSettings.setSortCriteria(criteria);
        ioExecutor.execute(this::publish);
    }

    @Override
    public void setSortAscending(boolean ascending) {
        sortSettings.setSortAscending(ascending);
        ioExecutor.execute(this::publish);
    }

    @Override
    public void setSearchQuery(@NonNull String query) {
        state.setQuery(query);
        ioExecutor.execute(this::publish);
    }

    private void publish() {
        List<Saving> visible = state.visible(getSortCriteria(), isSortAscending());
        if (visible != null) savingsLiveData.postValue(visible);
    }

    public void deleteSaving(Saving saving) {
        ioExecutor.execute(() -> {
            deleteSaving.execute(saving);
            loadSavingsBlocking();
        });
    }

    public void unarchiveSaving(Saving saving) {
        ioExecutor.execute(() -> {
            setArchived.execute(saving.getID(), false);
            loadSavingsBlocking();
        });
    }
}
