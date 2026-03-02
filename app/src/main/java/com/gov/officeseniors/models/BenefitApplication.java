package com.gov.officeseniors.models;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class BenefitApplication implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String seniorId;
    private String seniorName;
    private String applicationType;
    private String status;
    private String priority;
    private String submissionDate;
    private String expectedDecisionDate;
    private String actualDecisionDate;
    private String assignedWorker;
    private String notes;
    private List<String> requiredDocuments;
    private List<String> submittedDocuments;
    private String rejectionReason;
    private Date createdAt;
    private Date updatedAt;

    // Backend-computed document completion counts
    private int totalDocumentsCount;
    private int submittedDocumentsCount;
    private int completionPercentage; // NEW: Direct from backend

    // Constructors
    public BenefitApplication() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    public BenefitApplication(String seniorId, String seniorName, String applicationType, String status) {
        this();
        this.seniorId = seniorId;
        this.seniorName = seniorName;
        this.applicationType = applicationType;
        this.status = status;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSeniorId() { return seniorId; }
    public void setSeniorId(String seniorId) { this.seniorId = seniorId; }

    public String getSeniorName() { return seniorName; }
    public void setSeniorName(String seniorName) { this.seniorName = seniorName; }

    public String getApplicationType() { return applicationType; }
    public void setApplicationType(String applicationType) { this.applicationType = applicationType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(String submissionDate) { this.submissionDate = submissionDate; }

    public String getExpectedDecisionDate() { return expectedDecisionDate; }
    public void setExpectedDecisionDate(String expectedDecisionDate) { this.expectedDecisionDate = expectedDecisionDate; }

    public String getActualDecisionDate() { return actualDecisionDate; }
    public void setActualDecisionDate(String actualDecisionDate) { this.actualDecisionDate = actualDecisionDate; }

    public String getAssignedWorker() { return assignedWorker; }
    public void setAssignedWorker(String assignedWorker) { this.assignedWorker = assignedWorker; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<String> getRequiredDocuments() { return requiredDocuments; }
    public void setRequiredDocuments(List<String> requiredDocuments) { this.requiredDocuments = requiredDocuments; }

    public List<String> getSubmittedDocuments() { return submittedDocuments; }
    public void setSubmittedDocuments(List<String> submittedDocuments) { this.submittedDocuments = submittedDocuments; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public int getTotalDocumentsCount() { return totalDocumentsCount; }
    public void setTotalDocumentsCount(int totalDocumentsCount) { this.totalDocumentsCount = totalDocumentsCount; }

    public int getSubmittedDocumentsCount() { return submittedDocumentsCount; }
    public void setSubmittedDocumentsCount(int submittedDocumentsCount) { this.submittedDocumentsCount = submittedDocumentsCount; }

    // NEW: Direct completion percentage from backend
    public void setCompletionPercentageValue(int completionPercentage) { this.completionPercentage = completionPercentage; }

    // Helper methods
    public String getStatusColor() {
        switch (status != null ? status.toLowerCase() : "") {
            case "approved":
                return "#4CAF50"; // Green
            case "pending":
            case "under review":
                return "#FF9800"; // Orange
            case "rejected":
            case "denied":
                return "#F44336"; // Red
            case "incomplete":
                return "#9C27B0"; // Purple
            case "submitted":
                return "#2196F3"; // Blue
            default:
                return "#607D8B"; // Blue Gray
        }
    }

    public String getPriorityColor() {
        switch (priority != null ? priority.toLowerCase() : "") {
            case "urgent":
            case "high":
                return "#F44336"; // Red
            case "medium":
                return "#FF9800"; // Orange
            case "low":
                return "#4CAF50"; // Green
            default:
                return "#2196F3"; // Blue
        }
    }

    public String getApplicationIcon() {
        switch (applicationType != null ? applicationType.toLowerCase() : "") {
            case "social security disability":
                return "♿";
            case "medicare enrollment":
                return "🏥";
            case "medicaid application":
                return "💊";
            case "snap benefits":
            case "food stamps":
                return "🍎";
            case "housing voucher":
            case "section 8":
                return "🏠";
            case "utility assistance":
                return "⚡";
            case "transportation assistance":
                return "🚌";
            case "prescription assistance":
                return "💉";
            default:
                return "📄";
        }
    }

    public int getCompletionPercentage() {
        // NEW: Use backend-computed completionPercentage if available (from fixed backend)
        if (completionPercentage >= 0) {
            return completionPercentage;
        }
        
        // Fallback: Calculate from backend-computed counts when available
        if (totalDocumentsCount > 0) {
            int pct = (submittedDocumentsCount * 100) / totalDocumentsCount;
            if (pct < 0) pct = 0;
            if (pct > 100) pct = 100;
            return pct;
        }

        // Final fallback: Use local required/submitted documents lists (used by mock data)
        if (requiredDocuments == null || requiredDocuments.isEmpty()) {
            return 0; // Fixed: Return 0 instead of 100 when no documents
        }
        if (submittedDocuments == null || submittedDocuments.isEmpty()) {
            return 0;
        }
        return (submittedDocuments.size() * 100) / requiredDocuments.size();
    }
}
