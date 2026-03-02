package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class Contact {
    @SerializedName("id")
    private int id;

    @SerializedName("seniorId")
    private int seniorId;

    @SerializedName("name")
    private String name;

    @SerializedName("phone")
    private String phone;

    @SerializedName("email")
    private String email;

    @SerializedName("relationship")
    private String relationship;

    @SerializedName("role")
    private String role;

    @SerializedName("isEmergency")
    private boolean isEmergency;

    @SerializedName("createdAt")
    private String createdAt;

    // Default constructor
    public Contact() {}

    // Constructor for creating new contacts (without id, createdAt)
    public Contact(int seniorId, String name, String phone, String email,
                   String relationship, String role, boolean isEmergency) {
        this.seniorId = seniorId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.relationship = relationship;
        this.role = role;
        this.isEmergency = isEmergency;
    }

    // Full constructor
    public Contact(int id, int seniorId, String name, String phone, String email,
                   String relationship, String role, boolean isEmergency, String createdAt) {
        this.id = id;
        this.seniorId = seniorId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.relationship = relationship;
        this.role = role;
        this.isEmergency = isEmergency;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getSeniorId() {
        return seniorId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getRelationship() {
        return relationship;
    }

    public String getRole() {
        return role;
    }

    public boolean isEmergency() {
        return isEmergency;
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

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setEmergency(boolean emergency) {
        isEmergency = emergency;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public String getRelationshipDisplayName() {
        if (relationship == null || relationship.isEmpty()) {
            return "Contact";
        }
        
        switch (relationship.toLowerCase()) {
            case "spouse":
                return "Spouse";
            case "child":
                return "Child";
            case "parent":
                return "Parent";
            case "sibling":
                return "Sibling";
            case "friend":
                return "Friend";
            case "neighbor":
                return "Neighbor";
            case "caregiver":
                return "Caregiver";
            case "doctor":
                return "Doctor";
            case "case_worker":
                return "Case Worker";
            case "other":
                return "Other";
            default:
                return relationship.substring(0, 1).toUpperCase() + relationship.substring(1).toLowerCase();
        }
    }

    public String getRoleDisplayName() {
        if (role == null || role.isEmpty()) {
            return "";
        }
        
        switch (role.toLowerCase()) {
            case "primary_contact":
                return "Primary Contact";
            case "emergency_contact":
                return "Emergency Contact";
            case "healthcare_proxy":
                return "Healthcare Proxy";
            case "power_of_attorney":
                return "Power of Attorney";
            case "family":
                return "Family";
            case "medical":
                return "Medical";
            default:
                return role.replace("_", " ").substring(0, 1).toUpperCase() + 
                       role.replace("_", " ").substring(1).toLowerCase();
        }
    }

    public String getEmergencyStatus() {
        return isEmergency ? "Emergency Contact" : "";
    }

    public boolean hasPhone() {
        return phone != null && !phone.trim().isEmpty();
    }

    public boolean hasEmail() {
        return email != null && !email.trim().isEmpty();
    }

    public String getFormattedPhone() {
        if (!hasPhone()) return "No phone";
        
        // Basic phone formatting (you can enhance this)
        String cleaned = phone.replaceAll("[^0-9]", "");
        if (cleaned.length() == 10) {
            return String.format("(%s) %s-%s",
                    cleaned.substring(0, 3),
                    cleaned.substring(3, 6),
                    cleaned.substring(6, 10));
        }
        return phone;
    }

    @Override
    public String toString() {
        return "Contact{" +
                "id=" + id +
                ", seniorId=" + seniorId +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", relationship='" + relationship + '\'' +
                ", role='" + role + '\'' +
                ", isEmergency=" + isEmergency +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}

