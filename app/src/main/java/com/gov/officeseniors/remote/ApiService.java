package com.gov.officeseniors.remote;

// Retrofit imports
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.PATCH;

// Model imports - all the ones we actually use
import com.gov.officeseniors.models.AuthResponse;
import com.gov.officeseniors.models.LoginRequest;
import com.gov.officeseniors.models.RegisterRequest;
import com.gov.officeseniors.models.UserProfileResponse;
import com.gov.officeseniors.models.CompleteProfileRequest;
import com.gov.officeseniors.models.UpdateProfileRequest;
import com.gov.officeseniors.models.CreateStaffRequest;
import com.gov.officeseniors.models.CreateStaffResponse;
import com.gov.officeseniors.models.StaffListResponse;
import com.gov.officeseniors.models.StaffDashboardResponse;
import com.gov.officeseniors.models.AssignedSeniorsResponse;
import com.gov.officeseniors.models.HealthRecord;
import com.gov.officeseniors.models.HealthRecordsResponse;
import com.gov.officeseniors.models.HealthRecordResponse;
import com.gov.officeseniors.models.PendingTasksResponse;
import com.gov.officeseniors.models.SeniorsResponse;
import com.gov.officeseniors.models.UserStatisticsResponse;
import com.gov.officeseniors.models.AdminApprovalsResponse;
import com.gov.officeseniors.models.SeniorCountsResponse;
// Note: AdminApprovalsResponse and UserStatisticsResponse are in models package
import com.gov.officeseniors.models.AssignmentRequest;
import com.gov.officeseniors.models.AssignmentResponse;
import com.gov.officeseniors.models.AssignmentListResponse;
import com.gov.officeseniors.models.UpdateSeniorRequest;
import com.gov.officeseniors.models.UpdateSeniorResponse;
import com.gov.officeseniors.models.StatusUpdateRequest;
import com.gov.officeseniors.models.AppointmentStatusUpdateRequest;
import com.gov.officeseniors.models.CreateAppointmentRequest;
import com.gov.officeseniors.models.AppointmentsResponse;
import com.gov.officeseniors.models.AppointmentResponse;
import com.gov.officeseniors.models.ReportsResponse;
import com.gov.officeseniors.models.RecentActivitiesResponse;
import com.gov.officeseniors.models.CreateRescheduleRequest;
import com.gov.officeseniors.models.ApproveRescheduleRequest;
import com.gov.officeseniors.models.RejectRescheduleRequest;
import com.gov.officeseniors.models.RescheduleRequestResponse;
import com.gov.officeseniors.remote.ProgramApplicationRequest;
import com.gov.officeseniors.remote.DeleteResponse;
import com.gov.officeseniors.remote.ProgramsWithStatusResponse;
import com.gov.officeseniors.remote.ProgramApplicationsResponse;
import com.gov.officeseniors.remote.ApiResponse;
import com.gov.officeseniors.models.FinancialDistribution;
import com.gov.officeseniors.models.FinancialDistributionRequest;
import com.gov.officeseniors.models.FinancialDistributionResponse;
import com.gov.officeseniors.models.FinancialStatsResponse;

public interface ApiService {
    
    // ========================================
    // AUTHENTICATION ENDPOINTS
    // ========================================
    
