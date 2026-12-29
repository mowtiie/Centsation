package com.eipna.centsation.data.preferences;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;
import com.eipna.centsation.domain.model.Contrast;
import com.eipna.centsation.domain.model.Currency;
import com.eipna.centsation.domain.model.DateFormat;
import com.eipna.centsation.domain.model.HistorySort;
import com.eipna.centsation.domain.model.SortCriteria;
import com.eipna.centsation.domain.model.Theme;
import com.eipna.centsation.domain.repository.AppearanceSettings;
import com.eipna.centsation.domain.repository.DisplaySettings;
import com.eipna.centsation.domain.repository.SortSettings;
import dagger.hilt.android.qualifiers.ApplicationContext;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Backs all three settings interfaces with the default SharedPreferences file, the same one the
 * settings screen writes to. The keys and stored values must not change: existing installs have
 * them saved.
 */
@Singleton
public class SharedPreferencesSettings implements AppearanceSettings, DisplaySettings, SortSettings {

    private static final String KEY_THEME = "theme";
    private static final String KEY_CONTRAST = "contrast";
    private static final String KEY_DYNAMIC_COLORS = "dynamic_colors";
    private static final String KEY_SCREEN_PRIVACY = "screen_privacy";
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_DEADLINE_FORMAT = "deadline_format";
    private static final String KEY_SORT_CRITERIA = "sort_criteria";
    private static final String KEY_SORT_ORDER = "sort_order";
    private static final String KEY_HISTORY_SORT_CRITERIA = "history_sort_criteria";
    private static final String KEY_HISTORY_SORT_ORDER = "history_sort_order";

    private final SharedPreferences preferences;

    @Inject
    public SharedPreferencesSettings(@ApplicationContext Context context) {
        this.preferences = PreferenceManager.getDefaultSharedPreferences(context);
    }

    @NonNull
    @Override
    public Theme getTheme() {
        return Theme.fromValue(preferences.getString(KEY_THEME, null));
    }

    @NonNull
    @Override
    public Contrast getContrast() {
        return Contrast.fromValue(preferences.getString(KEY_CONTRAST, null));
    }

    @Override
    public boolean isDynamicColors() {
        return preferences.getBoolean(KEY_DYNAMIC_COLORS, false);
    }

    @Override
    public boolean isScreenPrivacyEnabled() {
        return preferences.getBoolean(KEY_SCREEN_PRIVACY, false);
    }

    @NonNull
    @Override
    public Currency getCurrency() {
        return Currency.fromCode(preferences.getString(KEY_CURRENCY, null));
    }

    @NonNull
    @Override
    public DateFormat getDateFormat() {
        return DateFormat.fromPattern(preferences.getString(KEY_DEADLINE_FORMAT, null));
    }

    @NonNull
    @Override
    public SortCriteria getSortCriteria() {
        return SortCriteria.fromValue(preferences.getString(KEY_SORT_CRITERIA, null));
    }

    @Override
    public void setSortCriteria(@NonNull SortCriteria criteria) {
        preferences.edit().putString(KEY_SORT_CRITERIA, criteria.getValue()).apply();
    }

    @Override
    public boolean isSortAscending() {
        return preferences.getBoolean(KEY_SORT_ORDER, true);
    }

    @Override
    public void setSortAscending(boolean ascending) {
        preferences.edit().putBoolean(KEY_SORT_ORDER, ascending).apply();
    }

    @NonNull
    @Override
    public HistorySort getHistorySort() {
        return HistorySort.fromValue(preferences.getString(KEY_HISTORY_SORT_CRITERIA, null));
    }

    @Override
    public void setHistorySort(@NonNull HistorySort sort) {
        preferences.edit().putString(KEY_HISTORY_SORT_CRITERIA, sort.getValue()).apply();
    }

    @Override
    public boolean isHistoryAscending() {
        return preferences.getBoolean(KEY_HISTORY_SORT_ORDER, false);
    }

    @Override
    public void setHistoryAscending(boolean ascending) {
        preferences.edit().putBoolean(KEY_HISTORY_SORT_ORDER, ascending).apply();
    }
}
