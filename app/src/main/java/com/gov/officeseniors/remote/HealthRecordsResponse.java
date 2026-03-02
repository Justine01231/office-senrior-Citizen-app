package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class HealthRecordsResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private List<HealthRecord> data;

    @SerializedName("count")
    private int count;

    // Default constructor
    public HealthRecordsResponse() {}

    // Constructor
    public HealthRecordsResponse(boolean success, String message, List<HealthRecord> data, int count) {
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

    public List<HealthRecord> getData() {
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

    public void setData(List<HealthRecord> data) {
        this.data = data;
    }

    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "HealthRecordsResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", count=" + count +
                '}';
    }
}
