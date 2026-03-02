package com.gov.officeseniors.remote;

import java.util.List;

public class StaffDashboardResponse {
    private boolean success;
    private String error;
    private Dashboard dashboard;
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    public Dashboard getDashboard() {
        return dashboard;
    }
    
    public void setDashboard(Dashboard dashboard) {
        this.dashboard = dashboard;
    }
    
    public static class Dashboard {
        private StaffInfo staffInfo;
        private Statistics statistics;
        private List<AssignedSenior> assignedSeniors;
        
        public StaffInfo getStaffInfo() {
            return staffInfo;
        }
        
        public void setStaffInfo(StaffInfo staffInfo) {
            this.staffInfo = staffInfo;
        }
        
        public Statistics getStatistics() {
            return statistics;
        }
        
        public void setStatistics(Statistics statistics) {
            this.statistics = statistics;
        }
        
        public List<AssignedSenior> getAssignedSeniors() {
            return assignedSeniors;
        }
        
        public void setAssignedSeniors(List<AssignedSenior> assignedSeniors) {
            this.assignedSeniors = assignedSeniors;
        }
    }
    
    public static class StaffInfo {
        private int id;
        private String name;
        private String position;
        private String email;
        
        public int getId() {
            return id;
        }
        
        public void setId(int id) {
            this.id = id;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getPosition() {
            return position;
        }
        
        public void setPosition(String position) {
            this.position = position;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
    }
    
    public static class Statistics {
        private int assignedSeniors;
        private int pendingTasks;
        private int completedTasks;
        
        public int getAssignedSeniors() {
            return assignedSeniors;
        }
        
        public void setAssignedSeniors(int assignedSeniors) {
            this.assignedSeniors = assignedSeniors;
        }
        
        public int getPendingTasks() {
            return pendingTasks;
        }
        
        public void setPendingTasks(int pendingTasks) {
            this.pendingTasks = pendingTasks;
        }
        
        public int getCompletedTasks() {
            return completedTasks;
        }
        
        public void setCompletedTasks(int completedTasks) {
            this.completedTasks = completedTasks;
        }
    }
    
    public static class AssignedSenior {
        private int id;
        private int userId;
        private String name;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String address;
        private String dateOfBirth;
        private String socialSecurity;
        private String emergencyContactName;
        private String emergencyContactPhone;
        private String status;
        private boolean isActive;
        private String assignedAt;
        private int assignmentId;
        
        public int getId() {
            return id;
        }
        
        public void setId(int id) {
            this.id = id;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getAssignedAt() {
            return assignedAt;
        }
        
        public void setAssignedAt(String assignedAt) {
            this.assignedAt = assignedAt;
        }
        
        public int getAssignmentId() {
            return assignmentId;
        }
        
        public void setAssignmentId(int assignmentId) {
            this.assignmentId = assignmentId;
        }
        
        public int getUserId() {
            return userId;
        }
        
        public void setUserId(int userId) {
            this.userId = userId;
        }
        
        public String getFirstName() {
            return firstName;
        }
        
        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }
        
        public String getLastName() {
            return lastName;
        }
        
        public void setLastName(String lastName) {
            this.lastName = lastName;
        }
        
        public String getPhone() {
            return phone;
        }
        
        public void setPhone(String phone) {
            this.phone = phone;
        }
        
        public String getAddress() {
            return address;
        }
        
        public void setAddress(String address) {
            this.address = address;
        }
        
        public String getDateOfBirth() {
            return dateOfBirth;
        }
        
        public void setDateOfBirth(String dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
        }
        
        public String getSocialSecurity() {
            return socialSecurity;
        }
        
        public void setSocialSecurity(String socialSecurity) {
            this.socialSecurity = socialSecurity;
        }
        
        public String getEmergencyContactName() {
            return emergencyContactName;
        }
        
        public void setEmergencyContactName(String emergencyContactName) {
            this.emergencyContactName = emergencyContactName;
        }
        
        public String getEmergencyContactPhone() {
            return emergencyContactPhone;
        }
        
        public void setEmergencyContactPhone(String emergencyContactPhone) {
            this.emergencyContactPhone = emergencyContactPhone;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
        
        public boolean isActive() {
            return isActive;
        }
        
        public void setActive(boolean active) {
            isActive = active;
        }
    }
}
