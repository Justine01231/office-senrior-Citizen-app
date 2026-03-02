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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.gov.officeseniors.adapters.AssignmentAdapter;
import com.gov.officeseniors.models.AssignmentListResponse;
import com.gov.officeseniors.models.SeniorsResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.DeleteResponse;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AssignmentOverviewActivity extends AppCompatActivity implements AssignmentAdapter.OnAssignmentClickListener {
    
    private static final String TAG = "AssignmentOverview";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private TextView tvTotalAssignments;
    private TextView tvActiveAssignments;
    private TextView tvUnassignedSeniors;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView rvAssignments;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAddAssignment;
    
    // Statistics Cards
    private MaterialCardView cardTotalAssignments;
    private MaterialCardView cardActiveAssignments;
    private MaterialCardView cardUnassignedSeniors;
    
    // Data
    private ApiService apiService;
    private AssignmentAdapter assignmentAdapter;
    private List<AssignmentListResponse.Assignment> assignments;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignment_overview);
        
        // Check if user is admin
        if (!AuthHelper.isLoggedIn(this) || !isUserAdmin()) {
            finish();
            return;
        }
        
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadAssignmentData();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvTotalAssignments = findViewById(R.id.tv_total_assignments);
        tvActiveAssignments = findViewById(R.id.tv_active_assignments);
        tvUnassignedSeniors = findViewById(R.id.tv_unassigned_seniors);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        rvAssignments = findViewById(R.id.rv_assignments);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        fabAddAssignment = findViewById(R.id.fab_add_assignment);
        
        // Statistics cards
        cardTotalAssignments = findViewById(R.id.card_total_assignments);
        cardActiveAssignments = findViewById(R.id.card_active_assignments);
        cardUnassignedSeniors = findViewById(R.id.card_unassigned_seniors);
        
        tvTitle.setText("Assignment Overview");
        apiService = RetrofitClient.getClient().create(ApiService.class);
        assignments = new ArrayList<>();
    }
    
    private void setupRecyclerView() {
        assignmentAdapter = new AssignmentAdapter(this, assignments, this);
        rvAssignments.setLayoutManager(new LinearLayoutManager(this));
        rvAssignments.setAdapter(assignmentAdapter);
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        swipeRefreshLayout.setOnRefreshListener(this::loadAssignmentData);
        
        fabAddAssignment.setOnClickListener(v -> {
            Intent intent = new Intent(this, AssignSeniorsActivity.class);
            startActivity(intent);
        });
        
        // Statistics card click listeners
        cardTotalAssignments.setOnClickListener(v -> {
            Toast.makeText(this, "Total Assignments: " + assignments.size(), Toast.LENGTH_SHORT).show();
        });
        
        cardActiveAssignments.setOnClickListener(v -> {
            long activeCount = assignments.stream().filter(a -> a.isActive()).count();
            Toast.makeText(this, "Active Assignments: " + activeCount, Toast.LENGTH_SHORT).show();
        });
        
        cardUnassignedSeniors.setOnClickListener(v -> {
            Intent intent = new Intent(this, AssignSeniorsActivity.class);
            startActivity(intent);
        });
    }
    
    private void loadAssignmentData() {
        Log.d(TAG, "Loading assignment data");
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        Call<AssignmentListResponse> call = apiService.getAllAssignments("Bearer " + token);
        call.enqueue(new Callback<AssignmentListResponse>() {
            @Override
            public void onResponse(Call<AssignmentListResponse> call, Response<AssignmentListResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    AssignmentListResponse assignmentResponse = response.body();
                    
                    if (assignmentResponse.isSuccess()) {
                        assignments.clear();
                        assignments.addAll(assignmentResponse.getAssignments());
                        
                        updateUI();
                        updateStatistics();
                        
                        Log.d(TAG, "Loaded " + assignments.size() + " assignments");
                    } else {
                        Toast.makeText(AssignmentOverviewActivity.this, 
                            "Failed to load assignments", Toast.LENGTH_SHORT).show();
                        showEmptyState();
                    }
                } else {
                    Toast.makeText(AssignmentOverviewActivity.this, 
                        "Error loading assignments", Toast.LENGTH_SHORT).show();
                    showEmptyState();
                }
            }
            
            @Override
            public void onFailure(Call<AssignmentListResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "Error loading assignments", t);
                Toast.makeText(AssignmentOverviewActivity.this, 
                    "Network error", Toast.LENGTH_SHORT).show();
                showEmptyState();
            }
        });
    }
    
    private void updateUI() {
        if (assignments.isEmpty()) {
            showEmptyState();
        } else {
            showAssignmentsList();
            assignmentAdapter.notifyDataSetChanged();
        }
    }
    
    private void updateStatistics() {
        int totalAssignments = assignments.size();
        long activeAssignments = assignments.stream().filter(a -> a.isActive()).count();
        
        tvTotalAssignments.setText(String.valueOf(totalAssignments));
        tvActiveAssignments.setText(String.valueOf(activeAssignments));
        
        // Calculate unassigned seniors count
        loadUnassignedSeniorsCount();
    }
    
    private void showEmptyState() {
        layoutEmptyState.setVisibility(View.VISIBLE);
        rvAssignments.setVisibility(View.GONE);
    }
    
    private void showAssignmentsList() {
        layoutEmptyState.setVisibility(View.GONE);
        rvAssignments.setVisibility(View.VISIBLE);
    }
    
    @Override
    public void onAssignmentClick(AssignmentListResponse.Assignment assignment) {
        // Navigate to assignment details or staff/senior details
        Toast.makeText(this, "Assignment: " + assignment.getStaffName() + " → " + assignment.getSeniorName(), 
            Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void onUnassignClick(AssignmentListResponse.Assignment assignment) {
        showUnassignConfirmationDialog(assignment);
    }
    
    private void showUnassignConfirmationDialog(AssignmentListResponse.Assignment assignment) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Remove Assignment")
                .setMessage("Are you sure you want to remove the assignment between " + 
                    assignment.getStaffName() + " and " + assignment.getSeniorName() + 
                    "? This action cannot be undone.")
                .setPositiveButton("Remove", (dialog, which) -> {
                    deleteAssignment(assignment);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void deleteAssignment(AssignmentListResponse.Assignment assignment) {
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Call<DeleteResponse> call = apiService.removeAssignment("Bearer " + token, assignment.getId());
        call.enqueue(new Callback<DeleteResponse>() {
            @Override
            public void onResponse(Call<DeleteResponse> call, Response<DeleteResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DeleteResponse deleteResponse = response.body();
                    
                    if (deleteResponse.isSuccess()) {
                        Toast.makeText(AssignmentOverviewActivity.this, 
                            "Assignment removed successfully", Toast.LENGTH_SHORT).show();
                        
                        // Remove from local list and update UI
                        assignments.remove(assignment);
                        assignmentAdapter.notifyDataSetChanged();
                        updateStatistics();
                        
                        // Show empty state if no assignments left
                        if (assignments.isEmpty()) {
                            showEmptyState();
                        }
                    } else {
                        Toast.makeText(AssignmentOverviewActivity.this, 
                            deleteResponse.getMessage() != null ? deleteResponse.getMessage() : "Failed to remove assignment", 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AssignmentOverviewActivity.this, 
                        "Error removing assignment", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<DeleteResponse> call, Throwable t) {
                Toast.makeText(AssignmentOverviewActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void loadUnassignedSeniorsCount() {
        // Get all seniors and subtract assigned ones
        Call<SeniorsResponse> call = apiService.getAllSeniors();
        call.enqueue(new Callback<SeniorsResponse>() {
            @Override
            public void onResponse(Call<SeniorsResponse> call, Response<SeniorsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SeniorsResponse seniorResponse = response.body();
                    if (seniorResponse.isSuccess()) {
                        int totalSeniors = seniorResponse.getSeniors().size();
                        
                        // Count unique assigned seniors
                        Set<Integer> assignedSeniorIds = new HashSet<>();
                        for (AssignmentListResponse.Assignment assignment : assignments) {
                            if (assignment.isActive()) {
                                assignedSeniorIds.add(assignment.getSeniorId());
                            }
                        }
                        
                        int unassignedCount = totalSeniors - assignedSeniorIds.size();
                        tvUnassignedSeniors.setText(String.valueOf(Math.max(0, unassignedCount)));
                    }
                }
            }
            
            @Override
            public void onFailure(Call<SeniorsResponse> call, Throwable t) {
                // Fallback to 0 if API call fails
                tvUnassignedSeniors.setText("0");
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning from other activities
        loadAssignmentData();
    }
    
    private boolean isUserAdmin() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "admin".equals(userRole);
    }
}
