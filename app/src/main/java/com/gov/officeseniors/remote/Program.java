package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class Program {
    @SerializedName("id")
    private int id;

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
    private int capacity;

    @SerializedName("cost")
    private String cost;

    @SerializedName("createdAt")
    private String createdAt;

    // Default constructor
    public Program() {}

    // Constructor for creating new programs (without id, createdAt)
    public Program(String name, String description, String category, String scheduleDays,
                   String location, String instructor, int capacity, String cost) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.scheduleDays = scheduleDays;
        this.location = location;
        this.instructor = instructor;
        this.capacity = capacity;
        this.cost = cost;
    }

    // Full constructor
    public Program(int id, String name, String description, String category, String scheduleDays,
                   String location, String instructor, int capacity, String cost, String createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.scheduleDays = scheduleDays;
        this.location = location;
        this.instructor = instructor;
        this.capacity = capacity;
        this.cost = cost;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getScheduleDays() {
        return scheduleDays;
    }

    public String getLocation() {
        return location;
    }

    public String getInstructor() {
        return instructor;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getCost() {
        return cost;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setScheduleDays(String scheduleDays) {
        this.scheduleDays = scheduleDays;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setCost(String cost) {
        this.cost = cost;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public String getCategoryDisplayName() {
        if (category == null) return "General";
        
        switch (category.toLowerCase()) {
            case "fitness":
                return "Fitness & Exercise";
            case "education":
                return "Education & Learning";
            case "social":
                return "Social Activities";
            case "health":
                return "Health & Wellness";
            case "arts":
                return "Arts & Crafts";
            case "recreation":
                return "Recreation";
            default:
                return category.substring(0, 1).toUpperCase() + category.substring(1).toLowerCase();
        }
    }

    public String getFormattedSchedule() {
        if (scheduleDays == null || scheduleDays.trim().isEmpty()) {
            return "Schedule TBD";
        }
        return scheduleDays;
    }

    public String getFormattedCost() {
        if (cost == null || cost.trim().isEmpty()) {
            return "Free";
        }
        
        // If cost doesn't start with currency symbol, add it
        if (!cost.startsWith("$") && !cost.toLowerCase().contains("free")) {
            return "$" + cost;
        }
        
        return cost;
    }

    public String getCapacityInfo() {
        return capacity > 0 ? "Capacity: " + capacity : "No limit";
    }

    @Override
    public String toString() {
        return "Program{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", category='" + category + '\'' +
                ", scheduleDays='" + scheduleDays + '\'' +
                ", location='" + location + '\'' +
                ", instructor='" + instructor + '\'' +
                ", capacity=" + capacity +
                ", cost='" + cost + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
