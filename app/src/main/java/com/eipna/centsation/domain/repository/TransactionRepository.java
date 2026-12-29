package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Transaction;

import java.util.List;

/** Blocking read API for transaction history. Call from a background thread. */
public interface TransactionRepository {

    /** Newest first. */
    @NonNull
    List<Transaction> getForSaving(@NonNull String savingID);

    @NonNull
    List<Transaction> getAll();

    @Nullable
    Transaction get(int transactionID);
}
