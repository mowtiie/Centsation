package com.eipna.centsation.ui.main;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.eipna.centsation.R;
import com.eipna.centsation.data.platform.CrashReportStore;
import com.eipna.centsation.databinding.ActivityMainBinding;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.ui.transaction.TransactionBottomSheet;
import com.eipna.centsation.ui.about.AboutActivity;
import com.eipna.centsation.ui.archive.ArchiveActivity;
import com.eipna.centsation.ui.common.CentsationActivity;
import com.eipna.centsation.ui.common.CrashDialog;
import com.eipna.centsation.ui.common.SavingDialogs;
import com.eipna.centsation.ui.common.SavingListMenu;
import com.eipna.centsation.ui.common.ShareIntents;
import com.eipna.centsation.ui.form.SavingFormActivity;
import com.eipna.centsation.ui.history.HistoryActivity;
import com.eipna.centsation.ui.saving.SavingAdapter;
import com.eipna.centsation.ui.saving.SavingOperation;
import com.eipna.centsation.ui.settings.SettingsActivity;
import com.google.android.material.shape.MaterialShapeDrawable;
import dagger.hilt.android.AndroidEntryPoint;

import javax.inject.Inject;
import java.util.List;

@AndroidEntryPoint
public class MainActivity extends CentsationActivity implements SavingAdapter.Listener {

    @Inject
    CrashReportStore crashReportStore;

    private ActivityMainBinding binding;
    private MainViewModel viewModel;
    private SavingAdapter savingAdapter;
    private SavingListMenu listMenu;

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
        listMenu = new SavingListMenu(this, viewModel);

        savingAdapter = new SavingAdapter(this, moneyFormatter, dateFormatter);
        binding.savingList.setLayoutManager(new LinearLayoutManager(this));
        binding.savingList.setAdapter(savingAdapter);

        viewModel.getSavings().observe(this, this::onSavingsChanged);
        getSupportFragmentManager().setFragmentResultListener(TransactionBottomSheet.RESULT_CHANGED, this,
                (key, result) -> viewModel.loadSavings());

        binding.createSaving.setOnClickListener(v -> startActivity(SavingFormActivity.newIntent(this, null)));

        if (savedInstanceState == null) {
            CrashDialog.showIfPending(this, crashReportStore, saveCrashLauncher);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadSavings();
        listMenu.showSortChoice();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    private void onSavingsChanged(List<Saving> updated) {
        savingAdapter.submitList(updated);

        boolean empty = updated.isEmpty();
        binding.emptyText.setText(viewModel.getSearchQuery().trim().isEmpty()
                ? R.string.empty_indicator_main : R.string.empty_indicator_search);
        binding.emptyIndicator.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.savingList.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        listMenu.inflate(menu);
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (listMenu.onItemSelected(item)) return true;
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

        return super.onOptionsItemSelected(item);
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
                TransactionBottomSheet.show(getSupportFragmentManager(), selected.getID(), Transaction.NEW_ID);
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
}
