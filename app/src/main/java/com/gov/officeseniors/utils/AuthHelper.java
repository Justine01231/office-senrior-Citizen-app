package com.gov.officeseniors.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.gov.officeseniors.models.AuthData;

public class AuthHelper {
    
    private static final String TAG = "AuthHelper";
    private static final String PREF_NAME = "office_seniors_auth";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_FIRST_NAME = "user_first_name";
    private static final String KEY_USER_LAST_NAME = "user_last_name";
    private static final String KEY_USER_POSITION = "user_position";
    private static final String KEY_IS_ACTIVE = "is_active";
    private static final String KEY_APPROVAL_STATUS = "approval_status";
    private static final String KEY_HAS_ASSIGNMENT = "has_assignment";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_EXPIRES_IN = "expires_in";
    private static final String KEY_LOGIN_TIME = "login_time";
    
    /**
     * Save authentication data after successful login/register
     */
    public static void saveAuthData(Context context, AuthData authData) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        editor.putString(KEY_ACCESS_TOKEN, authData.getAccessToken());
        editor.putString(KEY_REFRESH_TOKEN, authData.getRefreshToken());
        editor.putInt(KEY_USER_ID, authData.getUser().getId());
        editor.putString(KEY_USER_EMAIL, authData.getUser().getEmail());
        editor.putString(KEY_USER_ROLE, authData.getUser().getRole());
        editor.putString(KEY_USER_FIRST_NAME, authData.getUser().getFirstName());
        editor.putString(KEY_USER_LAST_NAME, authData.getUser().getLastName());
        editor.putString(KEY_USER_POSITION, authData.getUser().getPosition());
        editor.putBoolean(KEY_IS_ACTIVE, authData.getUser().isActive());
        editor.putString(KEY_APPROVAL_STATUS, authData.getUser().getApprovalStatus());
        editor.putBoolean(KEY_HAS_ASSIGNMENT, authData.getUser().hasAssignment());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_EXPIRES_IN, authData.getExpiresIn());
        editor.putLong(KEY_LOGIN_TIME, System.currentTimeMillis());
        
        editor.apply();
        
        Log.d(TAG, "Auth data saved for user: " + authData.getUser().getEmail());
    }
    
    /**
     * Check if user is currently logged in
     */
    public static boolean isLoggedIn(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false);
        Log.d(TAG, "isLoggedIn check - stored value: " + isLoggedIn);
        
        if (isLoggedIn) {
            // Check if token is expired
            long loginTime = prefs.getLong(KEY_LOGIN_TIME, 0);
            int expiresIn = prefs.getInt(KEY_EXPIRES_IN, 0);
            long currentTime = System.currentTimeMillis();
            
            // Convert expiresIn from seconds to milliseconds
            long expirationTime = loginTime + (expiresIn * 1000L);
            
            Log.d(TAG, "Token expiry check - loginTime: " + loginTime + ", expiresIn: " + expiresIn + 
                  ", currentTime: " + currentTime + ", expirationTime: " + expirationTime);
            
            if (currentTime >= expirationTime) {
                Log.d(TAG, "Token expired, logging out user");
                logout(context);
                return false;
            } else {
                long timeRemaining = expirationTime - currentTime;
                Log.d(TAG, "Token still valid - time remaining: " + (timeRemaining / 1000) + " seconds");
            }
        }
        
        return isLoggedIn;
    }
    
    /**
     * Get access token for API calls
     */
    public static String getAccessToken(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_ACCESS_TOKEN, null);
    }
    
    /**
     * Get current user ID
     */
    public static int getCurrentUserId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_USER_ID, -1);
    }
    
    /**
     * Get refresh token
     */
    public static String getRefreshToken(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_REFRESH_TOKEN, null);
    }
    
    /**
     * Get current user ID
     */
    public static int getUserId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_USER_ID, -1);
    }
    
    /**
     * Get current user email
     */
    public static String getUserEmail(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_EMAIL, null);
    }
    
    /**
     * Get current user role
     */
    public static String getUserRole(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_ROLE, null);
    }
    
    /**
     * Get current user's full name
     */
    public static String getUserFullName(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String firstName = prefs.getString(KEY_USER_FIRST_NAME, "");
        String lastName = prefs.getString(KEY_USER_LAST_NAME, "");
        
        if (firstName.isEmpty() && lastName.isEmpty()) {
            return "User";
        }
        
        return (firstName + " " + lastName).trim();
    }
    
    /**
     * Get current user's first name
     */
    public static String getCurrentUserFirstName(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_FIRST_NAME, "");
    }
    
    /**
     * Get current user's last name
     */
    public static String getCurrentUserLastName(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_LAST_NAME, "");
    }
    
    // Duplicate methods removed - using getCurrentUserFirstName and getCurrentUserLastName instead
    
    /**
     * Clear all auth data (for logout)
     */
    public static void clearAuthData(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        editor.clear();
        editor.apply();
        
        Log.d(TAG, "Auth data cleared");
    }
    
    /**
     * Update access token (for token refresh)
     */
    public static void updateAccessToken(Context context, String newAccessToken, int expiresIn) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        editor.putString(KEY_ACCESS_TOKEN, newAccessToken);
        editor.putInt(KEY_EXPIRES_IN, expiresIn);
        editor.putLong(KEY_LOGIN_TIME, System.currentTimeMillis());
        
        editor.apply();
        
        Log.d(TAG, "Access token updated");
    }
    
    /**
     * Logout user and clear all auth data
     */
    public static void logout(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        editor.clear();
        editor.apply();
        
        Log.d(TAG, "User logged out, auth data cleared");
    }
    
    /**
     * Get authorization header for API calls
     */
    public static String getAuthorizationHeader(Context context) {
        String token = getAccessToken(context);
        if (token != null) {
            return "Bearer " + token;
        }
        return null;
    }
    
    /**
     * Get current user's role
     */
    public static String getCurrentUserRole(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_ROLE, null);
    }
    
    /**
     * Get current user's name
     */
    public static String getCurrentUserName(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String firstName = prefs.getString(KEY_USER_FIRST_NAME, "");
        String lastName = prefs.getString(KEY_USER_LAST_NAME, "");
        
        if (firstName != null && !firstName.isEmpty()) {
            if (lastName != null && !lastName.isEmpty()) {
                return firstName + " " + lastName;
            }
            return firstName;
        }
        return "User";
    }
    
    /**
     * Get current user's position
     */
    public static String getCurrentUserPosition(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_POSITION, null);
    }
    
    /**
     * Check if current user is active (approved by admin)
     */
    public static boolean isUserActive(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_ACTIVE, false); // Default to false (pending)
    }
}
