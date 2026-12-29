package com.eipna.centsation.data.repository;

import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.eipna.centsation.data.local.CentsationDatabase;
import com.eipna.centsation.data.local.SavingDao;
import com.eipna.centsation.data.local.TransactionDao;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.repository.SavingRepository;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Singleton
public class SavingRepositoryImpl implements SavingRepository {

    private final CentsationDatabase database;
    private final SavingDao savingDao;
    private final TransactionDao transactionDao;

    @Inject
    public SavingRepositoryImpl(CentsationDatabase database, SavingDao savingDao, TransactionDao transactionDao) {
        this.database = database;
        this.savingDao = savingDao;
        this.transactionDao = transactionDao;
    }

    @Override
    public boolean create(@NonNull Saving saving) {
        SQLiteDatabase db = database.getWritableDatabase();
        db.beginTransaction();
        try {
            if (!savingDao.insert(saving)) return false;
            if (!transactionDao.insert(newTransaction(saving.getID(), saving.getCurrentSaving(), TransactionType.CREATED))) return false;
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void update(@NonNull Saving saving) {
        savingDao.update(saving);
    }

    @Override
    public void delete(@NonNull String savingID) {
        savingDao.delete(savingID);
    }

    @Nullable
    @Override
    public Saving getSaving(@NonNull String savingID) {
        return savingDao.get(savingID);
    }

    @NonNull
    @Override
    public List<Saving> getSavings(boolean archived) {
        return savingDao.getByArchived(archived);
    }

    @NonNull
    @Override
    public List<Saving> getAllSavings() {
        return savingDao.getAll();
    }

    @Override
    public boolean hasSavings() {
        return savingDao.hasAny();
    }

    @Override
    public boolean applyTransaction(@NonNull String savingID, double amount, @NonNull TransactionType type,
                                    long date, @NonNull String note) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) return false;
        double delta;
        if (type == TransactionType.DEPOSIT) delta = amount;
        else if (type == TransactionType.WITHDRAW) delta = -amount;
        else return false;

        SQLiteDatabase db = database.getWritableDatabase();
        db.beginTransaction();
        try {
            if (!savingDao.adjustBalance(savingID, delta)) return false;
            if (!transactionDao.insert(new Transaction(Transaction.NEW_ID, savingID, amount, type, date, note))) return false;
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public boolean editTransaction(@NonNull Transaction edited) {
        SQLiteDatabase db = database.getWritableDatabase();
        db.beginTransaction();
        try {
            Transaction stored = transactionDao.get(edited.getID());
            if (stored == null || !stored.getSavingID().equals(edited.getSavingID())) return false;
            if (!transactionDao.update(edited)) return false;
            if (!savingDao.adjustBalance(edited.getSavingID(), edited.getSignedAmount() - stored.getSignedAmount())) return false;
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public boolean deleteTransaction(@NonNull String savingID, int transactionID) {
        SQLiteDatabase db = database.getWritableDatabase();
        db.beginTransaction();
        try {
            Transaction stored = transactionDao.get(transactionID);
            if (stored == null || !stored.getSavingID().equals(savingID)) return false;
            if (!transactionDao.delete(transactionID)) return false;
            if (!savingDao.adjustBalance(savingID, -stored.getSignedAmount())) return false;
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    @NonNull
    @Override
    public List<Saving> importAll(@NonNull List<Saving> savings, @NonNull List<Transaction> transactions) {
        List<Saving> inserted = new ArrayList<>();
        Set<String> insertedIds = new HashSet<>();

        SQLiteDatabase db = database.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Saving saving : savings) {
                if (savingDao.exists(saving.getID())) continue;
                if (!savingDao.insert(saving)) throw new SQLException("Could not import saving " + saving.getID());
                inserted.add(saving);
                insertedIds.add(saving.getID());
            }
            for (Transaction transaction : transactions) {
                if (insertedIds.contains(transaction.getSavingID())
                        && !transactionDao.insert(transaction)) {
                    throw new SQLException("Could not import a transaction of saving " + transaction.getSavingID());
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return inserted;
    }

    private static Transaction newTransaction(String savingID, double amount, TransactionType type) {
        return new Transaction(Transaction.NEW_ID, savingID, Math.abs(amount), type, System.currentTimeMillis());
    }
}
