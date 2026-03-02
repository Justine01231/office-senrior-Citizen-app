package com.gov.officeseniors;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.models.AssignmentResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyStaffActivity extends AppCompatActivity {

    // UI Components
    private Toolbar toolbar;
    private MaterialCardView cardStaffInfo;
    private LinearLayout layoutLoading;
    private LinearLayout layoutEmptyState;
    private LinearLayout layoutStaffDetails;
    
    // Staff Info Views
    private TextView tvStaffInitials;
    private TextView tvStaffName;
    private TextView tvStaffPosition;
    private TextView tvStaffEmail;
    private TextView tvStaffPhone;
    private TextView tvOfficeHours;
    
    // Action Buttons
    private MaterialButton btnCall;
    private MaterialButton btnEmail;
    
    // API Service
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_staff);
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        setupToolbar();
        loadStaffInfo();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        cardStaffInfo = findViewById(R.id.card_staff_info);
        layoutLoading = findViewById(R.id.layout_loading);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        layoutStaffDetails = findViewById(R.id.layout_staff_details);
        
        tvStaffInitials = findViewById(R.id.tv_staff_initials);
        tvStaffName = findViewById(R.id.tv_staff_name);
        tvStaffPosition = findViewById(R.id.tv_staff_position);
        tvStaffEmail = findViewById(R.id.tv_staff_email);
        tvStaffPhone = findViewById(R.id.tv_staff_phone);
        tvOfficeHours = findViewById(R.id.tv_office_hours);
        
        btnCall = findViewById(R.id.btn_call);
        btnEmail = findViewById(R.id.btn_email);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadStaffInfo() {
        showLoading();
        
        Call<AssignmentResponse> call = apiService.getMyAssignment();
        call.enqueue(new Callback<AssignmentResponse>() {
            @Override
            public void onResponse(Call<AssignmentResponse> call, Response<AssignmentResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AssignmentResponse assignmentResponse = response.body();
                    if (assignmentResponse.isSuccess() && assignmentResponse.hasAssignment()) {
                        AssignmentResponse.Assignment assignment = assignmentResponse.getAssignment();
                        displayStaffInfo(assignment);
                    } else {
                        showEmptyState();
                    }
                } else {
                    showError("Failed to load staff information");
                }
            }

            @Override
            public void onFailure(Call<AssignmentResponse> call, Throwable t) {
                showError("Network error: " + t.getMessage());
            }
        });
    }

    private void displayStaffInfo(AssignmentResponse.Assignment assignment) {
        layoutLoading.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.GONE);
        layoutStaffDetails.setVisibility(View.VISIBLE);
        
        // Set staff initials
        String firstName = assignment.getStaffName() != null ? assignment.getStaffName() : "";
        String lastName = assignment.getStaffLastName() != null ? assignment.getStaffLastName() : "";
        String initials = "";
        if (!firstName.isEmpty()) {
            initials += firstName.charAt(0);
        }
        if (!lastName.isEmpty()) {
            initials += lastName.charAt(0);
        }
        tvStaffInitials.setText(initials.toUpperCase());
        
        // Set staff name
        String fullName = firstName + " " + lastName;
        tvStaffName.setText(fullName.trim());
        
        // Set position
        String position = assignment.getStaffPosition() != null ? assignment.getStaffPosition() : "Health Coordinator";
        tvStaffPosition.setText(position);
        
        // Set email
        String email = assignment.getStaffEmail() != null ? assignment.getStaffEmail() : "Not available";
        tvStaffEmail.setText(email);
        
        // Set phone (you might want to add this field to the Assignment model)
        tvStaffPhone.setText("Contact via email for phone number");
        
        // Set office hours
        tvOfficeHours.setText("Monday - Friday\n8:00 AM - 5:00 PM");
        
        // Setup action buttons
        btnCall.setOnClickListener(v -> {
            // For now, show toast. You can add phone field to Assignment model later
            Toast.makeText(this, "Please contact via email to get phone number", Toast.LENGTH_SHORT).show();
        });
        
        btnEmail.setOnClickListener(v -> {
            if (assignment.getStaffEmail() != null && !assignment.getStaffEmail().isEmpty()) {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + assignment.getStaffEmail()));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Message from " + AuthHelper.getUserFullName(this));
                if (emailIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(emailIntent);
                } else {
                    Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Email not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading() {
        layoutLoading.setVisibility(View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);
        layoutStaffDetails.setVisibility(View.GONE);
    }

    private void showEmptyState() {
        layoutLoading.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.VISIBLE);
        layoutStaffDetails.setVisibility(View.GONE);
    }

    private void showError(String message) {
        layoutLoading.setVisibility(View.GONE);
        layoutEmptyState.setVisibility(View.VISIBLE);
        layoutStaffDetails.setVisibility(View.GONE);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
