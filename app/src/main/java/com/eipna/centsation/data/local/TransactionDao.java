package com.eipna.centsation.data.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Transaction;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;

import static com.eipna.centsation.data.local.DbContract.*;

/** Raw SQL for the transactions table. */
@Singleton
public class TransactionDao {

    private final CentsationDatabase helper;

    @Inject
    public TransactionDao(CentsationDatabase helper) {
        this.helper = helper;
    }

    private SQLiteDatabase db() {
        return helper.getWritableDatabase();
    }

    public boolean insert(Transaction transaction) {
        ContentValues values = values(transaction);
        values.put(COLUMN_TRANSACTION_SAVING_ID, transaction.getSavingID());
        return db().insert(TABLE_TRANSACTION, null, values) != -1;
    }

    /** Updates everything about the entry except which saving it belongs to. */
    public boolean update(Transaction transaction) {
        return db().update(TABLE_TRANSACTION, values(transaction), COLUMN_TRANSACTION_ID + " = ?",
                new String[]{String.valueOf(transaction.getID())}) == 1;
    }

    public boolean delete(int transactionID) {
        return db().delete(TABLE_TRANSACTION, COLUMN_TRANSACTION_ID + " = ?",
                new String[]{String.valueOf(transactionID)}) == 1;
    }

    @Nullable
    public Transaction get(int transactionID) {
        String query = "SELECT * FROM " + TABLE_TRANSACTION + " WHERE " + COLUMN_TRANSACTION_ID + " = ?";
        try (Cursor cursor = db().rawQuery(query, new String[]{String.valueOf(transactionID)})) {
            return cursor.moveToFirst() ? CursorMappers.toTransaction(cursor) : null;
        }
    }

    private static ContentValues values(Transaction transaction) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANSACTION_AMOUNT, transaction.getAmount());
        values.put(COLUMN_TRANSACTION_TYPE, transaction.getType().getValue());
        values.put(COLUMN_TRANSACTION_DATE, transaction.getDate());
        values.put(COLUMN_TRANSACTION_NOTE, transaction.getNote());
        return values;
    }

    public List<Transaction> getForSaving(String savingID) {
        String query = "SELECT * FROM " + TABLE_TRANSACTION + " WHERE " + COLUMN_TRANSACTION_SAVING_ID + " = ? ORDER BY " + COLUMN_TRANSACTION_DATE + " DESC, " + COLUMN_TRANSACTION_ID + " DESC";
        try (Cursor cursor = db().rawQuery(query, new String[]{savingID})) {
            return readAll(cursor);
        }
    }

    public List<Transaction> getAll() {
        try (Cursor cursor = db().rawQuery("SELECT * FROM " + TABLE_TRANSACTION, null)) {
            return readAll(cursor);
        }
    }

    private static List<Transaction> readAll(Cursor cursor) {
        List<Transaction> list = new ArrayList<>(cursor.getCount());
        while (cursor.moveToNext()) {
            Transaction transaction = CursorMappers.toTransaction(cursor);
            if (transaction != null) list.add(transaction);
        }
        return list;
    }
}
