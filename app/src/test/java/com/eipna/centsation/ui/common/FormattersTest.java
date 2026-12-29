package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.model.DateFormat;
import com.eipna.centsation.domain.repository.DisplaySettings;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FormattersTest {

    private Locale previousLocale;
    private TimeZone previousZone;

    private static DisplaySettings settings(Currency currency, DateFormat format) {
        return new DisplaySettings() {
            @NonNull
            @Override
            public Currency getCurrency() {
                return currency;
            }

            @NonNull
            @Override
            public DateFormat getDateFormat() {
                return format;
            }
        };
    }

    @Before
    public void fixLocaleAndZone() {
        previousLocale = Locale.getDefault();
        previousZone = TimeZone.getDefault();
        Locale.setDefault(Locale.US);
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @After
    public void restore() {
        Locale.setDefault(previousLocale);
        TimeZone.setDefault(previousZone);
    }

    @Test
    public void money_putsTheSymbolBeforeTheAmount() {
        MoneyFormatter money = new MoneyFormatter(settings(Currency.fromCode("GBP"), DateFormat.MM_DD_YYYY));

        assertEquals("£", money.getSymbol(null));
        assertEquals("£1,234.5", money.format(1234.5, null));
        assertEquals("£0", money.format(0, null));
    }

    @Test
    public void money_putsSomeSymbolsAfterTheAmount() {
        MoneyFormatter money = new MoneyFormatter(settings(Currency.EURO, DateFormat.MM_DD_YYYY));

        assertEquals("1,234.5\u00a0€", money.format(1234.5, null));
        assertEquals("-5\u00a0€", money.format(-5, null));
    }

    @Test
    public void money_putsTheMinusSignFirst() {
        MoneyFormatter money = new MoneyFormatter(settings(Currency.fromCode("GBP"), DateFormat.MM_DD_YYYY));

        assertEquals("-£5", money.format(-5, null));
    }

    @Test
    public void money_usesTheSavingsOwnCurrencyOverTheSetting() {
        MoneyFormatter money = new MoneyFormatter(settings(Currency.fromCode("GBP"), DateFormat.MM_DD_YYYY));

        assertEquals("$5", money.format(5, "USD"));
        assertEquals("5\u00a0€", money.format(5, "EUR"));
    }

    @Test
    public void money_knowsWhichCurrenciesReadRightToLeft() {
        assertFalse(new MoneyFormatter(settings(Currency.fromCode("GBP"), DateFormat.MM_DD_YYYY)).isRightToLeft(null));
        assertTrue(new MoneyFormatter(settings(Currency.fromCode("SAR"), DateFormat.MM_DD_YYYY)).isRightToLeft(null));
    }

    @Test
    public void dates_followTheChosenFormat() {
        Calendar day = Calendar.getInstance();
        day.clear();
        day.set(2030, Calendar.JUNE, 15, 14, 5, 0);
        long millis = day.getTimeInMillis();

        assertEquals("06/15/2030", new DateFormatter(settings(Currency.PHILIPPINE_PESO, DateFormat.MM_DD_YYYY)).formatDeadline(millis));
        assertEquals("15/06/2030", new DateFormatter(settings(Currency.PHILIPPINE_PESO, DateFormat.DD_MM_YYYY)).formatDeadline(millis));
        assertEquals("2030/06/15", new DateFormatter(settings(Currency.PHILIPPINE_PESO, DateFormat.YYYY_MM_DD)).formatDeadline(millis));
    }

    @Test
    public void timestamps_includeTheTimeOfDay() {
        Calendar moment = Calendar.getInstance();
        moment.clear();
        moment.set(2030, Calendar.JUNE, 15, 14, 5, 0);

        DateFormatter dates = new DateFormatter(settings(Currency.PHILIPPINE_PESO, DateFormat.YYYY_MM_DD));

        assertEquals("06/15/2030 02:05 PM", dates.formatTimestamp(moment.getTimeInMillis()));
    }
}
