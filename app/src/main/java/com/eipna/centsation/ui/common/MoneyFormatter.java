package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.repository.DisplaySettings;

import javax.inject.Inject;
import java.text.NumberFormat;

/** Formats amounts with the currency the user picked in settings. */
public class MoneyFormatter {

    private final DisplaySettings settings;
    // Not thread-safe; formatters are created per screen and used on the main thread only.
    private final NumberFormat numberFormat = NumberFormat.getInstance();

    @Inject
    public MoneyFormatter(DisplaySettings settings) {
        this.settings = settings;
    }

    @NonNull
    public String getSymbol() {
        return settings.getCurrency().SYMBOL;
    }

    public boolean isRightToLeft() {
        return Currency.isRTLCurrency(settings.getCurrency().CODE);
    }

    /** For example "$1,234.5": the symbol followed by the amount in the device's number format. */
    @NonNull
    public String format(double amount) {
        return getSymbol() + numberFormat.format(amount);
    }
}
