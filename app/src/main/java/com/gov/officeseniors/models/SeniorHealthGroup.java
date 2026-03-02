package com.gov.officeseniors.models;

import java.util.ArrayList;
import java.util.List;

public class SeniorHealthGroup {
    
    public interface PendingUpdateChecker {
        boolean needsUpdate(HealthRecord healthRecord);
    }
    private int seniorId;
    private String seniorName;
    private String seniorFirstName;
    private String seniorLastName;
    private List<HealthRecord> healthRecords;
    private boolean isExpanded;
    private int pendingCount;
    
    public SeniorHealthGroup() {
        this.healthRecords = new ArrayList<>();
        this.isExpanded = true; // Default to expanded
        this.pendingCount = 0;
    }
    
    public SeniorHealthGroup(int seniorId, String seniorName) {
        this();
        this.seniorId = seniorId;
        this.seniorName = seniorName;
        
        // Split name into first and last name
        if (seniorName != null && seniorName.contains(" ")) {
            String[] nameParts = seniorName.split(" ", 2);
            this.seniorFirstName = nameParts[0];
            this.seniorLastName = nameParts[1];
        } else {
            this.seniorFirstName = seniorName;
            this.seniorLastName = "";
        }
    }
    
    public SeniorHealthGroup(int seniorId, String firstName, String lastName) {
        this();
        this.seniorId = seniorId;
        this.seniorFirstName = firstName;
        this.seniorLastName = lastName;
        this.seniorName = firstName + (lastName != null && !lastName.isEmpty() ? " " + lastName : "");
    }
    
    // Getters and Setters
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
        
        // Update first and last name when full name is set
        if (seniorName != null && seniorName.contains(" ")) {
            String[] nameParts = seniorName.split(" ", 2);
            this.seniorFirstName = nameParts[0];
            this.seniorLastName = nameParts[1];
        } else {
            this.seniorFirstName = seniorName;
            this.seniorLastName = "";
        }
    }
    
    public String getSeniorFirstName() {
        return seniorFirstName;
    }
    
    public void setSeniorFirstName(String seniorFirstName) {
        this.seniorFirstName = seniorFirstName;
    }
    
    public String getSeniorLastName() {
        return seniorLastName;
    }
    
    public void setSeniorLastName(String seniorLastName) {
        this.seniorLastName = seniorLastName;
    }
    
    public List<HealthRecord> getHealthRecords() {
        return healthRecords;
    }
    
    public void setHealthRecords(List<HealthRecord> healthRecords) {
        this.healthRecords = healthRecords != null ? healthRecords : new ArrayList<>();
    }
    
    public void addHealthRecord(HealthRecord healthRecord) {
        if (this.healthRecords == null) {
            this.healthRecords = new ArrayList<>();
        }
        this.healthRecords.add(healthRecord);
    }
    
    public boolean isExpanded() {
        return isExpanded;
    }
    
    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
    
    public void toggleExpanded() {
        this.isExpanded = !this.isExpanded;
    }
    
    public int getRecordCount() {
        return healthRecords != null ? healthRecords.size() : 0;
    }
    
    public int getPendingCount() {
        return pendingCount;
    }
    
    public void setPendingCount(int pendingCount) {
        this.pendingCount = pendingCount;
    }
    
    public void incrementPendingCount() {
        this.pendingCount++;
    }
    
    public void calculatePendingCount(PendingUpdateChecker checker) {
        if (healthRecords == null || checker == null) {
            this.pendingCount = 0;
            return;
        }
        
        int count = 0;
        for (HealthRecord record : healthRecords) {
            if (checker.needsUpdate(record)) {
                count++;
            }
        }
        this.pendingCount = count;
    }
    
    @Override
    public String toString() {
        return "SeniorHealthGroup{" +
                "seniorId=" + seniorId +
                ", seniorName='" + seniorName + '\'' +
                ", recordCount=" + getRecordCount() +
                ", pendingCount=" + pendingCount +
                ", isExpanded=" + isExpanded +
                '}';
    }
}
