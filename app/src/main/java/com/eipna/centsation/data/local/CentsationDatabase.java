package com.eipna.centsation.data.local;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.NonNull;

import static com.eipna.centsation.data.local.DbContract.*;

/**
 * The single SQLite helper for the whole app. Provided as a singleton by Hilt and never closed:
 * one shared connection removes the lock contention that came from many short-lived helpers.
 */
public class CentsationDatabase extends SQLiteOpenHelper {

    public CentsationDatabase(@NonNull Context context) {
        this(context, DATABASE_NAME);
    }

    public CentsationDatabase(@NonNull Context context, @NonNull String name) {
        super(context, name, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SAVING + "(" +
                COLUMN_SAVING_ID + " TEXT PRIMARY KEY, " +
                COLUMN_SAVING_NAME + " TEXT NOT NULL, " +
                COLUMN_SAVING_CURRENT_SAVING + " REAL NOT NULL, " +
                COLUMN_SAVING_GOAL + " REAL NOT NULL, " +
                COLUMN_SAVING_NOTES + " TEXT, " +
                COLUMN_SAVING_IS_ARCHIVED + " INTEGER NOT NULL, " +
                COLUMN_SAVING_DEADLINE + " INTEGER, " +
                COLUMN_SAVING_CURRENCY + " TEXT);");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_TRANSACTION + "(" +
                COLUMN_TRANSACTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TRANSACTION_SAVING_ID + " TEXT NOT NULL, " +
                COLUMN_TRANSACTION_AMOUNT + " REAL NOT NULL, " +
                COLUMN_TRANSACTION_TYPE + " TEXT NOT NULL, " +
                COLUMN_TRANSACTION_DATE + " INTEGER NOT NULL, " +
                COLUMN_TRANSACTION_NOTE + " TEXT, " +
                "FOREIGN KEY (" + COLUMN_TRANSACTION_SAVING_ID + ") REFERENCES " + TABLE_SAVING + "(" + COLUMN_SAVING_ID + ") ON DELETE CASCADE);");

        createTransactionIndex(db);
    }

    /** Serves the history query and the cascade delete, which both look rows up by saving. */
    private static void createTransactionIndex(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS " + INDEX_TRANSACTION_SAVING_DATE + " ON " + TABLE_TRANSACTION +
                "(" + COLUMN_TRANSACTION_SAVING_ID + ", " + COLUMN_TRANSACTION_DATE + ");");
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    /**
     * Stepwise migrations only. Never drop user tables here: add one
     * {@code if (oldVersion < N)} block per DATABASE_VERSION bump.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createTransactionIndex(db);
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_SAVING + " ADD COLUMN " + COLUMN_SAVING_CURRENCY + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_TRANSACTION + " ADD COLUMN " + COLUMN_TRANSACTION_NOTE + " TEXT");
        }
    }
}
