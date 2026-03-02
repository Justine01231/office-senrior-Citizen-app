package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class CompleteProfileRequest {
    @SerializedName("phone")
    private String phone;
    
    @SerializedName("address")
    private String address;
    
    @SerializedName("dateOfBirth")
    private String dateOfBirth;
    
    @SerializedName("emergencyContactName")
    private String emergencyContactName;
    
    @SerializedName("emergencyContactPhone")
    private String emergencyContactPhone;
    
    @SerializedName("gender")
    private String gender;
    
    @SerializedName("socialSecurity")
    private String socialSecurity; // Optional
    
    // Constructor
    public CompleteProfileRequest(String phone, String address, String dateOfBirth, 
                                String gender, String emergencyContactName, String emergencyContactPhone, 
                                String socialSecurity) {
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactPhone = emergencyContactPhone;
        this.socialSecurity = socialSecurity;
    }
    
    // Getters and setters
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getDateOfBirth() {
        return dateOfBirth;
    }
    
    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public String getEmergencyContactName() {
        return emergencyContactName;
    }
    
    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }
    
    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }
    
    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }
    
    public String getSocialSecurity() {
        return socialSecurity;
    }
    
    public void setSocialSecurity(String socialSecurity) {
        this.socialSecurity = socialSecurity;
    }
}
