package com.eipna.centsation.ui.saving;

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