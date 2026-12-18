package com.eipna.centsation.domain.model;

/** The backup was written by a newer version of the app than this one. */
public class UnsupportedBackupVersionException extends BackupFormatException {

    private final int version;

    public UnsupportedBackupVersionException(int version) {
        super("Unsupported backup version " + version);
        this.version = version;
    }

    public int getVersion() {
        return version;
    }
}
