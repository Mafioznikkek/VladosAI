package com.ggmk.practice.kalenikov.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsManager {
    private static final String PREF_NAME = "vlados_settings";
    private static final String KEY_NIGHT_MODE = "night_mode";
    
    private static SettingsManager instance;
    private final SharedPreferences sharedPreferences;

    private SettingsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SettingsManager getInstance(Context context) {
        if (instance == null) {
            instance = new SettingsManager(context.getApplicationContext());
        }
        return instance;
    }

    public void setNightMode(boolean isEnabled) {
        sharedPreferences.edit().putBoolean(KEY_NIGHT_MODE, isEnabled).apply();
    }

    public boolean isNightMode() {
        return sharedPreferences.getBoolean(KEY_NIGHT_MODE, false);
    }
}
