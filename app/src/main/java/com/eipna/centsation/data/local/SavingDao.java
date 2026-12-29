package com.eipna.centsation.data.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Saving;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;

import static com.eipna.centsation.data.local.DbContract.*;

/** Raw SQL for the savings table. Callers wrap multi-step work in a database transaction. */
@Singleton
public class SavingDao {

    private final CentsationDatabase helper;

    @Inject
    public SavingDao(CentsationDatabase helper) {
        this.helper = helper;
    }

    SQLiteDatabase db() {
        return helper.getWritableDatabase();
    }

    public boolean insert(Saving saving) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SAVING_ID, saving.getID());
        values.put(COLUMN_SAVING_NAME, saving.getName());
        values.put(COLUMN_SAVING_CURRENT_SAVING, saving.getCurrentSaving());
        values.put(COLUMN_SAVING_GOAL, saving.getGoal());
        values.put(COLUMN_SAVING_NOTES, saving.getNotes());
        values.put(COLUMN_SAVING_IS_ARCHIVED, saving.isArchived() ? 1 : 0);
        values.put(COLUMN_SAVING_DEADLINE, saving.getDeadline());
        values.put(COLUMN_SAVING_CURRENCY, saving.getCurrencyCode());
        return db().insert(TABLE_SAVING, null, values) != -1;
    }

    /** Updates every column except the balance, which only {@link #adjustBalance} changes. */
    public void update(Saving saving) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SAVING_NAME, saving.getName());
        values.put(COLUMN_SAVING_GOAL, saving.getGoal());
        values.put(COLUMN_SAVING_NOTES, saving.getNotes());
        values.put(COLUMN_SAVING_IS_ARCHIVED, saving.isArchived() ? 1 : 0);
        values.put(COLUMN_SAVING_DEADLINE, saving.getDeadline());
        values.put(COLUMN_SAVING_CURRENCY, saving.getCurrencyCode());
        db().update(TABLE_SAVING, values, COLUMN_SAVING_ID + " = ?", new String[]{saving.getID()});
    }

    public void delete(String savingID) {
        db().delete(TABLE_SAVING, COLUMN_SAVING_ID + " = ?", new String[]{savingID});
    }

    public boolean exists(String savingID) {
        try (Cursor cursor = db().rawQuery("SELECT 1 FROM " + TABLE_SAVING + " WHERE " + COLUMN_SAVING_ID + " = ?", new String[]{savingID})) {
            return cursor.moveToFirst();
        }
    }

    public boolean hasAny() {
        try (Cursor cursor = db().rawQuery("SELECT 1 FROM " + TABLE_SAVING + " LIMIT 1", null)) {
            return cursor.moveToFirst();
        }
    }

    @Nullable
    public Saving get(String savingID) {
        try (Cursor cursor = db().rawQuery("SELECT * FROM " + TABLE_SAVING + " WHERE " + COLUMN_SAVING_ID + " = ?", new String[]{savingID})) {
            return cursor.moveToFirst() ? CursorMappers.toSaving(cursor) : null;
        }
    }

    public List<Saving> getByArchived(boolean archived) {
        try (Cursor cursor = db().rawQuery("SELECT * FROM " + TABLE_SAVING + " WHERE " + COLUMN_SAVING_IS_ARCHIVED + " = ?", new String[]{archived ? "1" : "0"})) {
            return readAll(cursor);
        }
    }

    public List<Saving> getAll() {
        try (Cursor cursor = db().rawQuery("SELECT * FROM " + TABLE_SAVING, null)) {
            return readAll(cursor);
        }
    }

    /**
     * Applies a signed change to the stored balance in one statement, so concurrent callers
     * cannot overwrite each other. The result is rounded to cents so errors do not build up. The
     * balance may go below zero.
     *
     * @return true if exactly one row was updated
     */
    public boolean adjustBalance(String savingID, double delta) {
        String sql = "UPDATE " + TABLE_SAVING + " SET " + COLUMN_SAVING_CURRENT_SAVING + " = ROUND(" + COLUMN_SAVING_CURRENT_SAVING + " + ?, 2) WHERE " +
                COLUMN_SAVING_ID + " = ?";
        try (SQLiteStatement statement = db().compileStatement(sql)) {
            statement.bindDouble(1, delta);
            statement.bindString(2, savingID);
            return statement.executeUpdateDelete() == 1;
        }
    }

    private static List<Saving> readAll(Cursor cursor) {
        List<Saving> list = new ArrayList<>(cursor.getCount());
        while (cursor.moveToNext()) {
            list.add(CursorMappers.toSaving(cursor));
        }
        return list;
    }
}
