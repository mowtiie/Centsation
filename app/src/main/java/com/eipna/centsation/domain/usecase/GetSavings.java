package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.repository.SavingRepository;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

public class GetSavings {

    private final SavingRepository savings;

    @Inject
    public GetSavings(SavingRepository savings) {
        this.savings = savings;
    }

    @NonNull
    public List<Saving> active(@NonNull SortCriteria criteria, boolean ascending) {
        List<Saving> list = new ArrayList<>(savings.getSavings(false));
        list.sort(criteria.comparator(ascending));
        return list;
    }

    @NonNull
    public List<Saving> archived(@NonNull SortCriteria criteria, boolean ascending) {
        List<Saving> list = new ArrayList<>(savings.getSavings(true));
        list.sort(criteria.comparator(ascending));
        return list;
    }
}
