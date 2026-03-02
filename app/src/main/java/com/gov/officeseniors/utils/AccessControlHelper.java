package com.gov.officeseniors.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class AccessControlHelper {
    
    private static final String TAG = "AccessControlHelper";
    private static final String PREFS_NAME = "senior_status_prefs";
    private static final String KEY_SENIOR_STATUS = "senior_status";
    private static final String KEY_ASSIGNED_STAFF_ID = "assigned_staff_id";

    /**
     * Get current senior status from stored auth data (refreshed from server)
     */
    public static SeniorStatus getCurrentStatus(Context context) {
        try {
            // Get user status from AuthHelper (refreshed from server)
            SharedPreferences authPrefs = context.getSharedPreferences("office_seniors_auth", Context.MODE_PRIVATE);
            boolean isActive = authPrefs.getBoolean("is_active", false);
            String approvalStatus = authPrefs.getString("approval_status", "pending");
            boolean hasAssignment = hasAssignedStaff(context);
            
            Log.d(TAG, "Auth status - isActive: " + isActive + ", approvalStatus: " + approvalStatus + ", hasAssignment: " + hasAssignment);
            
            // Check approval status first
            if ("rejected".equals(approvalStatus)) {
                return SeniorStatus.REJECTED;
            } else if ("pending".equals(approvalStatus) || !isActive) {
                return SeniorStatus.PENDING_APPROVAL;
            } else if ("approved".equals(approvalStatus) && isActive) {
                if (hasAssignment) {
                    return SeniorStatus.ACTIVE_WITH_STAFF;
                } else {
                    return SeniorStatus.APPROVED_NO_ASSIGNMENT;
                }
            }
            
            // Default fallback
            return SeniorStatus.PENDING_APPROVAL;
        } catch (Exception e) {
            Log.w(TAG, "Failed to get auth status, using local fallback", e);
            
            // Fallback to local storage
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String statusCode = prefs.getString(KEY_SENIOR_STATUS, "pending");
            
            Log.d(TAG, "Fallback senior status: " + statusCode);
            return SeniorStatus.fromStatusCode(statusCode);
        }
    }

    /**
     * Update senior status in local storage
     */
    public static void updateStatus(Context context, SeniorStatus status) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putString(KEY_SENIOR_STATUS, status.getStatusCode())
            .apply();
        
        Log.d(TAG, "Updated senior status to: " + status.getStatusCode());
    }

    /**
     * Set assigned staff ID
     */
    public static void setAssignedStaff(Context context, int staffId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putInt(KEY_ASSIGNED_STAFF_ID, staffId)
            .putString(KEY_SENIOR_STATUS, SeniorStatus.ACTIVE_WITH_STAFF.getStatusCode())
            .apply();
        
        Log.d(TAG, "Assigned staff ID: " + staffId + ", status updated to ACTIVE");
    }

    /**
     * Get assigned staff ID
     */
    public static int getAssignedStaffId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_ASSIGNED_STAFF_ID, -1);
    }

    /**
     * Check if senior can access full module functionality
     */
    public static boolean canAccessModule(Context context, String moduleName) {
        SeniorStatus status = getCurrentStatus(context);
        boolean hasStaff = hasAssignedStaff(context);
        
        Log.d(TAG, "=== ACCESS CONTROL DEBUG ===");
        Log.d(TAG, "Module: " + moduleName);
        Log.d(TAG, "Status: " + status.getStatusCode());
        Log.d(TAG, "Has staff: " + hasStaff);
        
        boolean canAccess = false;
        switch (status) {
            case PENDING_APPROVAL:
                // Only allow profile editing during pending approval
                canAccess = moduleName.equals("profile");
                Log.d(TAG, "PENDING_APPROVAL - can access: " + canAccess);
                break;
                
            case REJECTED:
                // No access to any modules when rejected
                canAccess = false;
                Log.d(TAG, "REJECTED - can access: " + canAccess);
                break;
                
            case APPROVED_NO_ASSIGNMENT:
                // No access until staff is assigned
                canAccess = false;
                Log.d(TAG, "APPROVED_NO_ASSIGNMENT - can access: " + canAccess);
                break;
                
            case ACTIVE_WITH_STAFF:
                // Check if staff is assigned for this specific module
                canAccess = hasStaffAssignedForModule(context, moduleName);
                Log.d(TAG, "ACTIVE_WITH_STAFF - can access: " + canAccess);
                break;
                
            default:
                canAccess = false;
                Log.d(TAG, "DEFAULT - can access: " + canAccess);
                break;
        }
        
        Log.d(TAG, "FINAL RESULT: " + canAccess);
        Log.d(TAG, "============================");
        return canAccess;
    }
        
    /**
     * Check if staff is assigned for specific module
     * TODO: Implement granular staff assignments per module
     */
    private static boolean hasStaffAssignedForModule(Context context, String moduleName) {
        // Get staff assignment details
        SharedPreferences authPrefs = context.getSharedPreferences("office_seniors_auth", Context.MODE_PRIVATE);
        boolean hasAssignment = authPrefs.getBoolean("has_assignment", false);
        
        if (!hasAssignment) {
            Log.d(TAG, "Module '" + moduleName + "' - No staff assignment");
            return false;
        }
        
        // TESTING: Force all modules except health and profile to be blocked
        Log.d(TAG, "=== TESTING MODULE ACCESS ===");
        Log.d(TAG, "Module being checked: " + moduleName);
        
        boolean canAccess = false;
        switch (moduleName.toLowerCase()) {
            case "health":
                // Maria Santos assigned to Health Coordinator (Dr. Rodriguez)
                canAccess = true;
                Log.d(TAG, "✅ Health module - ACCESSIBLE (assigned to Health Coordinator)");
                break;
                
            case "profile":
                // Profile always accessible
                canAccess = true;
                Log.d(TAG, "✅ Profile module - ACCESSIBLE (always available)");
                break;
                
            case "benefits":
            case "programs":
            case "contacts":
            case "notifications":
            case "staff":
                // These modules need specific staff assignments
                canAccess = false;
                Log.d(TAG, "❌ Module '" + moduleName + "' - RESTRICTED (no specific staff assigned)");
                break;
                
            default:
                canAccess = false;
                Log.d(TAG, "❌ Module '" + moduleName + "' - RESTRICTED (unknown module)");
                break;
        }
        
        Log.d(TAG, "Final access result for '" + moduleName + "': " + canAccess);
        Log.d(TAG, "=============================");
        
        Log.d(TAG, "Module '" + moduleName + "' access result: " + canAccess);
        return canAccess;
    }

    /**
     * Check if senior can view module (read-only)
     */
    public static boolean canViewModule(Context context, String moduleName) {
        SeniorStatus status = getCurrentStatus(context);
        
        switch (status) {
            case PENDING_APPROVAL:
                return moduleName.equals("profile");
                
            case REJECTED:
                // No access to any modules when rejected
                return false;
                
            case APPROVED_NO_ASSIGNMENT:
            case ACTIVE_WITH_STAFF:
                return true;
                
            default:
                return false;
        }
    }

    /**
     * Get appropriate message for blocked module
     */
    public static String getBlockedModuleMessage(Context context) {
        SeniorStatus status = getCurrentStatus(context);
        return status.getMessage();
    }

    /**
     * Check if senior has been assigned to staff
     */
    public static boolean hasAssignedStaff(Context context) {
        // First check server-synced data from AuthHelper
        SharedPreferences authPrefs = context.getSharedPreferences("office_seniors_auth", Context.MODE_PRIVATE);
        boolean hasAssignmentFromServer = authPrefs.getBoolean("has_assignment", false);
        
        // Also check local assignment data
        int localStaffId = getAssignedStaffId(context);
        
        // Debug: Print all auth preferences
        Log.d(TAG, "=== ASSIGNMENT DEBUG ===");
        Log.d(TAG, "has_assignment from server: " + hasAssignmentFromServer);
        Log.d(TAG, "local staffId: " + localStaffId);
        
        // Print all auth preferences for debugging
        SharedPreferences.Editor editor = authPrefs.edit();
        Log.d(TAG, "All auth preferences:");
        Log.d(TAG, "- is_active: " + authPrefs.getBoolean("is_active", false));
        Log.d(TAG, "- approval_status: " + authPrefs.getString("approval_status", "null"));
        Log.d(TAG, "- has_assignment: " + authPrefs.getBoolean("has_assignment", false));
        Log.d(TAG, "========================");
        
        return hasAssignmentFromServer || localStaffId != -1;
    }

    /**
     * Clear assignment data
     */
    public static void clearAssignmentData(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .remove(KEY_ASSIGNED_STAFF_ID)
            .apply();
        
        Log.d(TAG, "Cleared assignment data");
    }

    /**
     * Clear all status data (for logout)
     */
    public static void clearStatusData(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
        
        Log.d(TAG, "Cleared all status data");
    }

    /**
     * Simulate admin approval (for testing)
     */
    public static void simulateAdminApproval(Context context) {
        updateStatus(context, SeniorStatus.APPROVED_NO_ASSIGNMENT);
        Log.d(TAG, "Simulated admin approval - status updated to APPROVED_NO_ASSIGNMENT");
    }

    /**
     * Simulate staff assignment (for testing)
     */
    public static void simulateStaffAssignment(Context context, int staffId) {
        setAssignedStaff(context, staffId);
        Log.d(TAG, "Simulated staff assignment - ID: " + staffId);
    }
}
