package com.gov.officeseniors.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsHelper {
    
    private static final String PREFS_NAME = "OfficeOfSeniorsPrefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_NOTIFICATIONS = "notifications";
    private static final String KEY_AUTO_REFRESH = "auto_refresh";
    private static final String KEY_CONFIRM_DELETE = "confirm_delete";
    
    private final SharedPreferences prefs;
    
    public SettingsHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    // Dark Mode
    public boolean isDarkModeEnabled() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }
    
    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }
    
    // Notifications
    public boolean areNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }
    
    public void setNotifications(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }
    
    // Auto Refresh
    public boolean isAutoRefreshEnabled() {
        return prefs.getBoolean(KEY_AUTO_REFRESH, true);
    }
    
    public void setAutoRefresh(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_REFRESH, enabled).apply();
    }
    
    // Confirm Delete
    public boolean isConfirmDeleteEnabled() {
        return prefs.getBoolean(KEY_CONFIRM_DELETE, true);
    }
    
    public void setConfirmDelete(boolean enabled) {
        prefs.edit().putBoolean(KEY_CONFIRM_DELETE, enabled).apply();
    }
}
