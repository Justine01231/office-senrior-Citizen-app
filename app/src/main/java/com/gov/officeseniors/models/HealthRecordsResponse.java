package com.gov.officeseniors.models;

import java.util.List;

public class HealthRecordsResponse {
    private boolean success;
    private String message;
    private List<HealthRecord> data;

    // Constructors
    public HealthRecordsResponse() {}

    public HealthRecordsResponse(boolean success, String message, List<HealthRecord> data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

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

    public List<HealthRecord> getData() {
        return data;
    }

    public void setData(List<HealthRecord> data) {
        this.data = data;
    }

    public List<HealthRecord> getHealthRecords() {
        return data;
    }
}
