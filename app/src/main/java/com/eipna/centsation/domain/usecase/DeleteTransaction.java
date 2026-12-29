package com.eipna.centsation.domain.usecase;

import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.repository.TransactionRepository;

import javax.inject.Inject;

/** Removes a history entry and takes its effect out of the balance. */
public class DeleteTransaction {

    private final SavingRepository savings;
    private final TransactionRepository transactions;

    @Inject
    public DeleteTransaction(SavingRepository savings, TransactionRepository transactions) {
        this.savings = savings;
        this.transactions = transactions;
    }

    /** @return false if nothing was changed; the opening entry cannot be deleted */
    public boolean execute(int transactionID) {
        Transaction stored = transactions.get(transactionID);
        if (stored == null || stored.getType() == TransactionType.CREATED) return false;
        return savings.deleteTransaction(stored.getSavingID(), stored.getID());
    }
}
