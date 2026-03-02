package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class NotificationCountResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("data")
    private CountData data;

    public static class CountData {
        @SerializedName("total")
        private int total;
        
        @SerializedName("unread")
        private int unread;

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public int getUnread() {
            return unread;
        }

        public void setUnread(int unread) {
            this.unread = unread;
        }
    }

    // Constructors
    public NotificationCountResponse() {}

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public CountData getData() {
        return data;
    }

    public void setData(CountData data) {
        this.data = data;
    }
}
