package com.eipna.centsation.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Base class for receivers annotated with @AndroidEntryPoint. Hilt's generated subclass injects
 * the receiver in onReceive and then calls super.onReceive; javac refuses a super call to the
 * abstract BroadcastReceiver method, so this gives it an empty body to call.
 */
public abstract class HiltBroadcastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Intentionally empty: subclasses do the work after calling super.onReceive.
    }
}
