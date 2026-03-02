package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class EnrollmentResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private Enrollment data;

    // Default constructor
    public EnrollmentResponse() {}

    // Constructor
    public EnrollmentResponse(boolean success, String message, Enrollment data) {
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

    public Enrollment getData() {
        return data;
    }

    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(Enrollment data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "EnrollmentResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
