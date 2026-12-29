package com.eipna.centsation.ui.history;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.core.view.MenuCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.eipna.centsation.R;
import com.eipna.centsation.databinding.ActivityHistoryBinding;
import com.eipna.centsation.domain.model.HistorySort;
import com.eipna.centsation.ui.common.CentsationActivity;
import com.eipna.centsation.ui.transaction.TransactionBottomSheet;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class HistoryActivity extends CentsationActivity {

    private static final String EXTRA_SAVING_ID = "saving_id";

    public static Intent newIntent(@NonNull Context context, @NonNull String savingID) {
        return new Intent(context, HistoryActivity.class).putExtra(EXTRA_SAVING_ID, savingID);
    }

    private ActivityHistoryBinding binding;
    private HistoryViewModel viewModel;
    private boolean scrollToTop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setUpScreen(binding.getRoot(), binding.toolbar, true);

        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);
        viewModel.setSavingID(getIntent().getStringExtra(EXTRA_SAVING_ID));

        TransactionAdapter transactionAdapter = new TransactionAdapter(
                transaction -> TransactionBottomSheet.show(getSupportFragmentManager(),
                        transaction.getSavingID(), transaction.getID()),
                moneyFormatter, dateFormatter);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(transactionAdapter);

        getSupportFragmentManager().setFragmentResultListener(TransactionBottomSheet.RESULT_CHANGED, this,
                (key, result) -> viewModel.loadTransactions());
        viewModel.getSaving().observe(this, saving -> transactionAdapter.setCurrencyCode(saving.getCurrencyCode()));
        viewModel.getTransactions().observe(this, transactions -> transactionAdapter.submitList(transactions, () -> {
            if (!scrollToTop || binding == null) return;
            scrollToTop = false;
            binding.recyclerView.scrollToPosition(0);
        }));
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        MenuCompat.setGroupDividerEnabled(menu, true);
        menu.findItem(viewModel.getSort() == HistorySort.AMOUNT ? R.id.sort_amount : R.id.sort_date).setChecked(true);
        menu.findItem(viewModel.isAscending() ? R.id.sort_ascending : R.id.sort_descending).setChecked(true);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_date) viewModel.setSort(HistorySort.DATE);
        else if (id == R.id.sort_amount) viewModel.setSort(HistorySort.AMOUNT);
        else if (id == R.id.sort_ascending) viewModel.setAscending(true);
        else if (id == R.id.sort_descending) viewModel.setAscending(false);
        else return super.onOptionsItemSelected(item);
        item.setChecked(true);
        scrollToTop = true;
        return true;
    }
}
