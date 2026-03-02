package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

public class SetAvailabilityRequest {
    
    @SerializedName("isAvailable")
    private boolean isAvailable;
    
    public SetAvailabilityRequest(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
    
    // Getters and Setters
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
