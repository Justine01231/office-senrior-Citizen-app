package com.gov.officeseniors.models;

import java.util.List;

public class FinancialDistributionResponse {
    private boolean success;
    private String message;
    private List<FinancialDistribution> data;
    private int count;

    // Constructors
    public FinancialDistributionResponse() {}

    public FinancialDistributionResponse(boolean success, String message,
                                        List<FinancialDistribution> data, int count) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.count = count;
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<FinancialDistribution> getData() { return data; }
    public void setData(List<FinancialDistribution> data) { this.data = data; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
}
