package com.example.tura.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class PreferencesManager {

    private static final String PREFS_NAME = "tura_prefs";

    private static final String KEY_THEME = "theme_mode";
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_VIEW_MODE = "default_view_mode";
    private static final String KEY_SORT_ORDER = "default_sort_order";

    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";

    public static final String FONT_SMALL = "small";
    public static final String FONT_NORMAL = "normal";
    public static final String FONT_LARGE = "large";

    public static final String VIEW_LIST = "list";
    public static final String VIEW_GRID = "grid";

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getThemeMode() {
        return prefs.getString(KEY_THEME, THEME_SYSTEM);
    }

    public void setThemeMode(String mode) {
        prefs.edit().putString(KEY_THEME, mode).apply();
        applyTheme(mode);
    }

    public void applySavedTheme() {
        applyTheme(getThemeMode());
    }

    public static void applyTheme(String mode) {
        if (THEME_LIGHT.equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (THEME_DARK.equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    public String getFontSize() {
        return prefs.getString(KEY_FONT_SIZE, FONT_NORMAL);
    }

    public void setFontSize(String size) {
        prefs.edit().putString(KEY_FONT_SIZE, size).apply();
    }

    public float getFontScale() {
        String size = getFontSize();
        if (FONT_SMALL.equals(size)) {
            return 0.88f;
        } else if (FONT_LARGE.equals(size)) {
            return 1.16f;
        }
        return 1.0f;
    }

    public String getDefaultViewMode() {
        return prefs.getString(KEY_VIEW_MODE, VIEW_LIST);
    }

    public void setDefaultViewMode(String viewMode) {
        prefs.edit().putString(KEY_VIEW_MODE, viewMode).apply();
    }

    public boolean isDefaultGridMode() {
        return VIEW_GRID.equals(getDefaultViewMode());
    }

    public String getDefaultSortOrder() {
        return prefs.getString(KEY_SORT_ORDER, CatalogRepository.SORT_TITLE_ASC);
    }

    public void setDefaultSortOrder(String sortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER, sortOrder).apply();
    }
}
