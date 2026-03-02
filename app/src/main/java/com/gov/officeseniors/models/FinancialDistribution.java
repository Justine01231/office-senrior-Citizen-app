package com.gov.officeseniors.models;

public class FinancialDistribution {
    private int id;
    private int seniorId;
    private String seniorName;
    private String seniorInitials;
    private String amount;
    private String distributionDate;
    private String status; // "unclaimed" or "claimed"
    private String claimedDate;
    private String category; // Emergency Aid, Monthly Allowance, Medical Subsidy, Housing Support, Other
    private String description;
    private int createdBy;
    private String createdAt;

    // Constructors
    public FinancialDistribution() {}

    public FinancialDistribution(int id, int seniorId, String seniorName, String seniorInitials,
                                 String amount, String distributionDate, String status,
                                 String claimedDate, String category, String description,
                                 int createdBy, String createdAt) {
        this.id = id;
        this.seniorId = seniorId;
        this.seniorName = seniorName;
        this.seniorInitials = seniorInitials;
        this.amount = amount;
        this.distributionDate = distributionDate;
        this.status = status;
        this.claimedDate = claimedDate;
        this.category = category;
        this.description = description;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSeniorId() { return seniorId; }
    public void setSeniorId(int seniorId) { this.seniorId = seniorId; }

    public String getSeniorName() { return seniorName; }
    public void setSeniorName(String seniorName) { this.seniorName = seniorName; }

    public String getSeniorInitials() { return seniorInitials; }
    public void setSeniorInitials(String seniorInitials) { this.seniorInitials = seniorInitials; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getDistributionDate() { return distributionDate; }
    public void setDistributionDate(String distributionDate) { this.distributionDate = distributionDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getClaimedDate() { return claimedDate; }
    public void setClaimedDate(String claimedDate) { this.claimedDate = claimedDate; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    // Helper method to check if unclaimed
    public boolean isUnclaimed() {
        return "unclaimed".equalsIgnoreCase(status);
    }

    // Helper method to check if claimed
    public boolean isClaimed() {
        return "claimed".equalsIgnoreCase(status);
    }
}
