package com.gov.officeseniors.utils;

public enum SeniorStatus {
    PENDING_APPROVAL("pending", "⏳ Pending Approval", 
        "Your registration is being reviewed by our admin team. You'll be notified once approved."),
    
    REJECTED("rejected", "❌ Registration Declined", 
        "Your registration has been declined. Please contact the Office of Seniors for assistance.\n\nCall: (555) 123-4567\nEmail: admin@office.gov"),
    
    APPROVED_NO_ASSIGNMENT("approved", "👥 Awaiting Assignment", 
        "Staff Assignment Required\n\nPlease contact your administrator to be assigned to a case worker before accessing this feature.\n\nCall: (555) 123-4567\nEmail: admin@office.gov"),
    
    ACTIVE_WITH_STAFF("active", "✅ Active", 
        "Welcome! You can now manage your records with your assigned case worker.");

    private final String statusCode;
    private final String displayName;
    private final String message;

    SeniorStatus(String statusCode, String displayName, String message) {
        this.statusCode = statusCode;
        this.displayName = displayName;
        this.message = message;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getMessage() {
        return message;
    }

    public static SeniorStatus fromStatusCode(String statusCode) {
        for (SeniorStatus status : values()) {
            if (status.statusCode.equals(statusCode)) {
                return status;
            }
        }
        return PENDING_APPROVAL; // default
    }

    public boolean canAccessModules() {
        return this == ACTIVE_WITH_STAFF;
    }

    public boolean canViewModules() {
        return this == APPROVED_NO_ASSIGNMENT || this == ACTIVE_WITH_STAFF;
    }

    public boolean isPendingApproval() {
        return this == PENDING_APPROVAL;
    }
    
    public boolean isRejected() {
        return this == REJECTED;
    }
    
    public boolean canCompleteProfile() {
        return this == PENDING_APPROVAL || this == APPROVED_NO_ASSIGNMENT || this == ACTIVE_WITH_STAFF;
    }
}
