package com.eipna.centsation.ui.history;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.eipna.centsation.databinding.ActivityHistoryBinding;
import com.eipna.centsation.ui.common.CentsationActivity;
import com.eipna.centsation.ui.transaction.TransactionDialogFragment;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class HistoryActivity extends CentsationActivity {

    private static final String EXTRA_SAVING_ID = "saving_id";

    public static Intent newIntent(@NonNull Context context, @NonNull String savingID) {
        return new Intent(context, HistoryActivity.class).putExtra(EXTRA_SAVING_ID, savingID);
    }

    private ActivityHistoryBinding binding;
    private HistoryViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setUpScreen(binding.getRoot(), binding.toolbar, true);

        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);
        viewModel.setSavingID(getIntent().getStringExtra(EXTRA_SAVING_ID));

        TransactionAdapter transactionAdapter = new TransactionAdapter(
                transaction -> TransactionDialogFragment.show(getSupportFragmentManager(),
                        transaction.getSavingID(), transaction.getID()),
                moneyFormatter, dateFormatter);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(transactionAdapter);

        getSupportFragmentManager().setFragmentResultListener(TransactionDialogFragment.RESULT_CHANGED, this,
                (key, result) -> viewModel.loadTransactions());
        viewModel.getSaving().observe(this, saving -> transactionAdapter.setCurrencyCode(saving.getCurrencyCode()));
        viewModel.getTransactions().observe(this, transactionAdapter::submitList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadTransactions();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
