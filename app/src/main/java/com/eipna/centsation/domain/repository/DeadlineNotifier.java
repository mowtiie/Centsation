package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;

/** Shows the user that a deadline has arrived. */
public interface DeadlineNotifier {

    /** Safe to call repeatedly. */
    void createChannel();

    void notifyDeadline(@NonNull String savingID, @NonNull String savingName);
}
