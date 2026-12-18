package com.eipna.centsation.domain.usecase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.eipna.centsation.domain.model.Saving;

import org.junit.Test;

public class ExportBackupTest {

    private final FakeSavingRepository savings = new FakeSavingRepository();
    private final FakeBackupRepository backups = new FakeBackupRepository();
    private final ExportBackup exportBackup = new ExportBackup(savings, backups);

    @Test
    public void canExport_isFalseWhenThereAreNoSavings() {
        assertFalse(exportBackup.canExport());
    }

    @Test
    public void canExport_countsArchivedSavingsToo() {
        savings.create(new Saving("a", "Old", 0, 10, "", true, Saving.NO_DEADLINE));

        assertTrue(exportBackup.canExport());
    }

    @Test
    public void execute_writesTheBackup() throws Exception {
        exportBackup.execute(null);

        assertEquals(1, backups.exportCalls);
    }
}
