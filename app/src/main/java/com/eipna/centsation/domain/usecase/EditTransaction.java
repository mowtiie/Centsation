package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.repository.TransactionRepository;
import com.eipna.centsation.domain.time.TimeSource;

import javax.inject.Inject;

/** Corrects a history entry; the saving's balance changes by the difference. */
public class EditTransaction {

    private final SavingRepository savings;
    private final TransactionRepository transactions;
    private final TimeSource time;

    @Inject
    public EditTransaction(SavingRepository savings, TransactionRepository transactions, TimeSource time) {
        this.savings = savings;
        this.transactions = transactions;
        this.time = time;
    }

    /**
     * The opening entry stays the opening entry and may be zero. Any other entry is a deposit or a
     * withdrawal of a positive amount.
     *
     * @return false if nothing was changed
     */
    public boolean execute(int transactionID, double amount, @NonNull TransactionType type, long date,
                           @Nullable String note) {
        Transaction stored = transactions.get(transactionID);
        if (stored == null) return false;
        // A stored date may already be ahead (imported, or the clock moved back); keeping it is fine.
        if (date != stored.getDate() && date > time.now()) return false;

        boolean opening = stored.getType() == TransactionType.CREATED;
        if (opening != (type == TransactionType.CREATED)) return false;
        AmountValidator.Result checked = AmountValidator.validate(amount,
                opening ? AmountValidator.Rule.NON_NEGATIVE : AmountValidator.Rule.POSITIVE);
        if (!checked.isValid()) return false;

        return savings.editTransaction(new Transaction(stored.getID(), stored.getSavingID(), checked.getValue(),
                type, date, note == null ? "" : note.trim()));
    }
}
