package com.gov.officeseniors.remote;

import com.gov.officeseniors.models.ProgramWithStatus;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProgramsWithStatusResponse {
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("data")
    private List<ProgramWithStatus> data;
    
    @SerializedName("count")
    private Integer count;
    
    @SerializedName("message")
    private String message;
    
    // Constructors
    public ProgramsWithStatusResponse() {}
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public List<ProgramWithStatus> getData() { return data; }
    public void setData(List<ProgramWithStatus> data) { this.data = data; }
    
    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}