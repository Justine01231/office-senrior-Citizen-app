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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import androidx.appcompat.app.AlertDialog;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.adapters.HealthRecordsAdapter;
import com.gov.officeseniors.adapters.MinimalGroupedHealthRecordsAdapter;
import com.gov.officeseniors.models.HealthRecord;
import com.gov.officeseniors.models.HealthRecordsResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.RoleThemeHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthRecordsManagementActivity extends AppCompatActivity implements MinimalGroupedHealthRecordsAdapter.OnHealthRecordClickListener {
    
    private static final String TAG = "HealthRecordsManagement";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView rvHealthRecords;
    private LinearLayout layoutEmptyState;
    private TextView tvEmptyMessage;
    private MaterialButton btnAddNewRecord;
    
    // Header Stats
    private MaterialCardView cardTotalRecords;
    private MaterialCardView cardRecentRecords;
    private MaterialCardView cardPendingUpdates;
    private TextView tvTotalRecords;
    private TextView tvRecentRecords;
    private TextView tvPendingUpdates;
    
    // Data
    private ApiService apiService;
    private MinimalGroupedHealthRecordsAdapter groupedAdapter;
    private List<HealthRecord> healthRecords;
    private int currentStaffId;
    
    // Theme context
    private String roleTheme = null;
    private String roleDisplayName = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_records_management);
        
        // Check if user is staff
        if (!AuthHelper.isLoggedIn(this) || !isUserStaff()) {
            finish();
            return;
        }
        
        currentStaffId = AuthHelper.getCurrentUserId(this);
        
        // Get role theme from intent
        Intent intent = getIntent();
        if (intent != null) {
            roleTheme = intent.getStringExtra("role_theme");
            roleDisplayName = intent.getStringExtra("role_display_name");
        }
        
        // If no role theme provided, try to get from current user position
        if (roleTheme == null) {
            String userPosition = AuthHelper.getCurrentUserPosition(this);
            roleTheme = RoleThemeHelper.getRoleThemeFromPosition(userPosition);
        }
        
        initViews();
        applyRoleTheme();
        setupRecyclerView();
        setupClickListeners();
        loadHealthRecords();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvSubtitle = findViewById(R.id.tv_subtitle);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        rvHealthRecords = findViewById(R.id.rv_health_records);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        btnAddNewRecord = findViewById(R.id.btn_add_new_record);
        
        // Header Stats
        cardTotalRecords = findViewById(R.id.card_total_records);
        cardRecentRecords = findViewById(R.id.card_recent_records);
        cardPendingUpdates = findViewById(R.id.card_pending_updates);
        tvTotalRecords = findViewById(R.id.tv_total_records);
        tvRecentRecords = findViewById(R.id.tv_recent_records);
        tvPendingUpdates = findViewById(R.id.tv_pending_updates);
        
        tvTitle.setText("Health Records Management");
        tvSubtitle.setText("Manage health records for your assigned seniors");
        
        apiService = RetrofitClient.getInstance(this).getApiService();
        healthRecords = new ArrayList<>();
    }
    
    private void setupRecyclerView() {
        // Setup RecyclerView with grouped adapter and pending update checker
        groupedAdapter = new MinimalGroupedHealthRecordsAdapter(this, roleTheme, this);
        groupedAdapter.setPendingUpdateChecker(this::needsUpdate); // Pass the needsUpdate method
        
        // Configure RecyclerView for NestedScrollView
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvHealthRecords.setLayoutManager(layoutManager);
        rvHealthRecords.setAdapter(groupedAdapter);
        rvHealthRecords.setHasFixedSize(false); // Allow dynamic height calculation
        rvHealthRecords.setNestedScrollingEnabled(false); // Disable nested scrolling for NestedScrollView
        
        Log.d(TAG, "🔧 MinimalGroupedHealthRecordsAdapter configured for senior-grouped display");
        
        swipeRefreshLayout.setOnRefreshListener(this::loadHealthRecords);
        
        btnAddNewRecord.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddHealthRecordActivity.class);
            intent.putExtra("role_theme", roleTheme);
            intent.putExtra("role_display_name", roleDisplayName);
            startActivity(intent);
        });
        
        cardTotalRecords.setOnClickListener(v -> {
            Toast.makeText(this, "Total Records: " + healthRecords.size(), Toast.LENGTH_SHORT).show();
        });
    }
    
    /**
     * Apply consistent blue theme to Health Records (matches dashboard design)
     */
    private void applyRoleTheme() {
        Log.d(TAG, "Applying consistent blue theme for Health Records");
        
        // Use consistent blue color (matching dashboard design)
        int blueColor = ContextCompat.getColor(this, R.color.primary);
        int lightBlue = ContextCompat.getColor(this, R.color.primary_light);
        int darkBlue = ContextCompat.getColor(this, R.color.primary_dark);
        
        // Apply blue theme to header layout
        View headerLayout = findViewById(R.id.header_layout);
        if (headerLayout != null) {
            headerLayout.setBackgroundColor(blueColor);
        }
        
        // Apply white text for visibility on blue background
        if (tvTitle != null) {
            tvTitle.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply white text to subtitle
        if (tvSubtitle != null) {
            tvSubtitle.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            tvSubtitle.setAlpha(0.9f);
        }
        
        // Apply white tint to back button
        if (ivBack != null) {
            ivBack.setColorFilter(ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply specific colors to stats cards
        // Total Records - Blue
        if (cardTotalRecords != null) {
            cardTotalRecords.setCardBackgroundColor(blueColor);
            cardTotalRecords.setStrokeColor(darkBlue);
            cardTotalRecords.setStrokeWidth(2);
        }
        
        // This Week - Orange (like admin dashboard)
        if (cardRecentRecords != null) {
            int orangeColor = ContextCompat.getColor(this, android.R.color.holo_orange_dark);
            cardRecentRecords.setCardBackgroundColor(orangeColor);
            cardRecentRecords.setStrokeColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            cardRecentRecords.setStrokeWidth(2);
        }
        
        // Pending - Green (like admin dashboard)
        if (cardPendingUpdates != null) {
            int greenColor = ContextCompat.getColor(this, android.R.color.holo_green_dark);
            cardPendingUpdates.setCardBackgroundColor(greenColor);
            cardPendingUpdates.setStrokeColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            cardPendingUpdates.setStrokeWidth(2);
        }
        
        // Apply white text to stats cards for visibility
        if (tvTotalRecords != null) {
            tvTotalRecords.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
        if (tvRecentRecords != null) {
            tvRecentRecords.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
        if (tvPendingUpdates != null) {
            tvPendingUpdates.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply blue theme to ADD NEW HEALTH RECORD button
        if (btnAddNewRecord != null) {
            btnAddNewRecord.setBackgroundColor(blueColor);
            btnAddNewRecord.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply blue theme to swipe refresh
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setColorSchemeColors(
                blueColor,
                lightBlue,
                darkBlue
            );
        }
        
        Log.d(TAG, "Consistent blue theme applied successfully for Health Records");
    }
    
    private void loadHealthRecords() {
        swipeRefreshLayout.setRefreshing(true);
        
        // Load all health records for staff's assigned seniors
        Call<HealthRecordsResponse> call = apiService.getHealthRecords(
            AuthHelper.getAuthorizationHeader(this)
        );
        
        call.enqueue(new Callback<HealthRecordsResponse>() {
            @Override
            public void onResponse(Call<HealthRecordsResponse> call, Response<HealthRecordsResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    HealthRecordsResponse healthRecordsResponse = response.body();
                    
                    if (healthRecordsResponse.isSuccess()) {
                        healthRecords.clear();
                        healthRecords.addAll(healthRecordsResponse.getHealthRecords());
                        
                        Log.d(TAG, "✅ Received " + healthRecordsResponse.getHealthRecords().size() + " health records from API");
                        Log.d(TAG, "📋 Health records list size after adding: " + healthRecords.size());
                        
                        groupedAdapter.updateHealthRecords(healthRecords);
                        
                        Log.d(TAG, "🔄 Grouped adapter updated with " + healthRecords.size() + " records");
                        
                        updateStats();
                        
                        if (healthRecords.isEmpty()) {
                            showEmptyState("No health records found for your assigned seniors.");
                        } else {
                            showHealthRecordsList();
                        }
                    } else {
                        showError("Failed to load health records: " + healthRecordsResponse.getMessage());
                    }
                } else {
                    showError("Failed to load health records. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<HealthRecordsResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "Error loading health records", t);
                showError("Network error. Please check your connection.");
            }
        });
    }
    
    private void updateStats() {
        int totalRecords = healthRecords.size();
        int recentRecords = 0; // Count records from last 7 days
        int pendingUpdates = 0; // Count records that need updates
        
        Calendar calendar = Calendar.getInstance();
        long currentTime = calendar.getTimeInMillis();
        
        // Calculate 7 days ago for recent records
        calendar.add(Calendar.DAY_OF_YEAR, -7);
        long sevenDaysAgo = calendar.getTimeInMillis();
        
        for (HealthRecord record : healthRecords) {
            // Count recent records (created in last 7 days)
            if (record.getCreatedAt() != null) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                    Date createdDate = sdf.parse(record.getCreatedAt());
                    if (createdDate != null && createdDate.getTime() > sevenDaysAgo) {
                        recentRecords++;
                    }
                } catch (Exception e) {
                    // If parsing fails, don't count as recent
                }
            }
            
            // Check if record needs updates (pending logic)
            if (needsUpdate(record)) {
                pendingUpdates++;
            }
        }
        
        tvTotalRecords.setText(String.valueOf(totalRecords));
        tvRecentRecords.setText(String.valueOf(recentRecords));
        tvPendingUpdates.setText(String.valueOf(pendingUpdates));
        
        Log.d(TAG, "Stats updated - Total: " + totalRecords + ", Recent: " + recentRecords + ", Pending: " + pendingUpdates);
    }
    
    /**
     * Determine if a health record needs updates based on various criteria
     */
    private boolean needsUpdate(HealthRecord record) {
        if (record == null) return false;
        
        String type = record.getType() != null ? record.getType().toLowerCase() : "";
        String description = record.getDescription() != null ? record.getDescription() : "";
        String notes = record.getNotes() != null ? record.getNotes() : "";
        
        Calendar calendar = Calendar.getInstance();
        long currentTime = calendar.getTimeInMillis();
        
        try {
            // Parse record creation date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date createdDate = record.getCreatedAt() != null ? sdf.parse(record.getCreatedAt()) : null;
            
            if (createdDate != null) {
                long recordAge = currentTime - createdDate.getTime();
                long daysOld = recordAge / (1000 * 60 * 60 * 24);
                
                switch (type) {
                    case "medication":
                        // Medication records need update if:
                        // - Older than 90 days (quarterly review)
                        // - Contains keywords suggesting temporary medication
                        if (daysOld > 90) return true;
                        if (description.toLowerCase().contains("temporary") || 
                            description.toLowerCase().contains("short-term") ||
                            notes.toLowerCase().contains("review in")) return true;
                        break;
                        
                    case "medical appointment":
                    case "appointment":
                        // Appointment records need update if:
                        // - Older than 30 days and no follow-up noted
                        // - Contains follow-up requirements
                        if (daysOld > 30 && !notes.toLowerCase().contains("follow-up completed")) return true;
                        if (description.toLowerCase().contains("follow-up required") ||
                            notes.toLowerCase().contains("schedule follow-up") ||
                            notes.toLowerCase().contains("return in")) return true;
                        break;
                        
                    case "health condition":
                    case "condition":
                        // Health condition records need update if:
                        // - Older than 180 days (semi-annual review)
                        // - Chronic conditions need regular monitoring
                        if (daysOld > 180) return true;
                        if (description.toLowerCase().contains("chronic") ||
                            description.toLowerCase().contains("ongoing") ||
                            notes.toLowerCase().contains("monitor")) return true;
                        break;
                        
                    case "medical test":
                    case "test":
                        // Test records need update if:
                        // - Older than 365 days (annual tests)
                        // - Contains keywords suggesting repeat testing
                        if (daysOld > 365) return true;
                        if (description.toLowerCase().contains("annual") ||
                            description.toLowerCase().contains("yearly") ||
                            notes.toLowerCase().contains("repeat in")) return true;
                        break;
                        
                    case "vaccination":
                        // Vaccination records need update if:
                        // - Older than 365 days (annual vaccines like flu)
                        // - Contains booster requirements
                        if (daysOld > 365) return true;
                        if (description.toLowerCase().contains("booster") ||
                            description.toLowerCase().contains("annual") ||
                            notes.toLowerCase().contains("due")) return true;
                        break;
                        
                    case "allergy":
                        // Allergy records need update if:
                        // - Older than 2 years (allergies can change)
                        // - Contains severity that needs monitoring
                        if (daysOld > 730) return true; // 2 years
                        if (description.toLowerCase().contains("severe") ||
                            notes.toLowerCase().contains("monitor") ||
                            notes.toLowerCase().contains("retest")) return true;
                        break;
                        
                    case "exercise/therapy":
                    case "exercise":
                        // Exercise/therapy records need update if:
                        // - Older than 60 days (therapy plans change frequently)
                        // - Contains progress review requirements
                        if (daysOld > 60) return true;
                        if (description.toLowerCase().contains("review progress") ||
                            notes.toLowerCase().contains("reassess") ||
                            notes.toLowerCase().contains("adjust")) return true;
                        break;
                        
                    default:
                        // Generic records need update if older than 1 year
                        if (daysOld > 365) return true;
                        break;
                }
                
                // General criteria for all records
                // Check if record is incomplete or has pending notes
                if (description.isEmpty() || description.toLowerCase().contains("pending") ||
                    notes.toLowerCase().contains("incomplete") ||
                    notes.toLowerCase().contains("to be updated") ||
                    notes.toLowerCase().contains("follow up needed")) {
                    return true;
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking if record needs update: " + e.getMessage());
        }
        
        return false;
    }
    
    private void setupClickListeners() {
        // Back button
        ivBack.setOnClickListener(v -> {
            Log.d(TAG, "🔙 Back button clicked");
            finish(); // Close this activity and return to previous screen
        });
        
        btnAddNewRecord.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddHealthRecordActivity.class);
            startActivity(intent);
        });
        
        cardTotalRecords.setOnClickListener(v -> {
            Toast.makeText(this, "Total Records: " + healthRecords.size(), Toast.LENGTH_SHORT).show();
        });
        
        cardRecentRecords.setOnClickListener(v -> {
            Toast.makeText(this, "Recent Records: Last 7 days", Toast.LENGTH_SHORT).show();
        });
        
        cardPendingUpdates.setOnClickListener(v -> {
            Toast.makeText(this, "Pending Updates: Records needing attention", Toast.LENGTH_SHORT).show();
        });
    }
    
    // Interface implementations
    @Override
    public void onHealthRecordClick(HealthRecord healthRecord) {
        // Handle health record click - could open edit activity
        Intent intent = new Intent(this, AddEditHealthRecordActivity.class);
        intent.putExtra("health_record", healthRecord);
        intent.putExtra("is_edit_mode", true);
        startActivity(intent);
    }
    
    @Override
    public void onHealthRecordDelete(HealthRecord healthRecord) {
        deleteHealthRecord(healthRecord);
    }
    
    
    private void showEmptyState(String message) {
        layoutEmptyState.setVisibility(View.VISIBLE);
        rvHealthRecords.setVisibility(View.GONE);
        tvEmptyMessage.setText(message);
    }
    
    private void showHealthRecordsList() {
        layoutEmptyState.setVisibility(View.GONE);
        rvHealthRecords.setVisibility(View.VISIBLE);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    private void showLoading(boolean isLoading) {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(isLoading);
        }
    }
    
    private void openHealthRecordDetails(HealthRecord healthRecord) {
        // Staff should edit health records when clicking on them
        editHealthRecord(healthRecord);
    }
    
    private void editHealthRecord(HealthRecord healthRecord) {
        Intent intent = new Intent(this, AddEditHealthRecordActivity.class);
        intent.putExtra("health_record_id", healthRecord.getId());
        intent.putExtra("senior_id", healthRecord.getSeniorId());
        intent.putExtra("action_mode", "edit");
        intent.putExtra("staff_mode", true);
        startActivity(intent);
    }
    
    private void deleteHealthRecord(HealthRecord healthRecord) {
        // Show confirmation dialog
        new AlertDialog.Builder(this)
            .setTitle("Delete Health Record")
            .setMessage("Are you sure you want to delete this health record?\n\n" + 
                       healthRecord.getTitle() + "\n\nThis action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> {
                dialog.dismiss(); // Ensure dialog is dismissed
                performDeleteHealthRecord(healthRecord);
            })
            .setNegativeButton("Cancel", null)
            .setCancelable(false) // Prevent accidental dismissal
            .show();
    }
    
    private void performDeleteHealthRecord(HealthRecord healthRecord) {
        showLoading(true);
        
        Call<HealthRecordsResponse> call = apiService.deleteHealthRecord(
            AuthHelper.getAuthorizationHeader(this),
            healthRecord.getId()
        );
        
        call.enqueue(new Callback<HealthRecordsResponse>() {
            @Override
            public void onResponse(Call<HealthRecordsResponse> call, Response<HealthRecordsResponse> response) {
                showLoading(false);
                Log.d(TAG, "🗑️ DELETE Response received - Success: " + response.isSuccessful() + ", Code: " + response.code());
                
                if (response.isSuccessful() && response.body() != null) {
                    HealthRecordsResponse healthResponse = response.body();
                    Log.d(TAG, "📋 DELETE Response body - Success: " + healthResponse.isSuccess() + ", Message: " + healthResponse.getMessage());
                    
                    if (healthResponse.isSuccess()) {
                        Toast.makeText(HealthRecordsManagementActivity.this, 
                                     "Health record deleted successfully", Toast.LENGTH_SHORT).show();
                        loadHealthRecords(); // Refresh the list
                    } else {
                        showError("Failed to delete health record: " + healthResponse.getMessage());
                    }
                } else {
                    Log.e(TAG, "❌ DELETE Response error - Code: " + response.code() + ", Message: " + response.message());
                    showError("Failed to delete health record. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<HealthRecordsResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "❌ DELETE Network error: " + t.getMessage(), t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private boolean isUserStaff() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "staff".equals(userRole);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning from other activities
        loadHealthRecords();
    }
}
