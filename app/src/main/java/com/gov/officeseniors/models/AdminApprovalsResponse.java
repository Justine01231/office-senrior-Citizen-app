package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AdminApprovalsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("data")
    private List<Senior> data;
    
    @SerializedName("seniors")
    private List<Senior> seniors;
    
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
    
    public List<Senior> getData() {
        return data;
    }
    
    public void setData(List<Senior> data) {
        this.data = data;
    }
    
    public List<Senior> getSeniors() {
        return seniors;
    }
    
    public void setSeniors(List<Senior> seniors) {
        this.seniors = seniors;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
}
