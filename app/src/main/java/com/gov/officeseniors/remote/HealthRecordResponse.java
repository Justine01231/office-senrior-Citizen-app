package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class HealthRecordResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private HealthRecord data;

    // Default constructor
    public HealthRecordResponse() {}

    // Constructor
    public HealthRecordResponse(boolean success, String message, HealthRecord data) {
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

    public HealthRecord getData() {
        return data;
    }

    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(HealthRecord data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "HealthRecordResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
