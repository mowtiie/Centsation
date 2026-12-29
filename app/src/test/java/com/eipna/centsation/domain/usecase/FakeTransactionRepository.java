package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.List;

/** Reads the history kept by a {@link FakeSavingRepository}. */
public class FakeTransactionRepository implements TransactionRepository {

    private final FakeSavingRepository savings;

    public FakeTransactionRepository(FakeSavingRepository savings) {
        this.savings = savings;
    }

    @NonNull
    @Override
    public List<Transaction> getForSaving(@NonNull String savingID) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : savings.transactions) if (t.getSavingID().equals(savingID)) result.add(t);
        return result;
    }

    @NonNull
    @Override
    public List<Transaction> getAll() {
        return savings.transactions;
    }

    @Nullable
    @Override
    public Transaction get(int transactionID) {
        for (Transaction t : savings.transactions) if (t.getID() == transactionID) return t;
        return null;
    }
}
