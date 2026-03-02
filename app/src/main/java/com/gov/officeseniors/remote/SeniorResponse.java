package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class SeniorResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private Senior data;

    // Default constructor
    public SeniorResponse() {}

    // Constructor
    public SeniorResponse(boolean success, String message, Senior data) {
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

    @Override
    public String toString() {
        return "SeniorResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
