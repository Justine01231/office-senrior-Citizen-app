package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class StaffListResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("staff")
    private List<StaffMember> staff;
    
    @SerializedName("message")
    private String message;
    
    // Constructor
    public StaffListResponse() {}
    
    public StaffListResponse(boolean success, List<StaffMember> staff, String message) {
        this.success = success;
        this.staff = staff;
        this.message = message;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public List<StaffMember> getStaff() {
        return staff;
    }
    
    public void setStaff(List<StaffMember> staff) {
        this.staff = staff;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
