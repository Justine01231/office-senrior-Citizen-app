package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

public class UserProfile {
    @SerializedName("id")
    private int id;
    
    @SerializedName("username")
    private String username;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("firstName")
    private String firstName;
    
    @SerializedName("lastName")
    private String lastName;
    
    @SerializedName("role")
    private String role;
    
    @SerializedName("isActive")
    private boolean isActive;
    
    @SerializedName("createdAt")
    private String createdAt;
    
    @SerializedName("updatedAt")
    private String updatedAt;
    
    @SerializedName("phone")
    private String phone;
    
    @SerializedName("address")
    private String address;
    
    @SerializedName("dateOfBirth")
    private String dateOfBirth;
    
    @SerializedName("gender")
    private String gender;
    
    @SerializedName("emergencyContactName")
    private String emergencyContactName;
    
    @SerializedName("emergencyContactPhone")
    private String emergencyContactPhone;
    
    @SerializedName("socialSecurity")
    private String socialSecurity;
    
    @SerializedName("profileCompleted")
    private boolean profileCompleted;
    
    @SerializedName("approvalStatus")
    private String approvalStatus;
    
    // Constructors
    public UserProfile() {}
    
    public UserProfile(int id, String email, String firstName, String lastName, String role, String createdAt) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.createdAt = createdAt;
    }
    
    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getRole() { return role; }
    public boolean isActive() { return isActive; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setRole(String role) { this.role = role; }
    public void setActive(boolean active) { isActive = active; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getEmergencyContactName() { return emergencyContactName; }
    public void setEmergencyContactName(String emergencyContactName) { this.emergencyContactName = emergencyContactName; }
    
    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public void setEmergencyContactPhone(String emergencyContactPhone) { this.emergencyContactPhone = emergencyContactPhone; }
    
    public String getSocialSecurity() { return socialSecurity; }
    public void setSocialSecurity(String socialSecurity) { this.socialSecurity = socialSecurity; }
    
    public boolean isProfileCompleted() { return profileCompleted; }
    public void setProfileCompleted(boolean profileCompleted) { this.profileCompleted = profileCompleted; }
    
    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    
    // Helper methods
    public String getFullName() {
        if (firstName == null && lastName == null) return "User";
        if (firstName == null) return lastName;
        if (lastName == null) return firstName;
        return firstName + " " + lastName;
    }
    
    public String getRoleDisplayName() {
        switch (role) {
            case "ADMIN": return "Administrator";
            case "STAFF": return "Staff Member";
            case "SENIOR": return "Senior Citizen";
            case "FAMILY": return "Family Member";
            default: return role;
        }
    }
    
    /**
     * Calculate age from date of birth
     * @return age in years, or 0 if date of birth is not set
     */
    public int getAge() {
        if (dateOfBirth == null || dateOfBirth.isEmpty()) {
            return 0;
        }
        
        try {
            // Parse date of birth (expected format: yyyy-MM-dd)
            LocalDate birthDate = LocalDate.parse(dateOfBirth);
            LocalDate currentDate = LocalDate.now();
            
            // Calculate age
            return Period.between(birthDate, currentDate).getYears();
        } catch (Exception e) {
            // If parsing fails, return 0
            return 0;
        }
    }
    
    /**
     * Get formatted age string
     * @return age as "X years old" or "Age not available"
     */
    public String getAgeString() {
        int age = getAge();
        if (age > 0) {
            return age + " years old";
        } else {
            return "Age not available";
        }
    }
}
