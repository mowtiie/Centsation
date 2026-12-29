package com.eipna.centsation.domain.usecase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.SavingRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory repository that follows the same rules as the SQLite implementation. */
public class FakeSavingRepository implements SavingRepository {

    public final Map<String, Saving> stored = new LinkedHashMap<>();
    public final List<Transaction> transactions = new ArrayList<>();
    private int nextTransactionID = 1;

    @Override
    public boolean create(@NonNull Saving saving) {
        if (stored.containsKey(saving.getID())) return false;
        stored.put(saving.getID(), saving);
        transactions.add(new Transaction(nextTransactionID++, saving.getID(), saving.getCurrentSaving(), TransactionType.CREATED, 0));
        return true;
    }

    @Override
    public void update(@NonNull Saving saving) {
        Saving existing = stored.get(saving.getID());
        if (existing == null) return;
        stored.put(saving.getID(), saving.withCurrentSaving(existing.getCurrentSaving()));
    }

    @Override
    public void delete(@NonNull String savingID) {
        stored.remove(savingID);
        transactions.removeIf(t -> t.getSavingID().equals(savingID));
    }

    @Nullable
    @Override
    public Saving getSaving(@NonNull String savingID) {
        return stored.get(savingID);
    }

    @NonNull
    @Override
    public List<Saving> getSavings(boolean archived) {
        List<Saving> list = new ArrayList<>();
        for (Saving s : stored.values()) if (s.isArchived() == archived) list.add(s);
        return list;
    }

    @NonNull
    @Override
    public List<Saving> getAllSavings() {
        return new ArrayList<>(stored.values());
    }

    @Override
    public boolean hasSavings() {
        return !stored.isEmpty();
    }

    @Override
    public boolean applyTransaction(@NonNull String savingID, double amount, @NonNull TransactionType type,
                                    long date, @NonNull String note) {
        Saving existing = stored.get(savingID);
        if (existing == null || amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) return false;
        double delta = type == TransactionType.DEPOSIT ? amount : type == TransactionType.WITHDRAW ? -amount : 0;
        if (delta == 0) return false;
        adjustBalance(savingID, delta);
        transactions.add(new Transaction(nextTransactionID++, savingID, amount, type, date, note));
        return true;
    }

    @Override
    public boolean editTransaction(@NonNull Transaction edited) {
        int index = indexOf(edited.getSavingID(), edited.getID());
        if (index < 0) return false;
        adjustBalance(edited.getSavingID(), edited.getSignedAmount() - transactions.get(index).getSignedAmount());
        transactions.set(index, edited);
        return true;
    }

    @Override
    public boolean deleteTransaction(@NonNull String savingID, int transactionID) {
        int index = indexOf(savingID, transactionID);
        if (index < 0) return false;
        adjustBalance(savingID, -transactions.remove(index).getSignedAmount());
        return true;
    }

    private int indexOf(String savingID, int transactionID) {
        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            if (t.getID() == transactionID && t.getSavingID().equals(savingID)) return i;
        }
        return -1;
    }

    private void adjustBalance(String savingID, double delta) {
        Saving existing = stored.get(savingID);
        double result = Math.round((existing.getCurrentSaving() + delta) * 100) / 100.0;
        stored.put(savingID, existing.withCurrentSaving(result));
    }

    @NonNull
    @Override
    public List<Saving> importAll(@NonNull List<Saving> savings, @NonNull List<Transaction> incoming) {
        List<Saving> inserted = new ArrayList<>();
        for (Saving s : savings) {
            if (stored.containsKey(s.getID())) continue;
            stored.put(s.getID(), s);
            inserted.add(s);
        }
        for (Transaction t : incoming) {
            if (stored.containsKey(t.getSavingID()) && inserted.stream().anyMatch(s -> s.getID().equals(t.getSavingID()))) {
                transactions.add(t);
            }
        }
        return inserted;
    }
}
