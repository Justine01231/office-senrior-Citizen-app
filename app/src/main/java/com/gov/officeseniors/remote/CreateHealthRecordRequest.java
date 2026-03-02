package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class CreateHealthRecordRequest {
    @SerializedName("seniorId")
    private String seniorId;

    @SerializedName("type")
    private String type;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("dateTime")
    private String dateTime;

    @SerializedName("reminderTime")
    private String reminderTime;


    @SerializedName("notes")
    private String notes;
    
    // Recurrence fields
    @SerializedName("isRecurring")
    private boolean isRecurring;
    
    @SerializedName("recurrencePattern")
    private String recurrencePattern;
    
    @SerializedName("recurrenceTime")
    private String recurrenceTime;
    
    @SerializedName("startDate")
    private String startDate;
    
    @SerializedName("endDate")
    private String endDate;
    
    @SerializedName("recurrenceDays")
    private String recurrenceDays;
    
    // Emergency contact fields
    @SerializedName("contactName")
    private String contactName;
    
    @SerializedName("contactPhone")
    private String contactPhone;
    
    @SerializedName("relationship")
    private String relationship;
    
    // Vaccination fields
    @SerializedName("vaccineName")
    private String vaccineName;
    
    @SerializedName("vaccinationDate")
    private String vaccinationDate;
    
    @SerializedName("nextDueDate")
    private String nextDueDate;
    
    @SerializedName("vaccineProvider")
    private String vaccineProvider;
    
    // Health condition fields
    @SerializedName("severity")
    private String severity;
    
    @SerializedName("diagnosedDate")
    private String diagnosedDate;
    
    @SerializedName("treatment")
    private String treatment;
    
    // Medical test fields
    @SerializedName("testType")
    private String testType;
    
    @SerializedName("testResults")
    private String testResults;
    
    @SerializedName("labFacility")
    private String labFacility;
    
    @SerializedName("testDate")
    private String testDate;
    
    // Allergy fields
    @SerializedName("allergen")
    private String allergen;
    
    @SerializedName("reaction")
    private String reaction;
    
    @SerializedName("allergySeverity")
    private String allergySeverity;
    
    // Exercise/Therapy fields
    @SerializedName("activityType")
    private String activityType;
    
    @SerializedName("duration")
    private String duration;
    
    @SerializedName("exerciseFrequency")
    private String exerciseFrequency;
    
    @SerializedName("therapist")
    private String therapist;
    
    @SerializedName("sessionDate")
    private String sessionDate;

    // Constructor
    public CreateHealthRecordRequest(String seniorId, String type, String title, String description,
                                   String dateTime, String reminderTime, String notes) {
        this.seniorId = seniorId;
        this.type = type;
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.reminderTime = reminderTime;
        this.notes = notes;
    }

    // Getters and Setters
    public String getSeniorId() {
        return seniorId;
    }

    public void setSeniorId(String seniorId) {
        this.seniorId = seniorId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public String getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(String reminderTime) {
        this.reminderTime = reminderTime;
    }


    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Recurrence getters and setters
    public boolean isRecurring() {
        return isRecurring;
    }

    public void setRecurring(boolean recurring) {
        isRecurring = recurring;
    }

    public String getRecurrencePattern() {
        return recurrencePattern;
    }

    public void setRecurrencePattern(String recurrencePattern) {
        this.recurrencePattern = recurrencePattern;
    }

    public String getRecurrenceTime() {
        return recurrenceTime;
    }

    public void setRecurrenceTime(String recurrenceTime) {
        this.recurrenceTime = recurrenceTime;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getRecurrenceDays() {
        return recurrenceDays;
    }

    public void setRecurrenceDays(String recurrenceDays) {
        this.recurrenceDays = recurrenceDays;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    @Override
    public String toString() {
        return "CreateHealthRecordRequest{" +
                "seniorId='" + seniorId + '\'' +
                ", type='" + type + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", dateTime='" + dateTime + '\'' +
                ", reminderTime='" + reminderTime + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
}
