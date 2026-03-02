package com.gov.officeseniors.utils;

import android.content.Context;

public class RoleManager {
    
    public enum Role {
        ADMIN, STAFF, SENIOR, FAMILY
    }
    
    public static Role getCurrentUserRole(Context context) {
        String roleString = AuthHelper.getUserRole(context);
        if (roleString == null) {
            return Role.SENIOR; // Default role
        }
        
        try {
            return Role.valueOf(roleString.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Role.SENIOR; // Default role if invalid
        }
    }
    
    public static boolean canCreateSeniors(Context context) {
        Role role = getCurrentUserRole(context);
        return role == Role.ADMIN || role == Role.STAFF;
    }
    
    public static boolean canEditAllSeniors(Context context) {
        Role role = getCurrentUserRole(context);
        return role == Role.ADMIN || role == Role.STAFF;
    }
    
    public static boolean canDeleteSeniors(Context context) {
        Role role = getCurrentUserRole(context);
        return role == Role.ADMIN;
    }
    
    public static boolean canViewAllSeniors(Context context) {
        Role role = getCurrentUserRole(context);
        return role == Role.ADMIN || role == Role.STAFF || role == Role.FAMILY;
    }
    
    public static boolean isAdmin(Context context) {
        return getCurrentUserRole(context) == Role.ADMIN;
    }
    
    public static boolean isStaff(Context context) {
        return getCurrentUserRole(context) == Role.STAFF;
    }
    
    public static boolean isSenior(Context context) {
        return getCurrentUserRole(context) == Role.SENIOR;
    }
    
    public static boolean isFamily(Context context) {
        return getCurrentUserRole(context) == Role.FAMILY;
    }
    
    public static String getRoleDisplayName(Context context) {
        Role role = getCurrentUserRole(context);
        switch (role) {
            case ADMIN:
                return "Administrator";
            case STAFF:
                return "Staff Member";
            case SENIOR:
                return "Senior Citizen";
            case FAMILY:
                return "Family Member";
            default:
                return "User";
        }
    }
}
