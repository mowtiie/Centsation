package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eipna.centsation.data.saving.Saving;
import com.eipna.centsation.data.transaction.Transaction;
import com.eipna.centsation.data.transaction.TransactionType;

import java.util.List;

/** Blocking storage API for savings. Call from a background thread. */
public interface SavingRepository {

    /**
     * Stores the saving and its CREATED transaction atomically.
     *
     * @return false if the ID already exists or either insert failed; nothing is stored then
     */
    boolean create(@NonNull Saving saving);

    /** Updates everything except the balance; use {@link #applyTransaction} to change money. */
    void update(@NonNull Saving saving);

    void delete(@NonNull String savingID);

    @Nullable
    Saving getSaving(@NonNull String savingID);

    @NonNull
    List<Saving> getSavings(int isArchive);

    @NonNull
    List<Saving> getAllSavings();

    /**
     * Records a deposit or withdrawal and changes the balance in one atomic step.
     *
     * @return false if the saving is missing, the amount is not a positive finite number, or a
     * withdrawal would take the balance below zero; nothing is changed in that case
     */
    boolean applyTransaction(@NonNull String savingID, double amount, @NonNull TransactionType type);

    /**
     * Inserts savings whose ID is not already stored, plus their transactions, in one atomic step.
     * Savings that already exist (and their transactions) are skipped, so importing the same file
     * twice changes nothing.
     *
     * @return the savings that were actually inserted
     */
    @NonNull
    List<Saving> importAll(@NonNull List<Saving> savings, @NonNull List<Transaction> transactions);
}
