package com.example.personalfinancetracker.backend.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "finance_settings_prefs";
    
    // Keys
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_HIDE_BALANCE = "hide_balance";
    private static final String KEY_SECURITY_ENABLED = "security_enabled";
    private static final String KEY_REMINDER_ENABLED = "reminder_enabled";
    private static final String KEY_REMINDER_HOUR = "reminder_hour";
    private static final String KEY_REMINDER_MINUTE = "reminder_minute";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_IS_PREMIUM = "is_premium";

    private final SharedPreferences sharedPreferences;

    public PreferenceManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Login State
    public void setLoggedIn(boolean isLoggedIn) {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Premium State
    public void setPremium(boolean isPremium) {
        sharedPreferences.edit().putBoolean(KEY_IS_PREMIUM, isPremium).apply();
    }

    public boolean isPremium() {
        return sharedPreferences.getBoolean(KEY_IS_PREMIUM, false);
    }

    // Currency Logic
    public void setCurrency(String symbol) {
        sharedPreferences.edit().putString(KEY_CURRENCY, symbol).apply();
    }

    public String getCurrency() {
        return sharedPreferences.getString(KEY_CURRENCY, "$");
    }

    // Theme Logic
    public void setDarkMode(boolean isEnabled) {
        sharedPreferences.edit().putBoolean(KEY_DARK_MODE, isEnabled).apply();
    }

    public boolean isDarkMode() {
        return sharedPreferences.getBoolean(KEY_DARK_MODE, true);
    }

    // Language Logic
    public void setLanguage(String code) {
        sharedPreferences.edit().putString(KEY_LANGUAGE, code).apply();
    }

    public String getLanguage() {
        return sharedPreferences.getString(KEY_LANGUAGE, "en");
    }

    // Privacy Logic
    public void setHideBalance(boolean hide) {
        sharedPreferences.edit().putBoolean(KEY_HIDE_BALANCE, hide).apply();
    }

    public boolean isBalanceHidden() {
        return sharedPreferences.getBoolean(KEY_HIDE_BALANCE, false);
    }

    // Security Logic
    public void setSecurityEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(KEY_SECURITY_ENABLED, enabled).apply();
    }

    public boolean isSecurityEnabled() {
        return sharedPreferences.getBoolean(KEY_SECURITY_ENABLED, false);
    }

    // Reminder Logic
    public void setReminderEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(KEY_REMINDER_ENABLED, enabled).apply();
    }

    public boolean isReminderEnabled() {
        return sharedPreferences.getBoolean(KEY_REMINDER_ENABLED, false);
    }

    public void setReminderTime(int hour, int minute) {
        sharedPreferences.edit()
                .putInt(KEY_REMINDER_HOUR, hour)
                .putInt(KEY_REMINDER_MINUTE, minute)
                .apply();
    }

    public int getReminderHour() {
        return sharedPreferences.getInt(KEY_REMINDER_HOUR, 20); // 8 PM default
    }

    public int getReminderMinute() {
        return sharedPreferences.getInt(KEY_REMINDER_MINUTE, 0);
    }
}
