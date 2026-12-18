package com.eipna.centsation.domain.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Stored preference strings must keep working across updates, and bad values must fall back safely. */
public class SettingsEnumsTest {

    @Test
    public void theme_storedValuesRoundTrip() {
        for (Theme theme : Theme.values()) assertEquals(theme, Theme.fromValue(theme.VALUE));
        assertEquals("System Default", Theme.SYSTEM.VALUE);
        assertEquals("Battery Saving", Theme.BATTERY.VALUE);
        assertEquals("Light", Theme.LIGHT.VALUE);
        assertEquals("Dark", Theme.DARK.VALUE);
    }

    @Test
    public void theme_unknownFallsBackToSystem() {
        assertEquals(Theme.SYSTEM, Theme.fromValue(null));
        assertEquals(Theme.SYSTEM, Theme.fromValue("Sepia"));
    }

    @Test
    public void contrast_storedValuesRoundTrip() {
        for (Contrast contrast : Contrast.values()) assertEquals(contrast, Contrast.fromValue(contrast.VALUE));
        assertEquals("contrast_low", Contrast.LOW.VALUE);
        assertEquals("contrast_medium", Contrast.MEDIUM.VALUE);
        assertEquals("contrast_high", Contrast.HIGH.VALUE);
    }

    @Test
    public void contrast_unknownFallsBackToLow() {
        assertEquals(Contrast.LOW, Contrast.fromValue(null));
        assertEquals(Contrast.LOW, Contrast.fromValue("contrast_extreme"));
    }

    @Test
    public void dateFormat_storedPatternsRoundTrip() {
        for (DateFormat format : DateFormat.values()) assertEquals(format, DateFormat.fromPattern(format.PATTERN));
        assertEquals("MM/dd/yyyy", DateFormat.MM_DD_YYYY.PATTERN);
    }

    @Test
    public void dateFormat_unknownFallsBackToMonthDayYear() {
        assertEquals(DateFormat.MM_DD_YYYY, DateFormat.fromPattern(null));
        assertEquals(DateFormat.MM_DD_YYYY, DateFormat.fromPattern("yy"));
    }

    @Test
    public void currency_fromCode_findsKnownAndFallsBackToPeso() {
        assertEquals("GBP", Currency.fromCode("GBP").CODE);
        assertEquals(Currency.PHILIPPINE_PESO, Currency.fromCode(null));
        assertEquals(Currency.PHILIPPINE_PESO, Currency.fromCode("???"));
        assertEquals("PHP", Currency.PHILIPPINE_PESO.CODE);
    }
}
