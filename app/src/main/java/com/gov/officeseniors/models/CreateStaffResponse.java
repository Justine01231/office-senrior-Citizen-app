package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class CreateStaffResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("staff")
    private StaffMember staff;
    
    // Constructor
    public CreateStaffResponse() {}
    
    public CreateStaffResponse(boolean success, String message, StaffMember staff) {
        this.success = success;
        this.message = message;
        this.staff = staff;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public StaffMember getStaff() {
        return staff;
    }
    
    public void setStaff(StaffMember staff) {
        this.staff = staff;
    }
}
