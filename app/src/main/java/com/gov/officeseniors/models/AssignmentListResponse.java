package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AssignmentListResponse {
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("assignments")
    private List<Assignment> assignments;
    
    @SerializedName("message")
    private String message;

    // Default constructor
    public AssignmentListResponse() {}

    // Constructor
    public AssignmentListResponse(boolean success, List<Assignment> assignments, String message) {
        this.success = success;
        this.assignments = assignments;
        this.message = message;
    }

    // Getters and setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<Assignment> assignments) {
        this.assignments = assignments;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "AssignmentListResponse{" +
                "success=" + success +
                ", assignments=" + assignments +
                ", message='" + message + '\'' +
                '}';
    }
    
    // Inner Assignment class
    public static class Assignment {
        @SerializedName("id")
        private int id;
        
        @SerializedName("staffId")
        private int staffId;
        
        @SerializedName("seniorId")
        private int seniorId;
        
        @SerializedName("staffName")
        private String staffName;
        
        @SerializedName("seniorName")
        private String seniorName;
        
        @SerializedName("staffPosition")
        private String staffPosition;
        
        @SerializedName("assignedAt")
        private String assignedAt;
        
        @SerializedName("isActive")
        private boolean isActive;
        
        // Default constructor
        public Assignment() {}
        
        // Constructor
        public Assignment(int id, int staffId, int seniorId, String staffName, String seniorName, 
                         String staffPosition, String assignedAt, boolean isActive) {
            this.id = id;
            this.staffId = staffId;
            this.seniorId = seniorId;
            this.staffName = staffName;
            this.seniorName = seniorName;
            this.staffPosition = staffPosition;
            this.assignedAt = assignedAt;
            this.isActive = isActive;
        }
        
        // Getters and setters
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
        
        public String getStaffName() {
            return staffName;
        }
        
        public void setStaffName(String staffName) {
            this.staffName = staffName;
        }
        
        public String getSeniorName() {
            return seniorName;
        }
        
        public void setSeniorName(String seniorName) {
            this.seniorName = seniorName;
        }
        
        public String getStaffPosition() {
            return staffPosition;
        }
        
        public void setStaffPosition(String staffPosition) {
            this.staffPosition = staffPosition;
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
        
        @Override
        public String toString() {
            return "Assignment{" +
                    "id=" + id +
                    ", staffId=" + staffId +
                    ", seniorId=" + seniorId +
                    ", staffName='" + staffName + '\'' +
                    ", seniorName='" + seniorName + '\'' +
                    ", staffPosition='" + staffPosition + '\'' +
                    ", assignedAt='" + assignedAt + '\'' +
                    ", isActive=" + isActive +
                    '}';
        }
    }
}
