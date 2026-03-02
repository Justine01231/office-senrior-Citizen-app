package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.adapters.RecentActivityAdapter;
import com.gov.officeseniors.models.Activity;
import com.gov.officeseniors.models.StaffDashboardResponse;
import com.gov.officeseniors.models.RecentActivitiesResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.LayoutUtils;
import com.gov.officeseniors.utils.RoleThemeHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StaffDashboardActivity extends AppCompatActivity {
    
    private static final String TAG = "StaffDashboardActivity";
    
    // UI Components - Header
    private LinearLayout headerLayout;
    private ImageView ivRoleIcon;
    private TextView tvRoleTitle;
    private TextView tvWelcomeStaff;
    private ImageView ivLogout;
    
    // UI Components - Stats Cards
    private MaterialCardView cardAssignedSeniors;
    private MaterialCardView cardPendingTasks;
    private TextView tvAssignedSeniors;
    private TextView tvPendingTasks;
    
    // UI Components - Action Cards
    private MaterialCardView cardMySeniors;
    private MaterialCardView cardHealthRecords;
    private MaterialCardView cardHealthRecordsAlt;
    private MaterialCardView cardAppointments;
    private MaterialCardView cardReports;
    // private TextView tvRescheduleBadge; // Removed since we replaced with health records
    
    // UI Components - Recent Activity
    private RecyclerView rvRecentActivity;
    private LinearLayout layoutEmptyActivity;
    private RecentActivityAdapter recentActivityAdapter;
    
    // Data
    private ApiService apiService;
    private String staffName;
    private String userPosition;
    private String roleTheme;
    private int staffId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_dashboard);
        
        // Check if user is staff
        if (!AuthHelper.isLoggedIn(this) || !isUserStaff()) {
            Toast.makeText(this, "Access denied. Staff privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        // Get staff info
        staffId = AuthHelper.getCurrentUserId(this);
        staffName = AuthHelper.getCurrentUserName(this);
        userPosition = AuthHelper.getCurrentUserPosition(this);
        
        initViews();
        applyConsistentTheme();
        setupClickListeners();
        setupRecyclerView();
        loadDashboardData();
        
        // Apply responsive layout adjustments
        applyResponsiveLayout();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        
        // Refresh recent activities when returning to dashboard
        // This ensures new health records appear immediately
        Log.d(TAG, "🔄 Dashboard resumed - refreshing recent activities and reschedule requests");
        loadRecentActivities();
        
        // Also refresh reschedule requests count for real-time badge updates
        loadRescheduleRequestsCount();
    }
    
    private void initViews() {
        // Header components
        headerLayout = findViewById(R.id.header_layout);
        ivRoleIcon = findViewById(R.id.iv_role_icon);
        tvRoleTitle = findViewById(R.id.tv_role_title);
        tvWelcomeStaff = findViewById(R.id.tv_welcome_staff);
        ivLogout = findViewById(R.id.iv_logout);
        
        // Stats cards
        cardAssignedSeniors = findViewById(R.id.card_assigned_seniors);
        cardPendingTasks = findViewById(R.id.card_pending_tasks);
        tvAssignedSeniors = findViewById(R.id.tv_assigned_seniors);
        tvPendingTasks = findViewById(R.id.tv_pending_tasks);
        
        // Action cards
        cardMySeniors = findViewById(R.id.card_my_seniors);
        cardHealthRecords = findViewById(R.id.card_health_records); // May not exist in layout
        cardHealthRecordsAlt = findViewById(R.id.card_health_records_alt);
        cardAppointments = findViewById(R.id.card_appointments);
        cardReports = findViewById(R.id.card_reports);
        // tvRescheduleBadge = findViewById(R.id.tv_reschedule_badge); // Removed since we replaced with health records
        
        // Recent activity
        rvRecentActivity = findViewById(R.id.rv_recent_activity);
        layoutEmptyActivity = findViewById(R.id.layout_empty_activity);
        
        // Set dynamic content
        String dashboardTitle = (userPosition != null && !userPosition.isEmpty()) 
            ? userPosition + " Dashboard" 
            : "Staff Dashboard";
        tvRoleTitle.setText(dashboardTitle);
        
        if (staffName != null && !staffName.isEmpty()) {
            tvWelcomeStaff.setText("Welcome, " + staffName);
        } else {
            tvWelcomeStaff.setText("Welcome, Staff Member");
        }
    }
    
    /**
     * Apply consistent blue theme to all staff dashboards (like admin dashboard)
     */
    private void applyConsistentTheme() {
        Log.d(TAG, "Applying consistent blue theme for all staff positions");
        
        // Use consistent blue colors like admin dashboard
        int primaryBlue = ContextCompat.getColor(this, R.color.primary);
        int secondaryGreen = ContextCompat.getColor(this, android.R.color.holo_green_dark);
        
        // Apply blue theme to role icon
        if (ivRoleIcon != null) {
            ivRoleIcon.setColorFilter(primaryBlue);
        }
        
        // Apply blue theme to role title
        if (tvRoleTitle != null) {
            tvRoleTitle.setTextColor(primaryBlue);
        }
        
        // Apply blue theme to assigned seniors card
        if (cardAssignedSeniors != null) {
            cardAssignedSeniors.setCardBackgroundColor(primaryBlue);
        }
        
        // Apply green theme to pending tasks card (for contrast like admin)
        if (cardPendingTasks != null) {
            cardPendingTasks.setCardBackgroundColor(secondaryGreen);
        }
        
        // Apply blue theme to action card icons
        applyConsistentThemeToActionCards(primaryBlue);
        
        Log.d(TAG, "Consistent blue theme applied successfully");
    }
    
    private void applyConsistentThemeToActionCards(int primaryBlue) {
        // Apply consistent blue theme to action card icons and borders
        View[] actionCards = {cardMySeniors, cardHealthRecords, cardAppointments, cardReports};
        
        for (View card : actionCards) {
            if (card instanceof MaterialCardView) {
                MaterialCardView materialCard = (MaterialCardView) card;
                materialCard.setStrokeColor(ContextCompat.getColor(this, R.color.primary_light));
                materialCard.setStrokeWidth(2);
                
                // Find and theme the icon in each card with consistent blue
                ImageView icon = findIconInCard(materialCard);
                if (icon != null) {
                    icon.setColorFilter(primaryBlue);
                }
            }
        }
    }
    
    private ImageView findIconInCard(MaterialCardView card) {
        // Helper method to find the ImageView icon in action cards
        if (card.getChildCount() > 0 && card.getChildAt(0) instanceof LinearLayout) {
            LinearLayout layout = (LinearLayout) card.getChildAt(0);
            for (int i = 0; i < layout.getChildCount(); i++) {
                if (layout.getChildAt(i) instanceof ImageView) {
                    return (ImageView) layout.getChildAt(i);
                }
            }
        }
        return null;
    }
    
    private void setupClickListeners() {
        // Logout
        ivLogout.setOnClickListener(v -> logout());
        
        // Stats cards (clickable for navigation)
        if (cardAssignedSeniors != null) {
            cardAssignedSeniors.setOnClickListener(v -> {
                Intent intent = new Intent(this, StaffAssignedSeniorsActivity.class);
                intent.putExtra("action_type", "view_all");
                intent.putExtra("action_title", "My Assigned Seniors");
                startActivity(intent);
            });
        }
        
        if (cardPendingTasks != null) {
            cardPendingTasks.setOnClickListener(v -> {
                Intent intent = new Intent(this, PendingTasksActivity.class);
                intent.putExtra("filter_type", "all_tasks");
                startActivity(intent);
            });
        }
        
        // Action cards
        if (cardMySeniors != null) {
            cardMySeniors.setOnClickListener(v -> {
                Intent intent = new Intent(this, StaffAssignedSeniorsActivity.class);
                intent.putExtra("action_type", "view_all");
                intent.putExtra("action_title", "My Assigned Seniors");
                startActivity(intent);
            });
        }
        
        if (cardHealthRecords != null) {
            cardHealthRecords.setOnClickListener(v -> {
                Intent intent = new Intent(this, HealthRecordsManagementActivity.class);
                startActivity(intent);
            });
        }
        
        if (cardHealthRecordsAlt != null) {
            cardHealthRecordsAlt.setOnClickListener(v -> {
                Intent intent = new Intent(this, HealthRecordsManagementActivity.class);
                startActivity(intent);
            });
        }
        
        if (cardAppointments != null) {
            cardAppointments.setOnClickListener(v -> {
                Intent intent = new Intent(this, com.gov.officeseniors.activities.AppointmentsActivity.class);
                // Add reschedule requests count as extra data
                intent.putExtra("reschedule_requests_count", getRescheduleRequestsCount());
                startActivity(intent);
            });
        }
        
        if (cardReports != null) {
            cardReports.setOnClickListener(v -> {
                Intent intent = new Intent(this, com.gov.officeseniors.activities.ReportsActivity.class);
                startActivity(intent);
            });
        }
    }
    
    private void setupRecyclerView() {
        Log.d(TAG, "🔧 Setting up RecyclerView for Recent Activities");
        
        // Create LinearLayoutManager and disable auto-measurement for nested scrolling
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setAutoMeasureEnabled(true);
        rvRecentActivity.setLayoutManager(layoutManager);
        
        // Disable nested scrolling and set proper scroll behavior
        rvRecentActivity.setNestedScrollingEnabled(false);
        rvRecentActivity.setHasFixedSize(false);
        
        // Initialize RecentActivityAdapter
        recentActivityAdapter = new RecentActivityAdapter(this, new RecentActivityAdapter.OnActivityClickListener() {
            @Override
            public void onActivityClick(Activity activity) {
                Toast.makeText(StaffDashboardActivity.this, "Activity: " + activity.getTitle(), Toast.LENGTH_SHORT).show();
                // TODO: Handle activity click - navigate to relevant screen
            }
        });
        
        rvRecentActivity.setAdapter(recentActivityAdapter);
        Log.d(TAG, "🔧 RecyclerView setup complete - adapter attached with proper measurement");
        
        // Load real activities from API
        loadRecentActivities();
    }
    
    private void loadDashboardData() {
        Log.d(TAG, "Loading staff dashboard data for staff ID: " + staffId + ", Position: " + userPosition);
        
        String authHeader = AuthHelper.getAuthorizationHeader(this);
        Call<StaffDashboardResponse> call = apiService.getStaffDashboard(authHeader);

        call.enqueue(new Callback<StaffDashboardResponse>() {
            @Override
            public void onResponse(Call<StaffDashboardResponse> call,
                                 Response<StaffDashboardResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    StaffDashboardResponse dashboardData = response.body();
                    updateDashboardStats(dashboardData);
                } else {
                    Log.e(TAG, "Failed to load dashboard data: " + response.code());
                    showDefaultStats();
                }
            }

            @Override
            public void onFailure(Call<StaffDashboardResponse> call, Throwable t) {
                Log.e(TAG, "Error loading dashboard data", t);
                showDefaultStats();
            }
        });
        
        // Also load reschedule requests count
        loadRescheduleRequestsCount();
    }
    
    private void loadRescheduleRequestsCount() {
        String authHeader = AuthHelper.getAuthorizationHeader(this);
        Call<com.gov.officeseniors.models.RescheduleRequestResponse> call = apiService.getRescheduleRequests(authHeader);

        call.enqueue(new Callback<com.gov.officeseniors.models.RescheduleRequestResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.RescheduleRequestResponse> call,
                                 Response<com.gov.officeseniors.models.RescheduleRequestResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.RescheduleRequestResponse rescheduleResponse = response.body();
                    if (rescheduleResponse.isSuccess() && rescheduleResponse.getRequests() != null) {
                        // Count pending requests only
                        int pendingCount = 0;
                        for (com.gov.officeseniors.models.RescheduleRequest request : rescheduleResponse.getRequests()) {
                            if (request.isPending()) {
                                pendingCount++;
                            }
                        }
                        updateRescheduleBadge(pendingCount);
                    }
                }
            }

            @Override
            public void onFailure(Call<com.gov.officeseniors.models.RescheduleRequestResponse> call, Throwable t) {
                Log.e(TAG, "Error loading reschedule requests count", t);
                updateRescheduleBadge(0);
            }
        });
    }
    
    private void updateRescheduleBadge(int count) {
        // Badge functionality removed since we replaced reschedule requests with health records
        // if (tvRescheduleBadge != null) {
        //     if (count > 0) {
        //         tvRescheduleBadge.setText(String.valueOf(count));
        //         tvRescheduleBadge.setVisibility(View.VISIBLE);
        //         Log.d(TAG, "Reschedule requests badge updated: " + count);
        //     } else {
        //         tvRescheduleBadge.setVisibility(View.GONE);
        //     }
        // }
        // Store the count for passing to AppointmentsActivity
        this.currentRescheduleRequestsCount = count;
    }
    
    private int currentRescheduleRequestsCount = 0;
    
    private int getRescheduleRequestsCount() {
        return currentRescheduleRequestsCount;
    }
    
    private void updateDashboardStats(StaffDashboardResponse data) {
        // Update assigned seniors count
        tvAssignedSeniors.setText(String.valueOf(data.getDashboard().getStatistics().getAssignedSeniors()));
        
        // Update pending tasks count
        tvPendingTasks.setText(String.valueOf(data.getDashboard().getStatistics().getPendingTasks()));
        
        Log.d(TAG, "Updated dashboard stats - Assigned Seniors: " + data.getDashboard().getStatistics().getAssignedSeniors() + 
                   ", Pending Tasks: " + data.getDashboard().getStatistics().getPendingTasks());
    }
    
    private void showDefaultStats() {
        tvAssignedSeniors.setText("0");
        tvPendingTasks.setText("0");
    }
    
    private void loadRecentActivities() {
        Log.d(TAG, "🔥 Loading REAL-TIME recent activities from backend");
        
        String authHeader = AuthHelper.getAuthorizationHeader(this);
        Call<RecentActivitiesResponse> call = apiService.getRecentActivities(authHeader, 5);

        call.enqueue(new Callback<RecentActivitiesResponse>() {
            @Override
            public void onResponse(Call<RecentActivitiesResponse> call, Response<RecentActivitiesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RecentActivitiesResponse activitiesResponse = response.body();
                    if (activitiesResponse.isSuccess() && activitiesResponse.getData() != null) {
                        List<RecentActivitiesResponse.RecentActivity> apiActivities = activitiesResponse.getData().getActivities();
                        
                        Log.d(TAG, "✅ REAL-TIME ACTIVITIES RECEIVED: " + apiActivities.size() + " activities");
                        
                        // Convert API activities to Activity objects
                        List<Activity> activities = new ArrayList<>();
                        for (RecentActivitiesResponse.RecentActivity apiActivity : apiActivities) {
                            Activity activity = new Activity();
                            activity.setId(apiActivity.getId());
                            activity.setType(apiActivity.getType());
                            activity.setTitle(apiActivity.getTitle());
                            activity.setDescription(apiActivity.getDescription());
                            activity.setSeniorName(apiActivity.getSeniorName());
                            activity.setStaffName(apiActivity.getStaffName());
                            activity.setTimestamp(apiActivity.getCreatedAt());
                            activity.setTimeAgo(apiActivity.getTimeAgo());
                            activity.setIcon(apiActivity.getIcon());
                            activity.setColor(apiActivity.getColor());
                            activity.setImportant(apiActivity.isUrgent());
                            
                            activities.add(activity);
                            
                            Log.d(TAG, "📋 Activity: " + apiActivity.getTitle() + " - " + apiActivity.getSeniorName() + " (" + apiActivity.getTimeAgo() + ")");
                        }
                        
                        Log.d(TAG, "🔄 About to update adapter with " + activities.size() + " activities");
                        recentActivityAdapter.updateActivities(activities);
                        
                        if (activities.isEmpty()) {
                            rvRecentActivity.setVisibility(View.GONE);
                            layoutEmptyActivity.setVisibility(View.VISIBLE);
                            Log.d(TAG, "🔍 RecyclerView visibility set to GONE, empty layout set to VISIBLE");
                        } else {
                            rvRecentActivity.setVisibility(View.VISIBLE);
                            layoutEmptyActivity.setVisibility(View.GONE);
                            Log.d(TAG, "🔍 RecyclerView visibility set to VISIBLE, empty layout set to GONE");
                        }
                        
                        // Force layout refresh and measurement
                        rvRecentActivity.post(() -> {
                            // Force the RecyclerView to remeasure and layout all children
                            rvRecentActivity.requestLayout();
                            rvRecentActivity.getLayoutManager().requestLayout();
                            
                            Log.d(TAG, "📏 RecyclerView post-layout check:");
                            Log.d(TAG, "📏 - Adapter item count: " + recentActivityAdapter.getItemCount());
                            Log.d(TAG, "📏 - RecyclerView child count: " + rvRecentActivity.getChildCount());
                            Log.d(TAG, "📏 - RecyclerView height: " + rvRecentActivity.getHeight());
                            Log.d(TAG, "📏 - RecyclerView visibility: " + rvRecentActivity.getVisibility());
                            
                            // Post another check after layout is complete
                            rvRecentActivity.post(() -> {
                                Log.d(TAG, "📏 FINAL RecyclerView check after forced layout:");
                                Log.d(TAG, "📏 - Final child count: " + rvRecentActivity.getChildCount());
                                Log.d(TAG, "📏 - Final height: " + rvRecentActivity.getHeight());
                            });
                        });
                        
                        Log.d(TAG, "✅ RECENT ACTIVITY UI UPDATED WITH REAL DATA!");
                    } else {
                        Log.e(TAG, "❌ Invalid response structure");
                        showEmptyActivity();
                    }
                } else {
                    Log.e(TAG, "❌ Failed to load recent activities: " + response.code());
                    showEmptyActivity();
                }
            }

            @Override
            public void onFailure(Call<RecentActivitiesResponse> call, Throwable t) {
                Log.e(TAG, "❌ Error loading recent activities", t);
                showEmptyActivity();
            }
        });
    }
    
    
    private void showEmptyActivity() {
        rvRecentActivity.setVisibility(View.GONE);
        layoutEmptyActivity.setVisibility(View.VISIBLE);
    }
    
    private void applyResponsiveLayout() {
        // Apply responsive text sizing to the entire layout
        LinearLayout rootLayout = findViewById(R.id.root_layout);
        if (rootLayout != null) {
            LayoutUtils.applyResponsiveTextSizing(this, rootLayout);
        }
        
        // Apply responsive padding to cards
        int basePadding = getResources().getDimensionPixelSize(R.dimen.card_padding);
        
        if (cardMySeniors != null) {
            LayoutUtils.applyResponsivePadding(this, cardMySeniors, basePadding);
        }
        if (cardHealthRecords != null) {
            LayoutUtils.applyResponsivePadding(this, cardHealthRecords, basePadding);
        }
        if (cardAppointments != null) {
            LayoutUtils.applyResponsivePadding(this, cardAppointments, basePadding);
        }
        if (cardReports != null) {
            LayoutUtils.applyResponsivePadding(this, cardReports, basePadding);
        }
        
        // Log screen info for debugging
        int screenWidth = LayoutUtils.getScreenWidthDp(this);
        int screenHeight = LayoutUtils.getScreenHeightDp(this);
        boolean isTablet = LayoutUtils.isTablet(this);
        
        Log.d(TAG, "Screen: " + screenWidth + "x" + screenHeight + "dp, Tablet: " + isTablet);
    }
    
    private boolean isUserStaff() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        Log.d(TAG, "Checking staff access - Role: " + userRole + ", Position: " + userPosition);
        return "staff".equals(userRole);
    }
    
    private void logout() {
        Log.d(TAG, "Staff logout initiated");
        AuthHelper.logout(this);
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
