package com.eipna.centsation.domain.repository;

import androidx.annotation.NonNull;

import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.model.DateFormat;

/** How money and dates are shown. */
public interface DisplaySettings {

    @NonNull
    Currency getCurrency();

    @NonNull
    DateFormat getDateFormat();
}