    /**
     * Login user
     * @param loginRequest The login credentials
     * @return Call<AuthResponse> containing auth data
     */
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest loginRequest);
    
    /**
     * Register new user
     * @param registerRequest The registration data
     * @return Call<AuthResponse> containing auth data
     */
    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest registerRequest);
    
    /**
     * Get current user data
     * @return Call<AuthResponse> containing current user data
     */
    @GET("auth/me")
    Call<AuthResponse> getCurrentUser();
    
    /**
     * Get current senior's assignment
     * @return Call<AssignmentResponse> containing assignment data
     */
    @GET("api/assignments/my-assignment")
    Call<AssignmentResponse> getMyAssignment();
    
    // ========================================
    // PROFILE ENDPOINTS
    // ========================================
    
    /**
     * Get user profile
     * @return Call<UserProfileResponse> containing profile data
     */
    @GET("api/profile")
    Call<UserProfileResponse> getUserProfile();
    
    /**
     * Complete user profile
     * @param request Profile completion data
     * @return Call<UserProfileResponse> containing updated profile
     */
    @POST("api/profile/complete")
    Call<UserProfileResponse> completeProfile(@Body CompleteProfileRequest request);
    
    /**
     * Complete user profile (alternative method name)
     * @param request Profile completion data
     * @return Call<UserProfileResponse> containing updated profile
     */
    @POST("api/profile/complete")
    Call<UserProfileResponse> completeUserProfile(@Body CompleteProfileRequest request);
    
    /**
     * Update user profile
     * @param request Profile update data
     * @return Call<UserProfileResponse> containing updated profile
     */
    @PUT("api/profile")
    Call<UserProfileResponse> updateUserProfile(@Body UpdateProfileRequest request);
    
    /**
     * Get senior profile by ID (for staff access)
     * @param seniorId Senior ID to get profile for
     * @return Call<UserProfileResponse> containing senior profile data
     */
    @GET("api/profile/senior/{id}")
    Call<UserProfileResponse> getSeniorProfile(@Path("id") int seniorId);
    
    // ========================================
    // STAFF ENDPOINTS
    // ========================================
    
    /**
     * Create staff member (Admin only)
     * @param request The staff creation request
     * @return Call<CreateStaffResponse> containing the created staff data
     */
    @POST("staff/create")
    Call<CreateStaffResponse> createStaff(@Body CreateStaffRequest request);
    
    /**
     * Get all staff members (Admin only)
     * @return Call<StaffListResponse> containing list of staff
     */
    @GET("staff/list")
    Call<StaffListResponse> getStaffList();
    
    
    /**
     * Get staff dashboard data (Staff only)
     * @param authorization Bearer token
     * @return Call<StaffDashboardResponse> containing dashboard data
     */
    @GET("api/staff/dashboard")
    Call<StaffDashboardResponse> getStaffDashboard(@Header("Authorization") String authorization);
    
    /**
     * Get recent activities for staff
     * @param authorization Bearer token
     * @param limit Number of activities to fetch (optional, default 10)
     * @return Call<RecentActivitiesResponse> containing recent activities
     */
    @GET("api/staff/recent-activities")
    Call<RecentActivitiesResponse> getRecentActivities(@Header("Authorization") String authorization, @Query("limit") Integer limit);
    
    /**
     * Get assigned seniors for staff
     * @param authorization Bearer token
     * @return Call<AssignedSeniorsResponse> containing assigned seniors
     */
    @GET("api/staff/assigned-seniors")
    Call<AssignedSeniorsResponse> getAssignedSeniors(@Header("Authorization") String authorization);
    
    // ========================================
    // HEALTH RECORDS ENDPOINTS
    // ========================================
    
    /**
     * Create health record
     */
    @POST("api/health")
    Call<HealthRecordResponse> createHealthRecord(@Body HealthRecord healthRecord);
    
    /**
     * Get health records for the authenticated user
     * @param authorization Bearer token
     * @return Call<HealthRecordsResponse> containing health records list
     */
    @GET("api/health")
    Call<HealthRecordsResponse> getHealthRecords(@Header("Authorization") String authorization);
    
    /**
     * Get single health record by ID
     * @param authorization Bearer token
     * @param recordId Health record ID
     * @return Call<HealthRecordResponse> containing single health record
     */
    @GET("api/health/{id}")
    Call<HealthRecordResponse> getHealthRecord(@Header("Authorization") String authorization, @Path("id") int recordId);
    
    /**
     * Update health record
     * @param authorization Authorization header with Bearer token
     * @param id Health record ID
     * @param healthRecord Updated health record data
     * @return Call<HealthRecordsResponse> containing updated record
     */
    @PUT("api/health/{id}")
    Call<HealthRecordsResponse> updateHealthRecord(@Header("Authorization") String authorization, @Path("id") int id, @Body HealthRecord healthRecord);
    
    /**
     * Delete health record
     * @param authorization Authorization header with Bearer token
     * @param id Health record ID to delete
     * @return Call<HealthRecordsResponse> containing deletion result
     */
    @DELETE("api/health/{id}")
    Call<HealthRecordsResponse> deleteHealthRecord(@Header("Authorization") String authorization, @Path("id") int id);
    
    // ========================================
    // ADMIN ENDPOINTS
    // ========================================
    
    /**
     * Get user statistics (Admin only)
     * @return Call<UserStatisticsResponse> containing user counts
     */
    @GET("api/users/statistics")
    Call<com.gov.officeseniors.models.UserStatisticsResponse> getUserStatistics();
    
    /**
     * Get all seniors (Admin only)
     * @return Call<SeniorsResponse> containing list of seniors
     */
    @GET("api/admin/seniors")
    Call<SeniorsResponse> getAllSeniors();
    
    /**
     * Get seniors by status (Admin only)
     * @param status Filter status: all, pending, approved, rejected, active
     * @return Call<AdminApprovalsResponse> containing filtered seniors list
     */
    @GET("api/admin/seniors")
    Call<com.gov.officeseniors.models.AdminApprovalsResponse> getSeniorsByStatus(@Query("status") String status);
    
    /**
     * Approve a senior's registration (Admin only)
     * @param seniorId The ID of the senior to approve
     * @return Call<AdminApprovalsResponse> containing approval result
     */
    @POST("api/admin/approve-senior/{id}")
    Call<com.gov.officeseniors.models.AdminApprovalsResponse> approveSenior(@Path("id") int seniorId);
    
    /**
     * Reject a senior's registration (Admin only)
     * @param seniorId The ID of the senior to reject
     * @return Call<AdminApprovalsResponse> containing rejection result
     */
    @POST("api/admin/reject-senior/{id}")
    Call<com.gov.officeseniors.models.AdminApprovalsResponse> rejectSenior(@Path("id") int seniorId);
    
    /**
     * Delete senior (Admin only)
     * @param id Senior ID to delete
     * @return Call<DeleteResponse> containing deletion result
     */
    @DELETE("api/seniors/{id}")
    Call<DeleteResponse> deleteSenior(@Path("id") int id);
    
    /**
     * Update senior information (Admin only)
     * @param id Senior ID
     * @param updateRequest Updated senior data
     * @return Call<UpdateSeniorResponse> containing update result
     */
    @PUT("api/seniors/{id}")
    Call<UpdateSeniorResponse> updateSenior(@Path("id") int id, @Body UpdateSeniorRequest updateRequest);
    
    /**
     * Update senior status (Admin only)
     * @param id Senior ID
     * @param statusRequest Status update request
     * @return Call<UpdateSeniorResponse> containing update result
     */
    @PATCH("api/seniors/{id}/status")
    Call<UpdateSeniorResponse> updateSeniorStatus(@Path("id") int id, @Body StatusUpdateRequest statusRequest);
    
    // ========================================
    // ASSIGNMENT ENDPOINTS
    // ========================================
    
    /**
     * Assign staff to senior (Admin only)
     * @param authorization Authorization header with Bearer token
     * @param request Assignment request
     * @return Call<AssignmentResponse> containing assignment result
     */
    @POST("api/assignments/assign")
    Call<AssignmentResponse> assignSeniorToStaff(@Header("Authorization") String authorization, @Body AssignmentRequest request);
    
    /**
     * Get all assignments (Admin only)
     * @param authorization Authorization header with Bearer token
     * @return Call<AssignmentListResponse> containing assignments list
     */
    @GET("api/assignments/list")
    Call<AssignmentListResponse> getAllAssignments(@Header("Authorization") String authorization);
    
    /**
     * Remove assignment (Admin only)
     * @param authorization Authorization header with Bearer token
     * @param id Assignment ID to remove
     * @return Call<DeleteResponse> containing removal result
     */
    @DELETE("api/assignments/{id}")
    Call<DeleteResponse> removeAssignment(@Header("Authorization") String authorization, @Path("id") int id);
    
    /**
     * Delete staff member (Admin only)
     * @param id Staff ID to delete
     * @return Call<DeleteResponse> containing deletion result
     */
    @DELETE("staff/{id}")
    Call<DeleteResponse> deleteStaff(@Path("id") int id);
    
    // ========================================
    // PENDING TASKS ENDPOINTS
    // ========================================
    
    /**
     * Get pending tasks for staff member
     * @param authorization Authorization header with Bearer token
     * @return Call<PendingTasksResponse> containing pending tasks list
     */
    @GET("api/staff/pending-tasks")
    Call<PendingTasksResponse> getPendingTasks(@Header("Authorization") String authorization);
    
    // ========================================
    // APPOINTMENTS ENDPOINTS
    // ========================================
    
    /**
     * Get all appointments
     * @param authorization Authorization header with Bearer token
     * @return Call<AppointmentsResponse> containing appointments list
     */
    @GET("api/appointments")
    Call<AppointmentsResponse> getAppointments(@Header("Authorization") String authorization);
    
    /**
     * Create new appointment
     * @param authorization Authorization header with Bearer token
     * @param request The appointment data
     * @return Call<AppointmentResponse> containing created appointment
     */
    @POST("api/appointments")
    Call<AppointmentResponse> createAppointment(@Header("Authorization") String authorization, @Body CreateAppointmentRequest request);
    
    /**
     * Update appointment status (e.g., mark as completed)
     * @param appointmentId ID of the appointment to update
     * @param authorization Bearer token
     * @param statusRequest Status update request containing new status
     * @return Call<AppointmentResponse> containing updated appointment
     */
    @PUT("api/appointments/{id}/status")
    Call<AppointmentResponse> updateAppointmentStatus(@Path("id") int appointmentId, @Header("Authorization") String authorization, @Body AppointmentStatusUpdateRequest statusRequest);
    
    /**
     * Update appointment details (for staff/health coordinators)
     * @param appointmentId Appointment ID
     * @param authorization Authorization header with Bearer token
     * @param updateRequest Appointment update request containing updated fields
     * @return Call<AppointmentResponse> containing updated appointment
     */
    @PUT("api/appointments/{id}")
    Call<AppointmentResponse> updateAppointment(@Path("id") int appointmentId, @Header("Authorization") String authorization, @Body com.gov.officeseniors.models.AppointmentUpdateRequest updateRequest);
    
    // Removed duplicate method - using the correct one below with plural "seniors" endpoint
    
    // ========================================
    // REPORTS ENDPOINTS
    // ========================================
    
    /**
     * Get comprehensive reports data
     * @param authorization Authorization header with Bearer token
     * @param period Time period in days (7, 30, 90, 180, 365)
     * @return Call<ReportsResponse> containing reports data
     */
    @GET("api/reports")
    Call<ReportsResponse> getReports(@Header("Authorization") String authorization, @Query("period") String period);
    
    // ========================================
    // PROGRAMS ENDPOINTS
    // ========================================
    
    /**
     * Get all programs with application status for seniors
     * @return Call<ProgramsWithStatusResponse> containing programs with status
     */
    @GET("api/programs")
    Call<ProgramsWithStatusResponse> getProgramsWithStatus();
    
    /**
     * Apply to a program
     * @param request Application request containing program ID and motivation
     * @return Call<ApiResponse> containing application result
     */
    @POST("api/program-applications")
    Call<ApiResponse> applyForProgram(@Body ProgramApplicationRequest request);
    
    /**
     * Get senior's program applications
     * @return Call<ProgramApplicationsResponse> containing applications list
     */
    @GET("api/program-applications/my-applications")
    Call<ProgramApplicationsResponse> getMyApplications();
    
    /**
     * Get all program applications (Admin only)
     * @return Call<ProgramApplicationsResponse> containing all applications
     */
    @GET("api/program-applications")
    Call<ProgramApplicationsResponse> getAllProgramApplications();
    
    /**
     * Get pending program applications (Admin only)
     * @return Call<ProgramApplicationsResponse> containing pending applications
     */
    @GET("api/program-applications/pending")
    Call<ProgramApplicationsResponse> getPendingProgramApplications();
    
    /**
     * Approve a program application (Admin only)
     * @param applicationId The ID of the application to approve
     * @return Call<ApiResponse> containing approval result
     */
    @POST("api/program-applications/{id}/approve")
    Call<ApiResponse> approveProgramApplication(@Path("id") String applicationId);
    
    /**
     * Reject a program application (Admin only)
     * @param applicationId The ID of the application to reject
     * @param request Status update request with rejection reason
     * @return Call<ApiResponse> containing rejection result
     */
    @POST("api/program-applications/{id}/reject")
    Call<ApiResponse> rejectProgramApplication(@Path("id") String applicationId, @Body StatusUpdateRequest request);

    /**
     * Get realtime counts for all seniors (programs and benefits)
     * @return Call<SeniorCountsResponse> containing seniors with their realtime counts
     */
    @GET("api/seniors/counts")
    Call<SeniorCountsResponse> getSeniorCounts();
    
    /**
     * Get appointments for a specific senior
     * @param authorization Bearer token for authentication
     * @param seniorId The ID of the senior whose appointments to fetch
     * @return Call<AppointmentsResponse> containing the senior's appointments
     */
    @GET("api/appointments/seniors/{seniorId}")
    Call<AppointmentsResponse> getSeniorAppointments(@Header("Authorization") String authorization, @Path("seniorId") int seniorId);
    
    // ========================================
    // RESCHEDULE REQUESTS ENDPOINTS
    // ========================================
    
    /**
     * Create a reschedule request (Senior)
     * @param authorization Bearer token for authentication
     * @param request Reschedule request data
     * @return Call<RescheduleRequestResponse> containing created reschedule request
     */
    @POST("api/reschedule-requests")
    Call<RescheduleRequestResponse> createRescheduleRequest(@Header("Authorization") String authorization, @Body CreateRescheduleRequest request);
    
    /**
     * Get pending reschedule requests (Health Coordinator/Admin)
     * @param authorization Bearer token for authentication
     * @return Call<RescheduleRequestResponse> containing pending reschedule requests
     */
    @GET("api/reschedule-requests/pending")
    Call<RescheduleRequestResponse> getPendingRescheduleRequests(@Header("Authorization") String authorization);
    
    /**
     * Get all reschedule requests (Health Coordinator/Admin)
     * @param authorization Bearer token for authentication
     * @return Call<RescheduleRequestResponse> containing list of reschedule requests
     */
    @GET("api/reschedule-requests")
    Call<RescheduleRequestResponse> getRescheduleRequests(@Header("Authorization") String authorization);
    
    /**
     * Approve a reschedule request (Health Coordinator/Admin)
     * @param requestId ID of the reschedule request to approve
     * @param authorization Bearer token for authentication
     * @param approval Approval data with new schedule
     * @return Call<RescheduleRequestResponse> containing approval result
     */
    @POST("api/reschedule-requests/{id}/approve")
    Call<RescheduleRequestResponse> approveRescheduleRequest(@Path("id") int requestId, @Header("Authorization") String authorization, @Body ApproveRescheduleRequest approval);
    
    /**
     * Reject a reschedule request (Health Coordinator/Admin)
     * @param requestId ID of the reschedule request to reject
     * @param authorization Bearer token for authentication
     * @param rejection Rejection data with reason
     * @return Call<RescheduleRequestResponse> containing rejection result
     */
    @POST("api/reschedule-requests/{id}/reject")
    Call<RescheduleRequestResponse> rejectRescheduleRequest(@Path("id") int requestId, @Header("Authorization") String authorization, @Body RejectRescheduleRequest rejection);

    // ========================================
    // NOTIFICATIONS ENDPOINTS
    // ========================================

    /**
     * Get all notifications for authenticated user
     * @param authorization Bearer token for authentication
     * @return Call<NotificationsResponse> containing notifications list
     */
    @GET("api/notifications")
    Call<NotificationsResponse> getNotifications(@Header("Authorization") String authorization);

    /**
     * Get unread notification count
     * @param authorization Bearer token for authentication
     * @return Call<NotificationCountResponse> containing total and unread counts
     */
    @GET("api/notifications/count")
    Call<NotificationCountResponse> getNotificationCount(@Header("Authorization") String authorization);

    /**
     * Mark single notification as read
     * @param notificationId Notification ID to mark as read
     * @param authorization Bearer token for authentication
     * @return Call<NotificationResponse> containing updated notification
     */
    @PUT("api/notifications/{id}/read")
    Call<NotificationResponse> markNotificationAsRead(@Path("id") int notificationId, @Header("Authorization") String authorization);

    /**
     * Mark all notifications as read for authenticated user
     * @param authorization Bearer token for authentication
     * @return Call<ApiResponse> containing operation result
     */
    @PUT("api/notifications/mark-all-read")
    Call<ApiResponse> markAllNotificationsAsRead(@Header("Authorization") String authorization);

    /**
     * Delete notification
     * @param notificationId Notification ID to delete
     * @param authorization Bearer token for authentication
     * @return Call<DeleteResponse> containing deletion result
     */
    @DELETE("api/notifications/{id}")
    Call<DeleteResponse> deleteNotification(@Path("id") int notificationId, @Header("Authorization") String authorization);

    // ========================================
    // FINANCIAL ASSISTANCE ENDPOINTS
    // ========================================

    /**
     * Get all financial distributions (Admin/Staff)
     * @param status Filter by status (optional: "all", "unclaimed", "claimed")
     * @param seniorId Filter by senior ID (optional)
     * @param authorization Bearer token for authentication
     * @return Call<FinancialDistributionResponse> containing list of distributions
     */
    @GET("api/financial-assistance")
    Call<FinancialDistributionResponse> getFinancialDistributions(
        @Query("status") String status,
        @Query("seniorId") Integer seniorId,
        @Header("Authorization") String authorization
    );

    /**
     * Get financial assistance statistics (Admin/Staff)
     * @param authorization Bearer token for authentication
     * @return Call<FinancialStatsResponse> containing statistics
     */
    @GET("api/financial-assistance/stats")
    Call<FinancialStatsResponse> getFinancialStats(@Header("Authorization") String authorization);

    /**
     * Get my financial assistance (Senior)
     * @param authorization Bearer token for authentication
     * @return Call<ApiResponse> containing senior's financial assistance data
     */
    @GET("api/financial-assistance/my-assistance")
    Call<ApiResponse> getMyFinancialAssistance(@Header("Authorization") String authorization);

    /**
     * Create new financial distribution (Admin)
     * @param request Financial distribution request details
     * @param authorization Bearer token for authentication
     * @return Call<ApiResponse> containing created distribution
     */
    @POST("api/financial-assistance")
    Call<ApiResponse> createFinancialDistribution(
        @Body FinancialDistributionRequest request,
        @Header("Authorization") String authorization
    );

    /**
     * Claim financial assistance (Senior)
     * @param distributionId Distribution ID to claim
     * @param authorization Bearer token for authentication
     * @return Call<ApiResponse> containing claim result
     */
    @PUT("api/financial-assistance/{id}/claim")
    Call<ApiResponse> claimFinancialAssistance(
        @Path("id") int distributionId,
        @Header("Authorization") String authorization
    );

    /**
     * Update distribution status (Admin)
     * @param distributionId Distribution ID
     * @param body Request body containing status
     * @param authorization Bearer token for authentication
     * @return Call<ApiResponse> containing update result
     */
    @PUT("api/financial-assistance/{id}/status")
    Call<ApiResponse> updateDistributionStatus(
        @Path("id") int distributionId,
        @Body com.gov.officeseniors.models.DistributionStatusRequest body,
        @Header("Authorization") String authorization
    );

    /**
     * Delete distribution (Admin)
     * @param distributionId Distribution ID to delete
     * @param authorization Bearer token for authentication
     * @return Call<ApiResponse> containing deletion result
     */
    @DELETE("api/financial-assistance/{id}")
    Call<ApiResponse> deleteDistribution(
        @Path("id") int distributionId,
        @Header("Authorization") String authorization
    );

    }
