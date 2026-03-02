package com.gov.officeseniors.models;

public class AppointmentResponse {
    private boolean success;
    private Appointment data;
    private String message;
    private String error;
    private String details;

    // Constructors
    public AppointmentResponse() {}

    public AppointmentResponse(boolean success, Appointment data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public Appointment getData() { return data; }
    public void setData(Appointment data) { this.data = data; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
