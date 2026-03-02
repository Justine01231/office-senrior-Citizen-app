package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class DeleteResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    // Default constructor
    public DeleteResponse() {}

    // Constructor
    public DeleteResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // Getters
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "DeleteResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                '}';
    }
}
