package com.eipna.centsation.ui.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

import com.eipna.centsation.R;
import com.eipna.centsation.databinding.ActivitySettingsBinding;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.model.Theme;
import com.eipna.centsation.ui.common.Event;
import com.eipna.centsation.ui.common.ThemeApplier;
import com.eipna.centsation.ui.viewmodel.SettingsViewModel;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SettingsActivity extends CentsationActivity {

    private ActivitySettingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings_container, new SettingsFragment())
                    .commit();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    @AndroidEntryPoint
    public static class SettingsFragment extends PreferenceFragmentCompat {

        private static final String EXPORT_FILE_NAME = "exported_savings.json";
        private static final String JSON_MIME_TYPE = "application/json";

        private SettingsViewModel viewModel;
        private AlertDialog progressDialog;

        private ListPreference listContrast;
        private ListPreference listTheme;
        private ListPreference listCurrency;

        private SwitchPreferenceCompat switchDynamicColors;
        private SwitchPreferenceCompat switchScreenPrivacy;

        private Preference exportSavings;
        private Preference importSavings;

        private final ActivityResultLauncher<Intent> exportDataLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    Uri uri = uriFrom(result.getResultCode(), result.getData());
                    if (uri != null) viewModel.export(uri);
                });

        private final ActivityResultLauncher<Intent> importDataLauncher =
                registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                    Uri uri = uriFrom(result.getResultCode(), result.getData());
                    if (uri != null) viewModel.importBackup(uri);
                });

        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.preferences_settings, rootKey);
            findPreferences();

            viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

            exportSavings.setOnPreferenceClickListener(preference -> {
                viewModel.requestExport();
                return true;
            });

            importSavings.setOnPreferenceClickListener(preference -> {
                launchImportPicker();
                return true;
            });

            listCurrency.setEntries(Currency.getNames());
            listCurrency.setEntryValues(Currency.getCodes());

            listTheme.setOnPreferenceChangeListener((preference, newValue) -> {
                ThemeApplier.applyNightMode(Theme.fromValue((String) newValue));
                return true;
            });

            listContrast.setOnPreferenceChangeListener((preference, newValue) -> {
                requireActivity().recreate();
                return true;
            });

            switchDynamicColors.setVisible(DynamicColors.isDynamicColorAvailable());
            switchDynamicColors.setOnPreferenceChangeListener((preference, newValue) -> {
                requireActivity().recreate();
                return true;
            });

            switchScreenPrivacy.setOnPreferenceChangeListener((preference, newValue) -> {
                requireActivity().recreate();
                return true;
            });
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            viewModel.getRunning().observe(getViewLifecycleOwner(), this::onOperationChanged);
            viewModel.getOutcomes().observe(getViewLifecycleOwner(), this::onOutcome);
        }

        @Override
        public void onDestroyView() {
            super.onDestroyView();
            dismissProgressDialog();
        }

        private void findPreferences() {
            listCurrency = findPreference("currency");
            listTheme = findPreference("theme");
            listContrast = findPreference("contrast");

            switchDynamicColors = findPreference("dynamic_colors");
            switchScreenPrivacy = findPreference("screen_privacy");

            exportSavings = findPreference("export");
            importSavings = findPreference("import");
        }

        @Nullable
        private static Uri uriFrom(int resultCode, @Nullable Intent data) {
            if (resultCode != RESULT_OK || data == null) return null;
            return data.getData();
        }

        private void launchExportPicker() {
            Intent exportIntent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            exportIntent.addCategory(Intent.CATEGORY_OPENABLE);
            exportIntent.setType(JSON_MIME_TYPE);
            exportIntent.putExtra(Intent.EXTRA_TITLE, EXPORT_FILE_NAME);
            exportDataLauncher.launch(exportIntent);
        }

        private void launchImportPicker() {
            Intent importIntent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            importIntent.addCategory(Intent.CATEGORY_OPENABLE);
            importIntent.setType(JSON_MIME_TYPE);
            importDataLauncher.launch(importIntent);
        }

        private void onOperationChanged(@Nullable SettingsViewModel.Operation operation) {
            if (operation == null) {
                dismissProgressDialog();
            } else {
                showProgressDialog(operation == SettingsViewModel.Operation.EXPORTING
                        ? R.string.progress_exporting
                        : R.string.progress_importing);
            }
        }

        private void onOutcome(Event<SettingsViewModel.Outcome> event) {
            SettingsViewModel.Outcome outcome = event.getContentIfNotHandled();
            if (outcome == null) return;

            switch (outcome) {
                case PICK_EXPORT_FILE:
                    launchExportPicker();
                    break;
                case NOTHING_TO_EXPORT:
                    toast(R.string.toast_export_no_savings_found);
                    break;
                case EXPORT_SUCCEEDED:
                    toast(R.string.toast_export_successful);
                    break;
                case EXPORT_FAILED:
                    toast(R.string.toast_export_failed);
                    break;
                case IMPORT_SUCCEEDED:
                    toast(R.string.toast_import_successful);
                    break;
                case IMPORT_SUCCEEDED_WITH_SKIPPED_HISTORY:
                    toast(R.string.toast_import_skipped_history);
                    break;
                case IMPORT_UNSUPPORTED_VERSION:
                    toast(R.string.toast_import_unsupported_version);
                    break;
                case IMPORT_FAILED:
                    toast(R.string.toast_import_failed);
                    break;
            }
        }

        private void toast(@StringRes int message) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }

        private void showProgressDialog(@StringRes int messageRes) {
            dismissProgressDialog();

            View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_progress, null, false);
            ((TextView) view.findViewById(R.id.progress_message)).setText(messageRes);

            progressDialog = new MaterialAlertDialogBuilder(requireContext())
                    .setView(view)
                    .setCancelable(false)
                    .create();
            progressDialog.show();
        }

        private void dismissProgressDialog() {
            if (progressDialog != null) {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                progressDialog = null;
            }
        }
    }
}
