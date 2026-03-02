package com.gov.officeseniors.models;

public class DistributionStatusRequest {
    private String status;
    
    public DistributionStatusRequest(String status) {
        this.status = status;
    }
    
    // Getter
    public String getStatus() {
        return status;
    }
    
    // Setter
    public void setStatus(String status) {
        this.status = status;
    }
}
