package com.eipna.centsation.ui.adapters;

public enum SavingOperation {
    TRANSACTION,
    HISTORY,
    SHARE,
    ARCHIVE,
    UNARCHIVE,
    DELETE;

    private static SavingOperation[] operations;

    static {
        operations = values();
    }
}