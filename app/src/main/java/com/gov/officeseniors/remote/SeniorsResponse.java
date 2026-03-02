package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SeniorsResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private List<Senior> data;

    @SerializedName("count")
    private int count;

    // Default constructor
    public SeniorsResponse() {}

    // Constructor
    public SeniorsResponse(boolean success, List<Senior> data, int count) {
        this.success = success;
        this.data = data;
        this.count = count;
    }

    // Getters
    public boolean isSuccess() {
        return success;
    }

    public List<Senior> getData() {
        return data;
    }

    public int getCount() {
        return count;
    }

    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setData(List<Senior> data) {
        this.data = data;
    }

    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "SeniorsResponse{" +
                "success=" + success +
                ", data=" + data +
                ", count=" + count +
                '}';
    }
}
