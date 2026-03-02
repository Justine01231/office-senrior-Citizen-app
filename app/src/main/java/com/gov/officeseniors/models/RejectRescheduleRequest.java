package com.gov.officeseniors.models;

public class RejectRescheduleRequest {
    private String reason;

    // Constructors
    public RejectRescheduleRequest() {}

    public RejectRescheduleRequest(String reason) {
        this.reason = reason;
    }

    // Getters and Setters
    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}