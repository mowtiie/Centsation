package com.eipna.centsation.ui.archive;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.eipna.centsation.databinding.ActivityArchiveBinding;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.ui.common.CentsationActivity;
import com.eipna.centsation.ui.common.SavingDialogs;
import com.eipna.centsation.ui.common.ShareIntents;
import com.eipna.centsation.ui.form.SavingFormActivity;
import com.eipna.centsation.ui.history.HistoryActivity;
import com.eipna.centsation.ui.saving.SavingAdapter;
import com.eipna.centsation.ui.saving.SavingOperation;
import com.google.android.material.shape.MaterialShapeDrawable;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ArchiveActivity extends CentsationActivity implements SavingAdapter.Listener {

    private ActivityArchiveBinding binding;
    private ArchiveViewModel viewModel;
    private SavingAdapter savingAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityArchiveBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setUpScreen(binding.getRoot(), binding.toolbar, true);

        Drawable appBarDrawable = MaterialShapeDrawable.createWithElevationOverlay(this);
        binding.appBar.setStatusBarForeground(appBarDrawable);

        viewModel = new ViewModelProvider(this).get(ArchiveViewModel.class);

        savingAdapter = new SavingAdapter(this, moneyFormatter, dateFormatter);
        binding.savingList.setLayoutManager(new LinearLayoutManager(this));
        binding.savingList.setAdapter(savingAdapter);

        viewModel.getSavings().observe(this, this::onSavingsChanged);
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

    @Override
    public void onClick(int position) {
        startActivity(SavingFormActivity.newIntent(this, savingAdapter.getSavingAt(position).getID()));
    }

    @Override
    public void onOperationClick(SavingOperation operation, int position) {
        Saving selected = savingAdapter.getSavingAt(position);
        switch (operation) {
            case UNARCHIVE:
                viewModel.unarchiveSaving(selected);
                break;
            case SHARE:
                ShareIntents.shareText(this, selected.getNotes());
                break;
            case DELETE:
                SavingDialogs.confirmDelete(this, () -> viewModel.deleteSaving(selected));
                break;
            case HISTORY:
                startActivity(HistoryActivity.newIntent(this, selected.getID()));
                break;
            default:
                break;
        }
    }
}
