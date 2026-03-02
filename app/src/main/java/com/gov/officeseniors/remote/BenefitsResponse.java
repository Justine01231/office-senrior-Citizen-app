package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BenefitsResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private List<Benefit> data;

    // Default constructor
    public BenefitsResponse() {}

    // Constructor
    public BenefitsResponse(boolean success, String message, List<Benefit> data) {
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

    public List<Benefit> getData() {
        return data;
    }

    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(List<Benefit> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "BenefitsResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
