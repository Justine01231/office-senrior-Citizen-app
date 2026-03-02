package com.gov.officeseniors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.adapters.AssignableSeniorsAdapter;
import com.gov.officeseniors.models.AssignmentRequest;
import com.gov.officeseniors.models.AssignmentResponse;
import com.gov.officeseniors.models.Senior;
import com.gov.officeseniors.models.SeniorsResponse;
import com.gov.officeseniors.models.StaffListResponse;
import com.gov.officeseniors.models.StaffMember;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AssignSeniorsActivity extends AppCompatActivity {
    
    private static final String TAG = "AssignSeniorsActivity";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private MaterialCardView cardStaffSelection;
    private Spinner spinnerStaff;
    private TextView tvSelectedStaff;
    private RecyclerView rvSeniors;
    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout layoutLoading;
    private LinearLayout layoutEmptyState;
    private MaterialButton btnAssignSelected;
    
    // Data
    private ApiService apiService;
    private AssignableSeniorsAdapter seniorsAdapter;
    private List<Senior> seniorsList;
    private List<StaffMember> staffList;
    private ArrayAdapter<String> staffSpinnerAdapter;
    private StaffMember selectedStaff;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_seniors);
        
        // Check if user is admin
        if (!AuthHelper.isLoggedIn(this) || !isUserAdmin()) {
            Toast.makeText(this, "Access denied. Admin privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        setupClickListeners();
        setupRecyclerView();
        setupStaffSpinner();
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).create(ApiService.class);
        
        // Load data
        loadStaffMembers();
        loadSeniors();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        cardStaffSelection = findViewById(R.id.card_staff_selection);
        spinnerStaff = findViewById(R.id.spinner_staff);
        tvSelectedStaff = findViewById(R.id.tv_selected_staff);
        rvSeniors = findViewById(R.id.rv_seniors);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        layoutLoading = findViewById(R.id.layout_loading);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        btnAssignSelected = findViewById(R.id.btn_assign_selected);
        
        tvTitle.setText("Assign Seniors to Staff");
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        swipeRefresh.setOnRefreshListener(() -> {
            loadStaffMembers();
            loadSeniors();
        });
        
        btnAssignSelected.setOnClickListener(v -> assignSelectedSeniors());
    }
    
    private void setupRecyclerView() {
        seniorsList = new ArrayList<>();
        seniorsAdapter = new AssignableSeniorsAdapter(seniorsList, new AssignableSeniorsAdapter.OnSeniorSelectionListener() {
            @Override
            public void onSelectionChanged(int selectedCount) {
                updateAssignButton(selectedCount);
            }
        });
        
        rvSeniors.setLayoutManager(new LinearLayoutManager(this));
        rvSeniors.setAdapter(seniorsAdapter);
    }
    
    private void setupStaffSpinner() {
        staffList = new ArrayList<>();
        List<String> staffNames = new ArrayList<>();
        staffNames.add("Select a staff member...");
        
        staffSpinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, staffNames);
        staffSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStaff.setAdapter(staffSpinnerAdapter);
        
        spinnerStaff.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0 && position <= staffList.size()) {
                    selectedStaff = staffList.get(position - 1);
                    tvSelectedStaff.setText("Selected: " + selectedStaff.getFirstName() + " " + 
                                          selectedStaff.getLastName() + " (" + selectedStaff.getPosition() + ")");
                    tvSelectedStaff.setVisibility(View.VISIBLE);
                    updateAssignButton(seniorsAdapter.getSelectedCount());
                } else {
                    selectedStaff = null;
                    tvSelectedStaff.setVisibility(View.GONE);
                    updateAssignButton(0);
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedStaff = null;
                tvSelectedStaff.setVisibility(View.GONE);
                updateAssignButton(0);
            }
        });
    }
    
    private void loadStaffMembers() {
        Call<StaffListResponse> call = apiService.getStaffList();
        call.enqueue(new Callback<StaffListResponse>() {
            @Override
            public void onResponse(Call<StaffListResponse> call, Response<StaffListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    StaffListResponse staffResponse = response.body();
                    if (staffResponse.isSuccess()) {
                        staffList.clear();
                        staffList.addAll(staffResponse.getStaff());
                        updateStaffSpinner();
                        
                        Log.d(TAG, "Loaded " + staffList.size() + " staff members");
                    } else {
                        Toast.makeText(AssignSeniorsActivity.this, 
                            staffResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AssignSeniorsActivity.this, 
                        "Failed to load staff list", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<StaffListResponse> call, Throwable t) {
                Log.e(TAG, "Error loading staff list", t);
                Toast.makeText(AssignSeniorsActivity.this, 
                    "Network error loading staff", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void loadSeniors() {
        showLoading(true);
        swipeRefresh.setRefreshing(false);
        
        Call<SeniorsResponse> call = apiService.getAllSeniors();
        call.enqueue(new Callback<SeniorsResponse>() {
            @Override
            public void onResponse(Call<SeniorsResponse> call, Response<SeniorsResponse> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    SeniorsResponse seniorsResponse = response.body();
                    if (seniorsResponse.isSuccess()) {
                        seniorsList.clear();
                        if (seniorsResponse.getSeniors() != null) {
                            // Filter out inactive seniors
                            for (Senior senior : seniorsResponse.getSeniors()) {
                                if (senior.isActive()) {
                                    seniorsList.add(senior);
                                }
                            }
                        }
                        seniorsAdapter.notifyDataSetChanged();
                        updateUI();
                        
                        Log.d(TAG, "Loaded " + seniorsList.size() + " seniors");
                    } else {
                        Toast.makeText(AssignSeniorsActivity.this, 
                            seniorsResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        updateUI();
                    }
                } else {
                    Toast.makeText(AssignSeniorsActivity.this, 
                        "Failed to load seniors", Toast.LENGTH_SHORT).show();
                    updateUI();
                }
            }
            
            @Override
            public void onFailure(Call<SeniorsResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Error loading seniors", t);
                Toast.makeText(AssignSeniorsActivity.this, 
                    "Network error loading seniors", Toast.LENGTH_SHORT).show();
                updateUI();
            }
        });
    }
    
    private void updateStaffSpinner() {
        List<String> staffNames = new ArrayList<>();
        staffNames.add("Select a staff member...");
        
        for (StaffMember staff : staffList) {
            staffNames.add(staff.getFirstName() + " " + staff.getLastName() + 
                          " (" + staff.getPosition() + ")");
        }
        
        staffSpinnerAdapter.clear();
        staffSpinnerAdapter.addAll(staffNames);
        staffSpinnerAdapter.notifyDataSetChanged();
    }
    
    private void assignSelectedSeniors() {
        if (selectedStaff == null) {
            Toast.makeText(this, "Please select a staff member", Toast.LENGTH_SHORT).show();
            return;
        }
        
        List<Senior> selectedSeniors = seniorsAdapter.getSelectedSeniors();
        if (selectedSeniors.isEmpty()) {
            Toast.makeText(this, "Please select at least one senior", Toast.LENGTH_SHORT).show();
            return;
        }
        
        btnAssignSelected.setEnabled(false);
        btnAssignSelected.setText("Assigning...");
        
        // Assign each selected senior
        assignNextSenior(selectedSeniors, 0, selectedSeniors.size());
    }
    
    private void assignNextSenior(List<Senior> seniors, int index, int total) {
        if (index >= seniors.size()) {
            // All assignments completed
            btnAssignSelected.setEnabled(true);
            btnAssignSelected.setText("Assign Selected");
            
            Toast.makeText(this, "Successfully assigned " + total + " seniors to " + 
                          selectedStaff.getFirstName() + " " + selectedStaff.getLastName(), 
                          Toast.LENGTH_LONG).show();
            
            // Clear selections and refresh
            seniorsAdapter.clearSelections();
            spinnerStaff.setSelection(0);
            return;
        }
        
        Senior senior = seniors.get(index);
        AssignmentRequest request = new AssignmentRequest(selectedStaff.getId(), senior.getId());
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Call<AssignmentResponse> call = apiService.assignSeniorToStaff("Bearer " + token, request);
        call.enqueue(new Callback<AssignmentResponse>() {
            @Override
            public void onResponse(Call<AssignmentResponse> call, Response<AssignmentResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AssignmentResponse assignmentResponse = response.body();
                    if (assignmentResponse.isSuccess()) {
                        Log.d(TAG, "Assigned senior " + senior.getFirstName() + " to staff " + selectedStaff.getFirstName());
                        // Continue with next senior
                        assignNextSenior(seniors, index + 1, total);
                    } else {
                        handleAssignmentError("Assignment failed: " + assignmentResponse.getMessage());
                    }
                } else {
                    handleAssignmentError("Failed to assign senior " + senior.getFirstName());
                }
            }
            
            @Override
            public void onFailure(Call<AssignmentResponse> call, Throwable t) {
                Log.e(TAG, "Error assigning senior", t);
                handleAssignmentError("Network error during assignment");
            }
        });
    }
    
    private void handleAssignmentError(String message) {
        btnAssignSelected.setEnabled(true);
        btnAssignSelected.setText("Assign Selected");
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    private void updateAssignButton(int selectedCount) {
        if (selectedStaff != null && selectedCount > 0) {
            btnAssignSelected.setEnabled(true);
            btnAssignSelected.setText("Assign " + selectedCount + " Senior" + 
                                    (selectedCount > 1 ? "s" : "") + " to " + selectedStaff.getFirstName());
        } else {
            btnAssignSelected.setEnabled(false);
            btnAssignSelected.setText("Select Staff and Seniors");
        }
    }
    
    private void showLoading(boolean show) {
        layoutLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        rvSeniors.setVisibility(show ? View.GONE : View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);
    }
    
    private void updateUI() {
        if (seniorsList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            rvSeniors.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvSeniors.setVisibility(View.VISIBLE);
        }
    }
    
    private boolean isUserAdmin() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "admin".equals(userRole);
    }
}
