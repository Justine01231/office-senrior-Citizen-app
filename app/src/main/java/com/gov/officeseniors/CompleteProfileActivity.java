package com.gov.officeseniors;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.models.UserProfileResponse;
import com.gov.officeseniors.models.CompleteProfileRequest;
import com.gov.officeseniors.utils.AuthHelper;

import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CompleteProfileActivity extends AppCompatActivity {
    
    private static final String TAG = "CompleteProfileActivity";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private EditText etPhone;
    private EditText etAddress;
    private EditText etDateOfBirth;
    private AutoCompleteTextView spinnerGender;
    private EditText etEmergencyContactName;
    private EditText etEmergencyContactPhone;
    private EditText etSocialSecurity;
    private Button btnCompleteProfile;
    
    // API Service
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_profile);
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        setupClickListeners();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        etPhone = findViewById(R.id.et_phone);
        etAddress = findViewById(R.id.et_address);
        etDateOfBirth = findViewById(R.id.et_date_of_birth);
        spinnerGender = findViewById(R.id.spinner_gender);
        etEmergencyContactName = findViewById(R.id.et_emergency_contact_name);
        etEmergencyContactPhone = findViewById(R.id.et_emergency_contact_phone);
        etSocialSecurity = findViewById(R.id.et_social_security);
        btnCompleteProfile = findViewById(R.id.btn_complete_profile);
        
        tvTitle.setText("Complete Your Profile");
        
        // Setup gender dropdown
        setupGenderDropdown();
    }
    
    private void setupGenderDropdown() {
        String[] genderOptions = {"Male", "Female", "Other", "Prefer not to say"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, genderOptions);
        spinnerGender.setAdapter(adapter);
        
        spinnerGender.setOnClickListener(v -> spinnerGender.showDropDown());
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> {
            // Don't allow going back - profile must be completed
            Toast.makeText(this, "Please complete your profile to continue", Toast.LENGTH_SHORT).show();
        });
        
        etDateOfBirth.setOnClickListener(v -> showDatePicker());
        
        btnCompleteProfile.setOnClickListener(v -> completeProfile());
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR) - 65; // Default to 65 years ago
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, selectedYear, selectedMonth, selectedDay) -> {
                String date = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                etDateOfBirth.setText(date);
            },
            year, month, day
        );
        
        // Set max date to 18 years ago (minimum age)
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.YEAR, -18);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
        
        // Set min date to 120 years ago (reasonable maximum age)
        Calendar minDate = Calendar.getInstance();
        minDate.add(Calendar.YEAR, -120);
        datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        
        datePickerDialog.show();
    }
    
    private void completeProfile() {
        if (!validateInput()) {
            return;
        }
        
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String dateOfBirth = etDateOfBirth.getText().toString().trim();
        String gender = spinnerGender.getText().toString().trim();
        String emergencyContactName = etEmergencyContactName.getText().toString().trim();
        String emergencyContactPhone = etEmergencyContactPhone.getText().toString().trim();
        String socialSecurity = etSocialSecurity.getText().toString().trim();
        
        // Create request
        CompleteProfileRequest request = new CompleteProfileRequest(
            phone, address, dateOfBirth, gender, emergencyContactName, 
            emergencyContactPhone, socialSecurity.isEmpty() ? null : socialSecurity
        );
        
        Log.d(TAG, "Completing profile...");
        btnCompleteProfile.setEnabled(false);
        btnCompleteProfile.setText("Completing...");
        
        Call<UserProfileResponse> call = apiService.completeUserProfile(request);
        call.enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                btnCompleteProfile.setEnabled(true);
                btnCompleteProfile.setText("Complete Profile");
                
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileResponse profileResponse = response.body();
                    if (profileResponse.isSuccess()) {
                        Toast.makeText(CompleteProfileActivity.this, 
                            "Profile completed! Your application is pending admin approval.", 
                            Toast.LENGTH_LONG).show();
                        
                        // Go to senior dashboard
                        Intent intent = new Intent(CompleteProfileActivity.this, SeniorDashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                        
                        Log.d(TAG, "Profile completed successfully");
                    } else {
                        Log.e(TAG, "Profile completion failed: " + profileResponse.getMessage());
                        showError("Failed to complete profile: " + profileResponse.getMessage());
                    }
                } else {
                    Log.e(TAG, "Failed to complete profile: " + response.code());
                    showError("Failed to complete profile. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                btnCompleteProfile.setEnabled(true);
                btnCompleteProfile.setText("Complete Profile");
                Log.e(TAG, "Error completing profile", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private boolean validateInput() {
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String dateOfBirth = etDateOfBirth.getText().toString().trim();
        String emergencyContactName = etEmergencyContactName.getText().toString().trim();
        String emergencyContactPhone = etEmergencyContactPhone.getText().toString().trim();
        
        if (phone.isEmpty()) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return false;
        }
        
        if (phone.length() < 10) {
            etPhone.setError("Please enter a valid phone number");
            etPhone.requestFocus();
            return false;
        }
        
        if (address.isEmpty()) {
            etAddress.setError("Address is required");
            etAddress.requestFocus();
            return false;
        }
        
        if (dateOfBirth.isEmpty()) {
            etDateOfBirth.setError("Date of birth is required");
            etDateOfBirth.requestFocus();
            return false;
        }
        
        String gender = spinnerGender.getText().toString().trim();
        if (gender.isEmpty()) {
            spinnerGender.setError("Gender is required");
            spinnerGender.requestFocus();
            return false;
        }
        
        if (emergencyContactName.isEmpty()) {
            etEmergencyContactName.setError("Emergency contact name is required");
            etEmergencyContactName.requestFocus();
            return false;
        }
        
        if (emergencyContactPhone.isEmpty()) {
            etEmergencyContactPhone.setError("Emergency contact phone is required");
            etEmergencyContactPhone.requestFocus();
            return false;
        }
        
        if (emergencyContactPhone.length() < 10) {
            etEmergencyContactPhone.setError("Please enter a valid phone number");
            etEmergencyContactPhone.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void onBackPressed() {
        // Don't allow going back - profile must be completed
        Toast.makeText(this, "Please complete your profile to continue", Toast.LENGTH_SHORT).show();
    }
}
