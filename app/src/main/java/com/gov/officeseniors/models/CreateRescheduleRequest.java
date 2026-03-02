package com.gov.officeseniors.models;

public class CreateRescheduleRequest {
    private int appointmentId;
    private String reason;
    private String requestedDate;
    private String requestedTime;

    // Constructors
    public CreateRescheduleRequest() {}

    public CreateRescheduleRequest(int appointmentId, String reason, String requestedDate, String requestedTime) {
        this.appointmentId = appointmentId;
        this.reason = reason;
        this.requestedDate = requestedDate;
        this.requestedTime = requestedTime;
    }

    // Getters and Setters
    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getRequestedDate() {
        return requestedDate;
    }

    public void setRequestedDate(String requestedDate) {
        this.requestedDate = requestedDate;
    }

    public String getRequestedTime() {
        return requestedTime;
    }

    public void setRequestedTime(String requestedTime) {
        this.requestedTime = requestedTime;
    }
}