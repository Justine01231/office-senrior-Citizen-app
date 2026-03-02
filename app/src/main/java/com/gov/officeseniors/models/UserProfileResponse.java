package com.gov.officeseniors.models;

public class UserProfileResponse {
    private boolean success;
    private String message;
    private UserProfile data;

    // Getters
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public UserProfile getData() { return data; }

    // Setters
    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
    public void setData(UserProfile data) { this.data = data; }
}
