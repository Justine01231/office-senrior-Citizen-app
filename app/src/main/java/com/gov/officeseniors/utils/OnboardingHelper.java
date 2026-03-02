package com.gov.officeseniors.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class OnboardingHelper {
    
    private static final String PREF_NAME = "onboarding_prefs";
    private static final String KEY_FIRST_TIME = "is_first_time";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    
    /**
     * Check if this is the first time the app is launched
     */
    public static boolean isFirstTime(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_FIRST_TIME, true);
    }
    
    /**
     * Mark that the app has been launched before
     */
    public static void setFirstTimeLaunched(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_FIRST_TIME, false).apply();
    }
    
    /**
     * Check if user has completed onboarding (seen welcome screen)
     */
    public static boolean hasCompletedOnboarding(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }
    
    /**
     * Alias for hasCompletedOnboarding - for compatibility
     */
    public static boolean isOnboardingCompleted(Context context) {
        return hasCompletedOnboarding(context);
    }
    
    /**
     * Mark onboarding as completed
     */
    public static void setOnboardingCompleted(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).apply();
    }
    
    /**
     * Reset onboarding state (for testing or clear data)
     */
    public static void resetOnboarding(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
    
    /**
     * Check if we should show welcome screen
     * For development: always show welcome
     * For production: show only if first time or not completed onboarding
     */
    public static boolean shouldShowWelcome(Context context) {
        // Check if this is a debug build (development)
        boolean isDebugBuild = (context.getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        
        if (isDebugBuild) {
            // Development: Always show welcome screen when running from Android Studio
            return !AuthHelper.isLoggedIn(context);
        } else {
            // Production: Show welcome only if first time or onboarding not completed
            return isFirstTime(context) || !hasCompletedOnboarding(context);
        }
    }
}
