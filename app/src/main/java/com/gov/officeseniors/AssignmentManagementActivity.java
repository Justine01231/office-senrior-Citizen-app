package com.gov.officeseniors;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gov.officeseniors.adapters.AssignmentAdapter;
import com.gov.officeseniors.utils.AuthHelper;
// import com.gov.officeseniors.models.Assignment; // Using AssignmentListResponse.Assignment instead
import com.gov.officeseniors.models.AssignmentListResponse;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.DeleteResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AssignmentManagementActivity extends AppCompatActivity implements AssignmentAdapter.OnAssignmentClickListener {

    private RecyclerView rvAssignments;
    private AssignmentAdapter assignmentAdapter;
    private List<AssignmentListResponse.Assignment> assignmentList;
    private ApiService apiService;

    // UI Components
    private ImageView ivBack, ivRefresh;
    private TextView tvTotalAssignments, tvActiveAssignments;
    private LinearLayout layoutLoading, layoutEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignment_management);

        // Check if user is admin
        if (!AuthHelper.isLoggedIn(this) || !isAdmin()) {
            Toast.makeText(this, "Access denied. Admin privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadAssignments();
    }

    private boolean isAdmin() {
        String userRole = AuthHelper.getUserRole(this);
        return "admin".equals(userRole);
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        ivRefresh = findViewById(R.id.iv_refresh);
        tvTotalAssignments = findViewById(R.id.tv_total_assignments);
        tvActiveAssignments = findViewById(R.id.tv_active_assignments);
        rvAssignments = findViewById(R.id.rv_assignments);
        layoutLoading = findViewById(R.id.layout_loading);
        layoutEmptyState = findViewById(R.id.layout_empty_state);

        apiService = RetrofitClient.getInstance(this).getApiService();
        assignmentList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        assignmentAdapter = new AssignmentAdapter(this, assignmentList, this);
        rvAssignments.setLayoutManager(new LinearLayoutManager(this));
        rvAssignments.setAdapter(assignmentAdapter);
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        ivRefresh.setOnClickListener(v -> loadAssignments());
    }

    private void loadAssignments() {
        showLoading(true);
        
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
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    AssignmentListResponse assignmentResponse = response.body();
                    
                    if (assignmentResponse.isSuccess()) {
                        List<AssignmentListResponse.Assignment> assignments = assignmentResponse.getAssignments();
                        
                        if (assignments != null && !assignments.isEmpty()) {
                            assignmentList.clear();
                            assignmentList.addAll(assignments);
                            assignmentAdapter.notifyDataSetChanged();
                            updateStatistics();
                            showEmptyState(false);
                        } else {
                            assignmentList.clear();
                            assignmentAdapter.notifyDataSetChanged();
                            updateStatistics();
                            showEmptyState(true);
                        }
                    } else {
                        Toast.makeText(AssignmentManagementActivity.this, 
                            assignmentResponse.getMessage() != null ? assignmentResponse.getMessage() : "Failed to load assignments", 
                            Toast.LENGTH_SHORT).show();
                        showEmptyState(true);
                    }
                } else {
                    String errorMessage = "Failed to load assignments";
                    if (response.code() == 401) {
                        errorMessage = "Authentication failed. Please login again.";
                    } else if (response.code() == 403) {
                        errorMessage = "Access denied. Admin privileges required.";
                    }
                    Toast.makeText(AssignmentManagementActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    showEmptyState(true);
                }
            }

            @Override
            public void onFailure(Call<AssignmentListResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(AssignmentManagementActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showEmptyState(true);
            }
        });
    }

    private void updateStatistics() {
        int totalAssignments = assignmentList.size();
        int activeAssignments = 0;
        
        for (AssignmentListResponse.Assignment assignment : assignmentList) {
            if (assignment.isActive()) {
                activeAssignments++;
            }
        }
        
        tvTotalAssignments.setText(String.valueOf(totalAssignments));
        tvActiveAssignments.setText(String.valueOf(activeAssignments));
    }

    private void showLoading(boolean show) {
        layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        rvAssignments.setVisibility(show ? View.GONE : View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);
    }
    
    private void showEmptyState(boolean show) {
        layoutEmptyState.setVisibility(show ? View.VISIBLE : View.GONE);
        rvAssignments.setVisibility(show ? View.GONE : View.VISIBLE);
        layoutLoading.setVisibility(View.GONE);
    }

    @Override
    public void onAssignmentClick(AssignmentListResponse.Assignment assignment) {
        // Show assignment details or navigate to details screen
        Toast.makeText(this, 
            "Assignment: " + assignment.getStaffName() + " → " + assignment.getSeniorName(), 
            Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onUnassignClick(AssignmentListResponse.Assignment assignment) {
        showUnassignConfirmationDialog(assignment);
    }

    private void showUnassignConfirmationDialog(AssignmentListResponse.Assignment assignment) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Assignment")
                .setMessage("Are you sure you want to remove the assignment between " + 
                    assignment.getStaffName() + " and " + assignment.getSeniorName() + 
                    "? This action cannot be undone.")
                .setPositiveButton("Remove", (dialog, which) -> {
                    unassignStaffFromSenior(assignment);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void unassignStaffFromSenior(AssignmentListResponse.Assignment assignment) {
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
                        Toast.makeText(AssignmentManagementActivity.this, 
                            "Assignment removed successfully", Toast.LENGTH_SHORT).show();
                        
                        // Remove from adapter
                        assignmentAdapter.removeAssignment(assignment);
                        updateStatistics();
                        
                        // Show empty state if no assignments left
                        if (assignmentList.isEmpty()) {
                            showEmptyState(true);
                        }
                    } else {
                        Toast.makeText(AssignmentManagementActivity.this, 
                            deleteResponse.getMessage() != null ? deleteResponse.getMessage() : "Failed to remove assignment", 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMessage = "Failed to remove assignment";
                    if (response.code() == 404) {
                        errorMessage = "Assignment not found or already removed";
                    } else if (response.code() == 403) {
                        errorMessage = "Access denied. Admin privileges required.";
                    }
                    Toast.makeText(AssignmentManagementActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DeleteResponse> call, Throwable t) {
                Toast.makeText(AssignmentManagementActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
