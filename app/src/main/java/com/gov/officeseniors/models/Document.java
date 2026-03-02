package com.gov.officeseniors.models;

public class Document {
    private String id;
    private String name;
    private String description;
    private String status; // REQUIRED, SUBMITTED, APPROVED, REJECTED
    private String type; // ID_PROOF, INCOME_PROOF, ADDRESS_PROOF, etc.
    private String fileName;
    private String filePath;
    private String uploadDate;
    private String uploadedBy;
    private String notes;
    private boolean isRequired;
    private String applicationId;
    private String seniorId;
    
    public Document() {}
    
    public Document(String id, String name, String description, String status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public String getUploadDate() {
        return uploadDate;
    }
    
    public void setUploadDate(String uploadDate) {
        this.uploadDate = uploadDate;
    }
    
    public String getUploadedBy() {
        return uploadedBy;
    }
    
    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public boolean isRequired() {
        return isRequired;
    }
    
    public void setRequired(boolean required) {
        isRequired = required;
    }
    
    public String getApplicationId() {
        return applicationId;
    }
    
    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }
    
    public String getSeniorId() {
        return seniorId;
    }
    
    public void setSeniorId(String seniorId) {
        this.seniorId = seniorId;
    }
    
    // Helper methods
    public String getStatusIcon() {
        switch (status.toLowerCase()) {
            case "submitted":
            case "uploaded":
                return "✅";
            case "approved":
                return "🟢";
            case "rejected":
                return "❌";
            case "required":
            case "pending":
            default:
                return "📄";
        }
    }
    
    public String getTypeIcon() {
        switch (type != null ? type.toLowerCase() : "") {
            case "id_proof":
                return "🆔";
            case "income_proof":
                return "💰";
            case "address_proof":
                return "🏠";
            case "medical":
                return "🏥";
            case "bank_statement":
                return "🏦";
            case "tax_document":
                return "📊";
            default:
                return "📄";
        }
    }
    
    public boolean isUploaded() {
        return "submitted".equalsIgnoreCase(status) || 
               "approved".equalsIgnoreCase(status) ||
               "uploaded".equalsIgnoreCase(status);
    }
}
