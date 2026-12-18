package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.AmountValidator;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.SavingRepository;

import javax.inject.Inject;

public class MakeTransaction {

    private final SavingRepository savings;

    @Inject
    public MakeTransaction(SavingRepository savings) {
        this.savings = savings;
    }

    /**
     * Deposits or withdraws money. The amount is checked again here, and the repository refuses a
     * withdrawal that would take the balance below zero.
     *
     * @return false if nothing was changed
     */
    public boolean execute(@NonNull String savingID, double amount, @NonNull TransactionType type) {
        if (type != TransactionType.DEPOSIT && type != TransactionType.WITHDRAW) return false;
        AmountValidator.Result checked = AmountValidator.validate(amount, AmountValidator.Rule.POSITIVE);
        if (!checked.isValid()) return false;
        return savings.applyTransaction(savingID, checked.getValue(), type);
    }
}
