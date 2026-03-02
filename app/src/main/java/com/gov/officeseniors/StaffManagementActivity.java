package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.adapters.StaffAdapter;
import com.gov.officeseniors.models.StaffMember;
import com.gov.officeseniors.models.StaffListResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.DeleteResponse;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StaffManagementActivity extends AppCompatActivity {
    
    private static final String TAG = "StaffManagementActivity";
    
    // UI Components
    private ImageView ivBack;
    private ImageView ivAddStaff;
    private RecyclerView rvStaffList;
    private LinearLayout layoutEmptyState;
    private LinearLayout layoutLoading;
    private MaterialButton btnAddFirstStaff;
    
    // Adapter and Data
    private StaffAdapter staffAdapter;
    private List<StaffMember> staffList;
    
    // API Service
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_management);
        
        // Check if user is admin
        if (!AuthHelper.isLoggedIn(this) || !isAdmin()) {
            Toast.makeText(this, "Access denied. Admin privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        setupClickListeners();
        setupRecyclerView();
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).create(ApiService.class);
        
        // Load staff list
        loadStaffList();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        ivAddStaff = findViewById(R.id.iv_add_staff);
        rvStaffList = findViewById(R.id.rv_staff_list);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        layoutLoading = findViewById(R.id.layout_loading);
        btnAddFirstStaff = findViewById(R.id.btn_add_first_staff);
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        ivAddStaff.setOnClickListener(v -> openAddStaffDialog());
        
        btnAddFirstStaff.setOnClickListener(v -> openAddStaffDialog());
    }
    
    private void setupRecyclerView() {
        staffList = new ArrayList<>();
        staffAdapter = new StaffAdapter(staffList, new StaffAdapter.OnStaffClickListener() {
            @Override
            public void onStaffClick(StaffMember staff) {
                // Handle staff item click
                showStaffDetails(staff);
            }
            
            @Override
            public void onStaffDeleteClick(StaffMember staff) {
                // Handle staff delete click
                showDeleteConfirmationDialog(staff);
            }
        });
        
        rvStaffList.setLayoutManager(new LinearLayoutManager(this));
        rvStaffList.setAdapter(staffAdapter);
    }
    
    private void loadStaffList() {
        showLoading(true);
        
        // Load staff list from API
        Call<StaffListResponse> call = apiService.getStaffList();
        call.enqueue(new Callback<StaffListResponse>() {
            @Override
            public void onResponse(Call<StaffListResponse> call, Response<StaffListResponse> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    StaffListResponse staffResponse = response.body();
                    if (staffResponse.isSuccess()) {
                        staffList.clear();
                        staffList.addAll(staffResponse.getStaff());
                        staffAdapter.notifyDataSetChanged();
                        updateUI();
                    } else {
                        Toast.makeText(StaffManagementActivity.this, 
                            staffResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        updateUI();
                    }
                } else {
                    Toast.makeText(StaffManagementActivity.this, 
                        "Failed to load staff list", Toast.LENGTH_SHORT).show();
                    updateUI();
                }
            }
            
            @Override
            public void onFailure(Call<StaffListResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Error loading staff list", t);
                Toast.makeText(StaffManagementActivity.this, 
                    "Network error. Please try again.", Toast.LENGTH_SHORT).show();
                updateUI();
            }
        });
    }
    
    private void showLoading(boolean show) {
        layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        rvStaffList.setVisibility(show ? View.GONE : View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);
    }
    
    private void showEmptyState(boolean show) {
        layoutEmptyState.setVisibility(show ? View.VISIBLE : View.GONE);
        rvStaffList.setVisibility(show ? View.GONE : View.VISIBLE);
        layoutLoading.setVisibility(View.GONE);
    }
    
    private void updateUI() {
        if (staffList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            rvStaffList.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvStaffList.setVisibility(View.VISIBLE);
        }
    }
    
    private void openAddStaffDialog() {
        Intent intent = new Intent(this, AddStaffActivity.class);
        startActivityForResult(intent, 100);
    }
    
    private void showStaffDetails(StaffMember staff) {
        Toast.makeText(this, "Staff Details: " + staff.getFirstName() + " " + staff.getLastName(), 
            Toast.LENGTH_SHORT).show();
    }
    
    private void showStaffMenu(StaffMember staff) {
        Toast.makeText(this, "Staff Menu: " + staff.getUsername(), Toast.LENGTH_SHORT).show();
    }
    
    private boolean isAdmin() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "admin".equals(userRole);
    }
    
    private void showDeleteConfirmationDialog(StaffMember staff) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Staff Member")
                .setMessage("Are you sure you want to delete " + staff.getFullName() + "? This will also remove all their assignments. This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteStaff(staff);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void deleteStaff(StaffMember staff) {
        // Make API call to delete staff
        Call<DeleteResponse> call = apiService.deleteStaff(staff.getId());
        call.enqueue(new Callback<DeleteResponse>() {
            @Override
            public void onResponse(Call<DeleteResponse> call, Response<DeleteResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DeleteResponse deleteResponse = response.body();
                    if (deleteResponse.isSuccess()) {
                        Toast.makeText( StaffManagementActivity.this, "Staff member deleted successfully", Toast.LENGTH_SHORT).show();
                        
                        // Remove from adapter
                        staffAdapter.removeStaff(staff);
                        
                        // Show empty state if no staff left
                        if (staffList.isEmpty()) {
                            showEmptyState(true);
                        }
                    } else {
                        Toast.makeText( StaffManagementActivity.this, 
                            deleteResponse.getMessage() != null ? deleteResponse.getMessage() : "Delete failed", 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Handle HTTP error responses
                    String errorMessage = "Failed to delete staff member";
                    if (response.code() == 500) {
                        errorMessage = "Server error: Staff member not found or already deleted";
                    } else if (response.code() == 404) {
                        errorMessage = "Staff member not found";
                    }
                    Toast.makeText( StaffManagementActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<DeleteResponse> call, Throwable t) {
                Toast.makeText( StaffManagementActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == 100 && resultCode == RESULT_OK) {
            // Staff was added successfully, refresh the list
            loadStaffList();
        }
    }
}
