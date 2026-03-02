package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;

public class ProgramApplicationRequest {
    @SerializedName("programId")
    private String programId;
    
    @SerializedName("motivation")
    private String motivation;

    public ProgramApplicationRequest() {
    }

    public ProgramApplicationRequest(String programId, String motivation) {
        this.programId = programId;
        this.motivation = motivation;
    }

    public String getProgramId() {
        return programId;
    }

    public void setProgramId(String programId) {
        this.programId = programId;
    }

    public String getMotivation() {
        return motivation;
    }

    public void setMotivation(String motivation) {
        this.motivation = motivation;
    }
}