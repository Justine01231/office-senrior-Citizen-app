package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class UserStatisticsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("data")
    private Statistics data;
    
    @SerializedName("error")
    private String error;
    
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
    
    public Statistics getData() {
        return data;
    }
    
    public void setData(Statistics data) {
        this.data = data;
    }
    
    // Backward compatibility
    public Statistics getStatistics() {
        return data;
    }
    
    public void setStatistics(Statistics statistics) {
        this.data = statistics;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    public static class Statistics {
        @SerializedName("totalUsers")
        private int totalUsers;
        
        @SerializedName(value = "seniorCount", alternate = {"totalSeniors", "registeredSeniors"})
        private int totalSeniors;
        
        @SerializedName(value = "staffCount", alternate = {"totalStaff"})
        private int totalStaff;
        
        @SerializedName(value = "adminCount", alternate = {"totalAdmins"})
        private int totalAdmins;
        
        @SerializedName("activeSeniors")
        private int activeSeniors;
        
        @SerializedName("pendingSeniors")
        private int pendingSeniors;
        
        @SerializedName("approvedSeniors")
        private int approvedSeniors;
        
        @SerializedName("rejectedSeniors")
        private int rejectedSeniors;
        
        // Getters and Setters
        public int getTotalUsers() {
            return totalUsers;
        }
        
        public void setTotalUsers(int totalUsers) {
            this.totalUsers = totalUsers;
        }
        
        public int getTotalSeniors() {
            return totalSeniors;
        }
        
        public void setTotalSeniors(int totalSeniors) {
            this.totalSeniors = totalSeniors;
        }
        
        public int getTotalStaff() {
            return totalStaff;
        }
        
        public void setTotalStaff(int totalStaff) {
            this.totalStaff = totalStaff;
        }
        
        public int getTotalAdmins() {
            return totalAdmins;
        }
        
        public void setTotalAdmins(int totalAdmins) {
            this.totalAdmins = totalAdmins;
        }
        
        public int getActiveSeniors() {
            return activeSeniors;
        }
        
        public void setActiveSeniors(int activeSeniors) {
            this.activeSeniors = activeSeniors;
        }
        
        public int getPendingSeniors() {
            return pendingSeniors;
        }
        
        public void setPendingSeniors(int pendingSeniors) {
            this.pendingSeniors = pendingSeniors;
        }
        
        public int getApprovedSeniors() {
            return approvedSeniors;
        }
        
        public void setApprovedSeniors(int approvedSeniors) {
            this.approvedSeniors = approvedSeniors;
        }
        
        public int getRejectedSeniors() {
            return rejectedSeniors;
        }
        
        public void setRejectedSeniors(int rejectedSeniors) {
            this.rejectedSeniors = rejectedSeniors;
        }
    }
}
