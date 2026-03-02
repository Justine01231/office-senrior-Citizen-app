package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class Benefit {
    @SerializedName("id")
    private int id;

    @SerializedName("seniorId")
    private int seniorId;

    @SerializedName("benefitType")
    private String benefitType;

    @SerializedName("applicationDate")
    private String applicationDate; // Format: "YYYY-MM-DD"

    @SerializedName("renewalDate")
    private String renewalDate; // Format: "YYYY-MM-DD"

    @SerializedName("amount")
    private String amount;

    @SerializedName("status")
    private String status;

    @SerializedName("caseWorker")
    private String caseWorker;

    @SerializedName("notes")
    private String notes;

    @SerializedName("createdAt")
    private String createdAt;

    // Default constructor
    public Benefit() {}

    // Constructor for creating new benefits (without id, createdAt)
    public Benefit(int seniorId, String benefitType, String applicationDate, 
                   String renewalDate, String amount, String status, 
                   String caseWorker, String notes) {
        this.seniorId = seniorId;
        this.benefitType = benefitType;
        this.applicationDate = applicationDate;
        this.renewalDate = renewalDate;
        this.amount = amount;
        this.status = status;
        this.caseWorker = caseWorker;
        this.notes = notes;
    }

    // Full constructor
    public Benefit(int id, int seniorId, String benefitType, String applicationDate,
                   String renewalDate, String amount, String status, String caseWorker,
                   String notes, String createdAt) {
        this.id = id;
        this.seniorId = seniorId;
        this.benefitType = benefitType;
        this.applicationDate = applicationDate;
        this.renewalDate = renewalDate;
        this.amount = amount;
        this.status = status;
        this.caseWorker = caseWorker;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getSeniorId() {
        return seniorId;
    }

    public String getBenefitType() {
        return benefitType;
    }

    public String getApplicationDate() {
        return applicationDate;
    }

    public String getRenewalDate() {
        return renewalDate;
    }

    public String getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getCaseWorker() {
        return caseWorker;
    }

    public String getNotes() {
        return notes;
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

    public void setBenefitType(String benefitType) {
        this.benefitType = benefitType;
    }

    public void setApplicationDate(String applicationDate) {
        this.applicationDate = applicationDate;
    }

    public void setRenewalDate(String renewalDate) {
        this.renewalDate = renewalDate;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCaseWorker(String caseWorker) {
        this.caseWorker = caseWorker;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public String getBenefitTypeDisplayName() {
        if (benefitType == null) return "Unknown";
        
        switch (benefitType.toLowerCase()) {
            case "social_security":
                return "Social Security";
            case "medicare":
                return "Medicare";
            case "medicaid":
                return "Medicaid";
            case "food_stamps":
                return "Food Stamps";
            case "housing_assistance":
                return "Housing Assistance";
            case "disability":
                return "Disability";
            default:
                return benefitType.replace("_", " ").toUpperCase();
        }
    }

    public String getFormattedApplicationDate() {
        if (applicationDate == null || applicationDate.isEmpty()) {
            return "No date set";
        }
        
        try {
            // Convert from "YYYY-MM-DD" to "MM/DD/YYYY"
            String[] parts = applicationDate.split("-");
            if (parts.length == 3) {
                return parts[1] + "/" + parts[2] + "/" + parts[0];
            }
        } catch (Exception e) {
            // If parsing fails, return original
        }
        
        return applicationDate;
    }

    public String getFormattedRenewalDate() {
        if (renewalDate == null || renewalDate.isEmpty()) {
            return "No renewal date";
        }
        
        try {
            // Convert from "YYYY-MM-DD" to "MM/DD/YYYY"
            String[] parts = renewalDate.split("-");
            if (parts.length == 3) {
                return parts[1] + "/" + parts[2] + "/" + parts[0];
            }
        } catch (Exception e) {
            // If parsing fails, return original
        }
        
        return renewalDate;
    }

    public String getStatusDisplayName() {
        if (status == null) return "Unknown";
        
        switch (status.toLowerCase()) {
            case "approved":
                return "Approved";
            case "pending":
                return "Pending";
            case "denied":
                return "Denied";
            case "expired":
                return "Expired";
            case "under_review":
                return "Under Review";
            default:
                return status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
        }
    }

    @Override
    public String toString() {
        return "Benefit{" +
                "id=" + id +
                ", seniorId=" + seniorId +
                ", benefitType='" + benefitType + '\'' +
                ", applicationDate='" + applicationDate + '\'' +
                ", renewalDate='" + renewalDate + '\'' +
                ", amount='" + amount + '\'' +
                ", status='" + status + '\'' +
                ", caseWorker='" + caseWorker + '\'' +
                ", notes='" + notes + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
