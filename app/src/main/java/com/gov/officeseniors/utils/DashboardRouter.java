package com.gov.officeseniors.utils;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.gov.officeseniors.AdminDashboardActivity;
import com.gov.officeseniors.LoginActivity;
import com.gov.officeseniors.MainActivity;
import com.gov.officeseniors.StaffDashboardActivity;

/**
 * Utility class to route users to appropriate dashboards based on their role and position
 */
public class DashboardRouter {
    
    private static final String TAG = "DashboardRouter";
    
    // Staff positions - Simplified unified roles (Benefits Specialist removed)
    public static final String POSITION_SENIOR_CARE_COORDINATOR = "Senior Care Coordinator";
    public static final String POSITION_PROGRAM_COORDINATOR = "Program Coordinator";
    public static final String POSITION_SOCIAL_WORKER = "Social Worker";
    
    /**
     * Route user to appropriate dashboard based on role and position
     * @param context Application context
     * @return Intent for the appropriate dashboard activity
     */
    public static Intent getAppropriateIntent(Context context) {
        if (!AuthHelper.isLoggedIn(context)) {
            Log.d(TAG, "User not logged in, routing to LoginActivity");
            return new Intent(context, LoginActivity.class);
        }
        
        String userRole = AuthHelper.getCurrentUserRole(context);
        String userPosition = AuthHelper.getCurrentUserPosition(context);
        
        Log.d(TAG, "Routing user - Role: " + userRole + ", Position: " + userPosition);
        
        if ("admin".equals(userRole)) {
            Log.d(TAG, "Routing to AdminDashboardActivity");
            return new Intent(context, AdminDashboardActivity.class);
        } else if ("senior".equals(userRole)) {
            Log.d(TAG, "Routing to MainActivity (Senior Dashboard)");
            return new Intent(context, MainActivity.class);
        } else if ("staff".equals(userRole)) {
            return getStaffDashboardIntent(context, userPosition);
        } else {
            Log.w(TAG, "Unknown role: " + userRole + ", routing to LoginActivity");
            return new Intent(context, LoginActivity.class);
        }
    }
    
    /**
     * Get appropriate staff dashboard based on position
     * All staff members now use the unified dashboard
     * @param context Application context
     * @param position Staff position
     * @return Intent for the appropriate staff dashboard
     */
    private static Intent getStaffDashboardIntent(Context context, String position) {
        Log.d(TAG, "Routing staff to unified StaffDashboardActivity with position: " + position);
        return new Intent(context, StaffDashboardActivity.class);
    }
    
    /**
     * Navigate to appropriate dashboard and clear activity stack
     * @param context Application context
     */
    public static void navigateToAppropriateActivity(Context context) {
        Intent intent = getAppropriateIntent(context);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
    
    /**
     * Check if user has access to specific dashboard
     * @param context Application context
     * @param requiredRole Required role for access
     * @param requiredPosition Required position for access (null if any position is allowed)
     * @return true if user has access, false otherwise
     */
    public static boolean hasAccess(Context context, String requiredRole, String requiredPosition) {
        if (!AuthHelper.isLoggedIn(context)) {
            return false;
        }
        
        String userRole = AuthHelper.getCurrentUserRole(context);
        String userPosition = AuthHelper.getCurrentUserPosition(context);
        
        // Check role
        if (!requiredRole.equals(userRole)) {
            return false;
        }
        
        // Check position (if required)
        if (requiredPosition != null && !requiredPosition.equals(userPosition)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Get dashboard title based on user role and position
     * @param context Application context
     * @return Dashboard title string
     */
    public static String getDashboardTitle(Context context) {
        String userRole = AuthHelper.getCurrentUserRole(context);
        String userPosition = AuthHelper.getCurrentUserPosition(context);
        
        if ("admin".equals(userRole)) {
            return "Admin Dashboard";
        } else if ("senior".equals(userRole)) {
            return "Senior Dashboard";
        } else if ("staff".equals(userRole)) {
            if (userPosition != null) {
                switch (userPosition) {
                    case POSITION_SENIOR_CARE_COORDINATOR:
                        return "Senior Care Coordinator Dashboard";
                    case POSITION_PROGRAM_COORDINATOR:
                        return "Program Coordinator Dashboard";
                    case POSITION_SOCIAL_WORKER:
                        return "Social Worker Dashboard";
                    default:
                        return "Staff Dashboard";
                }
            }
            return "Staff Dashboard";
        }
        
        return "Dashboard";
    }
}
