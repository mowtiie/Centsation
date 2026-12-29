package com.eipna.centsation.data.local;

/** Table and column names. The only place SQL identifiers are defined. */
public final class DbContract {

    private DbContract() {
    }

    public static final String DATABASE_NAME = "centsation.db";
    public static final int DATABASE_VERSION = 3;

    public static final String TABLE_SAVING = "savings";
    public static final String COLUMN_SAVING_ID = "id";
    public static final String COLUMN_SAVING_NAME = "name";
    public static final String COLUMN_SAVING_CURRENT_SAVING = "current_saving";
    public static final String COLUMN_SAVING_GOAL = "goal";
    public static final String COLUMN_SAVING_NOTES = "notes";
    public static final String COLUMN_SAVING_IS_ARCHIVED = "is_archived";
    public static final String COLUMN_SAVING_DEADLINE = "deadline";
    /** Null when the saving follows the currency chosen in settings. */
    public static final String COLUMN_SAVING_CURRENCY = "currency";

    public static final String TABLE_TRANSACTION = "transactions";
    public static final String COLUMN_TRANSACTION_ID = "id";
    public static final String COLUMN_TRANSACTION_SAVING_ID = "saving_id";
    public static final String COLUMN_TRANSACTION_AMOUNT = "amount";
    public static final String COLUMN_TRANSACTION_TYPE = "type";
    public static final String COLUMN_TRANSACTION_DATE = "date";
    public static final String COLUMN_TRANSACTION_NOTE = "note";
    public static final String INDEX_TRANSACTION_SAVING_DATE = "idx_transactions_saving_date";
}
