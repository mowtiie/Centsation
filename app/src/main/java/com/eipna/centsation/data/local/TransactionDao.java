package com.eipna.centsation.data.local;

import static com.eipna.centsation.data.local.DbContract.*;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.eipna.centsation.data.transaction.Transaction;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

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
        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANSACTION_SAVING_ID, transaction.getSavingID());
        values.put(COLUMN_TRANSACTION_AMOUNT, transaction.getAmount());
        values.put(COLUMN_TRANSACTION_TYPE, transaction.getType());
        values.put(COLUMN_TRANSACTION_DATE, transaction.getDate());
        return db().insert(TABLE_TRANSACTION, null, values) != -1;
    }

    public List<Transaction> getForSaving(String savingID) {
        String query = "SELECT * FROM " + TABLE_TRANSACTION + " WHERE " + COLUMN_TRANSACTION_SAVING_ID + " = ? ORDER BY " + COLUMN_TRANSACTION_DATE + " DESC";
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
            list.add(CursorMappers.toTransaction(cursor));
        }
        return list;
    }
}
