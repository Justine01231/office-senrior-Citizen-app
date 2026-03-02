package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EnrollmentsResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private List<Enrollment> data;

    @SerializedName("count")
    private int count;

    // Default constructor
    public EnrollmentsResponse() {}

    // Constructor
    public EnrollmentsResponse(boolean success, String message, List<Enrollment> data, int count) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.count = count;
    }

    // Getters
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<Enrollment> getData() {
        return data;
    }

    public int getCount() {
        return count;
    }

    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(List<Enrollment> data) {
        this.data = data;
    }

    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "EnrollmentsResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", count=" + count +
                '}';
    }
}
