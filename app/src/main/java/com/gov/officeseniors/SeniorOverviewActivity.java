package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.models.Senior;
import com.gov.officeseniors.models.SeniorsResponse;
import com.gov.officeseniors.models.SeniorCountsResponse;
import com.gov.officeseniors.remote.AdminApprovalsResponse;
import com.gov.officeseniors.adapters.PendingSeniorsAdapter;
import com.gov.officeseniors.utils.AuthHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeniorOverviewActivity extends AppCompatActivity implements SeniorOverviewAdapter.OnSeniorClickListener, PendingSeniorsAdapter.OnPendingSeniorActionListener {
    private static final String TAG = "SeniorOverviewActivity";
    
    // UI Components
    private MaterialToolbar toolbar;
    private TextView tvTotalSeniors;
    private TextView tvSeniorsCount;
    private TextView tvActiveSeniors;
    private TextView tvInactiveSeniors;
    private TextView tvPendingSeniors;
    private TextInputEditText etSearch;
    private MaterialButton btnFilterAll;
    private MaterialButton btnFilterActive;
    private MaterialButton btnFilterPending;
    private MaterialButton btnFilterRejected;
    private RecyclerView rvSeniors;
    private ProgressBar progressBar;
    private LinearLayout layoutEmptyState;
    private ExtendedFloatingActionButton fabManageAssignments;
    
    // Data
    private ApiService apiService;
    private SeniorOverviewAdapter adapter;
    private PendingSeniorsAdapter pendingSeniorsAdapter;
    private String currentFilter = "all";
    private List<Senior> pendingSeniors = new ArrayList<>();
    private List<Senior> seniors = new ArrayList<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_senior_overview);
        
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
        setupSearchAndFilters();
        setupClickListeners();
        
        // Handle intent filter from dashboard
        handleIntentFilter();
        
        loadSeniors();
        loadSeniorCounts(); // Load realtime counts
        loadPendingSeniorsCount();
    }
    
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTotalSeniors = findViewById(R.id.tv_total_seniors);
        tvActiveSeniors = findViewById(R.id.tv_active_seniors);
        tvInactiveSeniors = findViewById(R.id.tv_inactive_seniors);
        tvPendingSeniors = findViewById(R.id.tv_pending_seniors);
        tvSeniorsCount = findViewById(R.id.tv_seniors_count);
        etSearch = findViewById(R.id.et_search);
        btnFilterAll = findViewById(R.id.btn_filter_all);
        btnFilterActive = findViewById(R.id.btn_filter_active);
        btnFilterPending = findViewById(R.id.btn_filter_pending);
        btnFilterRejected = findViewById(R.id.btn_filter_rejected);
        rvSeniors = findViewById(R.id.rv_seniors);
        progressBar = findViewById(R.id.progress_bar);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        fabManageAssignments = findViewById(R.id.fab_manage_assignments);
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
        adapter = new SeniorOverviewAdapter(this);
        rvSeniors.setLayoutManager(new LinearLayoutManager(this));
        rvSeniors.setAdapter(adapter);
    }
    
    private void setupSearchAndFilters() {
        // Search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
                updateEmptyState();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        // Filter buttons
        btnFilterAll.setOnClickListener(v -> applyFilter("all"));
        btnFilterActive.setOnClickListener(v -> applyFilter("active"));
        btnFilterPending.setOnClickListener(v -> applyFilter("pending"));
        btnFilterRejected.setOnClickListener(v -> applyFilter("rejected"));
        
        // Set initial filter
        applyFilter("all");
    }
    
    private void setupClickListeners() {
        fabManageAssignments.setOnClickListener(v -> {
            // Show assignment management dialog or navigate to assignment activity
            showAssignmentManagementDialog();
        });
    }
    
    private void showAssignmentManagementDialog() {
        // Navigate to Assignment Management Activity
        Intent intent = new Intent(this, AssignSeniorsActivity.class);
        startActivity(intent);
    }
    
    private void applyFilter(String filter) {
        currentFilter = filter;
        Log.d(TAG, "🔍 APPLYING FILTER: " + filter);
        
        // Clear any cached data
        seniors.clear();
        pendingSeniors.clear();
        
        // Update button states
        resetFilterButtons();
        switch (filter) {
            case "all":
                btnFilterAll.setBackgroundColor(getColor(R.color.primary));
                btnFilterAll.setTextColor(getColor(android.R.color.white));
                break;
            case "active":
                btnFilterActive.setBackgroundColor(getColor(R.color.primary));
                btnFilterActive.setTextColor(getColor(android.R.color.white));
                break;
            case "pending":
                btnFilterPending.setBackgroundColor(getColor(R.color.primary));
                btnFilterPending.setTextColor(getColor(android.R.color.white));
                break;
            case "rejected":
                btnFilterRejected.setBackgroundColor(getColor(R.color.primary));
                btnFilterRejected.setTextColor(getColor(android.R.color.white));
                break;
        }
        
        // Apply filter by calling appropriate API
        loadSeniorsByFilter(filter);
        updateEmptyState();
    }
    
    private void resetFilterButtons() {
        int defaultColor = getColor(android.R.color.transparent);
        int defaultTextColor = getColor(R.color.primary);
        
        btnFilterAll.setBackgroundColor(defaultColor);
        btnFilterAll.setTextColor(defaultTextColor);
        btnFilterActive.setBackgroundColor(defaultColor);
        btnFilterActive.setTextColor(defaultTextColor);
        btnFilterPending.setBackgroundColor(defaultColor);
        btnFilterPending.setTextColor(defaultTextColor);
        btnFilterRejected.setBackgroundColor(defaultColor);
        btnFilterRejected.setTextColor(defaultTextColor);
    }
    
    private void loadSeniorsByFilter(String filter) {
        showLoading(true);
        
        if ("pending".equals(filter) || "rejected".equals(filter)) {
            // Use admin approval API for pending/rejected seniors
            Call<com.gov.officeseniors.models.AdminApprovalsResponse> call = apiService.getSeniorsByStatus(filter);
            call.enqueue(new Callback<com.gov.officeseniors.models.AdminApprovalsResponse>() {
                @Override
                public void onResponse(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Response<com.gov.officeseniors.models.AdminApprovalsResponse> response) {
                    showLoading(false);
                    if (response.isSuccessful() && response.body() != null) {
                        com.gov.officeseniors.models.AdminApprovalsResponse approvalsResponse = response.body();
                        if (approvalsResponse.isSuccess() && approvalsResponse.getData() != null) {
                            List<Senior> seniors = approvalsResponse.getData();
                            if (seniors != null) {
                                Log.d(TAG, "Received " + seniors.size() + " seniors for filter: " + filter);
                                
                                // Store the seniors data directly (no conversion needed)
                                pendingSeniors.clear();
                                pendingSeniors.addAll(seniors);
                                
                                Log.d(TAG, "Added " + seniors.size() + " seniors to pendingSeniors list");
                                for (Senior senior : seniors) {
                                    Log.d(TAG, "Senior: " + senior.getFirstName() + " " + senior.getLastName() + " (Status: " + senior.getApprovalStatus() + ")");
                                }
                                
                                // Switch to pending seniors adapter for pending/rejected
                                if ("pending".equals(filter)) {
                                    Log.d(TAG, "🔄 Switching to PENDING seniors adapter");
                                    setupPendingSeniorsAdapter();
                                } else {
                                    Log.d(TAG, "🔄 Switching to REJECTED seniors adapter");
                                    setupRejectedSeniorsAdapter();
                                }
                                
                                tvSeniorsCount.setText(seniors.size() + " seniors");
                                Log.d(TAG, "Updated UI with " + seniors.size() + " seniors");
                            }
                        } else {
                            Toast.makeText(SeniorOverviewActivity.this, 
                                approvalsResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(SeniorOverviewActivity.this, 
                            "Failed to load seniors", Toast.LENGTH_SHORT).show();
                    }
                    updateEmptyState();
                }
                
                @Override
                public void onFailure(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Throwable t) {
                    showLoading(false);
                    Toast.makeText(SeniorOverviewActivity.this, 
                        "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    updateEmptyState();
                }
            });
        } else {
            // Use regular seniors API for all/active
            loadRegularSeniors(filter);
        }
    }
    
    private void setupPendingSeniorsAdapter() {
        Log.d(TAG, "🔧 SETTING UP PENDING SENIORS ADAPTER");
        Log.d(TAG, "📊 pendingSeniors list size: " + pendingSeniors.size());
        
        // Convert Senior objects to PendingSenior objects for the adapter
        List<AdminApprovalsResponse.PendingSenior> pendingSeniorsList = convertToPendingSeniors(pendingSeniors);
        Log.d(TAG, "📊 Converted pendingSeniorsList size: " + pendingSeniorsList.size());
        
        pendingSeniorsAdapter = new PendingSeniorsAdapter(pendingSeniorsList, this);
        rvSeniors.setAdapter(pendingSeniorsAdapter);
        
        Log.d(TAG, "✅ PendingSeniorsAdapter set with " + pendingSeniorsList.size() + " items");
        Log.d(TAG, "🎯 Current adapter: " + rvSeniors.getAdapter().getClass().getSimpleName());
        for (AdminApprovalsResponse.PendingSenior senior : pendingSeniorsList) {
            Log.d(TAG, "📋 Pending Senior: " + senior.getFullName() + " (ID: " + senior.getId() + ", Status: " + senior.getApprovalStatus() + ")");
        }
    }
    
    private void setupRejectedSeniorsAdapter() {
        // Convert Senior objects to PendingSenior objects for the adapter
        List<AdminApprovalsResponse.PendingSenior> rejectedSeniorsList = convertToPendingSeniors(pendingSeniors);
        pendingSeniorsAdapter = new PendingSeniorsAdapter(rejectedSeniorsList, this);
        rvSeniors.setAdapter(pendingSeniorsAdapter);
    }
    
    private void loadRegularSeniors(String filter) {
        showLoading(true);
        
        if ("active".equals(filter)) {
            // Load only approved and active seniors
            Call<com.gov.officeseniors.models.AdminApprovalsResponse> call = apiService.getSeniorsByStatus("active");
            call.enqueue(new Callback<com.gov.officeseniors.models.AdminApprovalsResponse>() {
                @Override
                public void onResponse(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Response<com.gov.officeseniors.models.AdminApprovalsResponse> response) {
                    showLoading(false);
                    if (response.isSuccessful() && response.body() != null) {
                        com.gov.officeseniors.models.AdminApprovalsResponse approvalsResponse = response.body();
                        if (approvalsResponse.isSuccess() && approvalsResponse.getData() != null) {
                            List<Senior> approvedSeniors = approvalsResponse.getData();
                            if (approvedSeniors != null) {
                                // Convert to regular Senior objects and setup regular adapter
                                setupRegularAdapterFromApprovedSeniors(approvedSeniors);
                                tvSeniorsCount.setText(approvedSeniors.size() + " seniors");
                            }
                        } else {
                            Toast.makeText(SeniorOverviewActivity.this, 
                                approvalsResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(SeniorOverviewActivity.this, 
                            "Failed to load seniors", Toast.LENGTH_SHORT).show();
                    }
                    updateEmptyState();
                }
                
                @Override
                public void onFailure(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Throwable t) {
                    showLoading(false);
                    Toast.makeText(SeniorOverviewActivity.this, 
                        "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    updateEmptyState();
                }
            });
        } else {
            // Load all approved seniors (for "all" filter) - both active and inactive
            Call<com.gov.officeseniors.models.AdminApprovalsResponse> call = apiService.getSeniorsByStatus("approved");
            call.enqueue(new Callback<com.gov.officeseniors.models.AdminApprovalsResponse>() {
                @Override
                public void onResponse(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Response<com.gov.officeseniors.models.AdminApprovalsResponse> response) {
                    showLoading(false);
                    if (response.isSuccessful() && response.body() != null) {
                        com.gov.officeseniors.models.AdminApprovalsResponse approvalsResponse = response.body();
                        if (approvalsResponse.isSuccess() && approvalsResponse.getData() != null) {
                            List<Senior> approvedSeniors = approvalsResponse.getData();
                            if (approvedSeniors != null) {
                                // Convert to regular Senior objects and setup regular adapter
                                setupRegularAdapterFromApprovedSeniors(approvedSeniors);
                                tvSeniorsCount.setText(approvedSeniors.size() + " seniors");
                            }
                        } else {
                            Toast.makeText(SeniorOverviewActivity.this, 
                                approvalsResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(SeniorOverviewActivity.this, 
                            "Failed to load seniors", Toast.LENGTH_SHORT).show();
                    }
                    updateEmptyState();
                }
                
                @Override
                public void onFailure(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Throwable t) {
                    showLoading(false);
                    Toast.makeText(SeniorOverviewActivity.this, 
                        "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    updateEmptyState();
                }
            });
        }
    }
    
    private void setupRegularAdapterFromApprovedSeniors(List<Senior> approvedSeniors) {
        // Use the seniors directly since they're already Senior objects
        seniors.clear();
        if (approvedSeniors != null) {
            seniors.addAll(approvedSeniors);
        }
        
        // Setup regular adapter
        adapter = new SeniorOverviewAdapter(this);
        adapter.updateSeniors(seniors);
        rvSeniors.setAdapter(adapter);
        
        // Update statistics
        updateStatistics(seniors);
    }
    
    private List<AdminApprovalsResponse.PendingSenior> convertToPendingSeniors(List<Senior> seniors) {
        List<AdminApprovalsResponse.PendingSenior> pendingSeniors = new ArrayList<>();
        Log.d(TAG, "🔄 Converting " + seniors.size() + " seniors to PendingSenior objects");
        
        for (Senior senior : seniors) {
            AdminApprovalsResponse.PendingSenior pendingSenior = new AdminApprovalsResponse.PendingSenior();
            pendingSenior.setId(senior.getId());
            pendingSenior.setUserId(senior.getUserId());
            pendingSenior.setFirstName(senior.getFirstName());
            pendingSenior.setLastName(senior.getLastName());
            pendingSenior.setFullName(senior.getFirstName() + " " + senior.getLastName());
            pendingSenior.setEmail(senior.getEmail());
            pendingSenior.setUsername(senior.getUsername());
            pendingSenior.setPhone(senior.getPhone());
            pendingSenior.setAddress(senior.getAddress());
            pendingSenior.setDateOfBirth(senior.getDateOfBirth());
            pendingSenior.setApprovalStatus(senior.getApprovalStatus()); // Use getApprovalStatus() method
            pendingSenior.setRegisteredAt(senior.getCreatedAt());
            pendingSenior.setActive(senior.isActive());
            
            Log.d(TAG, "✅ Converted: " + pendingSenior.getFullName() + " (Status: " + pendingSenior.getApprovalStatus() + ")");
            pendingSeniors.add(pendingSenior);
        }
        
        Log.d(TAG, "🎯 Conversion complete: " + pendingSeniors.size() + " PendingSenior objects created");
        return pendingSeniors;
    }
    
    private void loadSeniors() {
        showLoading(true);
        
        Call<SeniorsResponse> call = apiService.getAllSeniors();
        call.enqueue(new Callback<SeniorsResponse>() {
            @Override
            public void onResponse(Call<SeniorsResponse> call, Response<SeniorsResponse> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    SeniorsResponse seniorsResponse = response.body();
                    
                    if (seniorsResponse.isSuccess() && seniorsResponse.getSeniors() != null) {
                        List<Senior> seniors = seniorsResponse.getSeniors();
                        
                        // Update UI with data
                        updateStatistics(seniors);
                        // Update adapter with seniors data
                        adapter.updateSeniors(seniors);
                        updateEmptyState();
                        
                        Log.d(TAG, "Loaded " + seniors.size() + " seniors successfully");
                    } else {
                        Log.e(TAG, "API returned error: No data received");
                        showError("Failed to load seniors: No data received");
                    }
                } else {
                    Log.e(TAG, "Failed to load seniors: " + response.code());
                    showError("Failed to load seniors. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<SeniorsResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Error loading seniors", t);
                showError("Network error. Please check your connection.");
            }
        });
    }
    
    private void updateStatistics(List<Senior> seniors) {
        int totalSeniors = seniors.size();
        int activeSeniors = 0;
        int inactiveSeniors = 0;
        int pendingSeniors = this.pendingSeniors.size(); // Use the pending seniors from the API
        
        // Count active and inactive seniors
        for (Senior senior : seniors) {
            if (senior.isActive()) {
                activeSeniors++;
            } else {
                inactiveSeniors++;
            }
        }
        
        // Update all statistics
        tvTotalSeniors.setText(String.valueOf(totalSeniors));
        tvActiveSeniors.setText(String.valueOf(activeSeniors));
        tvInactiveSeniors.setText(String.valueOf(inactiveSeniors));
        tvPendingSeniors.setText(String.valueOf(pendingSeniors));
        tvSeniorsCount.setText(totalSeniors + " seniors");
    }
    
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        rvSeniors.setVisibility(show ? View.GONE : View.VISIBLE);
    }
    
    private void updateEmptyState() {
        boolean isEmpty;
        if (rvSeniors.getAdapter() instanceof PendingSeniorsAdapter) {
            isEmpty = pendingSeniorsAdapter.getItemCount() == 0;
        } else {
            isEmpty = adapter != null && adapter.getItemCount() == 0;
        }
        layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvSeniors.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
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
    
    private void loadPendingSeniorsCount() {
        // Load pending seniors count for statistics
        Call<com.gov.officeseniors.models.AdminApprovalsResponse> call = apiService.getSeniorsByStatus("pending");
        call.enqueue(new Callback<com.gov.officeseniors.models.AdminApprovalsResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Response<com.gov.officeseniors.models.AdminApprovalsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.AdminApprovalsResponse approvalsResponse = response.body();
                    if (approvalsResponse.isSuccess() && approvalsResponse.getData() != null) {
                        List<Senior> pendingList = approvalsResponse.getData();
                        if (pendingList != null) {
                            pendingSeniors.clear();
                            pendingSeniors.addAll(pendingList);
                            // Update the pending count in statistics
                            tvPendingSeniors.setText(String.valueOf(pendingList.size()));
                        }
                    }
                }
            }
            
            @Override
            public void onFailure(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Throwable t) {
                // Silently fail for statistics - not critical
                Log.e(TAG, "Failed to load pending seniors count", t);
            }
        });
    }
    
    @Override
    public void onSeniorClick(Senior senior) {
        // Navigate to Senior Details
        Intent intent = new Intent(this, SeniorDetailsActivity.class);
        intent.putExtra(SeniorDetailsActivity.EXTRA_SENIOR, senior);
        startActivity(intent);
    }
    
    // PendingSeniorsAdapter interface methods
    @Override
    public void onSeniorClick(AdminApprovalsResponse.PendingSenior senior) {
        // Show senior details in a dialog or navigate to details
        Toast.makeText(this, "Senior: " + senior.getFirstName() + " " + senior.getLastName() + 
            "\nEmail: " + senior.getEmail() + 
            "\nActive: " + (senior.isActive() ? "Yes" : "No"), 
            Toast.LENGTH_LONG).show();
    }
    
    @Override
    public void onAcceptSenior(AdminApprovalsResponse.PendingSenior senior) {
        showLoading(true);
        Call<com.gov.officeseniors.models.AdminApprovalsResponse> call = apiService.approveSenior(senior.getId());
        call.enqueue(new Callback<com.gov.officeseniors.models.AdminApprovalsResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Response<com.gov.officeseniors.models.AdminApprovalsResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.AdminApprovalsResponse result = response.body();
                    if (result.isSuccess()) {
                        Toast.makeText(SeniorOverviewActivity.this, 
                            "Senior " + senior.getFirstName() + " " + senior.getLastName() + " approved successfully!", 
                            Toast.LENGTH_SHORT).show();
                        // Refresh the current filter
                        loadSeniorsByFilter(currentFilter);
                    } else {
                        Toast.makeText(SeniorOverviewActivity.this, 
                            result.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SeniorOverviewActivity.this, 
                        "Failed to approve senior", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(SeniorOverviewActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public void onRejectSenior(AdminApprovalsResponse.PendingSenior senior) {
        showLoading(true);
        Call<com.gov.officeseniors.models.AdminApprovalsResponse> call = apiService.rejectSenior(senior.getId());
        call.enqueue(new Callback<com.gov.officeseniors.models.AdminApprovalsResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Response<com.gov.officeseniors.models.AdminApprovalsResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.AdminApprovalsResponse result = response.body();
                    if (result.isSuccess()) {
                        Toast.makeText(SeniorOverviewActivity.this, 
                            "Senior " + senior.getFirstName() + " " + senior.getLastName() + " rejected successfully!", 
                            Toast.LENGTH_SHORT).show();
                        // Refresh the current filter
                        loadSeniorsByFilter(currentFilter);
                    } else {
                        Toast.makeText(SeniorOverviewActivity.this, 
                            result.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SeniorOverviewActivity.this, 
                        "Failed to reject senior", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<com.gov.officeseniors.models.AdminApprovalsResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(SeniorOverviewActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Handle intent filter from AdminDashboard (e.g., "pending" filter)
     */
    private void handleIntentFilter() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("filter")) {
            String filterType = intent.getStringExtra("filter");
            Log.d(TAG, "Received filter from intent: " + filterType);
            
            if ("pending".equals(filterType)) {
                // Set current filter to pending
                currentFilter = "pending";
                
                // Update UI to show pending is selected
                updateFilterButtonStates();
                
                // Auto-click the pending filter button to show pending seniors
                btnFilterPending.performClick();
                
                Log.d(TAG, "Automatically switched to pending filter");
            }
        }
    }
    
    /**
     * Update the visual state of filter buttons based on current filter
     */
    private void updateFilterButtonStates() {
        // Reset all button states first
        btnFilterAll.setSelected(false);
        btnFilterActive.setSelected(false);
        btnFilterPending.setSelected(false);
        btnFilterRejected.setSelected(false);
        
        // Set the current filter button as selected
        switch (currentFilter) {
            case "all":
                btnFilterAll.setSelected(true);
                break;
            case "active":
                btnFilterActive.setSelected(true);
                break;
            case "pending":
                btnFilterPending.setSelected(true);
                break;
            case "rejected":
                btnFilterRejected.setSelected(true);
                break;
        }
    }
    
    /**
     * Load realtime counts for all seniors (programs and benefits)
     */
    private void loadSeniorCounts() {
        Log.d(TAG, "Loading senior realtime counts...");
        
        Call<SeniorCountsResponse> call = apiService.getSeniorCounts();
        call.enqueue(new Callback<SeniorCountsResponse>() {
            @Override
            public void onResponse(Call<SeniorCountsResponse> call, Response<SeniorCountsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SeniorCountsResponse countsResponse = response.body();
                    
                    if (countsResponse.isSuccess() && countsResponse.getData() != null) {
                        Log.d(TAG, "✅ Senior counts loaded: " + countsResponse.getData().size() + " seniors");
                        
                        // Update adapter with realtime counts
                        if (adapter != null) {
                            adapter.updateSeniorCounts(countsResponse.getData());
                        }
                    } else {
                        Log.w(TAG, "❌ Senior counts response unsuccessful or empty data");
                    }
                } else {
                    Log.e(TAG, "❌ Failed to load senior counts: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<SeniorCountsResponse> call, Throwable t) {
                Log.e(TAG, "❌ Network error loading senior counts: " + t.getMessage());
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this activity
        loadSeniorsByFilter(currentFilter);
    }
}
