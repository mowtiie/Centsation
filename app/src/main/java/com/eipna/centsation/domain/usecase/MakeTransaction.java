package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.time.TimeSource;

import javax.inject.Inject;

public class MakeTransaction {

    private final SavingRepository savings;
    private final TimeSource time;

    @Inject
    public MakeTransaction(SavingRepository savings, TimeSource time) {
        this.savings = savings;
        this.time = time;
    }

    /**
     * Deposits or withdraws money. The amount is checked again here. A withdrawal may take the
     * balance below zero.
     *
     * @param date when the money moved; not in the future
     * @return false if nothing was changed
     */
    public boolean execute(@NonNull String savingID, double amount, @NonNull TransactionType type,
                           long date, @Nullable String note) {
        if (type != TransactionType.DEPOSIT && type != TransactionType.WITHDRAW) return false;
        if (date > time.now()) return false;
        AmountValidator.Result checked = AmountValidator.validate(amount, AmountValidator.Rule.POSITIVE);
        if (!checked.isValid()) return false;
        return savings.applyTransaction(savingID, checked.getValue(), type, date, note == null ? "" : note.trim());
    }
}
