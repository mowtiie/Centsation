package com.eipna.centsation.ui.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.eipna.centsation.domain.model.BackupFormatException;
import com.eipna.centsation.domain.model.ImportResult;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.UnsupportedBackupVersionException;
import com.eipna.centsation.domain.usecase.ExportBackup;
import com.eipna.centsation.domain.usecase.FakeBackupRepository;
import com.eipna.centsation.domain.usecase.FakeDeadlineScheduler;
import com.eipna.centsation.domain.usecase.FakeSavingRepository;
import com.eipna.centsation.domain.usecase.FixedTimeSource;
import com.eipna.centsation.domain.usecase.ImportBackup;
import com.eipna.centsation.domain.usecase.RescheduleDeadlines;
import com.eipna.centsation.ui.TestExecutors;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.io.IOException;
import java.util.Collections;

public class SettingsViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutor = new InstantTaskExecutorRule();

    private final FakeSavingRepository savings = new FakeSavingRepository();
    private final FakeBackupRepository backups = new FakeBackupRepository();
    private SettingsViewModel viewModel;

    @Before
    public void setUp() {
        RescheduleDeadlines reschedule = new RescheduleDeadlines(savings, new FakeDeadlineScheduler(), new FixedTimeSource());
        viewModel = new SettingsViewModel(new ExportBackup(savings, backups), new ImportBackup(backups, reschedule), TestExecutors.DIRECT);
    }

    private SettingsViewModel.Outcome outcome() {
        return viewModel.getOutcomes().getValue().getContentIfNotHandled();
    }

    @Test
    public void requestExport_withNothingSaved_saysSo() {
        viewModel.requestExport();

        assertEquals(SettingsViewModel.Outcome.NOTHING_TO_EXPORT, outcome());
    }

    @Test
    public void requestExport_withSavings_asksForAFile() {
        savings.create(new Saving("a", "A", 0, 10, "", false, 0));

        viewModel.requestExport();

        assertEquals(SettingsViewModel.Outcome.PICK_EXPORT_FILE, outcome());
    }

    @Test
    public void export_success_reportsItAndClearsTheRunningState() {
        viewModel.export(null);

        assertEquals(SettingsViewModel.Outcome.EXPORT_SUCCEEDED, outcome());
        assertNull(viewModel.getRunning().getValue());
        assertEquals(1, backups.exportCalls);
    }

    @Test
    public void export_failure_isReported() {
        backups.exportFailure = new IOException("disk full");

        viewModel.export(null);

        assertEquals(SettingsViewModel.Outcome.EXPORT_FAILED, outcome());
        assertNull(viewModel.getRunning().getValue());
    }

    @Test
    public void import_success_isReported() {
        viewModel.importBackup(null);

        assertEquals(SettingsViewModel.Outcome.IMPORT_SUCCEEDED, outcome());
        assertNull(viewModel.getRunning().getValue());
    }

    @Test
    public void import_thatSkippedHistory_saysSo() {
        backups.nextImport = new ImportResult(Collections.emptyList(), 3);

        viewModel.importBackup(null);

        assertEquals(SettingsViewModel.Outcome.IMPORT_SUCCEEDED_WITH_SKIPPED_HISTORY, outcome());
    }

    @Test
    public void import_ofANewerBackup_hasItsOwnMessage() {
        backups.importFailure = new UnsupportedBackupVersionException(9);

        viewModel.importBackup(null);

        assertEquals(SettingsViewModel.Outcome.IMPORT_UNSUPPORTED_VERSION, outcome());
    }

    @Test
    public void import_ofAnUnreadableFile_failsAndClearsTheRunningState() {
        backups.importFailure = new BackupFormatException("bad");

        viewModel.importBackup(null);

        assertEquals(SettingsViewModel.Outcome.IMPORT_FAILED, outcome());
        assertNull(viewModel.getRunning().getValue());
    }
}
