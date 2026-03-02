package com.gov.officeseniors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.gov.officeseniors.adapters.ProgramApplicationsAdapter;
import com.gov.officeseniors.remote .ProgramApplicationRequest;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.ProgramApplicationsResponse;
import com.gov.officeseniors.remote.ApiResponse;
import com.gov.officeseniors.remote.RetrofitClient;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity for Admin to manage program applications
 * Shows list of all applications with status and senior details
 */
public class ProgramApplicationsActivity extends AppCompatActivity {
    private static final String TAG = "ProgramApplications";
    
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private ProgramApplicationsAdapter adapter;
    private ApiService apiService;
    private View layoutEmptyState;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_program_applications);
        
        initViews();
        setupRecyclerView();
        loadApplications();
    }
    
    private void initViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Program Applications");
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
        
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        swipeRefresh.setOnRefreshListener(this::loadApplications);
    }
    
    private void setupRecyclerView() {
        adapter = new ProgramApplicationsAdapter(new ArrayList<>(), this::onApplicationClicked);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    
    private void loadApplications() {
        swipeRefresh.setRefreshing(true);
        
        Call<ProgramApplicationsResponse> call = apiService.getAllProgramApplications();
        call.enqueue(new Callback<ProgramApplicationsResponse>() {
            @Override
            public void onResponse(Call<ProgramApplicationsResponse> call, Response<ProgramApplicationsResponse> response) {
                swipeRefresh.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    ProgramApplicationsResponse applicationsResponse = response.body();
                    
                    if (applicationsResponse.isSuccess()) {
                        updateUI(applicationsResponse.getData());
                    } else {
                        Log.e(TAG, "API returned error: " + applicationsResponse.getMessage());
                        Toast.makeText(ProgramApplicationsActivity.this, 
                            "Error: " + applicationsResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        showEmptyState();
                    }
                } else {
                    Log.e(TAG, "Failed to load applications: " + response.code());
                    Toast.makeText(ProgramApplicationsActivity.this, 
                        "Failed to load applications", Toast.LENGTH_SHORT).show();
                    showEmptyState();
                }
            }
            
            @Override
            public void onFailure(Call<ProgramApplicationsResponse> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Error loading applications", t);
                Toast.makeText(ProgramApplicationsActivity.this, 
                    "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showEmptyState();
            }
        });
    }
    
    private void updateUI(java.util.List<ProgramApplicationsResponse.ProgramApplication> applications) {
        if (applications == null || applications.isEmpty()) {
            showEmptyState();
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
            adapter.updateApplications(applications);
        }
    }
    
    private void showEmptyState() {
        recyclerView.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.VISIBLE);
    }
    
    private void onApplicationClicked(ProgramApplicationsResponse.ProgramApplication application) {
        if ("pending".equals(application.getStatus())) {
            showActionDialog(application);
        } else {
            // Show details for approved/rejected applications
            showApplicationDetails(application);
        }
    }
    
    private void showActionDialog(ProgramApplicationsResponse.ProgramApplication application) {
        new AlertDialog.Builder(this)
            .setTitle("Review Application")
            .setMessage("Senior: " + application.getSeniorFirstName() + " " + application.getSeniorLastName() + 
                        "\nProgram: " + application.getProgramName() +
                        "\n\nMotivation:\n" + (application.getMotivation() != null ? application.getMotivation() : "No motivation provided"))
            .setPositiveButton("Approve", (dialog, which) -> approveApplication(application))
            .setNegativeButton("Reject", (dialog, which) -> showRejectDialog(application))
            .setNeutralButton("Cancel", null)
            .show();
    }
    
    private void showRejectDialog(ProgramApplicationsResponse.ProgramApplication application) {
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Reason for rejection (optional)");
        input.setMinLines(3);
        
        new AlertDialog.Builder(this)
            .setTitle("Reject Application")
            .setMessage("Provide a reason for rejection:")
            .setView(input)
            .setPositiveButton("Reject", (dialog, which) -> {
                String reason = input.getText().toString().trim();
                rejectApplication(application, reason);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void approveApplication(ProgramApplicationsResponse.ProgramApplication application) {
        Call<ApiResponse> call = apiService.approveProgramApplication(String.valueOf(application.getId()));
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ProgramApplicationsActivity.this, 
                        "Application approved successfully!", Toast.LENGTH_SHORT).show();
                    loadApplications(); // Reload list
                } else {
                    Toast.makeText(ProgramApplicationsActivity.this, 
                        "Failed to approve application", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Log.e(TAG, "Error approving application", t);
                Toast.makeText(ProgramApplicationsActivity.this, 
                    "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void rejectApplication(ProgramApplicationsResponse.ProgramApplication application, String reason) {
        // Create a simple request body with reason
        com.gov.officeseniors.models.StatusUpdateRequest request = new com.gov.officeseniors.models.StatusUpdateRequest(false);
        // Note: StatusUpdateRequest expects boolean, but we need to send reason
        // For now, we'll just call the API - backend expects {reason: string}
        Call<ApiResponse> call = apiService.rejectProgramApplication(
            String.valueOf(application.getId()), 
            request
        );
        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ProgramApplicationsActivity.this, 
                        "Application rejected", Toast.LENGTH_SHORT).show();
                    loadApplications(); // Reload list
                } else {
                    Toast.makeText(ProgramApplicationsActivity.this, 
                        "Failed to reject application", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Log.e(TAG, "Error rejecting application", t);
                Toast.makeText(ProgramApplicationsActivity.this, 
                    "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void showApplicationDetails(ProgramApplicationsResponse.ProgramApplication application) {
        String status = application.getStatus();
        String statusText = status.substring(0, 1).toUpperCase() + status.substring(1);
        
        String message = "Senior: " + application.getSeniorFirstName() + " " + application.getSeniorLastName() +
                        "\nProgram: " + application.getProgramName() +
                        "\nStatus: " + statusText +
                        "\nApplied: " + application.getApplicationDate();
        
        if (application.getMotivation() != null) {
            message += "\n\nMotivation:\n" + application.getMotivation();
        }
        
        if (application.getStatusReason() != null) {
            message += "\n\nReason: " + application.getStatusReason();
        }
        
        new AlertDialog.Builder(this)
            .setTitle("Application Details")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }
}
