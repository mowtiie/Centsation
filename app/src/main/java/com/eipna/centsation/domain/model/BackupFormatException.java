package com.eipna.centsation.domain.model;

/** The file is not a backup this app can read. Nothing was imported. */
public class BackupFormatException extends Exception {

    public BackupFormatException(String message) {
        super(message);
    }

    public BackupFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
