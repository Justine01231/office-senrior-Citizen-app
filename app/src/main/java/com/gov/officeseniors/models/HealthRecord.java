package com.gov.officeseniors.models;

import java.io.Serializable;

public class HealthRecord implements Serializable {
    private int id;
    private int seniorId;
    private String seniorName;
    private String seniorLastName;
    private String type;
    private String title;
    private String description;
    private String dateTime;
    private String reminderTime;
    private String notes;
    private String status;
    private String createdAt;
    
    // Recurrence fields
    private boolean isRecurring;
    private String recurrencePattern; // daily, weekly, monthly, one-time
    private String recurrenceTime; // HH:MM format
    private String startDate;
    private String endDate;
    private String recurrenceDays; // For weekly: "mon,wed,fri"
    
    // Medication fields
    private String medicineName;
    private String dosage;
    private String frequency;
    private String refillDate;
    
    // Appointment fields
    private String doctorName;
    private String location;
    private String appointmentDate;
    
    // Emergency contact fields
    private String contactName;
    private String contactPhone;
    private String relationship;
    
    // Vaccination fields
    private String vaccineName;
    private String vaccinationDate;
    private String nextDueDate;
    private String vaccineProvider;
    
    // Health condition fields
    private String severity;
    private String diagnosedDate;
    private String treatment;
    
    // Medical test fields
    private String testType;
    private String testResults;
    private String labFacility;
    private String testDate;
    
    // Allergy fields
    private String allergen;
    private String reaction;
    private String allergySeverity;
    
    // Exercise/Therapy fields
    private String activityType;
    private String duration;
    private String exerciseFrequency;
    private String therapist;
    private String sessionDate;

    // Constructors
    public HealthRecord() {}

    public HealthRecord(String type, String title, String description, String dateTime, String reminderTime, String notes) {
        this.type = type;
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.reminderTime = reminderTime;
        this.notes = notes;
        this.status = "active";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getSeniorLastName() {
        return seniorLastName;
    }

    public void setSeniorLastName(String seniorLastName) {
        this.seniorLastName = seniorLastName;
    }

    public String getFullSeniorName() {
        if (seniorName != null && seniorLastName != null) {
            return seniorName + " " + seniorLastName;
        } else if (seniorName != null) {
            return seniorName;
        } else {
            return "Senior " + seniorId;
        }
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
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

    // Medication getters and setters
    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getRefillDate() {
        return refillDate;
    }

    public void setRefillDate(String refillDate) {
        this.refillDate = refillDate;
    }

    // Appointment getters and setters
    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    // Emergency contact getters and setters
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

    // Vaccination getters and setters
    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public String getVaccinationDate() {
        return vaccinationDate;
    }

    public void setVaccinationDate(String vaccinationDate) {
        this.vaccinationDate = vaccinationDate;
    }

    public String getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(String nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public String getVaccineProvider() {
        return vaccineProvider;
    }

    public void setVaccineProvider(String vaccineProvider) {
        this.vaccineProvider = vaccineProvider;
    }

    // Health condition getters and setters
    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getDiagnosedDate() {
        return diagnosedDate;
    }

    public void setDiagnosedDate(String diagnosedDate) {
        this.diagnosedDate = diagnosedDate;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }

    // Medical test getters and setters
    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public String getTestResults() {
        return testResults;
    }

    public void setTestResults(String testResults) {
        this.testResults = testResults;
    }

    public String getLabFacility() {
        return labFacility;
    }

    public void setLabFacility(String labFacility) {
        this.labFacility = labFacility;
    }

    public String getTestDate() {
        return testDate;
    }

    public void setTestDate(String testDate) {
        this.testDate = testDate;
    }

    // Allergy getters and setters
    public String getAllergen() {
        return allergen;
    }

    public void setAllergen(String allergen) {
        this.allergen = allergen;
    }

    public String getReaction() {
        return reaction;
    }

    public void setReaction(String reaction) {
        this.reaction = reaction;
    }

    public String getAllergySeverity() {
        return allergySeverity;
    }

    public void setAllergySeverity(String allergySeverity) {
        this.allergySeverity = allergySeverity;
    }

    // Exercise/Therapy getters and setters
    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getExerciseFrequency() {
        return exerciseFrequency;
    }

    public void setExerciseFrequency(String exerciseFrequency) {
        this.exerciseFrequency = exerciseFrequency;
    }

    public String getTherapist() {
        return therapist;
    }

    public void setTherapist(String therapist) {
        this.therapist = therapist;
    }

    public String getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(String sessionDate) {
        this.sessionDate = sessionDate;
    }

    // Helper methods
    public String getTypeIcon() {
        switch (type) {
            case "medication":
                return "💊";
            case "appointment":
                return "🏥";
            case "condition":
                return "🩺";
            case "test":
                return "🧪";
            case "vaccination":
                return "💉";
            case "emergency":
                return "🚨";
            case "allergy":
                return "⚠️";
            case "exercise":
                return "🏃‍♂️";
            default:
                return "📋";
        }
    }

    public String getTypeName() {
        switch (type) {
            case "medication":
                return "Medication";
            case "appointment":
                return "Medical Appointment";
            case "condition":
                return "Health Condition";
            case "test":
                return "Medical Test";
            case "vaccination":
                return "Vaccination";
            case "emergency":
                return "Emergency Contact";
            case "allergy":
                return "Allergy";
            case "exercise":
                return "Exercise/Therapy";
            default:
                return "Health Record";
        }
    }

    public boolean isActive() {
        return "active".equals(status);
    }

    @Override
    public String toString() {
        return "HealthRecord{" +
                "id=" + id +
                ", seniorId=" + seniorId +
                ", type='" + type + '\'' +
                ", title='" + title + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
