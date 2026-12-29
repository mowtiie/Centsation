package com.eipna.centsation.data.local;

import android.database.Cursor;
import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;

import static com.eipna.centsation.data.local.DbContract.*;

/** The only place a database row becomes a model object. */
final class CursorMappers {

    private CursorMappers() {
    }

    static Saving toSaving(Cursor cursor) {
        return new Saving(
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SAVING_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SAVING_NAME)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SAVING_CURRENT_SAVING)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_SAVING_GOAL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SAVING_NOTES)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SAVING_IS_ARCHIVED)) != 0,
                cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_SAVING_DEADLINE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SAVING_CURRENCY)));
    }

    /** Returns null for a row whose type string is not one this app writes, so one bad row cannot break the list. */
    @Nullable
    static Transaction toTransaction(Cursor cursor) {
        TransactionType type = TransactionType.fromValueOrNull(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_TYPE)));
        if (type == null) return null;
        return new Transaction(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_SAVING_ID)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_AMOUNT)),
                type,
                cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_NOTE)));
    }
}
