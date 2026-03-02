package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class ProgramResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private Program data;

    // Default constructor
    public ProgramResponse() {}

    // Constructor
    public ProgramResponse(boolean success, String message, Program data) {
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

    public Program getData() {
        return data;
    }

    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(Program data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "ProgramResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
