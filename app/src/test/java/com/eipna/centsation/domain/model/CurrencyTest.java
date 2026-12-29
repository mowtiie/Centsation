package com.eipna.centsation.domain.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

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
    public void symbolAfterAmount_onlyWhereCustomary() {
        assertTrue(Currency.isSymbolAfterAmount("EUR"));
        assertTrue(Currency.isSymbolAfterAmount("PLN"));
        assertFalse(Currency.isSymbolAfterAmount("USD"));
        assertFalse(Currency.isSymbolAfterAmount("PHP"));
        assertFalse(Currency.isSymbolAfterAmount("JPY"));
    }

    @Test
    public void namesAndCodes_haveSameLengthAsEnum() {
        assertEquals(Currency.values().length, Currency.getNames().length);
        assertEquals(Currency.values().length, Currency.getCodes().length);
    }

    /** The settings list stores only the code, so two entries with one code could not be told apart. */
    @Test
    public void codes_areUnique() {
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String code : Currency.getCodes()) {
            assertTrue("duplicate code " + code, seen.add(code));
        }
    }

    @Test
    public void mergedCurrencies_stillResolveWithTheSameSymbolAsBefore() {
        assertEquals("FCFA", Currency.getSymbol("XAF"));
        assertEquals("CFA", Currency.getSymbol("XOF"));
        assertEquals("€", Currency.getSymbol("EUR"));
        assertEquals("Ft", Currency.getSymbol("HUF"));
        assertEquals("$", Currency.getSymbol("XCD"));
        assertEquals("$", Currency.getSymbol("AUD"));
        assertEquals("West African CFA Franc", Currency.fromCode("XOF").NAME);
    }

    @Test
    public void solomonIslandsDollar_hasItsOwnCode() {
        assertEquals("Solomon Islands Dollar", Currency.fromCode("SBD").NAME);
        assertEquals("Australian Dollar", Currency.fromCode("AUD").NAME);
    }
}
