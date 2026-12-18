package com.eipna.centsation.ui.common;

import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.StyleRes;
import androidx.appcompat.app.AppCompatDelegate;

import com.eipna.centsation.R;
import com.eipna.centsation.domain.model.Contrast;
import com.eipna.centsation.domain.model.Theme;
import com.eipna.centsation.domain.repository.AppearanceSettings;
import com.google.android.material.color.DynamicColors;

import javax.inject.Inject;

/** The one place that turns the saved theme, contrast and dynamic-color choices into UI state. */
public class ThemeApplier {

    private final AppearanceSettings settings;

    @Inject
    public ThemeApplier(AppearanceSettings settings) {
        this.settings = settings;
    }

    /** Call after super.onCreate and before setContentView. */
    public void apply(@NonNull Activity activity) {
        applyNightMode(settings.getTheme());
        activity.setTheme(styleFor(settings.getContrast()));
        if (settings.isDynamicColors()) DynamicColors.applyToActivityIfAvailable(activity);
    }

    public static void applyNightMode(@NonNull Theme theme) {
        AppCompatDelegate.setDefaultNightMode(nightModeFor(theme));
    }

    public static int nightModeFor(@NonNull Theme theme) {
        switch (theme) {
            case LIGHT:
                return AppCompatDelegate.MODE_NIGHT_NO;
            case DARK:
                return AppCompatDelegate.MODE_NIGHT_YES;
            case BATTERY:
                return AppCompatDelegate.MODE_NIGHT_AUTO_BATTERY;
            case SYSTEM:
            default:
                return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
    }

    @StyleRes
    public static int styleFor(@NonNull Contrast contrast) {
        switch (contrast) {
            case MEDIUM:
                return R.style.Theme_Centsation_MediumContrast;
            case HIGH:
                return R.style.Theme_Centsation_HighContrast;
            case LOW:
            default:
                return R.style.Theme_Centsation;
        }
    }
}
