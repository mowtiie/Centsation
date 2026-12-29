package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.repository.DisplaySettings;
import com.google.android.material.textfield.TextInputLayout;

import javax.inject.Inject;
import java.text.NumberFormat;

/**
 * Formats amounts in a saving's own currency. A null currency code means the saving has none, so
 * the one the user picked in settings is used.
 */
public class MoneyFormatter {

    private final DisplaySettings settings;
    // Not thread-safe; formatters are created per screen and used on the main thread only.
    private final NumberFormat numberFormat = NumberFormat.getInstance();

    @Inject
    public MoneyFormatter(DisplaySettings settings) {
        this.settings = settings;
    }

    @NonNull
    public String getSymbol(@Nullable String currencyCode) {
        return currency(currencyCode).SYMBOL;
    }

    public boolean isRightToLeft(@Nullable String currencyCode) {
        return Currency.isRTLCurrency(currency(currencyCode).CODE);
    }

    /** Puts the symbol on the customary side of an amount field. */
    public void applySymbol(@NonNull TextInputLayout field, @Nullable String currencyCode) {
        boolean after = Currency.isSymbolAfterAmount(currency(currencyCode).CODE);
        field.setPrefixText(after ? null : getSymbol(currencyCode));
        field.setSuffixText(after ? getSymbol(currencyCode) : null);
    }

    /**
     * The amount in the device's number format with the symbol on its customary side, for example
     * "$1,234.5", "-$5" or "1,234.5 €".
     */
    @NonNull
    public String format(double amount, @Nullable String currencyCode) {
        String sign = amount < 0 ? "-" : "";
        String number = numberFormat.format(Math.abs(amount));
        return Currency.isSymbolAfterAmount(currency(currencyCode).CODE)
                ? sign + number + '\u00a0' + getSymbol(currencyCode)
                : sign + getSymbol(currencyCode) + number;
    }

    private Currency currency(@Nullable String currencyCode) {
        return currencyCode == null ? settings.getCurrency() : Currency.fromCode(currencyCode);
    }
}
