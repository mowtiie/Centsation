package com.eipna.centsation.ui.main;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.MenuCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.eipna.centsation.R;
import com.eipna.centsation.data.platform.CrashReportStore;
import com.eipna.centsation.databinding.ActivityMainBinding;
import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.ui.about.AboutActivity;
import com.eipna.centsation.ui.archive.ArchiveActivity;
import com.eipna.centsation.ui.common.CentsationActivity;
import com.eipna.centsation.ui.common.CrashDialog;
import com.eipna.centsation.ui.common.Event;
import com.eipna.centsation.ui.common.SavingDialogs;
import com.eipna.centsation.ui.common.ShareIntents;
import com.eipna.centsation.ui.common.ValidationMessages;
import com.eipna.centsation.ui.form.SavingFormActivity;
import com.eipna.centsation.ui.history.HistoryActivity;
import com.eipna.centsation.ui.saving.SavingAdapter;
import com.eipna.centsation.ui.saving.SavingOperation;
import com.eipna.centsation.ui.settings.SettingsActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.Objects;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends CentsationActivity implements SavingAdapter.Listener {

    @Inject
    CrashReportStore crashReportStore;

    private ActivityMainBinding binding;
    private MainViewModel viewModel;
    private SavingAdapter savingAdapter;

    private final ActivityResultLauncher<Intent> saveCrashLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                Uri uri = result.getResultCode() == RESULT_OK && data != null ? data.getData() : null;
                if (uri != null) CrashDialog.onSavePicked(this, crashReportStore, uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setUpScreen(binding.getRoot(), binding.toolbar, false);

        Drawable appBarDrawable = MaterialShapeDrawable.createWithElevationOverlay(this);
        binding.appBar.setStatusBarForeground(appBarDrawable);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        savingAdapter = new SavingAdapter(this, moneyFormatter, dateFormatter);
        binding.savingList.setLayoutManager(new LinearLayoutManager(this));
        binding.savingList.setAdapter(savingAdapter);

        viewModel.getSavings().observe(this, this::onSavingsChanged);
        viewModel.getMessages().observe(this, this::onMessage);

        binding.createSaving.setOnClickListener(v -> startActivity(SavingFormActivity.newIntent(this, null)));

        if (savedInstanceState == null) {
            CrashDialog.showIfPending(this, crashReportStore, saveCrashLauncher);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadSavings();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    private void onSavingsChanged(List<Saving> updated) {
        savingAdapter.submitList(updated);

        boolean empty = updated.isEmpty();
        binding.emptyIndicator.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.savingList.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void onMessage(Event<MainViewModel.Message> event) {
        MainViewModel.Message message = event.getContentIfNotHandled();
        if (message == MainViewModel.Message.TRANSACTION_FAILED) {
            Toast.makeText(this, R.string.toast_transaction_failed, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        MenuCompat.setGroupDividerEnabled(menu, true);
        loadSortingMenu(menu);
        return true;
    }

    private void loadSortingMenu(Menu menu) {
        menu.findItem(menuIdFor(viewModel.getSortCriteria())).setChecked(true);
        menu.findItem(viewModel.isSortAscending() ? R.id.sort_ascending : R.id.sort_descending).setChecked(true);
    }

    private static int menuIdFor(SortCriteria criteria) {
        switch (criteria) {
            case VALUE:
                return R.id.sort_value;
            case GOAL:
                return R.id.sort_goal;
            case DEADLINE:
                return R.id.sort_deadline;
            case NAME:
            default:
                return R.id.sort_name;
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.archive) {
            startActivity(new Intent(this, ArchiveActivity.class));
            return true;
        }
        if (id == R.id.settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (id == R.id.about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }

        if (id == R.id.sort_name) return applySortCriteria(item, SortCriteria.NAME);
        if (id == R.id.sort_value) return applySortCriteria(item, SortCriteria.VALUE);
        if (id == R.id.sort_goal) return applySortCriteria(item, SortCriteria.GOAL);
        if (id == R.id.sort_deadline) return applySortCriteria(item, SortCriteria.DEADLINE);

        if (id == R.id.sort_ascending) return applySortOrder(item, true);
        if (id == R.id.sort_descending) return applySortOrder(item, false);

        return super.onOptionsItemSelected(item);
    }

    private boolean applySortCriteria(MenuItem item, SortCriteria criteria) {
        item.setChecked(true);
        viewModel.setSortCriteria(criteria);
        return true;
    }

    private boolean applySortOrder(MenuItem item, boolean ascending) {
        item.setChecked(true);
        viewModel.setSortAscending(ascending);
        return true;
    }

    @Override
    public void onClick(int position) {
        startActivity(SavingFormActivity.newIntent(this, savingAdapter.getSavingAt(position).getID()));
    }

    @Override
    public void onOperationClick(SavingOperation operation, int position) {
        Saving selected = savingAdapter.getSavingAt(position);
        switch (operation) {
            case DELETE:
                SavingDialogs.confirmDelete(this, () -> viewModel.deleteSaving(selected));
                break;
            case SHARE:
                ShareIntents.shareText(this, selected.getNotes());
                break;
            case TRANSACTION:
                showTransactionDialog(selected);
                break;
            case ARCHIVE:
                viewModel.archiveSaving(selected);
                break;
            case HISTORY:
                startActivity(HistoryActivity.newIntent(this, selected.getID()));
                break;
            default:
                break;
        }
    }

    private void showTransactionDialog(Saving selectedSaving) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_saving_transaction, null, false);

        TextInputLayout amountLayout = dialogView.findViewById(R.id.field_saving_amount_layout);
        TextInputEditText amountInput = dialogView.findViewById(R.id.field_saving_amount_text);
        MaterialRadioButton depositOption = dialogView.findViewById(R.id.radio_button_deposit);
        MaterialRadioButton withdrawOption = dialogView.findViewById(R.id.radio_button_withdraw);

        amountLayout.setPrefixText(moneyFormatter.getSymbol());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_title_create_transaction)
                .setIcon(R.drawable.ic_add_circle)
                .setView(dialogView)
                .setNegativeButton(R.string.dialog_button_cancel, null)
                .setPositiveButton(R.string.dialog_button_submit, null)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }

        dialog.setOnShowListener(shown -> {
            amountInput.requestFocus();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String amountText = Objects.requireNonNull(amountInput.getText()).toString();

                AmountValidator.Result checked = AmountValidator.validate(amountText, AmountValidator.Rule.POSITIVE);
                if (!checked.isValid()) {
                    amountLayout.setError(ValidationMessages.of(this, checked));
                    return;
                }
                double amount = checked.getValue();

                if (depositOption.isChecked()) {
                    viewModel.deposit(selectedSaving, amount);
                    dialog.dismiss();
                } else if (withdrawOption.isChecked()) {
                    if (!viewModel.withdraw(selectedSaving, amount)) {
                        amountLayout.setError(getString(R.string.field_error_negative_saving));
                        return;
                    }
                    dialog.dismiss();
                }
            });
        });
        dialog.show();
    }
}
