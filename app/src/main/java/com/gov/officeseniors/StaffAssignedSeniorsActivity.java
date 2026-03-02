package com.gov.officeseniors;

import android.content.Intent;
import android.net.Uri;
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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.gov.officeseniors.adapters.MySeniorsAdapter;
import com.gov.officeseniors.adapters.MySeniorsEnhancedAdapter;
import com.gov.officeseniors.models.AssignedSeniorsResponse;
import com.gov.officeseniors.models.Senior;
import com.gov.officeseniors.models.StaffDashboardResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.RoleThemeHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StaffAssignedSeniorsActivity extends AppCompatActivity {
    
    private static final String TAG = "StaffAssignedSeniors";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private TextView tvAssignedCount;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView rvAssignedSeniors;
    private LinearLayout layoutEmptyState;
    private TextView tvEmptyMessage;
    
    // Data
    private ApiService apiService;
    private MySeniorsAdapter mySeniorsAdapter;
    private MySeniorsEnhancedAdapter mySeniorsEnhancedAdapter;
    private List<AssignedSeniorsResponse.AssignedSenior> assignedSeniors;
    
    // Action context
    private String actionType = "view_all";
    private String actionTitle = "My Assigned Seniors";
    private String filterMode = null;
    
    // Theme context
    private String roleTheme = null;
    private String roleDisplayName = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_assigned_seniors);
        
        // Check authentication
        if (!AuthHelper.isLoggedIn(this)) {
            redirectToLogin();
            return;
        }
        
        // Check if user is staff
        if (!isUserStaff()) {
            Toast.makeText(this, "Access denied. Staff role required.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        // Get action context from intent
        Intent intent = getIntent();
        if (intent != null) {
            actionType = intent.getStringExtra("action_type");
            actionTitle = intent.getStringExtra("action_title");
            filterMode = intent.getStringExtra("filter_mode");
            roleTheme = intent.getStringExtra("role_theme");
            roleDisplayName = intent.getStringExtra("role_display_name");
            
            // Set defaults if null
            if (actionType == null) actionType = "view_all";
            if (actionTitle == null) actionTitle = "My Assigned Seniors";
        }
        
        // If no role theme provided, try to get from current user position
        if (roleTheme == null) {
            String userPosition = AuthHelper.getCurrentUserPosition(this);
            roleTheme = RoleThemeHelper.getRoleThemeFromPosition(userPosition);
        }
        
        Log.d(TAG, "Activity started - actionType: " + actionType + ", actionTitle: " + actionTitle);
        
        initViews();
        applyRoleTheme();
        setupRecyclerView();
        setupClickListeners();
        loadAssignedSeniors();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvAssignedCount = findViewById(R.id.tv_assigned_count);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        rvAssignedSeniors = findViewById(R.id.rv_assigned_seniors);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        
        tvTitle.setText(actionTitle);
        apiService = RetrofitClient.getInstance(this).create(ApiService.class);
        assignedSeniors = new ArrayList<>();
    }
    
    private void setupRecyclerView() {
        rvAssignedSeniors.setLayoutManager(new LinearLayoutManager(this));
        
        if ("view_all".equals(actionType)) {
            // Use enhanced adapter for "My Seniors" view with role theme
            mySeniorsEnhancedAdapter = new MySeniorsEnhancedAdapter(assignedSeniors, roleTheme, new MySeniorsEnhancedAdapter.OnSeniorActionListener() {
                @Override
                public void onSeniorClick(AssignedSeniorsResponse.AssignedSenior senior) {
                    StaffAssignedSeniorsActivity.this.onSeniorClick(senior);
                }
                
                @Override
                public void onViewDetails(AssignedSeniorsResponse.AssignedSenior senior) {
                    StaffAssignedSeniorsActivity.this.onSeniorClick(senior);
                }
            });
            rvAssignedSeniors.setAdapter(mySeniorsEnhancedAdapter);
        } else {
            // Use regular adapter for other modes (with/without Add Health Record button)
            boolean showAddHealthRecordButton = !"view_all".equals(actionType);
            
            mySeniorsAdapter = new MySeniorsAdapter(assignedSeniors, new MySeniorsAdapter.OnSeniorClickListener() {
                @Override
                public void onSeniorClick(AssignedSeniorsResponse.AssignedSenior senior) {
                    StaffAssignedSeniorsActivity.this.onSeniorClick(senior);
                }
                
                @Override
                public void onAddHealthRecord(AssignedSeniorsResponse.AssignedSenior senior) {
                    navigateToAddHealthRecord(senior);
                }
            }, showAddHealthRecordButton);
            rvAssignedSeniors.setAdapter(mySeniorsAdapter);
        }
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        swipeRefreshLayout.setOnRefreshListener(this::loadAssignedSeniors);
    }
    
    /**
     * Apply consistent blue theme to My Seniors (matches dashboard blue card)
     */
    private void applyRoleTheme() {
        Log.d(TAG, "Applying consistent blue theme for My Seniors");
        
        // Use consistent blue color (matching dashboard my seniors card)
        int blueColor = androidx.core.content.ContextCompat.getColor(this, R.color.primary);
        int lightBlue = androidx.core.content.ContextCompat.getColor(this, R.color.primary_light);
        
        // Apply blue theme to header layout
        View headerLayout = findViewById(R.id.header_layout);
        if (headerLayout != null) {
            headerLayout.setBackgroundColor(blueColor);
        }
        
        // Apply white text for visibility on blue background
        if (tvTitle != null) {
            tvTitle.setTextColor(androidx.core.content.ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply white text to assigned count
        if (tvAssignedCount != null) {
            tvAssignedCount.setTextColor(androidx.core.content.ContextCompat.getColor(this, android.R.color.white));
            tvAssignedCount.setAlpha(0.9f); // Slightly transparent for hierarchy
        }
        
        // Apply white tint to back button for visibility
        if (ivBack != null) {
            ivBack.setColorFilter(androidx.core.content.ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply blue theme to swipe refresh colors
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setColorSchemeColors(
                blueColor,
                lightBlue,
                androidx.core.content.ContextCompat.getColor(this, R.color.primary_dark)
            );
        }
        
        Log.d(TAG, "Consistent blue theme applied successfully for My Seniors");
    }
    
    private void loadAssignedSeniors() {
        Log.d(TAG, "Loading assigned seniors for staff");
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            showError("Authentication required");
            return;
        }
        
        swipeRefreshLayout.setRefreshing(true);
        
        Call<StaffDashboardResponse> call = apiService.getStaffDashboard("Bearer " + token);
        call.enqueue(new Callback<StaffDashboardResponse>() {
            @Override
            public void onResponse(Call<StaffDashboardResponse> call, Response<StaffDashboardResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    StaffDashboardResponse dashboardResponse = response.body();
                    Log.d(TAG, "Dashboard response success: " + dashboardResponse.isSuccess());
                    
                    if (dashboardResponse.isSuccess()) {
                        if (dashboardResponse.getDashboard() != null) {
                            List<StaffDashboardResponse.DashboardAssignedSenior> dashboardSeniorsList = 
                                dashboardResponse.getDashboard().getAssignedSeniors();
                            Log.d(TAG, "Dashboard seniors list: " + (dashboardSeniorsList != null ? dashboardSeniorsList.size() : "null"));
                            
                            // Convert DashboardAssignedSenior to AssignedSenior for adapter compatibility
                            assignedSeniors.clear();
                            if (dashboardSeniorsList != null) {
                                for (StaffDashboardResponse.DashboardAssignedSenior dashboardSenior : dashboardSeniorsList) {
                                    Log.d(TAG, "Processing senior: " + dashboardSenior.getFirstName() + " " + dashboardSenior.getLastName());
                                    
                                    // Create an AssignedSenior wrapper for the adapter
                                    AssignedSeniorsResponse.AssignedSenior adapterSenior = createAssignedSeniorFromDashboard(dashboardSenior);
                                    assignedSeniors.add(adapterSenior);
                                }
                            }
                        } else {
                            Log.e(TAG, "Dashboard object is null");
                        }
                        
                        updateUI();
                        Log.d(TAG, "Loaded " + assignedSeniors.size() + " assigned seniors");
                    } else {
                        Toast.makeText(StaffAssignedSeniorsActivity.this, 
                            "Failed to load assigned seniors", Toast.LENGTH_SHORT).show();
                        showEmptyState("Failed to load assigned seniors");
                    }
                } else {
                    Toast.makeText(StaffAssignedSeniorsActivity.this, 
                        "Error loading assigned seniors", Toast.LENGTH_SHORT).show();
                    showEmptyState("Error loading assigned seniors");
                }
            }
            
            @Override
            public void onFailure(Call<StaffDashboardResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "Error loading assigned seniors", t);
                Toast.makeText(StaffAssignedSeniorsActivity.this, 
                    "Network error", Toast.LENGTH_SHORT).show();
                showEmptyState("Network error. Pull to refresh.");
            }
        });
    }
    
    private void updateUI() {
        if (assignedSeniors.isEmpty()) {
            showEmptyState("You currently have no assigned seniors.\n\nContact your administrator to get senior assignments.");
        } else {
            showSeniorsList();
            tvAssignedCount.setText(assignedSeniors.size() + " assigned senior" + 
                (assignedSeniors.size() == 1 ? "" : "s"));
            
            // Notify the appropriate adapter
            if ("view_all".equals(actionType) && mySeniorsEnhancedAdapter != null) {
                mySeniorsEnhancedAdapter.notifyDataSetChanged();
            } else if (mySeniorsAdapter != null) {
                mySeniorsAdapter.notifyDataSetChanged();
            }
        }
    }
    
    private void showEmptyState(String message) {
        layoutEmptyState.setVisibility(View.VISIBLE);
        rvAssignedSeniors.setVisibility(View.GONE);
        tvEmptyMessage.setText(message);
        tvAssignedCount.setText("0 assigned seniors");
    }
    
    private void showSeniorsList() {
        layoutEmptyState.setVisibility(View.GONE);
        rvAssignedSeniors.setVisibility(View.VISIBLE);
    }
    
    private void onSeniorClick(AssignedSeniorsResponse.AssignedSenior senior) {
        // Check if we're in health records management mode
        if ("health_records_only".equals(filterMode)) {
            // Navigate directly to health records management for this senior
            Intent intent = new Intent(this, HealthRecordsActivity.class);
            intent.putExtra("senior_id", senior.getSeniorId());
            intent.putExtra("senior_name", senior.getFirstName() + " " + senior.getLastName());
            intent.putExtra("staff_mode", true);
            startActivity(intent);
            return;
        }
        
        // Handle click based on action type
        switch (actionType) {
            case "health_record":
                navigateToAddHealthRecord(senior);
                break;
            case "benefits":
                Toast.makeText(this, "Benefits management - Coming Soon!", Toast.LENGTH_SHORT).show();
                break;
            case "programs":
                navigateToEnrollProgram(senior);
                break;
            case "contacts":
                navigateToUpdateContacts(senior);
                break;
            case "view_all":
            default:
                // Navigate to staff senior details
                Intent intent = new Intent(this, StaffSeniorDetailsActivity.class);
                intent.putExtra(StaffSeniorDetailsActivity.EXTRA_SENIOR_ID, senior.getSeniorId());
                intent.putExtra(StaffSeniorDetailsActivity.EXTRA_SENIOR_NAME, senior.getFirstName() + " " + senior.getLastName());
                intent.putExtra("senior_first_name", senior.getFirstName());
                intent.putExtra("senior_last_name", senior.getLastName());
                intent.putExtra("senior_phone", senior.getPhone());
                intent.putExtra("senior_email", senior.getEmail());
                intent.putExtra("senior_address", senior.getAddress());
                intent.putExtra("senior_date_of_birth", senior.getDateOfBirth());
                intent.putExtra("senior_status", senior.getStatus());
                intent.putExtra("assignment_id", senior.getAssignmentId());
                intent.putExtra("assigned_at", senior.getAssignedAt());
                startActivity(intent);
                break;
        }
    }
    
    private void navigateToAddHealthRecord(AssignedSeniorsResponse.AssignedSenior senior) {
        Intent intent = new Intent(this, AddEditHealthRecordActivity.class);
        intent.putExtra("senior_id", senior.getSeniorId());
        intent.putExtra("senior_name", senior.getFullName());
        intent.putExtra("is_staff_mode", true);
        intent.putExtra("is_edit_mode", false);
        startActivity(intent);
    }
    
    private void navigateToManageBenefits(AssignedSeniorsResponse.AssignedSenior senior) {
        Toast.makeText(this, "Manage Benefits for " + senior.getFullName() + " - Coming Soon!", Toast.LENGTH_SHORT).show();
    }
    
    private void navigateToEnrollProgram(AssignedSeniorsResponse.AssignedSenior senior) {
        Toast.makeText(this, "Enroll " + senior.getFullName() + " in program - Coming Soon!", Toast.LENGTH_SHORT).show();
    }
    
    private void navigateToUpdateContacts(AssignedSeniorsResponse.AssignedSenior senior) {
        Toast.makeText(this, "Update contacts for " + senior.getFullName() + " - Coming Soon!", Toast.LENGTH_SHORT).show();
    }
    
    private void callSenior(AssignedSeniorsResponse.AssignedSenior senior) {
        if (senior.getPhone() != null && !senior.getPhone().isEmpty()) {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + senior.getPhone()));
            startActivity(callIntent);
        } else {
            Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void messageSenior(AssignedSeniorsResponse.AssignedSenior senior) {
        if (senior.getPhone() != null && !senior.getPhone().isEmpty()) {
            Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
            smsIntent.setData(Uri.parse("smsto:" + senior.getPhone()));
            smsIntent.putExtra("sms_body", "Hello " + senior.getFirstName() + ", this is your case worker from Office of Senior Affairs.");
            startActivity(smsIntent);
        } else {
            Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
        }
    }
    
    private boolean isUserStaff() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "staff".equals(userRole);
    }
    
    private AssignedSeniorsResponse.AssignedSenior createAssignedSeniorFromDashboard(StaffDashboardResponse.DashboardAssignedSenior dashboardSenior) {
        // Create a Senior object first
        Senior seniorObj = new Senior();
        seniorObj.setId(dashboardSenior.getId());
        seniorObj.setUserId(dashboardSenior.getUserId());
        seniorObj.setFirstName(dashboardSenior.getFirstName());
        seniorObj.setLastName(dashboardSenior.getLastName());
        seniorObj.setEmail(dashboardSenior.getEmail());
        seniorObj.setPhone(dashboardSenior.getPhone());
        seniorObj.setAddress(dashboardSenior.getAddress());
        seniorObj.setDateOfBirth(dashboardSenior.getDateOfBirth());
        
        // Create AssignedSenior and set the Senior object
        AssignedSeniorsResponse.AssignedSenior assignedSenior = new AssignedSeniorsResponse.AssignedSenior();
        assignedSenior.setSenior(seniorObj);
        assignedSenior.setAssignmentId(dashboardSenior.getAssignmentId());
        assignedSenior.setAssignedAt(dashboardSenior.getAssignedAt());
        assignedSenior.setActive(true); // Assume active if assigned
        
        return assignedSenior;
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
