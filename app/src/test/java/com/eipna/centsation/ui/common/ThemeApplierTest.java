package com.eipna.centsation.ui.common;

import static org.junit.Assert.assertEquals;

import androidx.appcompat.app.AppCompatDelegate;

import com.eipna.centsation.R;
import com.eipna.centsation.domain.model.Contrast;
import com.eipna.centsation.domain.model.Theme;

import org.junit.Test;

public class ThemeApplierTest {

    @Test
    public void nightMode_matchesEachTheme() {
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, ThemeApplier.nightModeFor(Theme.SYSTEM));
        assertEquals(AppCompatDelegate.MODE_NIGHT_AUTO_BATTERY, ThemeApplier.nightModeFor(Theme.BATTERY));
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, ThemeApplier.nightModeFor(Theme.LIGHT));
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, ThemeApplier.nightModeFor(Theme.DARK));
    }

    @Test
    public void style_matchesEachContrast() {
        assertEquals(R.style.Theme_Centsation, ThemeApplier.styleFor(Contrast.LOW));
        assertEquals(R.style.Theme_Centsation_MediumContrast, ThemeApplier.styleFor(Contrast.MEDIUM));
        assertEquals(R.style.Theme_Centsation_HighContrast, ThemeApplier.styleFor(Contrast.HIGH));
    }
}
