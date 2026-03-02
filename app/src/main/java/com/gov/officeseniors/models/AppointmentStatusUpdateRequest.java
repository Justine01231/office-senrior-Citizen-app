package com.gov.officeseniors.models;

public class AppointmentStatusUpdateRequest {
    private String status;
    
    public AppointmentStatusUpdateRequest(String status) {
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
