package com.eipna.centsation.data;

import static org.junit.Assert.assertEquals;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.eipna.centsation.data.local.CentsationDatabase;
import com.eipna.centsation.data.local.DbContract;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Opens a database written by the first release and checks that upgrading keeps every row. */
@RunWith(AndroidJUnit4.class)
public class DatabaseUpgradeTest {

    private static final String TEST_DB = "upgrade_test.db";
    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(TEST_DB);
    }

    @After
    public void tearDown() {
        context.deleteDatabase(TEST_DB);
    }

    private void createVersion1Database() {
        try (SQLiteDatabase db = context.openOrCreateDatabase(TEST_DB, Context.MODE_PRIVATE, null)) {
            db.execSQL("CREATE TABLE savings(id TEXT PRIMARY KEY, name TEXT NOT NULL, current_saving REAL NOT NULL, goal REAL NOT NULL, notes TEXT, is_archived INTEGER NOT NULL, deadline INTEGER);");
            db.execSQL("CREATE TABLE transactions(id INTEGER PRIMARY KEY AUTOINCREMENT, saving_id TEXT NOT NULL, amount REAL NOT NULL, type TEXT NOT NULL, date INTEGER NOT NULL, "
                    + "FOREIGN KEY (saving_id) REFERENCES savings(id) ON DELETE CASCADE);");
            ContentValues saving = new ContentValues();
            saving.put("id", "a");
            saving.put("name", "Trip");
            saving.put("current_saving", 12.5);
            saving.put("goal", 100.0);
            saving.put("is_archived", 0);
            db.insert("savings", null, saving);
            ContentValues transaction = new ContentValues();
            transaction.put("saving_id", "a");
            transaction.put("amount", 12.5);
            transaction.put("type", "Created");
            transaction.put("date", 1L);
            db.insert("transactions", null, transaction);
            db.setVersion(1);
        }
    }

    private int count(SQLiteDatabase db, String sql) {
        try (Cursor cursor = db.rawQuery(sql, null)) {
            cursor.moveToFirst();
            return cursor.getInt(0);
        }
    }

    @Test
    public void upgradeFromVersion1_keepsRowsAndAddsTheIndex() {
        createVersion1Database();

        CentsationDatabase helper = new CentsationDatabase(context, TEST_DB);
        try {
            SQLiteDatabase db = helper.getReadableDatabase();

            assertEquals(DbContract.DATABASE_VERSION, db.getVersion());
            assertEquals(1, count(db, "SELECT COUNT(*) FROM savings"));
            assertEquals(1, count(db, "SELECT COUNT(*) FROM transactions"));
            assertEquals(1, count(db, "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name = '" + DbContract.INDEX_TRANSACTION_SAVING_DATE + "'"));
        } finally {
            helper.close();
        }
    }

    @Test
    public void upgradeFromVersion1_addsTheCurrencyAndNoteColumns() {
        createVersion1Database();

        assertNewColumnsAreEmptyAfterUpgrade();
    }

    @Test
    public void upgradeFromVersion2_addsTheCurrencyAndNoteColumns() {
        createVersion1Database();
        try (SQLiteDatabase db = context.openOrCreateDatabase(TEST_DB, Context.MODE_PRIVATE, null)) {
            db.execSQL("CREATE INDEX " + DbContract.INDEX_TRANSACTION_SAVING_DATE + " ON transactions(saving_id, date)");
            db.setVersion(2);
        }

        assertNewColumnsAreEmptyAfterUpgrade();
    }

    private void assertNewColumnsAreEmptyAfterUpgrade() {
        CentsationDatabase helper = new CentsationDatabase(context, TEST_DB);
        try {
            SQLiteDatabase db = helper.getReadableDatabase();

            assertEquals(DbContract.DATABASE_VERSION, db.getVersion());
            assertEquals(1, count(db, "SELECT COUNT(*) FROM savings WHERE currency IS NULL AND current_saving = 12.5"));
            assertEquals(1, count(db, "SELECT COUNT(*) FROM transactions WHERE note IS NULL AND amount = 12.5"));
        } finally {
            helper.close();
        }
    }

    @Test
    public void freshDatabase_hasTheIndexToo() {
        CentsationDatabase helper = new CentsationDatabase(context, TEST_DB);
        try {
            SQLiteDatabase db = helper.getReadableDatabase();

            assertEquals(1, count(db, "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name = '" + DbContract.INDEX_TRANSACTION_SAVING_DATE + "'"));
        } finally {
            helper.close();
        }
    }
}
