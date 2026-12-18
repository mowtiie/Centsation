package com.eipna.centsation.ui.common;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.eipna.centsation.R;
import com.eipna.centsation.domain.model.AmountValidator;

/** Turns validation results into the text shown under a field. */
public final class ValidationMessages {

    private ValidationMessages() {
    }

    @StringRes
    public static int of(AmountValidator.Error error) {
        switch (error) {
            case REQUIRED:
                return R.string.field_error_required;
            case NOT_POSITIVE:
                return R.string.field_error_not_positive;
            case NEGATIVE:
                return R.string.field_error_negative_saving;
            case TOO_LARGE:
                return R.string.field_error_too_large;
            case INVALID_NUMBER:
            default:
                return R.string.field_error_invalid_number;
        }
    }

    /** The error text for a field, or null when the result is valid (which clears the error). */
    @Nullable
    public static String of(Context context, AmountValidator.Result result) {
        return result.isValid() ? null : context.getString(of(result.getError()));
    }
}
