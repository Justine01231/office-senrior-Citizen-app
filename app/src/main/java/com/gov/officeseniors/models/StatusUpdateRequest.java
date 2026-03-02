package com.gov.officeseniors.models;

public class StatusUpdateRequest {
    private boolean isActive;
    
    public StatusUpdateRequest(boolean isActive) {
        this.isActive = isActive;
    }
    
    // Getter
    public boolean isActive() {
        return isActive;
    }
    
    // Setter
    public void setActive(boolean active) {
        isActive = active;
    }
}
