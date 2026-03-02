package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class Notification {
    @SerializedName("id")
    private int id;

    @SerializedName("userId")
    private Integer userId;

    @SerializedName("title")
    private String title;

    @SerializedName("message")
    private String message;

    @SerializedName("type")
    private String type;

    @SerializedName("relatedId")
    private Integer relatedId;

    @SerializedName("isRead")
    private boolean isRead;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("readAt")
    private String readAt;

    @SerializedName("createdByName")
    private String createdByName;

    // Default constructor
    public Notification() {}

    // Constructor for creating new notifications
    public Notification(Integer userId, String title, String message, String type, 
                       Integer relatedId, boolean isRead) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.relatedId = relatedId;
        this.isRead = isRead;
    }

    // Full constructor
    public Notification(int id, Integer userId, String title, String message, String type,
                       Integer relatedId, boolean isRead, String createdAt, String readAt,
                       String createdByName) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.relatedId = relatedId;
        this.isRead = isRead;
        this.createdAt = createdAt;
        this.readAt = readAt;
        this.createdByName = createdByName;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Integer relatedId) {
        this.relatedId = relatedId;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getReadAt() {
        return readAt;
    }

    public void setReadAt(String readAt) {
        this.readAt = readAt;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    // Helper methods
    public String getTypeDisplayName() {
        if (type == null) return "Notification";

        switch (type.toLowerCase()) {
            case "appointment":
                return "Appointment";
            case "medication":
                return "Medication";
            case "health":
                return "Health";
            case "benefit":
                return "Benefit";
            case "program":
                return "Program";
            case "alert":
                return "Alert";
            case "emergency":
                return "Emergency";
            case "info":
            case "system":
                return "Information";
            default:
                return type.substring(0, 1).toUpperCase() + type.substring(1).toLowerCase();
        }
    }

    public String getPriorityDisplayName() {
        return "Normal";
    }

    public String getStatusDisplayName() {
        return isRead ? "Read" : "Unread";
    }

    public String getFormattedScheduledTime() {
        if (createdAt == null || createdAt.isEmpty()) {
            return "No time set";
        }

        try {
            // Convert from "YYYY-MM-DDTHH:mm:ss" to more readable format
            String[] parts = createdAt.split("T");
            if (parts.length == 2) {
                String datePart = parts[0];
                String timePart = parts[1].split("\\.")[0];

                String[] dateParts = datePart.split("-");
                if (dateParts.length == 3) {
                    String year = dateParts[0];
                    String month = dateParts[1];
                    String day = dateParts[2];

                    String[] timeParts = timePart.split(":");
                    if (timeParts.length >= 2) {
                        int hour24 = Integer.parseInt(timeParts[0]);
                        int minute = Integer.parseInt(timeParts[1]);

                        String amPm = hour24 >= 12 ? "PM" : "AM";
                        int hour12 = hour24;
                        if (hour12 == 0) {
                            hour12 = 12;
                        } else if (hour12 > 12) {
                            hour12 = hour12 - 12;
                        }

                        return String.format("%s/%s/%s at %d:%02d %s",
                                month, day, year, hour12, minute, amPm);
                    }
                }
            }
        } catch (Exception e) {
            // If parsing fails, return original
        }

        return createdAt;
    }

    public boolean isHighPriority() {
        return false;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", type='" + type + '\'' +
                ", relatedId=" + relatedId +
                ", isRead=" + isRead +
                ", createdAt='" + createdAt + '\'' +
                ", readAt='" + readAt + '\'' +
                ", createdByName='" + createdByName + '\'' +
                '}';
    }
}
