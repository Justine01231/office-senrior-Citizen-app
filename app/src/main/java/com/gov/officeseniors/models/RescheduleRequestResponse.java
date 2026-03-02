package com.gov.officeseniors.models;

import java.util.List;

public class RescheduleRequestResponse {
    private boolean success;
    private String message;
    private String error;
    private List<RescheduleRequest> data;  // Changed from single object to List
    private List<RescheduleRequest> requests;
    private int count;
    private int pendingCount;

    // Constructors
    public RescheduleRequestResponse() {}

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

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public List<RescheduleRequest> getData() {
        return data;
    }

    public void setData(List<RescheduleRequest> data) {
        this.data = data;
    }

    public List<RescheduleRequest> getRequests() {
        return requests;
    }

    public void setRequests(List<RescheduleRequest> requests) {
        this.requests = requests;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(int pendingCount) {
        this.pendingCount = pendingCount;
    }
}