package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.BackupFormatException;
import com.eipna.centsation.domain.model.ImportResult;
import com.eipna.centsation.domain.model.Saving;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ImportBackupTest {

    private final FakeBackupRepository backups = new FakeBackupRepository();
    private final FakeDeadlineScheduler scheduler = new FakeDeadlineScheduler();
    private final RescheduleDeadlines reschedule = new RescheduleDeadlines(new FakeSavingRepository(), scheduler, new FixedTimeSource());
    private final ImportBackup importBackup = new ImportBackup(backups, reschedule);

    private static Saving saving(String id, boolean archived, long deadline) {
        return new Saving(id, id, 0, 10, "", archived, deadline);
    }

    @Test
    public void schedulesOnlyImportedActiveSavingsWithFutureDeadlines() throws Exception {
        backups.nextImport = new ImportResult(Arrays.asList(
                saving("future", false, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 5),
                saving("past", false, FixedTimeSource.NOW - 2 * FixedTimeSource.DAY - 5),
                saving("archived", true, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 5),
                saving("none", false, Saving.NO_DEADLINE)), 2);

        ImportResult result = importBackup.execute(null);

        assertEquals(Arrays.asList("future"), scheduler.scheduled);
        assertEquals(2, result.getSkippedTransactions());
        assertEquals(4, result.getInsertedSavings().size());
    }

    @Test
    public void aReminderThatCannotBeSet_doesNotFailTheImport() throws Exception {
        backups.nextImport = new ImportResult(Arrays.asList(saving("future", false, FixedTimeSource.NOW + 2 * FixedTimeSource.DAY + 5)), 0);
        scheduler.failOnSchedule = true;

        ImportResult result = importBackup.execute(null);

        assertEquals(1, result.getInsertedSavings().size());
    }

    @Test
    public void importingNothingNew_schedulesNothing() throws Exception {
        importBackup.execute(null);

        assertTrue(scheduler.scheduled.isEmpty());
    }

    @Test
    public void unreadableFile_propagatesAndSchedulesNothing() {
        backups.importFailure = new BackupFormatException("bad");

        try {
            importBackup.execute(null);
            fail("expected BackupFormatException");
        } catch (BackupFormatException e) {
            assertEquals("bad", e.getMessage());
        } catch (Exception e) {
            fail("wrong exception: " + e);
        }
        assertTrue(scheduler.scheduled.isEmpty());
    }
}
