package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.Contrast;
import com.eipna.centsation.domain.model.Theme;

/** How the app looks and whether it hides its content from screenshots. */
public interface AppearanceSettings {

    @NonNull
    Theme getTheme();

    @NonNull
    Contrast getContrast();

    boolean isDynamicColors();

    boolean isScreenPrivacyEnabled();
}
