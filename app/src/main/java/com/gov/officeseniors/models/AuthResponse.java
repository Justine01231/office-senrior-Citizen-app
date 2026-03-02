package com.gov.officeseniors.models;

public class AuthResponse {
    private boolean success;
    private String message;
    private AuthData data;
    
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
    
    public AuthData getData() {
        return data;
    }
    
    public void setData(AuthData data) {
        this.data = data;
    }
}
