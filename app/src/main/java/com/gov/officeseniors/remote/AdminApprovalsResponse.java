package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AdminApprovalsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("data")
    private AdminApprovalsData data;
    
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
    
    public AdminApprovalsData getData() {
        return data;
    }
    
    public void setData(AdminApprovalsData data) {
        this.data = data;
    }
    
    // Inner Data Class
    public static class AdminApprovalsData {
        @SerializedName("seniors")
        private List<PendingSenior> seniors;
        
        @SerializedName("pendingSeniors")
        private List<PendingSenior> pendingSeniors;
        
        @SerializedName("count")
        private int count;
        
        @SerializedName("filter")
        private String filter;
        
        // Getters and Setters
        public List<PendingSenior> getSeniors() {
            return seniors;
        }
        
        public void setSeniors(List<PendingSenior> seniors) {
            this.seniors = seniors;
        }
        
        public List<PendingSenior> getPendingSeniors() {
            return pendingSeniors;
        }
        
        public void setPendingSeniors(List<PendingSenior> pendingSeniors) {
            this.pendingSeniors = pendingSeniors;
        }
        
        public int getCount() {
            return count;
        }
        
        public void setCount(int count) {
            this.count = count;
        }
        
        public String getFilter() {
            return filter;
        }
        
        public void setFilter(String filter) {
            this.filter = filter;
        }
    }
    
    // Inner PendingSenior Class
    public static class PendingSenior {
        @SerializedName("id")
        private int id;
        
        @SerializedName("userId")
        private int userId;
        
        @SerializedName("firstName")
        private String firstName;
        
        @SerializedName("lastName")
        private String lastName;
        
        @SerializedName("fullName")
        private String fullName;
        
        @SerializedName("email")
        private String email;
        
        @SerializedName("username")
        private String username;
        
        @SerializedName("phone")
        private String phone;
        
        @SerializedName("address")
        private String address;
        
        @SerializedName("dateOfBirth")
        private String dateOfBirth;
        
        @SerializedName("approvalStatus")
        private String approvalStatus;
        
        @SerializedName("registeredAt")
        private String registeredAt;
        
        @SerializedName("approvedAt")
        private String approvedAt;
        
        @SerializedName("isActive")
        private boolean isActive;
        
        // Getters and Setters
        public int getId() {
            return id;
        }
        
        public void setId(int id) {
            this.id = id;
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
        
        public String getFullName() {
            return fullName;
        }
        
        public void setFullName(String fullName) {
            this.fullName = fullName;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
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
        
        public String getApprovalStatus() {
            return approvalStatus;
        }
        
        public void setApprovalStatus(String approvalStatus) {
            this.approvalStatus = approvalStatus;
        }
        
        public String getRegisteredAt() {
            return registeredAt;
        }
        
        public void setRegisteredAt(String registeredAt) {
            this.registeredAt = registeredAt;
        }
        
        public String getApprovedAt() {
            return approvedAt;
        }
        
        public void setApprovedAt(String approvedAt) {
            this.approvedAt = approvedAt;
        }
        
        public boolean isActive() {
            return isActive;
        }
        
        public void setActive(boolean active) {
            isActive = active;
        }
        
        // Helper method to get formatted registration date
        public String getFormattedRegistrationDate() {
            if (registeredAt != null && registeredAt.length() >= 10) {
                return registeredAt.substring(0, 10);
            }
            return "Unknown";
        }
        
        // Helper method to check if pending
        public boolean isPending() {
            return "pending".equals(approvalStatus);
        }
        
        // Helper method to check if approved
        public boolean isApproved() {
            return "approved".equals(approvalStatus);
        }
        
        // Helper method to check if rejected
        public boolean isRejected() {
            return "rejected".equals(approvalStatus);
        }
    }
}
