package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.gov.officeseniors.adapters.PendingTasksAdapter;
import com.gov.officeseniors.models.PendingTasksResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.RoleThemeHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PendingTasksActivity extends AppCompatActivity {
    
    private static final String TAG = "PendingTasksActivity";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private TextView tvTotalTasks;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView rvPendingTasks;
    private LinearLayout layoutEmptyState;
    private TextView tvEmptyMessage;
    
    // Data
    private ApiService apiService;
    private PendingTasksAdapter tasksAdapter;
    private List<PendingTasksResponse.PendingTask> pendingTasks;
    
    // Theme context
    private String roleTheme = null;
    private String roleDisplayName = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_tasks);
        
        initializeViews();
        applyRoleTheme(); // Always apply consistent green theme
        setupRecyclerView();
        setupClickListeners();
        loadPendingTasks();
    }
    
    private void initializeViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvTotalTasks = findViewById(R.id.tv_total_tasks);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        rvPendingTasks = findViewById(R.id.rv_pending_tasks);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        pendingTasks = new ArrayList<>();
        
        // Set title
        tvTitle.setText("Pending Tasks");
    }
    
    private void setupRecyclerView() {
        tasksAdapter = new PendingTasksAdapter(this, pendingTasks, new PendingTasksAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(PendingTasksResponse.PendingTask task) {
                handleTaskClick(task);
            }
            
            @Override
            public void onMarkCompleteClick(PendingTasksResponse.PendingTask task) {
                markTaskComplete(task);
            }
        });
        
        rvPendingTasks.setLayoutManager(new LinearLayoutManager(this));
        rvPendingTasks.setAdapter(tasksAdapter);
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadPendingTasks();
        });
    }
    
    /**
     * Apply consistent green theme to Pending Tasks (matches dashboard green card)
     */
    private void applyRoleTheme() {
        Log.d(TAG, "Applying consistent green theme for Pending Tasks");
        
        // Use consistent green color (matching dashboard pending tasks card)
        int greenColor = ContextCompat.getColor(this, android.R.color.holo_green_dark);
        int lightGreen = ContextCompat.getColor(this, android.R.color.holo_green_light);
        
        // Apply green theme to header layout
        View headerLayout = findViewById(R.id.header_layout);
        if (headerLayout != null) {
            headerLayout.setBackgroundColor(greenColor);
        }
        
        // Apply white text for visibility on green background
        if (tvTitle != null) {
            tvTitle.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply white text to total tasks count
        if (tvTotalTasks != null) {
            tvTotalTasks.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            tvTotalTasks.setAlpha(0.9f); // Slightly transparent for hierarchy
        }
        
        // Apply white tint to back button for visibility
        if (ivBack != null) {
            ivBack.setColorFilter(ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply green theme to swipe refresh colors
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setColorSchemeColors(
                greenColor,
                lightGreen,
                ContextCompat.getColor(this, android.R.color.holo_green_light)
            );
        }
        
        Log.d(TAG, "Consistent green theme applied successfully for Pending Tasks");
    }
    
    private void loadPendingTasks() {
        Log.d(TAG, "Loading pending tasks");
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        swipeRefreshLayout.setRefreshing(true);
        
        Call<PendingTasksResponse> call = apiService.getPendingTasks("Bearer " + token);
        call.enqueue(new Callback<PendingTasksResponse>() {
            @Override
            public void onResponse(Call<PendingTasksResponse> call, Response<PendingTasksResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    PendingTasksResponse tasksResponse = response.body();
                    
                    if (tasksResponse.isSuccess()) {
                        pendingTasks.clear();
                        pendingTasks.addAll(tasksResponse.getTasks());
                        
                        updateUI();
                        
                        Log.d(TAG, "Loaded " + pendingTasks.size() + " pending tasks");
                    } else {
                        Log.e(TAG, "API returned error: " + tasksResponse.getMessage());
                        showError("Failed to load pending tasks: " + tasksResponse.getMessage());
                    }
                } else {
                    Log.e(TAG, "API call failed: " + response.code());
                    showError("Failed to load pending tasks");
                }
            }
            
            @Override
            public void onFailure(Call<PendingTasksResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "API call failed: " + t.getMessage());
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void updateUI() {
        if (pendingTasks.isEmpty()) {
            rvPendingTasks.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            tvEmptyMessage.setText("🎉 Great job! No pending tasks at the moment.");
            tvTotalTasks.setText("0 Tasks");
        } else {
            rvPendingTasks.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
            tvTotalTasks.setText(pendingTasks.size() + " Tasks");
        }
        
        tasksAdapter.notifyDataSetChanged();
    }
    
    private void handleTaskClick(PendingTasksResponse.PendingTask task) {
        // Handle different task types
        switch (task.getType()) {
            case "incomplete_profile":
                // Navigate to senior profile to complete missing info
                navigateToSeniorProfile(task);
                break;
            case "overdue_health_record":
                // Navigate to health records
                navigateToHealthRecords(task);
                break;
            case "missing_emergency_contact":
                // Navigate to emergency contacts form
                navigateToEmergencyContacts(task);
                break;
            case "medication_review":
                // Navigate to health records for medication review
                navigateToHealthRecords(task);
                break;
            default:
                Toast.makeText(this, "Task: " + task.getDescription(), Toast.LENGTH_SHORT).show();
                break;
        }
    }
    
    private void navigateToSeniorProfile(PendingTasksResponse.PendingTask task) {
        // Navigate to senior details/profile where staff can update missing information
        Intent intent = new Intent(this, StaffSeniorDetailsActivity.class);
        intent.putExtra("senior_id", task.getSeniorId());
        intent.putExtra("senior_name", task.getSeniorName());
        intent.putExtra("task_type", task.getType());
        intent.putExtra("task_description", task.getDescription());
        startActivity(intent);
    }
    
    private void navigateToHealthRecords(PendingTasksResponse.PendingTask task) {
        // Navigate to health records for this senior
        Intent intent = new Intent(this, HealthRecordsActivity.class);
        intent.putExtra("senior_id", task.getSeniorId());
        intent.putExtra("senior_name", task.getSeniorName());
        intent.putExtra("task_type", task.getType());
        startActivity(intent);
    }
    
    private void navigateToEmergencyContacts(PendingTasksResponse.PendingTask task) {
        // Show dialog to add emergency contact or navigate to contacts form
        showEmergencyContactDialog(task);
    }
    
    private void showEmergencyContactDialog(PendingTasksResponse.PendingTask task) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Missing Emergency Contact");
        builder.setMessage("Senior " + task.getSeniorName() + " needs emergency contact information.\n\nWhat would you like to do?");
        
        builder.setPositiveButton("Add Contact Now", (dialog, which) -> {
            // Navigate to add emergency contact form
            Intent intent = new Intent(this, StaffSeniorDetailsActivity.class);
            intent.putExtra("senior_id", task.getSeniorId());
            intent.putExtra("senior_name", task.getSeniorName());
            intent.putExtra("focus_section", "emergency_contact");
            intent.putExtra("task_type", task.getType());
            startActivity(intent);
        });
        
        builder.setNegativeButton("Call Senior", (dialog, which) -> {
            // Show senior's contact info for staff to call them
            showSeniorContactInfo(task);
        });
        
        builder.setNeutralButton("Cancel", (dialog, which) -> dialog.dismiss());
        
        builder.show();
    }
    
    private void showSeniorContactInfo(PendingTasksResponse.PendingTask task) {
        // TODO: Fetch senior's contact info and show in dialog
        // For now, show placeholder
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Contact " + task.getSeniorName());
        builder.setMessage("Senior's Contact Information:\n\n" +
                "📞 Phone: (Loading...)\n" +
                "📍 Address: (Loading...)\n\n" +
                "Please contact the senior to collect their emergency contact information.");
        
        builder.setPositiveButton("Mark as Contacted", (dialog, which) -> {
            Toast.makeText(this, "Task marked for follow-up", Toast.LENGTH_SHORT).show();
        });
        
        builder.setNegativeButton("Close", (dialog, which) -> dialog.dismiss());
        
        builder.show();
    }
    
    private void markTaskComplete(PendingTasksResponse.PendingTask task) {
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // TODO: Implement mark task as complete API call
        Toast.makeText(this, "Marked task as complete", Toast.LENGTH_SHORT).show();
        
        // Remove from list temporarily
        pendingTasks.remove(task);
        updateUI();
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        
        // Show empty state with error message
        rvPendingTasks.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.VISIBLE);
        tvEmptyMessage.setText("❌ " + message);
        tvTotalTasks.setText("0 Tasks");
    }
}
