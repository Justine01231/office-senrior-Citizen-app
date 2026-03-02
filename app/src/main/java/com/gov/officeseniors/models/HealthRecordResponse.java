package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class HealthRecordResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("data")
    private HealthRecord data;
    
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
    
    public HealthRecord getData() {
        return data;
    }
    
    public void setData(HealthRecord data) {
        this.data = data;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
}
