package com.gov.officeseniors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.gov.officeseniors.adapters.SeniorProgramsAdapter;
import com.gov.officeseniors.models.ProgramWithStatus;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.ProgramsWithStatusResponse;
import com.gov.officeseniors.remote.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeniorProgramsActivity extends AppCompatActivity {
    private static final String TAG = "SeniorProgramsActivity";
    
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private SeniorProgramsAdapter adapter;
    private ApiService apiService;
    private View layoutEmptyState;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_senior_programs);
        
        initViews();
        setupRecyclerView();
        loadPrograms();
    }
    
    private void initViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Community Programs");
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
        
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        swipeRefresh.setOnRefreshListener(this::loadPrograms);
    }
    
    private void setupRecyclerView() {
        adapter = new SeniorProgramsAdapter(new ArrayList<>(), this::onApplyClicked);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    
    private void loadPrograms() {
        swipeRefresh.setRefreshing(true);
        
        Call<ProgramsWithStatusResponse> call = apiService.getProgramsWithStatus();
        call.enqueue(new Callback<ProgramsWithStatusResponse>() {
            @Override
            public void onResponse(Call<ProgramsWithStatusResponse> call, Response<ProgramsWithStatusResponse> response) {
                swipeRefresh.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    List<ProgramWithStatus> programs = response.body().getData();
                    updateUI(programs);
                } else {
                    Log.e(TAG, "Failed to load programs: " + response.code());
                    Toast.makeText(SeniorProgramsActivity.this, "Failed to load programs", Toast.LENGTH_SHORT).show();
                    showEmptyState();
                }
            }
            
            @Override
            public void onFailure(Call<ProgramsWithStatusResponse> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Log.e(TAG, "Error loading programs", t);
                Toast.makeText(SeniorProgramsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showEmptyState();
            }
        });
    }
    
    private void updateUI(List<ProgramWithStatus> programs) {
        if (programs.isEmpty()) {
            showEmptyState();
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
            adapter.updatePrograms(programs);
        }
    }
    
    private void showEmptyState() {
        recyclerView.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.VISIBLE);
    }
    
    private void onApplyClicked(ProgramWithStatus program) {
        // TODO: Implement application logic
        if (program.isCanApply()) {
            showApplicationDialog(program);
        } else {
            String status = program.getApplicationStatus();
            if (status != null) {
                String message;
                switch (status) {
                    case "pending":
                        message = "Your application is pending review.";
                        break;
                    case "approved":
                        message = "Your application has been approved! You're enrolled in this program.";
                        break;
                    case "rejected":
                        message = "Your application was not approved. Please contact the office for more information.";
                        break;
                    default:
                        message = "Application status: " + status;
                        break;
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            } else if (program.isIsEnrolled()) {
                Toast.makeText(this, "You are already enrolled in this program!", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void showApplicationDialog(ProgramWithStatus program) {
        // Create dialog with motivation input
        android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Why do you want to join this program? (optional)");
        input.setMinLines(3);
        input.setMaxLines(5);
        input.setPadding(50, 30, 50, 30);
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Apply for Program")
            .setMessage("Program: " + program.getName() + "\n\nPlease share your motivation for joining this program:")
            .setView(input)
            .setPositiveButton("Submit Application", (dialog, which) -> {
                String motivation = input.getText().toString().trim();
                submitApplication(program.getId(), motivation);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void submitApplication(int programId, String motivation) {
        // Show loading
        android.app.ProgressDialog progressDialog = new android.app.ProgressDialog(this);
        progressDialog.setMessage("Submitting application...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        
        // Create request
        com.gov.officeseniors.remote.ProgramApplicationRequest request = 
            new com.gov.officeseniors.remote.ProgramApplicationRequest(String.valueOf(programId), motivation);
        
        Call<com.gov.officeseniors.remote.ApiResponse> call = apiService.applyForProgram(request);
        call.enqueue(new Callback<com.gov.officeseniors.remote.ApiResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.remote.ApiResponse> call, 
                                 Response<com.gov.officeseniors.remote.ApiResponse> response) {
                progressDialog.dismiss();
                
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(SeniorProgramsActivity.this, 
                        "Application submitted successfully!", Toast.LENGTH_LONG).show();
                    loadPrograms(); // Reload to show updated status
                } else {
                    String errorMsg = "Failed to submit application";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading error body", e);
                    }
                    Toast.makeText(SeniorProgramsActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }
            
            @Override
            public void onFailure(Call<com.gov.officeseniors.remote.ApiResponse> call, Throwable t) {
                progressDialog.dismiss();
                Log.e(TAG, "Error submitting application", t);
                Toast.makeText(SeniorProgramsActivity.this, 
                    "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}