package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.models.UserProfileResponse;
import com.gov.officeseniors.models.UserProfile;
import com.gov.officeseniors.models.UpdateProfileRequest;
import com.gov.officeseniors.utils.AuthHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {
    
    private static final String TAG = "ProfileActivity";
    
    // UI Components
    private ImageView ivBack;
    private EditText etFirstName;
    private EditText etLastName;
    private EditText etUsername;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etAddress;
    private EditText etDateOfBirth;
    private EditText etEmergencyContactName;
    private EditText etEmergencyContactPhone;
    private EditText etSocialSecurity;
    private TextView tvRole;
    private TextView tvMemberSince;
    private TextView tvAccountStatus;
    private Button btnSaveProfile;
    
    // API Service
    private ApiService apiService;
    private UserProfile currentProfile;
    
    // Avatar selection
    private static final int REQUEST_AVATAR_SELECTION = 1001;
    private ImageView ivProfileAvatar;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        setupClickListeners();
        loadUserProfile();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        etFirstName = findViewById(R.id.et_first_name);
        etLastName = findViewById(R.id.et_last_name);
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etAddress = findViewById(R.id.et_address);
        etDateOfBirth = findViewById(R.id.et_date_of_birth);
        etEmergencyContactName = findViewById(R.id.et_emergency_contact_name);
        etEmergencyContactPhone = findViewById(R.id.et_emergency_contact_phone);
        etSocialSecurity = findViewById(R.id.et_social_security);
        tvRole = findViewById(R.id.tv_role);
        tvMemberSince = findViewById(R.id.tv_member_since);
        tvAccountStatus = findViewById(R.id.tv_account_status);
        btnSaveProfile = findViewById(R.id.btn_save_profile);
        // Note: Avatar functionality will be added later when layout is updated
    }    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        btnSaveProfile.setOnClickListener(v -> saveProfile());
        
        // Date picker for date of birth
        etDateOfBirth.setOnClickListener(v -> showDatePicker());
    }
    
    private void loadUserProfile() {
        Log.d(TAG, "Loading user profile");
        
        Call<UserProfileResponse> call = apiService.getUserProfile();
        call.enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileResponse profileResponse = response.body();
                    if (profileResponse.isSuccess() && profileResponse.getData() != null) {
                        currentProfile = profileResponse.getData();
                        populateProfileData(currentProfile);
                        Log.d(TAG, "Profile loaded successfully");
                    } else {
                        Log.e(TAG, "Profile API returned error: " + profileResponse.getMessage());
                        showError("Failed to load profile data");
                    }
                } else {
                    Log.e(TAG, "Failed to load profile: " + response.code());
                    showError("Failed to load profile. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                Log.e(TAG, "Error loading profile", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void populateProfileData(UserProfile profile) {
        etFirstName.setText(profile.getFirstName());
        etLastName.setText(profile.getLastName());
        etUsername.setText(profile.getUsername());
        etEmail.setText(profile.getEmail());
        
        // Populate contact information
        etPhone.setText(profile.getPhone());
        etAddress.setText(profile.getAddress());
        etDateOfBirth.setText(profile.getDateOfBirth());
        etEmergencyContactName.setText(profile.getEmergencyContactName());
        etEmergencyContactPhone.setText(profile.getEmergencyContactPhone());
        etSocialSecurity.setText(profile.getSocialSecurity());
        
        // Set read-only fields
        tvRole.setText("Role: " + capitalizeFirst(profile.getRole()));
        tvMemberSince.setText("Member since: " + formatDate(profile.getCreatedAt()));
        
        // Show approval status for seniors
        if ("senior".equals(profile.getRole())) {
            String status = profile.getApprovalStatus();
            if ("pending".equals(status)) {
                tvAccountStatus.setText("Status: Pending Admin Approval");
            } else if ("approved".equals(status)) {
                tvAccountStatus.setText("Status: Approved");
            } else if ("rejected".equals(status)) {
                tvAccountStatus.setText("Status: Application Rejected");
            } else {
                tvAccountStatus.setText("Status: " + (profile.isActive() ? "Active" : "Inactive"));
            }
        } else {
            tvAccountStatus.setText("Status: " + (profile.isActive() ? "Active" : "Inactive"));
        }
        
        // Store current profile for updates
        currentProfile = profile;
    }
    
    private void saveProfile() {
        if (!validateInput()) {
            return;
        }
        
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        
        // Create update request
        UpdateProfileRequest request = new UpdateProfileRequest(firstName, lastName, email);
        
        Log.d(TAG, "Saving profile updates");
        
        Call<UserProfileResponse> call = apiService.updateUserProfile(request);
        call.enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileResponse profileResponse = response.body();
                    if (profileResponse.isSuccess()) {
                        Toast.makeText(ProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                        // Update current profile data
                        if (profileResponse.getData() != null) {
                            currentProfile = profileResponse.getData();
                            populateProfileData(currentProfile);
                        }
                    } else {
                        Log.e(TAG, "Profile update failed: " + profileResponse.getMessage());
                        showError("Failed to update profile: " + profileResponse.getMessage());
                    }
                } else {
                    Log.e(TAG, "Failed to update profile: " + response.code());
                    showError("Failed to update profile. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                Log.e(TAG, "Error updating profile", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private boolean validateInput() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        
        if (firstName.isEmpty()) {
            etFirstName.setError("First name is required");
            etFirstName.requestFocus();
            return false;
        }
        
        if (lastName.isEmpty()) {
            etLastName.setError("Last name is required");
            etLastName.requestFocus();
            return false;
        }
        
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return false;
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private String formatDate(String dateString) {
        try {
            return dateString.substring(0, 10); // Extract YYYY-MM-DD
        } catch (Exception e) {
            return "Recently";
        }
    }
    
    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    private void showDatePicker() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int year = calendar.get(java.util.Calendar.YEAR) - 65; // Default to 65 years ago
        int month = calendar.get(java.util.Calendar.MONTH);
        int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);
        
        android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
            this,
            (view, selectedYear, selectedMonth, selectedDay) -> {
                String date = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                etDateOfBirth.setText(date);
            },
            year, month, day
        );
        
        // Set max date to 18 years ago (minimum age)
        java.util.Calendar maxDate = java.util.Calendar.getInstance();
        maxDate.add(java.util.Calendar.YEAR, -18);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
        
        // Set min date to 120 years ago (reasonable maximum age)
        java.util.Calendar minDate = java.util.Calendar.getInstance();
        minDate.add(java.util.Calendar.YEAR, -120);
        datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        
        datePickerDialog.show();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_AVATAR_SELECTION && resultCode == RESULT_OK && data != null) {
            int selectedAvatar = data.getIntExtra("selected_avatar", R.drawable.default_avatar_1);
            String selectedName = data.getStringExtra("selected_name");
            
            // Avatar functionality will be added later
            // ivProfileAvatar.setImageResource(selectedAvatar);
            
            // Show confirmation
            Toast.makeText(this, "Avatar changed to: " + selectedName, Toast.LENGTH_SHORT).show();
            
            Log.d(TAG, "Avatar selected: " + selectedName + " (Resource ID: " + selectedAvatar + ")");
        }
    }
}
