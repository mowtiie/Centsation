package com.eipna.centsation.util;

import dagger.hilt.android.qualifiers.ApplicationContext;
import javax.inject.Inject;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;

import com.eipna.centsation.domain.model.Contrast;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.model.DateFormat;
import com.eipna.centsation.domain.model.Theme;
import com.eipna.centsation.domain.model.SortCriteria;

public class PreferenceUtil {

    private final SharedPreferences sharedPreferences;

    @Inject
    public PreferenceUtil(@ApplicationContext Context context) {
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
    }

    public boolean isDynamicColors() {
        return sharedPreferences.getBoolean("dynamic_colors", false);
    }

    public void setDynamicColors(boolean value) {
        sharedPreferences.edit().putBoolean("dynamic_colors", value).apply();
    }

    public String getTheme() {
        return sharedPreferences.getString("theme", Theme.SYSTEM.VALUE);
    }

    public void setTheme(String value) {
        sharedPreferences.edit().putString("theme", value).apply();
    }

    public String getCurrency() {
        return sharedPreferences.getString("currency", Currency.PHILIPPINE_PESO.CODE);
    }

    public void setCurrency(String value) {
        sharedPreferences.edit().putString("currency", value).apply();
    }

    public void setSortCriteria(String value) {
        sharedPreferences.edit().putString("sort_criteria", value).apply();
    }

    public String getSortCriteria() {
        return sharedPreferences.getString("sort_criteria", SortCriteria.NAME.getValue());
    }

    public void setSortOrder(boolean value) {
        sharedPreferences.edit().putBoolean("sort_order", value).apply();
    }

    public boolean getSortOrder() {
        return sharedPreferences.getBoolean("sort_order", true);
    }

    public String getContrast() {
        return sharedPreferences.getString("contrast", Contrast.LOW.VALUE);
    }

    public void setContrast(String value) {
        sharedPreferences.edit().putString("contrast", value).apply();
    }

    public void setDeadlineFormat(String value) {
        sharedPreferences.edit().putString("deadline_format", value).apply();
    }

    public String getDeadlineFormat() {
        return sharedPreferences.getString("deadline_format", DateFormat.MM_DD_YYYY.PATTERN);
    }

    public void setScreenPrivacy(boolean value) {
        sharedPreferences.edit().putBoolean("screen_privacy", value).apply();
    }

    public boolean isScreenPrivacyEnabled() {
        return sharedPreferences.getBoolean("screen_privacy", false);
    }
}