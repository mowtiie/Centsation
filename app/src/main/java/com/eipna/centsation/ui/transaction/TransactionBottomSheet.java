package com.eipna.centsation.ui.transaction;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.eipna.centsation.R;
import com.eipna.centsation.databinding.SheetTransactionBinding;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.ui.common.DateFormatter;
import com.eipna.centsation.ui.common.Event;
import com.eipna.centsation.ui.common.MoneyFormatter;
import com.eipna.centsation.ui.common.TransactionDatePicker;
import com.eipna.centsation.ui.common.ValidationMessages;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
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
public class TransactionBottomSheet extends BottomSheetDialogFragment {

    public static final String RESULT_CHANGED = "transaction_changed";

    private static final String TAG = "transaction_sheet";
    private static final String ARG_SAVING_ID = "saving_id";
    private static final String ARG_TRANSACTION_ID = "transaction_id";
    private static final String STATE_PREFILLED = "prefilled";

    @Inject
    MoneyFormatter moneyFormatter;
    @Inject
    DateFormatter dateFormatter;

    private SheetTransactionBinding binding;
    private TransactionViewModel viewModel;
    private boolean prefilled;

    /** @param transactionID the entry to edit, or {@link Transaction#NEW_ID} to add one */
    public static void show(@NonNull FragmentManager fragmentManager, @NonNull String savingID, int transactionID) {
        // A quick double tap must not stack two sheets.
        if (fragmentManager.isStateSaved() || fragmentManager.findFragmentByTag(TAG) != null) return;
        Bundle arguments = new Bundle();
        arguments.putString(ARG_SAVING_ID, savingID);
        arguments.putInt(ARG_TRANSACTION_ID, transactionID);
        TransactionBottomSheet sheet = new TransactionBottomSheet();
        sheet.setArguments(arguments);
        sheet.showNow(fragmentManager, TAG);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        // Open in full, so the buttons are never left below the fold.
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);
        if (dialog.getWindow() != null) {
            int keyboard = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
            if (requireArguments().getInt(ARG_TRANSACTION_ID) == Transaction.NEW_ID) {
                keyboard |= WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE;
            }
            dialog.getWindow().setSoftInputMode(keyboard);
        }
        return dialog;
    }

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = SheetTransactionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle arguments = requireArguments();
        int transactionID = arguments.getInt(ARG_TRANSACTION_ID);
        boolean adding = transactionID == Transaction.NEW_ID;
        prefilled = savedInstanceState != null && savedInstanceState.getBoolean(STATE_PREFILLED);

        viewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        viewModel.start(Objects.requireNonNull(arguments.getString(ARG_SAVING_ID)), transactionID);

        binding.sheetTitle.setText(adding
                ? R.string.dialog_title_create_transaction : R.string.dialog_title_edit_transaction);
        binding.buttonSubmit.setText(adding ? R.string.dialog_button_create : R.string.dialog_button_save);
        binding.buttonCancel.setOnClickListener(v -> dismiss());
        binding.buttonSubmit.setOnClickListener(v -> save());
        binding.buttonDelete.setOnClickListener(v -> confirmDelete());

        String[] types = {getString(R.string.radio_button_deposit), getString(R.string.radio_button_withdraw)};
        binding.fieldTransactionTypeText.setSimpleItems(types);
        binding.fieldTransactionTypeText.setOnItemClickListener(
                (parent, item, position, id) -> viewModel.setWithdraw(position == 1));

        TransactionDatePicker.reattach(getChildFragmentManager(), viewModel::pickDate);
        binding.fieldTransactionDateText.setOnClickListener(v -> TransactionDatePicker.show(
                getChildFragmentManager(), viewModel.selectedDay(), viewModel.today(), viewModel::pickDate));

        viewModel.getLoaded().observe(getViewLifecycleOwner(), this::onLoaded);
        viewModel.getWithdraw().observe(getViewLifecycleOwner(), withdraw -> showType(types, withdraw));
        showType(types, viewModel.getWithdraw().getValue());
        viewModel.getDate().observe(getViewLifecycleOwner(), millis -> binding.fieldTransactionDateText.setText(
                millis == null ? "" : dateFormatter.formatDeadline(millis)));
        viewModel.getAmountError().observe(getViewLifecycleOwner(), error -> binding.fieldSavingAmountLayout.setError(
                error == null ? null : getString(ValidationMessages.of(error))));
        viewModel.getOutcomes().observe(getViewLifecycleOwner(), this::onOutcome);
        if (adding) binding.fieldSavingAmountText.requestFocus();
    }

    private void showType(String[] types, @Nullable Boolean withdraw) {
        // Without filtering, or the list would shrink to the shown choice.
        binding.fieldTransactionTypeText.setText(types[Boolean.TRUE.equals(withdraw) ? 1 : 0], false);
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
        binding.fieldTransactionTypeLayout.setVisibility(opening ? View.GONE : View.VISIBLE);
        binding.buttonDelete.setVisibility(opening ? View.GONE : View.VISIBLE);
        // Only the first time: afterwards the fields hold what the user typed, restored by the views.
        if (prefilled) return;
        prefilled = true;
        // Always a dot, whatever the device language: the validator only accepts plain decimals.
        binding.fieldSavingAmountText.setText(String.format(Locale.US, "%.2f", entry.getAmount()));
        binding.fieldTransactionNoteText.setText(entry.getNote());
    }

    private void save() {
        boolean storing = viewModel.save(
                Objects.requireNonNull(binding.fieldSavingAmountText.getText()).toString(),
                Objects.requireNonNull(binding.fieldTransactionNoteText.getText()).toString());
        if (storing) lock();
    }

    /** Closing now would skip the result, and the screen behind would not reload. */
    private void lock() {
        setCancelable(false);
        binding.buttonCancel.setEnabled(false);
        binding.buttonSubmit.setEnabled(false);
        binding.buttonDelete.setEnabled(false);
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_title_delete_transaction)
                .setMessage(R.string.dialog_message_delete_transaction)
                .setNegativeButton(R.string.dialog_button_cancel, null)
                .setPositiveButton(R.string.dialog_button_delete, (dialog, which) -> {
                    lock();
                    viewModel.delete();
                })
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
