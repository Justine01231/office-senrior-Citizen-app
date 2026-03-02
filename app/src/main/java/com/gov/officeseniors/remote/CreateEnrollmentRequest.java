package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

/**
 * Request model specifically for creating enrollments.
 * Backend expects seniorId and programId as strings.
 */
public class CreateEnrollmentRequest {
    @SerializedName("seniorId")
    private String seniorId;

    @SerializedName("programId")
    private String programId;

    // Default constructor
    public CreateEnrollmentRequest() {}

    // Constructor accepting ints and converting to strings
    public CreateEnrollmentRequest(int seniorId, int programId) {
        this.seniorId = String.valueOf(seniorId);
        this.programId = String.valueOf(programId);
    }

    // Getters
    public String getSeniorId() {
        return seniorId;
    }

    public String getProgramId() {
        return programId;
    }

    // Setters that accept ints
    public void setSeniorId(int seniorId) {
        this.seniorId = String.valueOf(seniorId);
    }

    public void setProgramId(int programId) {
        this.programId = String.valueOf(programId);
    }

    // String setters for flexibility
    public void setSeniorIdString(String seniorId) {
        this.seniorId = seniorId;
    }

    public void setProgramIdString(String programId) {
        this.programId = programId;
    }

    @Override
    public String toString() {
        return "CreateEnrollmentRequest{" +
                "seniorId='" + seniorId + '\'' +
                ", programId='" + programId + '\'' +
                '}';
    }
}


