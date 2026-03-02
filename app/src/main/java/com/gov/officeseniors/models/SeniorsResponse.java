package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SeniorsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("data")
    private List<Senior> seniors;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("count")
    private int count;
    
    // Constructor
    public SeniorsResponse() {}
    
    public SeniorsResponse(boolean success, List<Senior> seniors, String message) {
        this.success = success;
        this.seniors = seniors;
        this.message = message;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public List<Senior> getSeniors() {
        return seniors;
    }
    
    public void setSeniors(List<Senior> seniors) {
        this.seniors = seniors;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public int getCount() {
        return count;
    }
    
    public void setCount(int count) {
        this.count = count;
    }
}
