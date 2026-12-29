package com.eipna.centsation.ui.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.AttrRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.eipna.centsation.R;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.ui.common.DateFormatter;
import com.eipna.centsation.ui.common.MoneyFormatter;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.textview.MaterialTextView;

import java.util.Objects;

public class TransactionAdapter extends ListAdapter<Transaction, TransactionAdapter.ViewHolder> {

    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Transaction>() {
                @Override
                public boolean areItemsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                    return oldItem.getID() == newItem.getID();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final MoneyFormatter moneyFormatter;
    private final DateFormatter dateFormatter;
    @Nullable
    private String currencyCode;

    public TransactionAdapter(MoneyFormatter moneyFormatter, DateFormatter dateFormatter) {
        super(DIFF_CALLBACK);
        this.moneyFormatter = moneyFormatter;
        this.dateFormatter = dateFormatter;
    }

    /** The currency of the saving whose history this is; set before the entries arrive. */
    public void setCurrencyCode(@Nullable String currencyCode) {
        if (Objects.equals(this.currencyCode, currencyCode)) return;
        this.currencyCode = currencyCode;
        notifyItemRangeChanged(0, getItemCount());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View transactionView = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_transaction, parent, false);
        return new ViewHolder(transactionView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), moneyFormatter, dateFormatter, currencyCode);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        private final MaterialCardView parent;
        private final MaterialTextView amount, date;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            parent = itemView.findViewById(R.id.transaction_parent);
            amount = itemView.findViewById(R.id.transaction_amount);
            date = itemView.findViewById(R.id.transaction_date);
        }

        public void bind(Transaction transaction, MoneyFormatter money, DateFormatter dates,
                         @Nullable String currencyCode) {
            boolean credit = transaction.getType().isCredit();

            // Theme attributes, not fixed colors, so dynamic color and the contrast levels apply.
            parent.setCardBackgroundColor(color(credit
                    ? com.google.android.material.R.attr.colorPrimaryContainer
                    : com.google.android.material.R.attr.colorTertiaryContainer));
            amount.setTextColor(color(credit
                    ? com.google.android.material.R.attr.colorOnPrimaryContainer
                    : com.google.android.material.R.attr.colorOnTertiaryContainer));

            amount.setText(itemView.getContext().getString(
                    credit ? R.string.transaction_amount_credit : R.string.transaction_amount_debit,
                    money.format(transaction.getAmount(), currencyCode)));
            date.setText(dates.formatTimestamp(transaction.getDate()));
        }

        private int color(@AttrRes int attribute) {
            return MaterialColors.getColor(itemView, attribute);
        }
    }
}
