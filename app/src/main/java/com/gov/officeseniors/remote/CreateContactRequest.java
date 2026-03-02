package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class CreateContactRequest {
    @SerializedName("seniorId")
    private String seniorId;  // API expects String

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
    private Boolean isEmergency;

    public CreateContactRequest() {}

    public CreateContactRequest(int seniorId, String name, String phone, String email,
                                String relationship, String role, boolean isEmergency) {
        this.seniorId = String.valueOf(seniorId);  // Convert int to String
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.relationship = relationship;
        this.role = role;
        this.isEmergency = isEmergency;
    }

    // Getters and Setters
    public String getSeniorId() {
        return seniorId;
    }

    public void setSeniorId(String seniorId) {
        this.seniorId = seniorId;
    }

    public void setSeniorId(int seniorId) {
        this.seniorId = String.valueOf(seniorId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Boolean getIsEmergency() {
        return isEmergency;
    }

    public void setIsEmergency(Boolean isEmergency) {
        this.isEmergency = isEmergency;
    }

    @Override
    public String toString() {
        return "CreateContactRequest{" +
                "seniorId='" + seniorId + '\'' +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", relationship='" + relationship + '\'' +
                ", role='" + role + '\'' +
                ", isEmergency=" + isEmergency +
                '}';
    }
}

