package com.gov.officeseniors.models;

public class FinancialDistributionRequest {
    private int seniorId;
    private String amount;
    private String category;
    private String distributionDate;
    private String description;

    // Constructor
    public FinancialDistributionRequest(int seniorId, String amount, String category,
                                       String distributionDate, String description) {
        this.seniorId = seniorId;
        this.amount = amount;
        this.category = category;
        this.distributionDate = distributionDate;
        this.description = description;
    }

    // Getters and Setters
    public int getSeniorId() { return seniorId; }
    public void setSeniorId(int seniorId) { this.seniorId = seniorId; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDistributionDate() { return distributionDate; }
    public void setDistributionDate(String distributionDate) { this.distributionDate = distributionDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
