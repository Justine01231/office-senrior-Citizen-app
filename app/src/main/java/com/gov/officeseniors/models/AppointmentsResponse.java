package com.gov.officeseniors.models;

import java.util.List;

public class AppointmentsResponse {
    private boolean success;
    private List<Appointment> data;
    private int count;
    private String error;
    private String details;

    // Constructors
    public AppointmentsResponse() {}

    public AppointmentsResponse(boolean success, List<Appointment> data, int count) {
        this.success = success;
        this.data = data;
        this.count = count;
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public List<Appointment> getData() { return data; }
    public void setData(List<Appointment> data) { this.data = data; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    
    // Additional getters for backward compatibility
    public List<Appointment> getAppointments() { return data; }
    public String getMessage() { return error; }
}
