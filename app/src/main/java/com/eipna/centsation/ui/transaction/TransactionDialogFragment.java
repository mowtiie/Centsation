package com.eipna.centsation.ui.transaction;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.eipna.centsation.R;
import com.eipna.centsation.databinding.DialogSavingTransactionBinding;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.ui.common.DateFormatter;
import com.eipna.centsation.ui.common.Event;
import com.eipna.centsation.ui.common.MoneyFormatter;
import com.eipna.centsation.ui.common.TransactionDatePicker;
import com.eipna.centsation.ui.common.ValidationMessages;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;
import java.util.Objects;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Adds a deposit or withdrawal, or edits and deletes a history entry. Listen for
 * {@link #RESULT_CHANGED} on the activity's fragment manager to reload after a change.
 */
@AndroidEntryPoint
public class TransactionDialogFragment extends DialogFragment {

    public static final String RESULT_CHANGED = "transaction_changed";

    private static final String TAG = "transaction_dialog";
    private static final String ARG_SAVING_ID = "saving_id";
    private static final String ARG_TRANSACTION_ID = "transaction_id";
    private static final String STATE_PREFILLED = "prefilled";

    @Inject
    MoneyFormatter moneyFormatter;
    @Inject
    DateFormatter dateFormatter;

    private DialogSavingTransactionBinding binding;
    private TransactionViewModel viewModel;
    private boolean adding;
    private boolean prefilled;

    /** @param transactionID the entry to edit, or {@link Transaction#NEW_ID} to add one */
    public static void show(@NonNull FragmentManager fragmentManager, @NonNull String savingID, int transactionID) {
        // A quick double tap must not stack two dialogs.
        if (fragmentManager.isStateSaved() || fragmentManager.findFragmentByTag(TAG) != null) return;
        Bundle arguments = new Bundle();
        arguments.putString(ARG_SAVING_ID, savingID);
        arguments.putInt(ARG_TRANSACTION_ID, transactionID);
        TransactionDialogFragment dialog = new TransactionDialogFragment();
        dialog.setArguments(arguments);
        dialog.showNow(fragmentManager, TAG);
    }

    // getLayoutInflater() would call back into onCreateDialog; the builder's context has the dialog theme.
    @SuppressLint("UseGetLayoutInflater")
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Bundle arguments = requireArguments();
        int transactionID = arguments.getInt(ARG_TRANSACTION_ID);
        adding = transactionID == Transaction.NEW_ID;
        prefilled = savedInstanceState != null && savedInstanceState.getBoolean(STATE_PREFILLED);

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        binding = DialogSavingTransactionBinding.inflate(LayoutInflater.from(builder.getContext()));
        builder.setTitle(adding ? R.string.dialog_title_create_transaction : R.string.dialog_title_edit_transaction)
                .setView(binding.getRoot())
                .setNegativeButton(R.string.dialog_button_cancel, null)
                .setPositiveButton(R.string.dialog_button_submit, null);
        if (!adding) builder.setNeutralButton(R.string.dialog_button_delete, null);
        AlertDialog dialog = builder.create();

        if (adding && dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }

        viewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        viewModel.start(Objects.requireNonNull(arguments.getString(ARG_SAVING_ID)), transactionID);

        TransactionDatePicker.reattach(getChildFragmentManager(), viewModel::pickDate);
        binding.fieldTransactionDateText.setOnClickListener(v -> TransactionDatePicker.show(
                getChildFragmentManager(), viewModel.selectedDay(), viewModel.today(), viewModel::pickDate));

        // Buttons exist only once the dialog is shown, and their default handlers would close it.
        dialog.setOnShowListener(shown -> {
            if (adding) binding.fieldSavingAmountText.requestFocus();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> save());
            if (!adding) {
                View delete = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
                delete.setOnClickListener(v -> confirmDelete());
                showDeleteUnlessOpeningEntry(delete, viewModel.getLoaded().getValue());
                viewModel.getLoaded().observe(this, loaded -> showDeleteUnlessOpeningEntry(delete, loaded));
            }
        });

        viewModel.getLoaded().observe(this, this::onLoaded);
        viewModel.getDate().observe(this, millis -> binding.fieldTransactionDateText.setText(
                millis == null ? "" : dateFormatter.formatDeadline(millis)));
        viewModel.getAmountError().observe(this, error -> binding.fieldSavingAmountLayout.setError(
                error == null ? null : getString(ValidationMessages.of(error))));
        viewModel.getOutcomes().observe(this, this::onOutcome);
        return dialog;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_PREFILLED, prefilled);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void onLoaded(TransactionViewModel.Loaded loaded) {
        moneyFormatter.applySymbol(binding.fieldSavingAmountLayout, loaded.saving.getCurrencyCode());
        Transaction entry = loaded.entry;
        if (entry == null) return;

        boolean opening = entry.getType() == TransactionType.CREATED;
        binding.radioGroupType.setVisibility(opening ? View.GONE : View.VISIBLE);
        // Only the first time: afterwards the fields hold what the user typed, restored by the views.
        if (prefilled) return;
        prefilled = true;
        // Always a dot, whatever the device language: the validator only accepts plain decimals.
        binding.fieldSavingAmountText.setText(String.format(Locale.US, "%.2f", entry.getAmount()));
        binding.fieldTransactionNoteText.setText(entry.getNote());
        if (entry.getType() == TransactionType.WITHDRAW) binding.radioButtonWithdraw.setChecked(true);
    }

    private void showDeleteUnlessOpeningEntry(View delete, @Nullable TransactionViewModel.Loaded loaded) {
        boolean deletable = loaded != null && loaded.entry != null && loaded.entry.getType() != TransactionType.CREATED;
        delete.setVisibility(deletable ? View.VISIBLE : View.GONE);
    }

    private void save() {
        boolean storing = viewModel.save(
                Objects.requireNonNull(binding.fieldSavingAmountText.getText()).toString(),
                binding.radioButtonWithdraw.isChecked(),
                Objects.requireNonNull(binding.fieldTransactionNoteText.getText()).toString());
        // Closing now would skip the result, and the screen behind would not reload.
        if (storing) setCancelable(false);
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_title_delete_transaction)
                .setMessage(R.string.dialog_message_delete_transaction)
                .setNegativeButton(R.string.dialog_button_cancel, null)
                .setPositiveButton(R.string.dialog_button_delete, (dialog, which) -> viewModel.delete())
                .show();
    }

    private void onOutcome(Event<TransactionViewModel.Outcome> event) {
        TransactionViewModel.Outcome outcome = event.getContentIfNotHandled();
        if (outcome == null) return;

        if (outcome != TransactionViewModel.Outcome.DONE) {
            Toast.makeText(requireContext(), R.string.toast_transaction_failed, Toast.LENGTH_SHORT).show();
        }
        getParentFragmentManager().setFragmentResult(RESULT_CHANGED, new Bundle());
        dismiss();
    }
}
