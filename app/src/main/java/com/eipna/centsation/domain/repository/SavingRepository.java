package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;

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
    List<Saving> getSavings(boolean archived);

    @NonNull
    List<Saving> getAllSavings();

    /** True if at least one saving exists, archived or not. Cheaper than loading them all. */
    boolean hasSavings();

    /**
     * Records a deposit or withdrawal and changes the balance in one atomic step.
     *
     * @return false if the saving is missing or the amount is not a positive finite number; nothing
     * is changed in that case. A withdrawal may take the balance below zero.
     */
    boolean applyTransaction(@NonNull String savingID, double amount, @NonNull TransactionType type,
                             long date, @NonNull String note);

    /**
     * Replaces the history entry with the same ID and saving, and changes the balance by the
     * difference, in one atomic step. The balance is never recomputed from the history.
     *
     * @return false if there is no such entry; nothing is changed then
     */
    boolean editTransaction(@NonNull Transaction edited);

    /**
     * Removes the history entry and takes its amount out of the balance, in one atomic step.
     *
     * @return false if there is no such entry; nothing is changed then
     */
    boolean deleteTransaction(@NonNull String savingID, int transactionID);

    /**
     * Inserts savings whose ID is not already stored, plus their transactions, in one atomic step.
     * Savings that already exist (and their transactions) are skipped, so importing the same file
     * twice changes nothing.
     *
     * @return the savings that were actually inserted
     * @throws android.database.SQLException if a row that should be inserted cannot be; nothing is stored then
     */
    @NonNull
    List<Saving> importAll(@NonNull List<Saving> savings, @NonNull List<Transaction> transactions);
}
