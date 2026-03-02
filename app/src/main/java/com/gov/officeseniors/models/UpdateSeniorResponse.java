package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import com.gov.officeseniors.remote.Senior;

public class UpdateSeniorResponse {
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("data")
    private Senior data;
    
    public UpdateSeniorResponse() {}
    
    public UpdateSeniorResponse(boolean success, String message, Senior data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }
    
    // Getters
    public boolean isSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public Senior getData() {
        return data;
    }
    
    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public void setData(Senior data) {
        this.data = data;
    }
}
