package com.gov.officeseniors;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
// Removed remote import - using models version instead
import com.gov.officeseniors.remote.AdminApprovalsResponse;
import com.gov.officeseniors.models.SeniorsResponse;
import com.gov.officeseniors.models.StaffListResponse;
import com.gov.officeseniors.utils.AuthHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardActivity extends AppCompatActivity {
    
    private static final String TAG = "AdminDashboardActivity";
    
    // UI Components
    private TextView tvWelcomeAdmin;
    private TextView tvTotalUsers;
    private TextView tvStaffCount;
    private TextView tvSeniorCount;
    private TextView tvPendingCount;
    private CardView cardStaffManagement;
    private CardView cardSeniorOverview;
    private CardView cardAssignmentManagement;
    private CardView cardBenefitsManagement;
    private CardView cardFinancialAssistance;
    private CardView cardProgramApplications;
    private CardView cardSystemSettings;
    private CardView cardQuickCreateStaff;
    private CardView cardQuickPendingApprovals;
    private CardView cardQuickRecentActivity;
    private ImageView ivLogout;
    
    // API Service
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        
        // Check if user is admin
        if (!AuthHelper.isLoggedIn(this) || !isUserAdmin()) {
            redirectToLogin();
            return;
        }
        
        // Initialize API service FIRST
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        setupClickListeners();
        loadDashboardData();
    }
    
    private void initViews() {
        tvWelcomeAdmin = findViewById(R.id.tv_welcome_admin);
        tvTotalUsers = findViewById(R.id.tv_total_users);
        tvStaffCount = findViewById(R.id.tv_staff_count);
        tvSeniorCount = findViewById(R.id.tv_senior_count);
        tvPendingCount = findViewById(R.id.tv_pending_count);
        cardStaffManagement = findViewById(R.id.card_staff_management);
        cardSeniorOverview = findViewById(R.id.card_senior_overview);
        cardAssignmentManagement = findViewById(R.id.card_assignment_management);
        cardBenefitsManagement = findViewById(R.id.card_benefits_management);
        cardFinancialAssistance = findViewById(R.id.card_financial_assistance);
        cardProgramApplications = findViewById(R.id.card_program_applications);
        cardSystemSettings = findViewById(R.id.card_system_settings);
        cardQuickCreateStaff = findViewById(R.id.card_quick_create_staff);
        cardQuickPendingApprovals = findViewById(R.id.card_quick_pending_approvals);
        cardQuickRecentActivity = findViewById(R.id.card_quick_recent_activity);
        ivLogout = findViewById(R.id.iv_logout);
        
        // Set welcome message
        String adminName = AuthHelper.getCurrentUserName(this);
        tvWelcomeAdmin.setText("Welcome, " + (adminName != null ? adminName : "Administrator"));
    }
    
    private void setupClickListeners() {
        cardStaffManagement.setOnClickListener(v -> {
            Intent intent = new Intent(this, StaffManagementActivity.class);
            startActivity(intent);
        });
        
        // Senior Overview - Navigate to Senior List
        cardSeniorOverview.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, SeniorOverviewActivity.class);
            startActivity(intent);
        });
        
        // Assignment Management - Navigate to Assignment Overview
        cardAssignmentManagement.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AssignmentOverviewActivity.class);
            startActivity(intent);
        });
        
        // Benefits Management - Navigate to Benefits Management
        cardBenefitsManagement.setOnClickListener(v -> {
            Log.d(TAG, "Benefits Management card clicked");
            try {
                Intent intent = new Intent(AdminDashboardActivity.this, BenefitsManagementActivity.class);
                Log.d(TAG, "Starting BenefitsManagementActivity");
                startActivity(intent);
                Log.d(TAG, "BenefitsManagementActivity started successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error starting BenefitsManagementActivity", e);
                Toast.makeText(this, "Error opening Benefits Management: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        
        // Financial Assistance Distribution - Navigate to Financial Assistance Management
        cardFinancialAssistance.setOnClickListener(v -> {
            Log.d(TAG, "Financial Assistance card clicked");
            try {
                Intent intent = new Intent(AdminDashboardActivity.this, FinancialAssistanceActivity.class);
                Log.d(TAG, "Starting FinancialAssistanceActivity");
                startActivity(intent);
                Log.d(TAG, "FinancialAssistanceActivity started successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error starting FinancialAssistanceActivity", e);
                Toast.makeText(this, "Error opening Financial Assistance: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        
        // Program Applications - Navigate to Program Applications Management
        cardProgramApplications.setOnClickListener(v -> {
            Log.d(TAG, "Program Applications card clicked");
            try {
                Intent intent = new Intent(AdminDashboardActivity.this, ProgramApplicationsActivity.class);
                Log.d(TAG, "Starting ProgramApplicationsActivity");
                startActivity(intent);
                Log.d(TAG, "ProgramApplicationsActivity started successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error starting ProgramApplicationsActivity", e);
                Toast.makeText(this, "Error opening Program Applications: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        
        cardSystemSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SystemSettingsActivity.class);
            startActivity(intent);
        });
        
        // Quick Action Click Listeners
        cardQuickCreateStaff.setOnClickListener(v -> {
            Intent intent = new Intent(this, StaffManagementActivity.class);
            intent.putExtra("action", "create_staff");
            startActivity(intent);
        });
        
        cardQuickPendingApprovals.setOnClickListener(v -> {
            Intent intent = new Intent(this, SeniorOverviewActivity.class);
            intent.putExtra("filter", "pending");
            startActivity(intent);
        });
        
        cardQuickRecentActivity.setOnClickListener(v -> {
            Intent intent = new Intent(this, AssignmentOverviewActivity.class);
            intent.putExtra("show_recent", true);
            startActivity(intent);
        });
        
        ivLogout.setOnClickListener(v -> logout());
    }
    
    private void loadDashboardData() {
        // Load real statistics from API
        loadUserStatistics();
        loadPendingApprovalsCount();
    }
    
    private void loadUserStatistics() {
        Log.d(TAG, "Loading real statistics from API");
        Call<com.gov.officeseniors.models.UserStatisticsResponse> call = apiService.getUserStatistics();
        call.enqueue(new Callback<com.gov.officeseniors.models.UserStatisticsResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.UserStatisticsResponse> call, Response<com.gov.officeseniors.models.UserStatisticsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.UserStatisticsResponse statisticsResponse = response.body();
                    
                    if (statisticsResponse.isSuccess() && statisticsResponse.getStatistics() != null) {
                        com.gov.officeseniors.models.UserStatisticsResponse.Statistics data = statisticsResponse.getStatistics();
                        
                        // Update UI with real data
                        tvTotalUsers.setText(String.valueOf(data.getTotalUsers()));
                        tvStaffCount.setText(String.valueOf(data.getTotalStaff()));
                        tvSeniorCount.setText(String.valueOf(data.getTotalSeniors()));
                        
                        Log.d(TAG, "Statistics loaded successfully: " + 
                              "Total=" + data.getTotalUsers() + 
                              ", Staff=" + data.getTotalStaff() + 
                              ", Seniors=" + data.getTotalSeniors());
                    } else {
                        Log.e(TAG, "Statistics API returned error: " + statisticsResponse.getMessage());
                        showFallbackData();
                    }
                } else {
                    Log.e(TAG, "Failed to load user statistics: " + response.code());
                    showFallbackData();
                }
            }
            
            @Override
            public void onFailure(Call<com.gov.officeseniors.models.UserStatisticsResponse> call, Throwable t) {
                Log.e(TAG, "Error loading user statistics", t);
                showFallbackData();
            }
        });
    }
    
    private void showFallbackData() {
        // Fallback to individual API calls if statistics endpoint fails
        loadSeniorCount();
        loadStaffCount();
    }
    
    private boolean isUserAdmin() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "admin".equals(userRole);
    }
    
    private void logout() {
        Log.d(TAG, "Logout button clicked - clearing auth data and navigating to login");
        
        AuthHelper.logout(this);
        
        Log.d(TAG, "Auth data cleared, starting LoginActivity");
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void loadSeniorCount() {
        Call<com.gov.officeseniors.models.SeniorsResponse> call = apiService.getAllSeniors();
        call.enqueue(new Callback<com.gov.officeseniors.models.SeniorsResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.SeniorsResponse> call, Response<com.gov.officeseniors.models.SeniorsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.SeniorsResponse seniorsResponse = response.body();
                    if (seniorsResponse.isSuccess() && seniorsResponse.getSeniors() != null) {
                        int seniorCount = seniorsResponse.getSeniors().size();
                        tvSeniorCount.setText(String.valueOf(seniorCount));
                        Log.d(TAG, "senior count loaded: " + seniorCount);
                    } else {
                        tvSeniorCount.setText("0");
                        Log.e(TAG, "Failed to get senior data from response");
                    }
                } else {
                    tvSeniorCount.setText("0");
                    Log.e(TAG, "Failed to load seniors: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<com.gov.officeseniors.models.SeniorsResponse> call, Throwable t) {
                tvSeniorCount.setText("0");
                Log.e(TAG, "API call failed for seniors", t);
            }
        });
    }
    
    private void loadStaffCount() {
        Call<StaffListResponse> call = apiService.getStaffList();
        call.enqueue(new Callback<StaffListResponse>() {
            @Override
            public void onResponse(Call<StaffListResponse> call, Response<StaffListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    StaffListResponse staffResponse = response.body();
                    if (staffResponse.isSuccess() && staffResponse.getStaff() != null) {
                        int staffCount = staffResponse.getStaff().size();
                        tvStaffCount.setText(String.valueOf(staffCount));
                        
                        // Total users = seniors + staff
                        String seniorCountStr = tvSeniorCount.getText().toString();
                        int seniorCount = seniorCountStr.equals("0") ? 0 : Integer.parseInt(seniorCountStr);
                        int totalUsers = seniorCount + staffCount;
                        tvTotalUsers.setText(String.valueOf(totalUsers));
                        
                        Log.d(TAG, "Staff count loaded: " + staffCount + ", Total users: " + totalUsers);
                    } else {
                        tvStaffCount.setText("0");
                        Log.e(TAG, "Failed to get staff data from response");
                    }
                } else {
                    tvStaffCount.setText("0");
                    Log.e(TAG, "Failed to load staff: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<StaffListResponse> call, Throwable t) {
                tvStaffCount.setText("0");
                Log.e(TAG, "API call failed for staff", t);
            }
        });
    }
    
    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void loadPendingApprovalsCount() {
        Call<com.gov.officeseniors.models.AdminApprovalsResponse> call = apiService.getSeniorsByStatus("pending");
        call.enqueue(new Callback<com.gov.officeseniors.models.AdminApprovalsResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Response<com.gov.officeseniors.models.AdminApprovalsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.AdminApprovalsResponse approvalsResponse = response.body();
                    if (approvalsResponse.isSuccess() && approvalsResponse.getData() != null) {
                        int pendingCount = approvalsResponse.getData().size();
                        tvPendingCount.setText("Pending (" + pendingCount + ")");
                        Log.d(TAG, "Pending approvals count loaded: " + pendingCount);
                    } else {
                        tvPendingCount.setText("Pending (0)");
                        Log.e(TAG, "Failed to get pending approvals data from response");
                    }
                } else {
                    tvPendingCount.setText("Pending (0)");
                    Log.e(TAG, "Failed to load pending approvals: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Throwable t) {
                tvPendingCount.setText("Pending (0)");
                Log.e(TAG, "API call failed for pending approvals", t);
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to dashboard
        loadDashboardData();
    }
}
