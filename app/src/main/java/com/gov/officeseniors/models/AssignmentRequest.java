package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class AssignmentRequest {
    
    @SerializedName("staffId")
    private int staffId;
    
    @SerializedName("seniorId")
    private int seniorId;
    
    // Constructor
    public AssignmentRequest(int staffId, int seniorId) {
        this.staffId = staffId;
        this.seniorId = seniorId;
    }
    
    // Getters and Setters
    public int getStaffId() {
        return staffId;
    }
    
    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }
    
    public int getSeniorId() {
        return seniorId;
    }
    
    public void setSeniorId(int seniorId) {
        this.seniorId = seniorId;
    }
}
