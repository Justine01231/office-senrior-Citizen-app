package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class CreateNotificationRequest {
    @SerializedName("seniorId")
    private String seniorId;  // API expects String, can be null

    @SerializedName("title")
    private String title;

    @SerializedName("type")
    private String type;

    @SerializedName("priority")
    private String priority;

    @SerializedName("scheduledTime")
    private String scheduledTime;

    public CreateNotificationRequest() {}

    public CreateNotificationRequest(Integer seniorId, String title, String type,
                                    String priority, String scheduledTime) {
        this.seniorId = seniorId != null ? String.valueOf(seniorId) : null;
        this.title = title;
        this.type = type;
        this.priority = priority;
        this.scheduledTime = scheduledTime;
    }

    // Getters and Setters
    public String getSeniorId() {
        return seniorId;
    }

    public void setSeniorId(String seniorId) {
        this.seniorId = seniorId;
    }

    public void setSeniorId(Integer seniorId) {
        this.seniorId = seniorId != null ? String.valueOf(seniorId) : null;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(String scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    @Override
    public String toString() {
        return "CreateNotificationRequest{" +
                "seniorId='" + seniorId + '\'' +
                ", title='" + title + '\'' +
                ", type='" + type + '\'' +
                ", priority='" + priority + '\'' +
                ", scheduledTime='" + scheduledTime + '\'' +
                '}';
    }
}

