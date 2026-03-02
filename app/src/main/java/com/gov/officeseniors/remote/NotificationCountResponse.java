package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class NotificationCountResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private NotificationCount data;

    public NotificationCountResponse() {}

    public NotificationCountResponse(boolean success, NotificationCount data) {
        this.success = success;
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public NotificationCount getData() {
        return data;
    }

    public void setData(NotificationCount data) {
        this.data = data;
    }

    public static class NotificationCount {
        @SerializedName("total")
        private int total;

        @SerializedName("unread")
        private int unread;

        public NotificationCount() {}

        public NotificationCount(int total, int unread) {
            this.total = total;
            this.unread = unread;
        }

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

    @Override
    public String toString() {
        return "NotificationCountResponse{" +
                "success=" + success +
                ", data=" + data +
                '}';
    }
}
