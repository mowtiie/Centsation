package com.eipna.centsation.ui.saving;

import android.content.Context;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.eipna.centsation.R;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.ui.common.DateFormatter;
import com.eipna.centsation.ui.common.MoneyFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textview.MaterialTextView;

import java.util.Objects;

public class SavingAdapter extends ListAdapter<Saving, SavingAdapter.ViewHolder> {

    private final Listener listener;
    private final MoneyFormatter moneyFormatter;
    private final DateFormatter dateFormatter;

    public SavingAdapter(Listener listener, MoneyFormatter moneyFormatter, DateFormatter dateFormatter) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        this.moneyFormatter = moneyFormatter;
        this.dateFormatter = dateFormatter;
    }

    public interface Listener {
        void onClick(int position);

        void onOperationClick(SavingOperation operation, int position);
    }

    public Saving getSavingAt(int position) {
        return getItem(position);
    }

    private static final DiffUtil.ItemCallback<Saving> DIFF_CALLBACK = new DiffUtil.ItemCallback<Saving>() {
        @Override
        public boolean areItemsTheSame(@NonNull Saving oldItem, @NonNull Saving newItem) {
            return Objects.equals(oldItem.getID(), newItem.getID());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Saving oldItem, @NonNull Saving newItem) {
            return oldItem.equals(newItem);
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View savingView = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_saving, parent, false);
        ViewHolder holder = new ViewHolder(savingView);

        holder.itemView.setOnClickListener(view -> dispatchClick(holder));
        holder.delete.setOnClickListener(view -> dispatchOperation(holder, SavingOperation.DELETE));
        holder.share.setOnClickListener(view -> dispatchOperation(holder, SavingOperation.SHARE));
        holder.update.setOnClickListener(view -> dispatchOperation(holder, SavingOperation.TRANSACTION));
        holder.archive.setOnClickListener(view -> dispatchOperation(holder, SavingOperation.ARCHIVE));
        holder.unarchive.setOnClickListener(view -> dispatchOperation(holder, SavingOperation.UNARCHIVE));
        holder.history.setOnClickListener(view -> dispatchOperation(holder, SavingOperation.HISTORY));
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), moneyFormatter, dateFormatter);
    }

    private void dispatchClick(ViewHolder holder) {
        int pos = holder.getBindingAdapterPosition();
        if (pos == RecyclerView.NO_POSITION) return;
        listener.onClick(pos);
    }

    private void dispatchOperation(ViewHolder holder, SavingOperation operation) {
        int pos = holder.getBindingAdapterPosition();
        if (pos == RecyclerView.NO_POSITION) return;
        listener.onOperationClick(operation, pos);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final MaterialCardView parent;
        final MaterialTextView name, saving, outOf, goal, percent, deadline;
        final MaterialButton update, history, archive, unarchive, delete, share;

        final LinearLayout description;
        final LinearProgressIndicator progress;

        private String boundSavingID;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            parent = itemView.findViewById(R.id.saving_parent);
            name = itemView.findViewById(R.id.saving_name);
            saving = itemView.findViewById(R.id.saving_current_saving);
            outOf = itemView.findViewById(R.id.saving_out_of);
            goal = itemView.findViewById(R.id.saving_goal);
            percent = itemView.findViewById(R.id.saving_percent);
            description = itemView.findViewById(R.id.saving_description);
            progress = itemView.findViewById(R.id.saving_progress);
            deadline = itemView.findViewById(R.id.saving_deadline);

            update = itemView.findViewById(R.id.saving_update);
            history = itemView.findViewById(R.id.saving_history);
            archive = itemView.findViewById(R.id.saving_archive);
            unarchive = itemView.findViewById(R.id.saving_unarchive);
            delete = itemView.findViewById(R.id.saving_delete);
            share = itemView.findViewById(R.id.saving_share);
        }

        /** Sets every view from the saving, so a recycled row never keeps state from its previous item. */
        public void bind(Saving currentSaving, MoneyFormatter money, DateFormatter dates) {
            Context context = itemView.getContext();
            int percentValue = currentSaving.getProgressPercent();

            String currencyCode = currentSaving.getCurrencyCode();
            boolean rightToLeft = money.isRightToLeft(currencyCode);
            int direction = rightToLeft ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR;
            int textDirection = rightToLeft ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR;
            description.setLayoutDirection(direction);
            saving.setTextDirection(textDirection);
            goal.setTextDirection(textDirection);

            boolean archived = currentSaving.isArchived();
            archive.setVisibility(archived ? View.GONE : View.VISIBLE);
            update.setVisibility(archived ? View.GONE : View.VISIBLE);
            unarchive.setVisibility(archived ? View.VISIBLE : View.GONE);
            delete.setVisibility(View.VISIBLE);
            history.setVisibility(View.VISIBLE);
            share.setVisibility(currentSaving.getNotes().isEmpty() ? View.GONE : View.VISIBLE);

            name.setAlpha(archived ? 0.6f : 1f);
            if (archived) {
                SpannableString struck = new SpannableString(currentSaving.getName());
                struck.setSpan(new StrikethroughSpan(), 0, struck.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                name.setText(struck);
            } else {
                name.setText(currentSaving.getName());
            }

            deadline.setVisibility(currentSaving.hasDeadline() ? View.VISIBLE : View.GONE);
            if (currentSaving.hasDeadline()) {
                deadline.setText(context.getString(R.string.saving_deadline, dates.formatDeadline(currentSaving.getDeadline())));
            }

            int goalVisibility = currentSaving.hasGoal() ? View.VISIBLE : View.GONE;
            outOf.setVisibility(goalVisibility);
            goal.setVisibility(goalVisibility);
            percent.setVisibility(goalVisibility);
            progress.setVisibility(goalVisibility);
            percent.setText(percentValue >= Saving.MAX_PROGRESS_PERCENT
                    ? context.getString(R.string.saving_percent_max)
                    : context.getString(R.string.saving_percent, percentValue));
            parent.setChecked(currentSaving.isGoalReached());
            saving.setText(money.format(currentSaving.getCurrentSaving(), currencyCode));
            goal.setText(money.format(currentSaving.getGoal(), currencyCode));
            // Animate a change to the same saving (a deposit), but not a recycled row showing another one.
            boolean sameSaving = Objects.equals(boundSavingID, currentSaving.getID());
            progress.setProgress(percentValue, sameSaving);
            boundSavingID = currentSaving.getID();
        }
    }
}
