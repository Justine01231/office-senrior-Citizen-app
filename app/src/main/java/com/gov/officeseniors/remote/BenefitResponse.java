package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class BenefitResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private Benefit data;

    // Default constructor
    public BenefitResponse() {}

    // Constructor
    public BenefitResponse(boolean success, String message, Benefit data) {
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

    public Benefit getData() {
        return data;
    }

    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(Benefit data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "BenefitResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
