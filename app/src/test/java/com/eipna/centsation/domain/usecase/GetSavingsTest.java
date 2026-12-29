package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class GetSavingsTest {

    private final FakeSavingRepository repo = new FakeSavingRepository();
    private final GetSavings getSavings = new GetSavings(repo);

    private void store(String id, String name, double current, boolean archived) {
        repo.create(new Saving(id, name, current, 100, "", archived, Saving.NO_DEADLINE));
    }

    @Test
    public void active_excludesArchivedAndAppliesTheSort() {
        store("1", "beta", 5, false);
        store("2", "Alpha", 9, false);
        store("3", "gone", 1, true);

        assertEquals("Alpha", getSavings.active(SortCriteria.NAME, true).get(0).getName());
        assertEquals(2, getSavings.active(SortCriteria.NAME, true).size());
        assertEquals("Alpha", getSavings.active(SortCriteria.VALUE, false).get(0).getName());
    }

    @Test
    public void archived_returnsOnlyArchived() {
        store("1", "beta", 5, false);
        store("3", "gone", 1, true);

        assertEquals(1, getSavings.archived(SortCriteria.NAME, true).size());
        assertEquals("gone", getSavings.archived(SortCriteria.NAME, true).get(0).getName());
    }
}
