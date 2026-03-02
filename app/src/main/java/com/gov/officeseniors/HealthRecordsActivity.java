package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.gov.officeseniors.adapters.HealthRecordsAdapter;
import com.gov.officeseniors.models.HealthRecord;
import com.gov.officeseniors.models.HealthRecordsResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.AccessControlHelper;
import com.gov.officeseniors.utils.SeniorStatus;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthRecordsActivity extends AppCompatActivity implements HealthRecordsAdapter.OnHealthRecordClickListener {
    
    private static final String TAG = "HealthRecordsActivity";
    private static final int ADD_HEALTH_RECORD_REQUEST = 1001;
    private static final int EDIT_HEALTH_RECORD_REQUEST = 1002;
    
    // UI Components
    private MaterialToolbar toolbar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private FloatingActionButton fabAdd;
    
    // Data
    private ApiService apiService;
    private HealthRecordsAdapter adapter;
    private List<HealthRecord> healthRecords = new ArrayList<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_records);
        
        // Check authentication
        if (!AuthHelper.isLoggedIn(this)) {
            redirectToLogin();
            return;
        }
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        setupToolbar();
        setupRecyclerView();
        setupSwipeRefresh();
        setupClickListeners();
        
        loadHealthRecords();
    }
    
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        recyclerView = findViewById(R.id.rv_health_records);
        progressBar = findViewById(R.id.progress_bar);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        fabAdd = findViewById(R.id.fab_add);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
    
    private void setupRecyclerView() {
        // Use enhanced health records adapter for seniors
        adapter = new HealthRecordsAdapter(this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        
        Log.d(TAG, "✨ Using beautiful senior health records UI");
    }
    
    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadHealthRecords);
        swipeRefreshLayout.setColorSchemeResources(R.color.primary);
    }
    
    private void setupClickListeners() {
        // Hide FAB completely - seniors cannot add health records
        fabAdd.setVisibility(View.GONE);
    }
    
    private void showStaffOnlyDialog() {
        SeniorStatus currentStatus = AccessControlHelper.getCurrentStatus(this);
        String message;
        
        switch (currentStatus) {
            case PENDING_APPROVAL:
                message = "Your registration is being reviewed by our admin team.\n\n" +
                         "Health records will be available after:\n" +
                         "• Admin approval\n" +
                         "• Staff assignment\n" +
                         "• Intake meeting\n\n" +
                         "Please wait for approval notification.";
                break;
                
            case APPROVED_NO_ASSIGNMENT:
                message = "You've been approved! Waiting for staff assignment.\n\n" +
                         "Health records will be added by your assigned Senior Care Coordinator during your intake meeting.\n\n" +
                         "Please wait for staff assignment notification.";
                break;
                
            case ACTIVE_WITH_STAFF:
            default:
                message = "Health records are managed by your assigned Senior Care Coordinator during intake meetings and regular check-ins.\n\n" +
                         "To add or update health information:\n" +
                         "• Schedule an appointment\n" +
                         "• Visit our office\n\n" +
                         "Your Senior Care Coordinator will update your records during meetings.";
                break;
        }
        
        new android.app.AlertDialog.Builder(this)
            .setTitle("Staff-Managed Records")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }
    
    private void loadHealthRecords() {
        Log.d(TAG, "Loading health records");
        showLoading(true);
        
        Call<HealthRecordsResponse> call = apiService.getHealthRecords(
            AuthHelper.getAuthorizationHeader(this)
        );
        call.enqueue(new Callback<HealthRecordsResponse>() {
            @Override
            public void onResponse(Call<HealthRecordsResponse> call, Response<HealthRecordsResponse> response) {
                showLoading(false);
                swipeRefreshLayout.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    HealthRecordsResponse healthResponse = response.body();
                    if (healthResponse.isSuccess() && healthResponse.getData() != null) {
                        healthRecords.clear();
                        healthRecords.addAll(healthResponse.getData());
                        adapter.updateHealthRecords(healthRecords);
                        updateEmptyState();
                        
                        Log.d(TAG, "Loaded " + healthRecords.size() + " health records");
                    } else {
                        Log.e(TAG, "API returned error: " + healthResponse.getMessage());
                        showError("Failed to load health records: " + healthResponse.getMessage());
                    }
                } else {
                    Log.e(TAG, "Failed to load health records: " + response.code());
                    showError("Failed to load health records. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<HealthRecordsResponse> call, Throwable t) {
                showLoading(false);
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "Error loading health records", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void updateEmptyState() {
        boolean isEmpty = healthRecords == null || healthRecords.isEmpty();
        
        if (isEmpty) {
            // Show status-based message instead of generic empty state
            SeniorStatus currentStatus = AccessControlHelper.getCurrentStatus(this);
            String statusMessage;
            
            switch (currentStatus) {
                case PENDING_APPROVAL:
                    statusMessage = "⏳ Waiting for Admin Approval\n\n" +
                                   "Your registration is being reviewed.\n" +
                                   "Health records will be available after approval and staff assignment.";
                    break;
                    
                case APPROVED_NO_ASSIGNMENT:
                    statusMessage = "👥 Waiting for Staff Assignment\n\n" +
                                   "You've been approved! Waiting for Senior Care Coordinator assignment.\n" +
                                   "Your health records will be added during your intake meeting.";
                    break;
                    
                case ACTIVE_WITH_STAFF:
                    statusMessage = "🏥 Welcome to Your Health Records!\n\n" +
                                   "Your health records will appear here once your Senior Care Coordinator adds them during your intake meeting.\n\n" +
                                   "📞 Ready to get started? Contact your coordinator to schedule your first appointment!";
                    break;
                    
                default:
                    statusMessage = "No health records found.\nYour Senior Care Coordinator will add records during meetings.";
                    break;
            }
            
            tvEmptyState.setText(statusMessage);
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
    
    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
            // updateEmptyState() will handle showing recyclerView or tvEmptyState
        }
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        finish();
    }
    
    @Override
    public void onHealthRecordClick(HealthRecord healthRecord) {
        // Show read-only view for seniors
        Log.d(TAG, "=== HEALTH RECORD CLICKED ===");
        Log.d(TAG, "Record: " + healthRecord.getTitle());
        Log.d(TAG, "Calling showHealthRecordDetails...");
        showHealthRecordDetails(healthRecord);
    }
    
    private void showHealthRecordDetails(HealthRecord record) {
        // Create a more visually appealing dialog with better formatting
        StringBuilder details = new StringBuilder();
        
        // Header with type icon and title
        String typeIcon = getTypeIcon(record.getTypeName());
        details.append(typeIcon).append(" ").append(record.getTypeName().toUpperCase()).append("\n");
        details.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        
        // Title with emphasis
        details.append("📋 TITLE\n");
        details.append("   ").append(record.getTitle()).append("\n\n");
        
        // Description if available
        if (record.getDescription() != null && !record.getDescription().isEmpty()) {
            details.append("💊 DESCRIPTION\n");
            details.append("   ").append(record.getDescription()).append("\n\n");
        }
        
        // Date/Time if available
        if (record.getDateTime() != null && !record.getDateTime().isEmpty()) {
            details.append("📅 SCHEDULED\n");
            details.append("   ").append(formatDateTimeForDisplay(record.getDateTime())).append("\n\n");
        }
        
        // Reminder time if available
        if (record.getReminderTime() != null && !record.getReminderTime().isEmpty()) {
            details.append("⏰ REMINDER\n");
            details.append("   ").append(record.getReminderTime()).append("\n\n");
        }
        
        // Notes if available
        if (record.getNotes() != null && !record.getNotes().isEmpty()) {
            details.append("📄 NOTES\n");
            details.append("   ").append(record.getNotes()).append("\n\n");
        }
        
        // Status indicator
        details.append("🟢 STATUS: ").append(record.isActive() ? "ACTIVE" : "INACTIVE");
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("🏥 Health Record Details")
            .setMessage(details.toString())
            .setPositiveButton("✅ Close", null)
            .setNeutralButton("📝 Request Update", (dialog, which) -> {
                showRequestUpdateDialog(record);
            })
            .setNegativeButton("🗑️ Request Removal", (dialog, which) -> {
                showRequestRemovalDialog(record);
            })
            .show();
    }
    
    private void showRequestRemovalDialog(HealthRecord record) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Request Record Removal")
            .setMessage("Would you like to request the removal of this health record?\n\n" +
                       "Record: " + record.getTitle() + "\n\n" +
                       "Your Senior Care Coordinator will review your request and handle the removal if appropriate.\n\n" +
                       "Contact your Senior Care Coordinator or call the office at (555) 123-4567")
            .setPositiveButton("I Understand", null)
            .setNegativeButton("Call Office", (dialog, which) -> {
                // Intent to call office
                android.content.Intent callIntent = new android.content.Intent(android.content.Intent.ACTION_DIAL);
                callIntent.setData(android.net.Uri.parse("tel:5551234567"));
                if (callIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(callIntent);
                }
            })
            .show();
    }
    
    private void showRequestUpdateDialog(HealthRecord record) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("📝 Request Record Update")
            .setMessage("To update this health record, please contact your assigned Senior Care Coordinator.\n\n" +
                       "Record: " + record.getTitle() + "\n\n" +
                       "Your Senior Care Coordinator will help you update:\n" +
                       "• Medication changes\n" +
                       "• New appointments\n" +
                       "• Dosage adjustments\n" +
                       "• Medical notes\n\n" +
                       "📞 Call the office at (555) 123-4567")
            .setPositiveButton("✅ I Understand", null)
            .setNegativeButton("📞 Call Office", (dialog, which) -> {
                // Intent to call office
                android.content.Intent callIntent = new android.content.Intent(android.content.Intent.ACTION_DIAL);
                callIntent.setData(android.net.Uri.parse("tel:5551234567"));
                if (callIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(callIntent);
                }
            })
            .show();
    }
    
    private String getTypeIcon(String typeName) {
        if (typeName == null) return "📋";
        
        switch (typeName.toLowerCase()) {
            case "medication":
                return "💊";
            case "appointment":
                return "📅";
            case "checkup":
                return "🩺";
            case "prescription":
                return "📝";
            case "test":
                return "🧪";
            case "surgery":
                return "🏥";
            default:
                return "📋";
        }
    }
    
    private String formatDateTimeForDisplay(String isoDateTime) {
        try {
            java.text.SimpleDateFormat isoFormat = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault());
            java.text.SimpleDateFormat displayFormat = new java.text.SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", java.util.Locale.getDefault());
            
            return displayFormat.format(isoFormat.parse(isoDateTime));
        } catch (Exception e) {
            return isoDateTime;
        }
    }
    
    @Override
    public void onViewDetails(HealthRecord healthRecord) {
        // Show enhanced details dialog for seniors
        showHealthRecordDetails(healthRecord);
    }
    
    @Override
    public void onRequestUpdate(HealthRecord healthRecord) {
        // Show dialog to request update from staff
        showRequestUpdateDialog(healthRecord);
    }
    
    
    private void deleteHealthRecord(HealthRecord healthRecord) {
        Log.d(TAG, "Deleting health record: " + healthRecord.getId());
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Call<HealthRecordsResponse> call = apiService.deleteHealthRecord("Bearer " + token, healthRecord.getId());
        call.enqueue(new Callback<HealthRecordsResponse>() {
            @Override
            public void onResponse(Call<HealthRecordsResponse> call, Response<HealthRecordsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    HealthRecordsResponse deleteResponse = response.body();
                    if (deleteResponse.isSuccess()) {
                        Toast.makeText(HealthRecordsActivity.this, 
                            "Health record deleted successfully", Toast.LENGTH_SHORT).show();
                        
                        // Remove from local list and update UI
                        healthRecords.remove(healthRecord);
                        adapter.updateHealthRecords(healthRecords);
                        updateEmptyState();
                        
                        Log.d(TAG, "Health record deleted successfully");
                    } else {
                        showError("Failed to delete health record: " + deleteResponse.getMessage());
                    }
                } else {
                    showError("Failed to delete health record. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<HealthRecordsResponse> call, Throwable t) {
                Log.e(TAG, "Error deleting health record", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == RESULT_OK) {
            if (requestCode == ADD_HEALTH_RECORD_REQUEST || requestCode == EDIT_HEALTH_RECORD_REQUEST) {
                // Refresh the list
                loadHealthRecords();
            }
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this activity
        loadHealthRecords();
    }
}
