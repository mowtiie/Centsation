package com.eipna.centsation.domain.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class CurrencyTest {

    @Test
    public void getSymbol_knownCode_returnsSymbol() {
        assertEquals("£", Currency.getSymbol("GBP"));
    }

    @Test
    public void getSymbol_unknownCode_returnsNull() {
        assertNull(Currency.getSymbol("???"));
    }

    @Test
    public void namesAndCodes_haveSameLengthAsEnum() {
        assertEquals(Currency.values().length, Currency.getNames().length);
        assertEquals(Currency.values().length, Currency.getCodes().length);
    }

    /**
     * Known defect (audit B15): several currencies share a code, so the settings ListPreference,
     * which stores only the code, cannot tell them apart. Pinned here so a new duplicate is noticed.
     */
    @Test
    public void duplicateCodes_areTheKnownSet() {
        java.util.Set<String> seen = new java.util.HashSet<>();
        java.util.Set<String> duplicates = new java.util.TreeSet<>();
        for (String code : Currency.getCodes()) {
            if (!seen.add(code)) duplicates.add(code);
        }
        assertEquals(new java.util.TreeSet<>(java.util.Arrays.asList("AUD", "EUR", "HUF", "XAF", "XCD", "XOF")), duplicates);
    }

    @Test
    public void duplicateCodes_shareOneSymbol() {
        assertEquals("FCFA", Currency.getSymbol("XAF"));
        assertEquals("CFA", Currency.getSymbol("XOF"));
    }
}
