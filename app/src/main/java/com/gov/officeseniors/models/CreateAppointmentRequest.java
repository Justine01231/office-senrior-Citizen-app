package com.gov.officeseniors.models;

public class CreateAppointmentRequest {
    private int seniorId;
    private Integer staffId;
    private String title;
    private String type;
    private String description;
    private String appointmentDate;
    private String appointmentTime;
    private Integer duration;
    private String location;
    private String doctorName;
    private String contactPhone;
    private String status;
    private String notes;

    // Constructor
    public CreateAppointmentRequest(int seniorId, String title, String type, 
                                  String appointmentDate, String appointmentTime) {
        this.seniorId = seniorId;
        this.title = title;
        this.type = type;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = "scheduled";
        this.duration = 30;
    }

    // Getters and Setters
    public int getSeniorId() { return seniorId; }
    public void setSeniorId(int seniorId) { this.seniorId = seniorId; }

    public Integer getStaffId() { return staffId; }
    public void setStaffId(Integer staffId) { this.staffId = staffId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }

    public String getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
