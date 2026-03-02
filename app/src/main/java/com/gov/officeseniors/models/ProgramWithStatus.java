package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class ProgramWithStatus {
    @SerializedName("id")
    private Integer id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("description")
    private String description;
    
    @SerializedName("category")
    private String category;
    
    @SerializedName("scheduleDays")
    private String scheduleDays;
    
    @SerializedName("location")
    private String location;
    
    @SerializedName("instructor")
    private String instructor;
    
    @SerializedName("capacity")
    private Integer capacity;
    
    @SerializedName("cost")
    private String cost;
    
    @SerializedName("applicationStatus")
    private String applicationStatus;
    
    @SerializedName("isEnrolled")
    private boolean isEnrolled;
    
    @SerializedName("canApply")
    private boolean canApply;
    
    @SerializedName("createdAt")
    private String createdAt;
    
    // Constructors
    public ProgramWithStatus() {}
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getScheduleDays() { return scheduleDays; }
    public void setScheduleDays(String scheduleDays) { this.scheduleDays = scheduleDays; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    
    public String getCost() { return cost; }
    public void setCost(String cost) { this.cost = cost; }
    
    public String getApplicationStatus() { return applicationStatus; }
    public void setApplicationStatus(String applicationStatus) { this.applicationStatus = applicationStatus; }
    
    public boolean isIsEnrolled() { return isEnrolled; }
    public void setIsEnrolled(boolean isEnrolled) { this.isEnrolled = isEnrolled; }
    
    public boolean isCanApply() { return canApply; }
    public void setCanApply(boolean canApply) { this.canApply = canApply; }
    
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    
    // Helper method to get status display text
    public String getStatusDisplay() {
        if (isEnrolled) {
            return "Enrolled";
        } else if (applicationStatus != null) {
            switch (applicationStatus.toLowerCase()) {
                case "pending":
                    return "Application Pending";
                case "approved":
                    return "Application Approved";
                case "rejected":
                    return "Application Rejected";
                default:
                    return applicationStatus;
            }
        } else if (canApply) {
            return "Available";
        } else {
            return "Not Available";
        }
    }
    
    // Helper method to get button text
    public String getButtonText() {
        if (isEnrolled) {
            return "Enrolled";
        } else if (applicationStatus != null) {
            switch (applicationStatus.toLowerCase()) {
                case "pending":
                    return "Pending Review";
                case "approved":
                    return "Approved";
                case "rejected":
                    return "Application Rejected";
                default:
                    return applicationStatus;
            }
        } else if (canApply) {
            return "Apply Now";
        } else {
            return "Not Available";
        }
    }
}