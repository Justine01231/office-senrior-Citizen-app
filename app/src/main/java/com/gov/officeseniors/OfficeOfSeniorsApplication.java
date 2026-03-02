package com.gov.officeseniors;

import android.app.Application;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;
import com.gov.officeseniors.utils.ApiClient;

public class OfficeOfSeniorsApplication extends Application {
    
    private static final String PREFS_NAME = "OfficeOfSeniorsPrefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize API client
        ApiClient.init(this);
        
        // Apply saved dark mode setting on app startup
        applyDarkModeSetting();
    }
    
    private void applyDarkModeSetting() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
