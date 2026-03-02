package com.gov.officeseniors.models;

import java.io.Serializable;

public class RescheduleRequest implements Serializable {
    private int id;
    private int appointmentId;
    private int seniorId;
    private String seniorName;
    private String reason;
    private String requestedDate;
    private String requestedTime;
    private String status; // pending, approved, rejected
    private String requestDate;
    private String appointmentTitle;
    private String originalDate;
    private String originalTime;

    // Constructors
    public RescheduleRequest() {}

    public RescheduleRequest(int appointmentId, String reason, String requestedDate, String requestedTime) {
        this.appointmentId = appointmentId;
        this.reason = reason;
        this.requestedDate = requestedDate;
        this.requestedTime = requestedTime;
        this.status = "pending";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getSeniorId() {
        return seniorId;
    }

    public void setSeniorId(int seniorId) {
        this.seniorId = seniorId;
    }

    public String getSeniorName() {
        return seniorName;
    }

    public void setSeniorName(String seniorName) {
        this.seniorName = seniorName;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }

    public String getAppointmentTitle() {
        return appointmentTitle;
    }

    public void setAppointmentTitle(String appointmentTitle) {
        this.appointmentTitle = appointmentTitle;
    }

    public String getOriginalDate() {
        return originalDate;
    }

    public void setOriginalDate(String originalDate) {
        this.originalDate = originalDate;
    }

    public String getOriginalTime() {
        return originalTime;
    }

    public void setOriginalTime(String originalTime) {
        this.originalTime = originalTime;
    }

    // Helper methods
    public boolean isPending() {
        return "pending".equalsIgnoreCase(status);
    }

    public boolean isApproved() {
        return "approved".equalsIgnoreCase(status);
    }

    public boolean isRejected() {
        return "rejected".equalsIgnoreCase(status);
    }

    public String getFormattedRequestedDateTime() {
        if (requestedDate != null && requestedTime != null) {
            return requestedDate + " at " + requestedTime;
        }
        return "";
    }

    public String getFormattedOriginalDateTime() {
        if (originalDate != null && originalTime != null) {
            return originalDate + " at " + originalTime;
        }
        return "";
    }
}