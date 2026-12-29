package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.repository.DisplaySettings;
import com.google.android.material.textfield.TextInputLayout;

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

    /** Puts the symbol on the customary side of an amount field. */
    public void applySymbol(@NonNull TextInputLayout field) {
        boolean after = isSymbolAfterAmount();
        field.setPrefixText(after ? null : getSymbol());
        field.setSuffixText(after ? getSymbol() : null);
    }

    /**
     * The amount in the device's number format with the symbol on its customary side, for example
     * "$1,234.5", "-$5" or "1,234.5 €".
     */
    @NonNull
    public String format(double amount) {
        String sign = amount < 0 ? "-" : "";
        String number = numberFormat.format(Math.abs(amount));
        return isSymbolAfterAmount()
                ? sign + number + '\u00a0' + getSymbol()
                : sign + getSymbol() + number;
    }

    private boolean isSymbolAfterAmount() {
        return Currency.isSymbolAfterAmount(settings.getCurrency().CODE);
    }
}
