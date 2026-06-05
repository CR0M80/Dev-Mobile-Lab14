package com.example.securestoragelabjava.prefs;

import android.content.Context;
import android.content.SharedPreferences;

public final class AppPrefs {
    private static final String PREFS_NAME = "app_settings_prefs";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_APP_LANG = "app_language";
    private static final String KEY_APP_THEME = "app_theme";

    private final SharedPreferences prefs;

    public AppPrefs(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSettings(String name, String lang, String theme) {
        prefs.edit()
                .putString(KEY_USER_NAME, name)
                .putString(KEY_APP_LANG, lang)
                .putString(KEY_APP_THEME, theme)
                .apply();
    }

    public boolean saveSettingsSync(String name, String lang, String theme) {
        return prefs.edit()
                .putString(KEY_USER_NAME, name)
                .putString(KEY_APP_LANG, lang)
                .putString(KEY_APP_THEME, theme)
                .commit();
    }

    public Settings loadSettings() {
        return new Settings(
                prefs.getString(KEY_USER_NAME, ""),
                prefs.getString(KEY_APP_LANG, "fr"),
                prefs.getString(KEY_APP_THEME, "system")
        );
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    public static class Settings {
        public final String name;
        public final String lang;
        public final String theme;

        public Settings(String name, String lang, String theme) {
            this.name = name;
            this.lang = lang;
            this.theme = theme;
        }
    }
}
