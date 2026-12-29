package com.eipna.centsation.ui.form;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import com.eipna.centsation.R;
import com.eipna.centsation.databinding.ActivitySavingFormBinding;
import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.ui.common.CentsationActivity;
import com.eipna.centsation.ui.common.DeadlinePicker;
import com.eipna.centsation.ui.common.Event;
import com.eipna.centsation.ui.common.NotificationPermissionHelper;
import com.eipna.centsation.ui.common.ValidationMessages;
import dagger.hilt.android.AndroidEntryPoint;

import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

/** Creates a saving, or edits an existing one when started with its ID. */
@AndroidEntryPoint
public class SavingFormActivity extends CentsationActivity {

    private static final String EXTRA_SAVING_ID = "saving_id";

    /** @param savingID the saving to edit, or null to create a new one */
    public static Intent newIntent(@NonNull Context context, @Nullable String savingID) {
        Intent intent = new Intent(context, SavingFormActivity.class);
        if (savingID != null) intent.putExtra(EXTRA_SAVING_ID, savingID);
        return intent;
    }

    private ActivitySavingFormBinding binding;
    private SavingFormViewModel viewModel;
    private NotificationPermissionHelper notificationPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySavingFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setUpScreen(binding.getRoot(), binding.toolbar, true);

        viewModel = new ViewModelProvider(this).get(SavingFormViewModel.class);
        viewModel.start(getIntent().getStringExtra(EXTRA_SAVING_ID));

        boolean editing = viewModel.isEditing();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(editing ? R.string.toolbar_edit : R.string.toolbar_create);
        }
        binding.fieldSavingCurrentSavingLayout.setVisibility(editing ? android.view.View.GONE : android.view.View.VISIBLE);


        notificationPermission = new NotificationPermissionHelper(this,
                () -> DeadlinePicker.show(getSupportFragmentManager(), viewModel::setDeadline));
        DeadlinePicker.reattach(getSupportFragmentManager(), viewModel::setDeadline);
        binding.fieldSavingDeadlineText.setOnClickListener(v -> notificationPermission.runWithPermission());
        binding.fieldSavingDeadlineLayout.setEndIconOnClickListener(v -> viewModel.setDeadline(Saving.NO_DEADLINE));

        setUpCurrencyPicker();

        viewModel.getDeadline().observe(this, this::showDeadline);
        viewModel.getLoaded().observe(this, this::onLoaded);
        viewModel.getValidation().observe(this, this::showValidation);
        viewModel.getOutcomes().observe(this, this::onOutcome);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_saving, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.save) {
            viewModel.save(
                    text(binding.fieldSavingNameText.getText()),
                    text(binding.fieldSavingCurrentSavingText.getText()),
                    text(binding.fieldSavingGoalText.getText()),
                    text(binding.fieldSavingNotesText.getText()));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** The first choice follows the app setting; the rest are the currencies, stored by code. */
    private void setUpCurrencyPicker() {
        String[] currencyNames = Currency.getNames();
        String[] currencyCodes = Currency.getCodes();
        String[] names = new String[currencyNames.length + 1];
        String[] codes = new String[currencyCodes.length + 1];
        names[0] = getString(R.string.field_saving_currency_default);
        System.arraycopy(currencyNames, 0, names, 1, currencyNames.length);
        System.arraycopy(currencyCodes, 0, codes, 1, currencyCodes.length);

        binding.fieldSavingCurrencyText.setSimpleItems(names);
        binding.fieldSavingCurrencyText.setOnItemClickListener(
                (parent, view, position, id) -> viewModel.setCurrency(codes[position]));
        viewModel.getCurrency().observe(this, code -> {
            int index = Math.max(0, Arrays.asList(codes).indexOf(code));
            binding.fieldSavingCurrencyText.setText(names[index], false);
            moneyFormatter.applySymbol(binding.fieldSavingCurrentSavingLayout, code);
            moneyFormatter.applySymbol(binding.fieldSavingGoalLayout, code);
        });
    }

    private static String text(CharSequence value) {
        return Objects.requireNonNull(value).toString();
    }

    private void showDeadline(long deadline) {
        boolean hasDeadline = deadline != Saving.NO_DEADLINE;
        binding.fieldSavingDeadlineText.setText(hasDeadline ? dateFormatter.formatDeadline(deadline) : "");
        binding.fieldSavingDeadlineLayout.setEndIconVisible(hasDeadline);
    }

    private void onLoaded(Event<Saving> event) {
        Saving saving = event.getContentIfNotHandled();
        if (saving == null) return;
        // Only fill fields that are still empty, so text restored after the process was killed is not overwritten.
        fillIfEmpty(binding.fieldSavingNameText, saving.getName());
        // Always a dot, whatever the device language: the validator only accepts plain decimals.
        if (saving.hasGoal()) {
            fillIfEmpty(binding.fieldSavingGoalText, String.format(Locale.US, "%.2f", saving.getGoal()));
        }
        fillIfEmpty(binding.fieldSavingNotesText, saving.getNotes());
    }

    private static void fillIfEmpty(TextView field, String value) {
        if (field.getText() == null || field.getText().length() == 0) field.setText(value);
    }

    private void showValidation(@Nullable SavingFormViewModel.Validation validation) {
        if (validation == null) return;
        binding.fieldSavingNameLayout.setError(validation.nameRequired ? getString(R.string.field_error_required) : null);
        binding.fieldSavingCurrentSavingLayout.setError(errorText(validation.currentSavingError));
        binding.fieldSavingGoalLayout.setError(errorText(validation.goalError));
    }

    @Nullable
    private String errorText(@Nullable AmountValidator.Error error) {
        return error == null ? null : getString(ValidationMessages.of(error));
    }

    private void onOutcome(Event<SavingFormViewModel.Outcome> event) {
        SavingFormViewModel.Outcome outcome = event.getContentIfNotHandled();
        if (outcome == null) return;

        switch (outcome) {
            case SAVED:
                setResult(RESULT_OK);
                finish();
                break;
            case SAVE_FAILED:
                Toast.makeText(this, R.string.toast_save_failed, Toast.LENGTH_SHORT).show();
                break;
            case NOT_FOUND:
                Toast.makeText(this, R.string.toast_saving_not_found, Toast.LENGTH_SHORT).show();
                finish();
                break;
        }
    }
}
