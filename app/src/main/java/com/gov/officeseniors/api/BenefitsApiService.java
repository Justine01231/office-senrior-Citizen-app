package com.gov.officeseniors.api;

import com.gov.officeseniors.models.BenefitApplication;
import com.gov.officeseniors.models.Document;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface BenefitsApiService {

    // ========================================
    // BENEFIT APPLICATIONS ENDPOINTS
    // ========================================

    @GET("api/benefits/applications")
    Call<ApiResponse<List<BenefitApplication>>> getAllApplications(
            @Query("status") String status,
            @Query("applicationType") String applicationType,
            @Query("priority") String priority,
            @Query("limit") String limit,
            @Query("offset") String offset);

    @GET("api/benefits/applications/stats")
    Call<ApiResponse<ApplicationStats>> getApplicationStats();

    @POST("api/benefits/applications")
    Call<ApiResponse<BenefitApplication>> createApplication(@Body CreateApplicationRequest request);

    @PUT("api/benefits/applications/{id}/status")
    Call<ApiResponse<BenefitApplication>> updateApplicationStatus(
            @Path("id") int id,
            @Body UpdateStatusRequest request);

    @GET("api/benefits/applications/{id}/history")
    Call<ApiResponse<List<StatusHistory>>> getApplicationHistory(@Path("id") int id);

    // ========================================
    // DOCUMENT MANAGEMENT ENDPOINTS
    // ========================================

    @GET("api/benefits/applications/{id}/documents")
    Call<ApiResponse<List<Document>>> getApplicationDocuments(@Path("id") int id);

    @POST("api/benefits/applications/{id}/documents")
    Call<ApiResponse<Document>> uploadDocument(@Path("id") int id, @Body UploadDocumentRequest request);

    @PUT("api/benefits/documents/{id}/status")
    Call<ApiResponse<Document>> updateDocumentStatus(@Path("id") int id, @Body UpdateDocumentStatusRequest request);

    // ========================================
    // REPORTS & ANALYTICS ENDPOINTS
    // ========================================

    @GET("api/benefits/reports")
    Call<ApiResponse<BenefitsReport>> getBenefitsReport(
            @Query("period") String period,
            @Query("startDate") String startDate,
            @Query("endDate") String endDate);

    // ========================================
    // ADDITIONAL ENDPOINTS
    // ========================================

    // Get single application details with completion percentage
    @GET("api/benefits/applications/{id}")
    Call<ApiResponse<BenefitApplication>> getApplicationById(@Path("id") int id);

    // Delete application
    @DELETE("api/benefits/applications/{id}")
    Call<ApiResponse<Void>> deleteApplication(@Path("id") int id);
    // ========================================
    // REQUEST/RESPONSE CLASSES
    // ========================================

    class CreateApplicationRequest {
        public String seniorId;
        public String applicationType;
        public String applicationDate;
        public String status;
        public String priority;
        public String estimatedAmount;
        public String notes;
        public String assignedTo;

        public CreateApplicationRequest(String seniorId, String applicationType, String applicationDate,
                String status, String priority, String estimatedAmount,
                String notes, String assignedTo) {
            this.seniorId = seniorId;
            this.applicationType = applicationType;
            this.applicationDate = applicationDate;
            this.status = status;
            this.priority = priority;
            this.estimatedAmount = estimatedAmount;
            this.notes = notes;
            this.assignedTo = assignedTo;
        }
    }

    class UpdateStatusRequest {
        public String newStatus;
        public String reason;

        public UpdateStatusRequest(String newStatus, String reason) {
            this.newStatus = newStatus;
            this.reason = reason;
        }
    }

    class UploadDocumentRequest {
        public String seniorId;
        public String name;
        public String description;
        public String documentType;
        public String status;
        public String fileName;
        public String filePath;
        public String fileSize;
        public String mimeType;

        public UploadDocumentRequest(String seniorId, String name, String description,
                String documentType, String status, String fileName,
                String filePath, String fileSize, String mimeType) {
            this.seniorId = seniorId;
            this.name = name;
            this.description = description;
            this.documentType = documentType;
            this.status = status;
            this.fileName = fileName;
            this.filePath = filePath;
            this.fileSize = fileSize;
            this.mimeType = mimeType;
        }
    }

    class UpdateDocumentStatusRequest {
        public String status;
        public String reviewNotes;

        public UpdateDocumentStatusRequest(String status, String reviewNotes) {
            this.status = status;
            this.reviewNotes = reviewNotes;
        }
    }

    class ApplicationStats {
        public int total;
        public List<StatusCount> byStatus;

        public static class StatusCount {
            public String status;
            public int count;
        }
    }

    class StatusHistory {
        public int id;
        public String previousStatus;
        public String newStatus;
        public String reason;
        public String updatedBy;
        public String updatedAt;
    }

    class BenefitsReport {
        public String period;
        public Overview overview;
        public Breakdown breakdown;
        public Performance performance;

        public static class Overview {
            public int totalApplications;
            public List<StatusCount> byStatus;
            public double approvalRate;
        }

        public static class Breakdown {
            public List<TypeCount> byType;
        }

        public static class Performance {
            public double approvalRate;
            public int avgProcessingDays;
        }

        public static class StatusCount {
            public String status;
            public int count;
        }

        public static class TypeCount {
            public String applicationType;
            public int count;
        }
    }

}
