package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class StaffCoverageResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("coverage")
    private Coverage coverage;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("error")
    private String error;
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public Coverage getCoverage() { return coverage; }
    public void setCoverage(Coverage coverage) { this.coverage = coverage; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    
    public static class Coverage {
        @SerializedName("primaryAssignments")
        private List<PrimaryAssignment> primaryAssignments;
        
        @SerializedName("backupAssignments")
        private List<BackupAssignment> backupAssignments;
        
        // Getters and Setters
        public List<PrimaryAssignment> getPrimaryAssignments() { return primaryAssignments; }
        public void setPrimaryAssignments(List<PrimaryAssignment> primaryAssignments) { this.primaryAssignments = primaryAssignments; }
        
        public List<BackupAssignment> getBackupAssignments() { return backupAssignments; }
        public void setBackupAssignments(List<BackupAssignment> backupAssignments) { this.backupAssignments = backupAssignments; }
    }
    
    public static class PrimaryAssignment {
        @SerializedName("assignmentId")
        private int assignmentId;
        
        @SerializedName("seniorId")
        private int seniorId;
        
        @SerializedName("seniorName")
        private String seniorName;
        
        @SerializedName("hasBackup")
        private boolean hasBackup;
        
        @SerializedName("isActive")
        private boolean isActive;
        
        @SerializedName("assignedAt")
        private String assignedAt;
        
        // Getters and Setters
        public int getAssignmentId() { return assignmentId; }
        public void setAssignmentId(int assignmentId) { this.assignmentId = assignmentId; }
        
        public int getSeniorId() { return seniorId; }
        public void setSeniorId(int seniorId) { this.seniorId = seniorId; }
        
        public String getSeniorName() { return seniorName; }
        public void setSeniorName(String seniorName) { this.seniorName = seniorName; }
        
        public boolean isHasBackup() { return hasBackup; }
        public void setHasBackup(boolean hasBackup) { this.hasBackup = hasBackup; }
        
        public boolean isActive() { return isActive; }
        public void setActive(boolean active) { isActive = active; }
        
        public String getAssignedAt() { return assignedAt; }
        public void setAssignedAt(String assignedAt) { this.assignedAt = assignedAt; }
    }
    
    public static class BackupAssignment {
        @SerializedName("assignmentId")
        private int assignmentId;
        
        @SerializedName("seniorId")
        private int seniorId;
        
        @SerializedName("seniorName")
        private String seniorName;
        
        @SerializedName("primaryStaffActive")
        private boolean primaryStaffActive;
        
        @SerializedName("assignedAt")
        private String assignedAt;
        
        // Getters and Setters
        public int getAssignmentId() { return assignmentId; }
        public void setAssignmentId(int assignmentId) { this.assignmentId = assignmentId; }
        
        public int getSeniorId() { return seniorId; }
        public void setSeniorId(int seniorId) { this.seniorId = seniorId; }
        
        public String getSeniorName() { return seniorName; }
        public void setSeniorName(String seniorName) { this.seniorName = seniorName; }
        
        public boolean isPrimaryStaffActive() { return primaryStaffActive; }
        public void setPrimaryStaffActive(boolean primaryStaffActive) { this.primaryStaffActive = primaryStaffActive; }
        
        public String getAssignedAt() { return assignedAt; }
        public void setAssignedAt(String assignedAt) { this.assignedAt = assignedAt; }
    }
}
