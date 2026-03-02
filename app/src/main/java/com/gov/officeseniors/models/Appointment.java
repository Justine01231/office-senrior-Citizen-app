package com.gov.officeseniors.models;

import java.io.Serializable;

public class Appointment implements Serializable {
    private int id;
    private String title;
    private String type;
    private String seniorName;
    private String seniorPhone;
    private String date;
    private String time;
    private String location;
    private String notes;
    private String status; // scheduled, completed, cancelled, rescheduled
    private boolean isToday;
    private boolean isUpcoming;

    // Constructors
    public Appointment() {}

    public Appointment(int id, String title, String type, String seniorName, String seniorPhone,
                      String date, String time, String location, String notes, String status) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.seniorName = seniorName;
        this.seniorPhone = seniorPhone;
        this.date = date;
        this.time = time;
        this.location = location;
        this.notes = notes;
        this.status = status;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSeniorName() {
        return seniorName;
    }

    public void setSeniorName(String seniorName) {
        this.seniorName = seniorName;
    }

    public String getSeniorPhone() {
        return seniorPhone;
    }

    public void setSeniorPhone(String seniorPhone) {
        this.seniorPhone = seniorPhone;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isToday() {
        return isToday;
    }

    public void setToday(boolean today) {
        isToday = today;
    }

    public boolean isUpcoming() {
        return isUpcoming;
    }

    public void setUpcoming(boolean upcoming) {
        isUpcoming = upcoming;
    }

    // Helper methods
    public String getSeniorInitials() {
        if (seniorName == null || seniorName.isEmpty()) {
            return "??";
        }
        
        String[] parts = seniorName.split(" ");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        } else {
            return seniorName.substring(0, Math.min(2, seniorName.length())).toUpperCase();
        }
    }

    public String getFormattedTime() {
        if (time == null || time.isEmpty()) {
            return "";
        }
        
        // Convert 24-hour format to 12-hour format with AM/PM
        try {
            String[] parts = time.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            
            String period = hour >= 12 ? "PM" : "AM";
            if (hour > 12) {
                hour -= 12;
            } else if (hour == 0) {
                hour = 12;
            }
            
            return String.format("%d:%02d %s", hour, minute, period);
        } catch (Exception e) {
            return time;
        }
    }

    public String getTimeOnly() {
        String formatted = getFormattedTime();
        if (formatted.contains(" ")) {
            return formatted.split(" ")[0];
        }
        return formatted;
    }

    public String getPeriodOnly() {
        String formatted = getFormattedTime();
        if (formatted.contains(" ")) {
            return formatted.split(" ")[1];
        }
        return "";
    }

    public boolean isCompleted() {
        return "completed".equalsIgnoreCase(status);
    }

    public boolean isCancelled() {
        return "cancelled".equalsIgnoreCase(status);
    }

    public boolean isScheduled() {
        return "scheduled".equalsIgnoreCase(status);
    }

    public boolean isRescheduled() {
        return "rescheduled".equalsIgnoreCase(status);
    }
    
    // Additional fields and getters for backend compatibility
    private String doctorName;
    private String description;
    private String appointmentDate;
    private String appointmentTime;
    
    // Reschedule request fields
    private boolean hasRescheduleRequest;
    private String rescheduleRequestId;
    private String rescheduleReason;
    private String priority; // low, medium, high, urgent
    
    public String getDoctorName() { 
        return doctorName != null ? doctorName : ""; 
    }
    
    public void setDoctorName(String doctorName) { 
        this.doctorName = doctorName; 
    }
    
    public String getDescription() { 
        return description != null ? description : ""; 
    }
    
    public void setDescription(String description) { 
        this.description = description; 
    }
    
    public String getAppointmentDate() { 
        return appointmentDate != null ? appointmentDate : date; 
    }
    
    public void setAppointmentDate(String appointmentDate) { 
        this.appointmentDate = appointmentDate; 
    }
    
    public String getAppointmentTime() { 
        return appointmentTime != null ? appointmentTime : time; 
    }
    
    public void setAppointmentTime(String appointmentTime) { 
        this.appointmentTime = appointmentTime; 
    }
    
    // Reschedule request getters and setters
    public boolean hasRescheduleRequest() {
        return hasRescheduleRequest;
    }
    
    public void setHasRescheduleRequest(boolean hasRescheduleRequest) {
        this.hasRescheduleRequest = hasRescheduleRequest;
    }
    
    public String getRescheduleRequestId() {
        return rescheduleRequestId;
    }
    
    public void setRescheduleRequestId(String rescheduleRequestId) {
        this.rescheduleRequestId = rescheduleRequestId;
    }
    
    public String getRescheduleReason() {
        return rescheduleReason;
    }
    
    public void setRescheduleReason(String rescheduleReason) {
        this.rescheduleReason = rescheduleReason;
    }
    
    public String getPriority() {
        return priority != null ? priority : "medium";
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public boolean isHighPriority() {
        return "high".equals(priority) || "urgent".equals(priority);
    }
}
