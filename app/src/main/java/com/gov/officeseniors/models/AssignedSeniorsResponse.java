package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AssignedSeniorsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("assignedSeniors")
    private List<AssignedSenior> seniors;
    
    @SerializedName("message")
    private String message;
    
    // Constructor
    public AssignedSeniorsResponse() {}
    
    public AssignedSeniorsResponse(boolean success, List<AssignedSenior> seniors, String message) {
        this.success = success;
        this.seniors = seniors;
        this.message = message;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public List<AssignedSenior> getSeniors() {
        return seniors;
    }
    
    public void setSeniors(List<AssignedSenior> seniors) {
        this.seniors = seniors;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    // Inner AssignedSenior class
    public static class AssignedSenior {
        @SerializedName("assignmentId")
        private int assignmentId;
        
        @SerializedName("senior")
        private Senior senior;
        
        @SerializedName("assignedAt")
        private String assignedAt;
        
        @SerializedName("isActive")
        private boolean isActive;
        
        // Getters and Setters
        public int getAssignmentId() {
            return assignmentId;
        }
        
        public void setAssignmentId(int assignmentId) {
            this.assignmentId = assignmentId;
        }
        
        public Senior getSenior() {
            return senior;
        }
        
        public void setSenior(Senior senior) {
            this.senior = senior;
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
        
        // Delegate methods for backward compatibility
        public int getSeniorId() {
            return senior != null ? senior.getId() : 0;
        }
        
        public String getFirstName() {
            return senior != null ? senior.getFirstName() : "";
        }
        
        public String getLastName() {
            return senior != null ? senior.getLastName() : "";
        }
        
        public String getPhone() {
            return senior != null ? senior.getPhone() : "";
        }
        
        public String getEmail() {
            return senior != null ? senior.getEmail() : "";
        }
        
        public String getAddress() {
            return senior != null ? senior.getAddress() : "";
        }
        
        public String getDateOfBirth() {
            return senior != null ? senior.getDateOfBirth() : "";
        }
        
        public String getStatus() {
            // Return status based on isActive flag
            return isActive ? "Active" : "Inactive";
        }
        
        // Helper methods
        public String getFullName() {
            return senior != null ? senior.getFirstName() + " " + senior.getLastName() : "";
        }
    }
}
