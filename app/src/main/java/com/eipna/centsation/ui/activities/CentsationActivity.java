package com.eipna.centsation.ui.activities;

import android.os.Bundle;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.eipna.centsation.domain.repository.AppearanceSettings;
import com.eipna.centsation.domain.repository.DisplaySettings;
import com.eipna.centsation.ui.common.ThemeApplier;

import javax.inject.Inject;

/**
 * Base class for every screen that follows the user's appearance settings. Subclasses must be
 * annotated with @AndroidEntryPoint so the fields below are injected.
 */
public abstract class CentsationActivity extends AppCompatActivity {

    @Inject
    protected AppearanceSettings appearanceSettings;

    @Inject
    protected DisplaySettings displaySettings;

    @Inject
    protected ThemeApplier themeApplier;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (appearanceSettings.isScreenPrivacyEnabled()) {
            getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
            );
        }

        themeApplier.apply(this);
    }
}
