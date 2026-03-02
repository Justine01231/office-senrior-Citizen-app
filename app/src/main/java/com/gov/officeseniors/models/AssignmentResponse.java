package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class AssignmentResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("hasAssignment")
    private boolean hasAssignment;
    
    @SerializedName("assignment")
    private Assignment assignment;
    
    // Constructor
    public AssignmentResponse() {}
    
    public AssignmentResponse(boolean success, String message, boolean hasAssignment, Assignment assignment) {
        this.success = success;
        this.message = message;
        this.hasAssignment = hasAssignment;
        this.assignment = assignment;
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
    
    public boolean hasAssignment() {
        return hasAssignment;
    }
    
    public void setHasAssignment(boolean hasAssignment) {
        this.hasAssignment = hasAssignment;
    }
    
    public Assignment getAssignment() {
        return assignment;
    }
    
    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }
    
    // Inner Assignment class
    public static class Assignment {
        @SerializedName("id")
        private int id;
        
        @SerializedName("staffId")
        private int staffId;
        
        @SerializedName("seniorId")
        private int seniorId;
        
        @SerializedName("assignedAt")
        private String assignedAt;
        
        @SerializedName("staffName")
        private String staffName;
        
        @SerializedName("staffLastName")
        private String staffLastName;
        
        @SerializedName("staffEmail")
        private String staffEmail;
        
        @SerializedName("staffPosition")
        private String staffPosition;
        
        // Getters and Setters
        public int getId() {
            return id;
        }
        
        public void setId(int id) {
            this.id = id;
        }
        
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
        
        public String getAssignedAt() {
            return assignedAt;
        }
        
        public void setAssignedAt(String assignedAt) {
            this.assignedAt = assignedAt;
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
        
        public String getStaffEmail() {
            return staffEmail;
        }
        
        public void setStaffEmail(String staffEmail) {
            this.staffEmail = staffEmail;
        }
        
        public String getStaffPosition() {
            return staffPosition;
        }
        
        public void setStaffPosition(String staffPosition) {
            this.staffPosition = staffPosition;
        }
    }
}
