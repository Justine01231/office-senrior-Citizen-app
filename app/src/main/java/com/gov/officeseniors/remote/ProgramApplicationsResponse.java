package com.gov.officeseniors.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ProgramApplicationsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("data")
    private List<ProgramApplication> data;
    
    @SerializedName("count")
    private int count;
    
    @SerializedName("message")
    private String message;
    
    public boolean isSuccess() {
        return success;
    }
    
    public List<ProgramApplication> getData() {
        return data;
    }
    
    public int getCount() {
        return count;
    }
    
    public String getMessage() {
        return message;
    }
    
    public static class ProgramApplication {
        @SerializedName("id")
        private int id;
        
        @SerializedName("seniorId")
        private int seniorId;
        
        @SerializedName("programId")
        private int programId;
        
        @SerializedName("status")
        private String status;
        
        @SerializedName("applicationDate")
        private String applicationDate;
        
        @SerializedName("statusUpdatedAt")
        private String statusUpdatedAt;
        
        @SerializedName("statusReason")
        private String statusReason;
        
        @SerializedName("motivation")
        private String motivation;
        
        @SerializedName("seniorUsername")
        private String seniorUsername;
        
        @SerializedName("seniorFirstName")
        private String seniorFirstName;
        
        @SerializedName("seniorLastName")
        private String seniorLastName;
        
        @SerializedName("seniorEmail")
        private String seniorEmail;
        
        @SerializedName("programName")
        private String programName;
        
        @SerializedName("programDescription")
        private String programDescription;
        
        @SerializedName("programCategory")
        private String programCategory;
        
        @SerializedName("programLocation")
        private String programLocation;
        
        @SerializedName("programInstructor")
        private String programInstructor;
        
        @SerializedName("programCost")
        private String programCost;
        
        // Getters
        public int getId() { return id; }
        public int getSeniorId() { return seniorId; }
        public int getProgramId() { return programId; }
        public String getStatus() { return status; }
        public String getApplicationDate() { return applicationDate; }
        public String getStatusUpdatedAt() { return statusUpdatedAt; }
        public String getStatusReason() { return statusReason; }
        public String getMotivation() { return motivation; }
        public String getSeniorUsername() { return seniorUsername; }
        public String getSeniorFirstName() { return seniorFirstName; }
        public String getSeniorLastName() { return seniorLastName; }
        public String getSeniorEmail() { return seniorEmail; }
        public String getProgramName() { return programName; }
        public String getProgramDescription() { return programDescription; }
        public String getProgramCategory() { return programCategory; }
        public String getProgramLocation() { return programLocation; }
        public String getProgramInstructor() { return programInstructor; }
        public String getProgramCost() { return programCost; }
    }
}
