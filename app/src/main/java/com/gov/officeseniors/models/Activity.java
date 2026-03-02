package com.gov.officeseniors.models;

import java.io.Serializable;

public class Activity implements Serializable {
    private int id;
    private String type;
    private String title;
    private String description;
    private String seniorName;
    private String staffName;
    private String timestamp;
    private String timeAgo;
    private String icon;
    private String color;
    private boolean isImportant;

    // Constructors
    public Activity() {}

    public Activity(int id, String type, String title, String description, String seniorName, 
                   String staffName, String timestamp, String timeAgo, String icon, String color, boolean isImportant) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.description = description;
        this.seniorName = seniorName;
        this.staffName = staffName;
        this.timestamp = timestamp;
        this.timeAgo = timeAgo;
        this.icon = icon;
        this.color = color;
        this.isImportant = isImportant;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSeniorName() {
        return seniorName;
    }

    public void setSeniorName(String seniorName) {
        this.seniorName = seniorName;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getTimeAgo() {
        return timeAgo;
    }

    public void setTimeAgo(String timeAgo) {
        this.timeAgo = timeAgo;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public boolean isImportant() {
        return isImportant;
    }

    public void setImportant(boolean important) {
        isImportant = important;
    }

    // Helper methods
    public String getSeniorInitials() {
        if (seniorName == null || seniorName.isEmpty()) {
            return "??";
        }
        
        String[] parts = seniorName.split(" ");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        } else {
            return seniorName.substring(0, Math.min(2, seniorName.length())).toUpperCase();
        }
    }

    public boolean isHealthRelated() {
        return "health_record".equals(type) || "medication".equals(type) || "appointment".equals(type);
    }

    public boolean isEmergency() {
        return "emergency_contact".equals(type) || isImportant;
    }

    public boolean isProfileRelated() {
        return "profile_update".equals(type) || "profile_complete".equals(type);
    }

    public boolean isStaffAction() {
        return "staff_assignment".equals(type) || "staff_action".equals(type);
    }
}
