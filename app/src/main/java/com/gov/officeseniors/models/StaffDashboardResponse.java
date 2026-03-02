package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class StaffDashboardResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("dashboard")
    private Dashboard dashboard;
    
    @SerializedName("error")
    private String error;
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public Dashboard getDashboard() { return dashboard; }
    public void setDashboard(Dashboard dashboard) { this.dashboard = dashboard; }
    
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    
    public static class Dashboard {
        @SerializedName("staffInfo")
        private StaffInfo staffInfo;
        
        @SerializedName("statistics")
        private Statistics statistics;
        
        @SerializedName("assignedSeniors")
        private List<DashboardAssignedSenior> assignedSeniors;
        
        // Getters and Setters
        public StaffInfo getStaffInfo() { return staffInfo; }
        public void setStaffInfo(StaffInfo staffInfo) { this.staffInfo = staffInfo; }
        
        public Statistics getStatistics() { return statistics; }
        public void setStatistics(Statistics statistics) { this.statistics = statistics; }
        
        public List<DashboardAssignedSenior> getAssignedSeniors() { return assignedSeniors; }
        public void setAssignedSeniors(List<DashboardAssignedSenior> assignedSeniors) { this.assignedSeniors = assignedSeniors; }
    }
    
    public static class Statistics {
        @SerializedName("assignedSeniors")
        private int assignedSeniors;
        
        @SerializedName("pendingTasks")
        private int pendingTasks;
        
        @SerializedName("completedTasks")
        private int completedTasks;
        
        // Getters and Setters
        public int getAssignedSeniors() { return assignedSeniors; }
        public void setAssignedSeniors(int assignedSeniors) { this.assignedSeniors = assignedSeniors; }
        
        public int getPendingTasks() { return pendingTasks; }
        public void setPendingTasks(int pendingTasks) { this.pendingTasks = pendingTasks; }
        
        public int getCompletedTasks() { return completedTasks; }
        public void setCompletedTasks(int completedTasks) { this.completedTasks = completedTasks; }
    }
    
    public static class StaffInfo {
        @SerializedName("id")
        private int id;
        
        @SerializedName("name")
        private String name;
        
        @SerializedName("position")
        private String position;
        
        @SerializedName("email")
        private String email;
        
        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
    
    // DashboardAssignedSenior class for the flatter structure returned by staff dashboard
    public static class DashboardAssignedSenior {
        @SerializedName("id")
        private int id;
        
        @SerializedName("seniorId")
        private int seniorId;
        
        @SerializedName("userId")
        private int userId;
        
        @SerializedName("name")
        private String name;
        
        @SerializedName("firstName")
        private String firstName;
        
        @SerializedName("lastName")
        private String lastName;
        
        @SerializedName("email")
        private String email;
        
        @SerializedName("phone")
        private String phone;
        
        @SerializedName("address")
        private String address;
        
        @SerializedName("dateOfBirth")
        private String dateOfBirth;
        
        @SerializedName("socialSecurity")
        private String socialSecurity;
        
        @SerializedName("emergencyContactName")
        private String emergencyContactName;
        
        @SerializedName("emergencyContactPhone")
        private String emergencyContactPhone;
        
        @SerializedName("isActive")
        private boolean isActive;
        
        @SerializedName("assignedAt")
        private String assignedAt;
        
        @SerializedName("assignmentId")
        private int assignmentId;
        
        // Getters
        public int getId() { return id; }
        public int getSeniorId() { return seniorId; }
        public int getUserId() { return userId; }
        public String getName() { return name; }
        public String getFirstName() { 
            return firstName != null && !firstName.isEmpty() ? firstName : 
                   (name != null ? name.split(" ")[0] : "");
        }
        public String getLastName() { 
            return lastName != null && !lastName.isEmpty() ? lastName : 
                   (name != null && name.contains(" ") ? name.substring(name.lastIndexOf(" ") + 1) : "");
        }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getDateOfBirth() { return dateOfBirth; }
        public String getSocialSecurity() { return socialSecurity; }
        public String getEmergencyContactName() { return emergencyContactName; }
        public String getEmergencyContactPhone() { return emergencyContactPhone; }
        public boolean isActive() { return isActive; }
        public String getAssignedAt() { return assignedAt; }
        public int getAssignmentId() { return assignmentId; }
        
        public String getStatus() { return isActive ? "Active" : "Inactive"; }
        public String getFullName() { return getFirstName() + " " + getLastName(); }
    }
}
