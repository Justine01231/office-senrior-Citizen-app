package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Response model for senior counts API
 * Contains realtime program and benefit counts for each senior
 */
public class SeniorCountsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("data")
    private List<SeniorWithCounts> data;
    
    // Constructors
    public SeniorCountsResponse() {}
    
    public SeniorCountsResponse(boolean success, String message, List<SeniorWithCounts> data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public List<SeniorWithCounts> getData() {
        return data;
    }
    
    public void setData(List<SeniorWithCounts> data) {
        this.data = data;
    }
    
    /**
     * Inner class representing a senior with their realtime counts
     */
    public static class SeniorWithCounts {
        
        @SerializedName("id")
        private int id;
        
        @SerializedName("name")
        private String name;
        
        @SerializedName("age")
        private int age;
        
        @SerializedName("programsCount")
        private int programsCount;
        
        @SerializedName("benefitsCount")
        private int benefitsCount;
        
        @SerializedName("status")
        private String status;
        
        // Constructors
        public SeniorWithCounts() {}
        
        public SeniorWithCounts(int id, String name, int age, int programsCount, int benefitsCount, String status) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.programsCount = programsCount;
            this.benefitsCount = benefitsCount;
            this.status = status;
        }
        
        // Getters and Setters
        public int getId() {
            return id;
        }
        
        public void setId(int id) {
            this.id = id;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public int getAge() {
            return age;
        }
        
        public void setAge(int age) {
            this.age = age;
        }
        
        public int getProgramsCount() {
            return programsCount;
        }
        
        public void setProgramsCount(int programsCount) {
            this.programsCount = programsCount;
        }
        
        public int getBenefitsCount() {
            return benefitsCount;
        }
        
        public void setBenefitsCount(int benefitsCount) {
            this.benefitsCount = benefitsCount;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
    }
}