package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class NotificationsResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private List<Notification> data;

    @SerializedName("count")
    private int count;

    public NotificationsResponse() {}

    public NotificationsResponse(boolean success, List<Notification> data, int count) {
        this.success = success;
        this.data = data;
        this.count = count;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<Notification> getData() {
        return data;
    }

    public void setData(List<Notification> data) {
        this.data = data;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "NotificationsResponse{" +
                "success=" + success +
                ", data=" + data +
                ", count=" + count +
                '}';
    }
}

