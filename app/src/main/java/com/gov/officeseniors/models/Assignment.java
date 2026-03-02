package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class Assignment {
    @SerializedName("assignmentId")
    private int assignmentId;
    
    @SerializedName("staffId")
    private int staffId;
    
    @SerializedName("staffName")
    private String staffName;
    
    @SerializedName("staffLastName")
    private String staffLastName;
    
    @SerializedName("staffPosition")
    private String staffPosition;
    
    @SerializedName("seniorId")
    private int seniorId;
    
    @SerializedName("seniorName")
    private String seniorName;
    
    @SerializedName("seniorLastName")
    private String seniorLastName;
    
    @SerializedName("assignedAt")
    private String assignedAt;
    
    @SerializedName("isActive")
    private boolean isActive;

    // Default constructor
    public Assignment() {}

    // Constructor
    public Assignment(int assignmentId, int staffId, String staffName, String staffLastName, 
                     String staffPosition, int seniorId, String seniorName, String seniorLastName, 
                     String assignedAt, boolean isActive) {
        this.assignmentId = assignmentId;
        this.staffId = staffId;
        this.staffName = staffName;
        this.staffLastName = staffLastName;
        this.staffPosition = staffPosition;
        this.seniorId = seniorId;
        this.seniorName = seniorName;
        this.seniorLastName = seniorLastName;
        this.assignedAt = assignedAt;
        this.isActive = isActive;
    }

    // Getters and setters
    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getStaffLastName() {
        return staffLastName;
    }

    public void setStaffLastName(String staffLastName) {
        this.staffLastName = staffLastName;
    }

    public String getStaffPosition() {
        return staffPosition;
    }

    public void setStaffPosition(String staffPosition) {
        this.staffPosition = staffPosition;
    }

    public int getSeniorId() {
        return seniorId;
    }

    public void setSeniorId(int seniorId) {
        this.seniorId = seniorId;
    }

    public String getSeniorName() {
        return seniorName;
    }

    public void setSeniorName(String seniorName) {
        this.seniorName = seniorName;
    }

    public String getSeniorLastName() {
        return seniorLastName;
    }

    public void setSeniorLastName(String seniorLastName) {
        this.seniorLastName = seniorLastName;
    }

    public String getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(String assignedAt) {
        this.assignedAt = assignedAt;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    // Helper methods
    public String getStaffFullName() {
        return staffName + " " + staffLastName;
    }

    public String getSeniorFullName() {
        return seniorName + " " + seniorLastName;
    }

    @Override
    public String toString() {
        return "Assignment{" +
                "assignmentId=" + assignmentId +
                ", staffId=" + staffId +
                ", staffName='" + staffName + '\'' +
                ", staffLastName='" + staffLastName + '\'' +
                ", staffPosition='" + staffPosition + '\'' +
                ", seniorId=" + seniorId +
                ", seniorName='" + seniorName + '\'' +
                ", seniorLastName='" + seniorLastName + '\'' +
                ", assignedAt='" + assignedAt + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}
