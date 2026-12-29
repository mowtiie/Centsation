package com.eipna.centsation.data.backup;

import androidx.annotation.NonNull;
import com.eipna.centsation.domain.model.BackupData;
import com.eipna.centsation.domain.model.BackupFormatException;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.model.Saving;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.model.TransactionType;
import com.eipna.centsation.domain.model.UnsupportedBackupVersionException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

import static com.eipna.centsation.data.local.DbContract.*;

/**
 * Converts between {@link BackupData} and the backup JSON text. No Android or storage code, so it
 * is fully unit-testable.
 *
 * <p>Format history: version 1 had no "version" key. Version 2 adds it and is otherwise
 * identical. Version 3 adds the optional "currency" of a saving and "note" of a history entry;
 * older app versions refuse it rather than silently dropping them. The keys are the table and
 * column names and must not change.
 */
public class BackupJsonSerializer {

    public static final int CURRENT_VERSION = 3;
    public static final String KEY_VERSION = "version";

    @Inject
    public BackupJsonSerializer() {
    }

    @NonNull
    public String serialize(@NonNull BackupData data) {
        try {
            JSONArray savings = new JSONArray();
            for (Saving saving : data.getSavings()) {
                JSONObject obj = new JSONObject();
                obj.put(COLUMN_SAVING_ID, saving.getID());
                obj.put(COLUMN_SAVING_NAME, saving.getName());
                obj.put(COLUMN_SAVING_CURRENT_SAVING, saving.getCurrentSaving());
                obj.put(COLUMN_SAVING_GOAL, saving.getGoal());
                obj.put(COLUMN_SAVING_NOTES, saving.getNotes());
                obj.put(COLUMN_SAVING_IS_ARCHIVED, saving.isArchived() ? 1 : 0);
                obj.put(COLUMN_SAVING_DEADLINE, saving.getDeadline());
                if (saving.getCurrencyCode() != null) obj.put(COLUMN_SAVING_CURRENCY, saving.getCurrencyCode());
                savings.put(obj);
            }

            JSONArray transactions = new JSONArray();
            for (Transaction transaction : data.getTransactions()) {
                JSONObject obj = new JSONObject();
                obj.put(COLUMN_TRANSACTION_ID, transaction.getID());
                obj.put(COLUMN_TRANSACTION_SAVING_ID, transaction.getSavingID());
                obj.put(COLUMN_TRANSACTION_AMOUNT, transaction.getAmount());
                obj.put(COLUMN_TRANSACTION_TYPE, transaction.getType().getValue());
                obj.put(COLUMN_TRANSACTION_DATE, transaction.getDate());
                if (!transaction.getNote().isEmpty()) obj.put(COLUMN_TRANSACTION_NOTE, transaction.getNote());
                transactions.put(obj);
            }

            JSONObject root = new JSONObject();
            root.put(KEY_VERSION, CURRENT_VERSION);
            root.put(TABLE_SAVING, savings);
            root.put(TABLE_TRANSACTION, transactions);
            return root.toString();
        } catch (JSONException e) {
            // Only reachable for a NaN or infinite amount, which the app never stores.
            throw new IllegalArgumentException("Backup data cannot be written as JSON", e);
        }
    }

    /**
     * @throws UnsupportedBackupVersionException if the file is from a newer app version
     * @throws BackupFormatException             if the text is not a readable backup; a saving that
     *                                           cannot be read rejects the whole file, while an unreadable
     *                                           history entry is skipped and counted
     */
    @NonNull
    public BackupData parse(@NonNull String json) throws BackupFormatException {
        JSONObject root;
        try {
            root = new JSONObject(json);
        } catch (JSONException e) {
            throw new BackupFormatException("The file is not valid JSON", e);
        }

        int version = root.optInt(KEY_VERSION, 1);
        if (version > CURRENT_VERSION) throw new UnsupportedBackupVersionException(version);
        if (version < 1) throw new BackupFormatException("Invalid backup version " + version);

        JSONArray savingArray = root.optJSONArray(TABLE_SAVING);
        JSONArray transactionArray = root.optJSONArray(TABLE_TRANSACTION);
        if (savingArray == null || transactionArray == null) {
            throw new BackupFormatException("The file is missing the savings or transactions list");
        }

        List<Saving> savings = new ArrayList<>(savingArray.length());
        for (int i = 0; i < savingArray.length(); i++) {
            savings.add(parseSaving(savingArray, i));
        }

        List<Transaction> transactions = new ArrayList<>(transactionArray.length());
        int skipped = 0;
        for (int i = 0; i < transactionArray.length(); i++) {
            Transaction transaction = parseTransactionOrNull(transactionArray, i);
            if (transaction == null) skipped++;
            else transactions.add(transaction);
        }
        return new BackupData(savings, transactions, skipped);
    }

    private static Saving parseSaving(JSONArray array, int index) throws BackupFormatException {
        try {
            JSONObject obj = array.getJSONObject(index);
            String id = obj.getString(COLUMN_SAVING_ID);
            if (id.trim().isEmpty()) throw new BackupFormatException("Saving " + index + " has no ID");

            double current = obj.getDouble(COLUMN_SAVING_CURRENT_SAVING);
            double goal = obj.getDouble(COLUMN_SAVING_GOAL);
            if (!isFinite(current) || !isFinite(goal)) {
                throw new BackupFormatException("Saving " + index + " has an invalid amount");
            }

            return new Saving(
                    id,
                    obj.getString(COLUMN_SAVING_NAME),
                    current,
                    goal,
                    obj.optString(COLUMN_SAVING_NOTES, ""),
                    obj.getInt(COLUMN_SAVING_IS_ARCHIVED) != 0,
                    obj.optLong(COLUMN_SAVING_DEADLINE, Saving.NO_DEADLINE),
                    parseCurrency(obj));
        } catch (JSONException e) {
            throw new BackupFormatException("Saving " + index + " is unreadable", e);
        }
    }

    /** Returns null for an entry that cannot be used, so one bad history row does not block a restore. */
    private static Transaction parseTransactionOrNull(JSONArray array, int index) {
        try {
            JSONObject obj = array.getJSONObject(index);
            TransactionType type = TransactionType.fromValueOrNull(obj.getString(COLUMN_TRANSACTION_TYPE));
            double amount = obj.getDouble(COLUMN_TRANSACTION_AMOUNT);
            if (type == null || !isFinite(amount) || amount < 0) return null;
            return new Transaction(
                    Transaction.NEW_ID,
                    obj.getString(COLUMN_TRANSACTION_SAVING_ID),
                    amount,
                    type,
                    obj.getLong(COLUMN_TRANSACTION_DATE),
                    obj.isNull(COLUMN_TRANSACTION_NOTE) ? "" : obj.optString(COLUMN_TRANSACTION_NOTE));
        } catch (JSONException e) {
            return null;
        }
    }

    /** A currency this version does not know falls back to the app's setting. */
    private static String parseCurrency(JSONObject obj) {
        String code = obj.optString(COLUMN_SAVING_CURRENCY, "");
        return Currency.isKnownCode(code) ? code : null;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}
