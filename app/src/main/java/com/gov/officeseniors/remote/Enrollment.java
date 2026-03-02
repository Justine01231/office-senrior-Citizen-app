package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class Enrollment {
    @SerializedName("id")
    private int id;

    @SerializedName("seniorId")
    private int seniorId;

    @SerializedName("programId")
    private int programId;

    @SerializedName("enrollmentDate")
    private String enrollmentDate;

    @SerializedName("status")
    private String status;

    @SerializedName("attendanceCount")
    private int attendanceCount;

    @SerializedName("completionPercentage")
    private int completionPercentage;

    @SerializedName("notes")
    private String notes;

    @SerializedName("createdAt")
    private String createdAt;

    // Additional fields for joined data
    @SerializedName("senior")
    private Senior senior;

    @SerializedName("program")
    private Program program;

    // Default constructor
    public Enrollment() {}

    // Constructor for creating new enrollments (without id, createdAt)
    public Enrollment(int seniorId, int programId, String enrollmentDate, String status,
                     int attendanceCount, int completionPercentage, String notes) {
        this.seniorId = seniorId;
        this.programId = programId;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
        this.attendanceCount = attendanceCount;
        this.completionPercentage = completionPercentage;
        this.notes = notes;
    }

    // Full constructor
    public Enrollment(int id, int seniorId, int programId, String enrollmentDate, String status,
                     int attendanceCount, int completionPercentage, String notes, String createdAt) {
        this.id = id;
        this.seniorId = seniorId;
        this.programId = programId;
        this.enrollmentDate = enrollmentDate;
        this.status = status;
        this.attendanceCount = attendanceCount;
        this.completionPercentage = completionPercentage;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getSeniorId() {
        return seniorId;
    }

    public int getProgramId() {
        return programId;
    }

    public String getEnrollmentDate() {
        return enrollmentDate;
    }

    public String getStatus() {
        return status;
    }

    public int getAttendanceCount() {
        return attendanceCount;
    }

    public int getCompletionPercentage() {
        return completionPercentage;
    }

    public String getNotes() {
        return notes;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public Senior getSenior() {
        return senior;
    }

    public Program getProgram() {
        return program;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setSeniorId(int seniorId) {
        this.seniorId = seniorId;
    }

    public void setProgramId(int programId) {
        this.programId = programId;
    }

    public void setEnrollmentDate(String enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setAttendanceCount(int attendanceCount) {
        this.attendanceCount = attendanceCount;
    }

    public void setCompletionPercentage(int completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setSenior(Senior senior) {
        this.senior = senior;
    }

    public void setProgram(Program program) {
        this.program = program;
    }

    // Helper methods
    public String getStatusDisplayName() {
        if (status == null) return "Unknown";
        
        switch (status.toLowerCase()) {
            case "active":
                return "Active";
            case "completed":
                return "Completed";
            case "dropped":
                return "Dropped";
            case "pending":
                return "Pending";
            case "suspended":
                return "Suspended";
            default:
                return status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
        }
    }

    public String getFormattedEnrollmentDate() {
        if (enrollmentDate == null || enrollmentDate.isEmpty()) {
            return "Date not set";
        }
        
        try {
            // Convert from "YYYY-MM-DD" to more readable format
            String[] parts = enrollmentDate.split("-");
            if (parts.length == 3) {
                String year = parts[0];
                String month = parts[1];
                String day = parts[2];
                return String.format("%s/%s/%s", month, day, year);
            }
        } catch (Exception e) {
            // If parsing fails, return original
        }
        
        return enrollmentDate;
    }

    public String getCompletionStatus() {
        return completionPercentage + "% Complete";
    }

    public String getAttendanceInfo() {
        return "Attended: " + attendanceCount + " sessions";
    }

    public String getSeniorName() {
        if (senior != null) {
            return senior.getFullName();
        }
        return "Unknown Senior";
    }

    public String getProgramName() {
        if (program != null) {
            return program.getName();
        }
        return "Unknown Program";
    }

    @Override
    public String toString() {
        return "Enrollment{" +
                "id=" + id +
                ", seniorId=" + seniorId +
                ", programId=" + programId +
                ", enrollmentDate='" + enrollmentDate + '\'' +
                ", status='" + status + '\'' +
                ", attendanceCount=" + attendanceCount +
                ", completionPercentage=" + completionPercentage +
                ", notes='" + notes + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
