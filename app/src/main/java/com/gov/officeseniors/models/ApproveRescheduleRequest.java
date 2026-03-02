package com.gov.officeseniors.models;

public class ApproveRescheduleRequest {
    private String newDate;
    private String newTime;
    private String notes;

    // Constructors
    public ApproveRescheduleRequest() {}

    public ApproveRescheduleRequest(String newDate, String newTime, String notes) {
        this.newDate = newDate;
        this.newTime = newTime;
        this.notes = notes;
    }

    public ApproveRescheduleRequest(String newDate, String newTime) {
        this.newDate = newDate;
        this.newTime = newTime;
    }

    // Getters and Setters
    public String getNewDate() {
        return newDate;
    }

    public void setNewDate(String newDate) {
        this.newDate = newDate;
    }

    public String getNewTime() {
        return newTime;
    }

    public void setNewTime(String newTime) {
        this.newTime = newTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}