package com.gov.officeseniors.models;

import com.google.gson.annotations.SerializedName;

import java.util.Date;
import java.util.List;

public class PendingTasksResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("tasks")
    private List<PendingTask> tasks;
    
    @SerializedName("totalCount")
    private int totalCount;
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public List<PendingTask> getTasks() { return tasks; }
    public void setTasks(List<PendingTask> tasks) { this.tasks = tasks; }
    
    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
    
    public static class PendingTask {
        
        @SerializedName("id")
        private String id;
        
        @SerializedName("type")
        private String type;
        
        @SerializedName("title")
        private String title;
        
        @SerializedName("description")
        private String description;
        
        @SerializedName("priority")
        private String priority;
        
        @SerializedName("seniorId")
        private int seniorId;
        
        @SerializedName("seniorName")
        private String seniorName;
        
        @SerializedName("dueDate")
        private Date dueDate;
        
        @SerializedName("createdAt")
        private Date createdAt;
        
        @SerializedName("category")
        private String category;
        
        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        
        public int getSeniorId() { return seniorId; }
        public void setSeniorId(int seniorId) { this.seniorId = seniorId; }
        
        public String getSeniorName() { return seniorName; }
        public void setSeniorName(String seniorName) { this.seniorName = seniorName; }
        
        public Date getDueDate() { return dueDate; }
        public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
        
        public Date getCreatedAt() { return createdAt; }
        public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
        
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
    }
}
