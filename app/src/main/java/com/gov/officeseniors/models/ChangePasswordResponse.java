package com.gov.officeseniors.models;

public class ChangePasswordResponse {
    private boolean success;
    private String message;

    // Getters
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }

    // Setters
    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
}
