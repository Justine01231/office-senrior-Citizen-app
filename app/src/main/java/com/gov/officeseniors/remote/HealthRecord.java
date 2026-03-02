package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import com.google.gson.annotations.Expose;

public class HealthRecord {
    @SerializedName("id")
    private int id;

    @SerializedName("seniorId")
    private int seniorId;

    @SerializedName("type")
    private String type;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("dateTime")
    private String dateTime; // Format: "YYYY-MM-DDTHH:mm:ss"

    @SerializedName("reminderTime")
    private String reminderTime; // Format: "HH:mm"


    @SerializedName("notes")
    private String notes;

    @SerializedName("status")
    private String status;

    @SerializedName("createdAt")
    private String createdAt;

    // Default constructor
    public HealthRecord() {}

    // Constructor for creating new health records (without id, createdAt)
    public HealthRecord(int seniorId, String type, String title, String description, 
                       String dateTime, String reminderTime, String notes, String status) {
        // Don't set id (leave as 0/default) for new records
        // Don't set createdAt (leave as null) for new records
        this.seniorId = seniorId;
        this.type = type;
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.reminderTime = reminderTime;
        this.notes = notes;
        this.status = status;
    }

    // Full constructor
    public HealthRecord(int id, int seniorId, String type, String title, String description,
                       String dateTime, String reminderTime, String notes,
                       String status, String createdAt) {
        this.id = id;
        this.seniorId = seniorId;
        this.type = type;
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.reminderTime = reminderTime;
        this.notes = notes;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getSeniorId() {
        return seniorId;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getReminderTime() {
        return reminderTime;
    }


    public String getNotes() {
        return notes;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setSeniorId(int seniorId) {
        this.seniorId = seniorId;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public void setReminderTime(String reminderTime) {
        this.reminderTime = reminderTime;
    }


    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public String getTypeDisplayName() {
        if (type == null) return "Unknown";
        
        switch (type.toLowerCase()) {
            case "medication":
                return "Medication";
            case "appointment":
                return "Appointment";
            case "condition":
                return "Condition";
            default:
                return type.substring(0, 1).toUpperCase() + type.substring(1).toLowerCase();
        }
    }

    public String getFormattedDateTime() {
            if (dateTime == null || dateTime.isEmpty()) {
                return "No date set";
            }
            
            try {
                // Convert from "YYYY-MM-DDTHH:mm:ss" to more readable format with 12-hour time
                String[] parts = dateTime.split("T");
                if (parts.length == 2) {
                    String datePart = parts[0]; // YYYY-MM-DD
                    String timePart = parts[1]; // HH:mm:ss
                    
                    // Format date part
                    String[] dateParts = datePart.split("-");
                    if (dateParts.length == 3) {
                        String year = dateParts[0];
                        String month = dateParts[1];
                        String day = dateParts[2];
                        
                        // Format time part (remove seconds and convert to 12-hour format)
                        String[] timeParts = timePart.split(":");
                        if (timeParts.length >= 2) {
                            int hour24 = Integer.parseInt(timeParts[0]);
                            int minute = Integer.parseInt(timeParts[1]);
                            
                            // Convert to 12-hour format
                            String amPm = hour24 >= 12 ? "PM" : "AM";
                            int hour12 = hour24;
                            if (hour12 == 0) {
                                hour12 = 12; // 12 AM
                            } else if (hour12 > 12) {
                                hour12 = hour12 - 12; // Convert to 12-hour format
                            }
                            
                            return String.format("%s/%s/%s at %d:%02d %s", 
                                    month, day, year, hour12, minute, amPm);
                        }
                    }
                }
            } catch (Exception e) {
                // If parsing fails, return original
            }
            
            return dateTime;
        }

    @Override
    public String toString() {
        return "HealthRecord{" +
                "id=" + id +
                ", seniorId=" + seniorId +
                ", type='" + type + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", dateTime='" + dateTime + '\'' +
                ", reminderTime='" + reminderTime + '\'' +
                ", notes='" + notes + '\'' +
                ", status='" + status + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
