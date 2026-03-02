package com.gov.officeseniors.api;

import retrofit2.Call;
import retrofit2.http.GET;

public interface StaffApiService {
    
    // ========================================
    // STAFF DASHBOARD ENDPOINTS
    // ========================================
    
    @GET("api/staff/dashboard")
    Call<StaffDashboardApiResponse> getStaffDashboard();
    
    // ========================================
    // RESPONSE MODELS
    // ========================================
    
    public static class StaffDashboardApiResponse {
        public boolean success;
        public StaffDashboardResponse dashboard;
        
        public boolean isSuccess() {
            return success;
        }
        
        public StaffDashboardResponse getDashboard() {
            return dashboard;
        }
    }
    
    public static class StaffDashboardResponse {
        public StaffStatistics statistics;
        
        public static class StaffStatistics {
            public int assignedSeniors;
            public int pendingTasks;
        }
    }
}
