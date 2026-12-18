package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;

import com.eipna.centsation.data.transaction.Transaction;

import java.util.List;

/** Blocking read API for transaction history. Call from a background thread. */
public interface TransactionRepository {

    /** Newest first. */
    @NonNull
    List<Transaction> getForSaving(@NonNull String savingID);

    @NonNull
    List<Transaction> getAll();
}
