package com.gov.officeseniors;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.gov.officeseniors.models.CreateStaffRequest;
import com.gov.officeseniors.models.CreateStaffResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddStaffActivity extends AppCompatActivity {
    
    private static final String TAG = "AddStaffActivity";
    
    // UI Components
    private ImageView ivBack;
    private TextInputLayout tilFirstName, tilLastName, tilUsername, tilEmail, tilPosition, tilPassword, tilConfirmPassword;
    private TextInputEditText etFirstName, etLastName, etUsername, etEmail, etPassword, etConfirmPassword;
    private AutoCompleteTextView etPosition;
    private MaterialButton btnCreateStaff, btnCancel;
    
    // Loading dialog
    private ProgressDialog loadingDialog;
    
    // API Service
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_staff);
        
        // Check if user is admin
        if (!AuthHelper.isLoggedIn(this) || !isUserAdmin()) {
            Toast.makeText(this, "Access denied. Admin privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initViews();
        setupPositionDropdown();
        setupClickListeners();
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).create(ApiService.class);
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        
        // Text Input Layouts
        tilFirstName = findViewById(R.id.til_first_name);
        tilLastName = findViewById(R.id.til_last_name);
        tilUsername = findViewById(R.id.til_username);
        tilEmail = findViewById(R.id.til_email);
        tilPosition = findViewById(R.id.til_position);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);
        
        // Edit Texts
        etFirstName = findViewById(R.id.et_first_name);
        etLastName = findViewById(R.id.et_last_name);
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPosition = findViewById(R.id.et_position);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        
        // Buttons
        btnCreateStaff = findViewById(R.id.btn_create_staff);
        btnCancel = findViewById(R.id.btn_cancel);
        
        // Initialize loading dialog
        loadingDialog = new ProgressDialog(this);
        loadingDialog.setMessage("Creating staff account...");
        loadingDialog.setCancelable(false);
    }
    
    private void setupPositionDropdown() {
        // Define staff positions
        String[] positions = {
            "Health Coordinator"
        };
        
        // Create adapter for dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_dropdown_item_1line,
            positions
        );
        
        // Set adapter to AutoCompleteTextView
        etPosition.setAdapter(adapter);
        
        // Set default selection to first item
        etPosition.setText(positions[0], false);
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        btnCancel.setOnClickListener(v -> finish());
        
        btnCreateStaff.setOnClickListener(v -> {
            if (validateForm()) {
                createStaffAccount();
            }
        });
    }
    
    private boolean validateForm() {
        boolean isValid = true;
        
        // Clear previous errors
        clearErrors();
        
        // Validate first name
        String firstName = etFirstName.getText().toString().trim();
        if (TextUtils.isEmpty(firstName)) {
            tilFirstName.setError("First name is required");
            isValid = false;
        }
        
        // Validate last name
        String lastName = etLastName.getText().toString().trim();
        if (TextUtils.isEmpty(lastName)) {
            tilLastName.setError("Last name is required");
            isValid = false;
        }
        
        // Validate username
        String username = etUsername.getText().toString().trim();
        if (TextUtils.isEmpty(username)) {
            tilUsername.setError("Username is required");
            isValid = false;
        } else if (username.length() < 3) {
            tilUsername.setError("Username must be at least 3 characters");
            isValid = false;
        }
        
        // Validate email (optional but must be valid if provided)
        String email = etEmail.getText().toString().trim();
        if (!TextUtils.isEmpty(email) && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Please enter a valid email address");
            isValid = false;
        }
        
        // Validate position
        String position = etPosition.getText().toString().trim();
        if (TextUtils.isEmpty(position)) {
            tilPosition.setError("Staff position is required");
            isValid = false;
        }
        
        // Validate password
        String password = etPassword.getText().toString();
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            isValid = false;
        }
        
        // Validate confirm password
        String confirmPassword = etConfirmPassword.getText().toString();
        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Please confirm the password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            isValid = false;
        }
        
        return isValid;
    }
    
    private void clearErrors() {
        tilFirstName.setError(null);
        tilLastName.setError(null);
        tilUsername.setError(null);
        tilEmail.setError(null);
        tilPosition.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
    }
    
    private void createStaffAccount() {
        // Show loading
        loadingDialog.show();
        btnCreateStaff.setEnabled(false);
        
        // Prepare request data
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String position = etPosition.getText().toString().trim();
        String password = etPassword.getText().toString();
        
        CreateStaffRequest request = new CreateStaffRequest(
            username, 
            TextUtils.isEmpty(email) ? null : email, 
            password, 
            firstName, 
            lastName,
            position
        );
        
        // Make API call to create staff
        Call<CreateStaffResponse> call = apiService.createStaff(request);
        call.enqueue(new Callback<CreateStaffResponse>() {
            @Override
            public void onResponse(Call<CreateStaffResponse> call, Response<CreateStaffResponse> response) {
                loadingDialog.dismiss();
                btnCreateStaff.setEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    CreateStaffResponse staffResponse = response.body();
                    if (staffResponse.isSuccess()) {
                        Toast.makeText(AddStaffActivity.this, 
                            "Staff account created successfully!", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        handleError(staffResponse.getMessage());
                    }
                } else {
                    handleError("Failed to create staff account");
                }
            }
            
            @Override
            public void onFailure(Call<CreateStaffResponse> call, Throwable t) {
                loadingDialog.dismiss();
                btnCreateStaff.setEnabled(true);
                
                Log.e(TAG, "Error creating staff account", t);
                handleError("Network error. Please try again.");
            }
        });
    }
    
    private void handleError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        
        // Check if it's a username conflict
        if (message.toLowerCase().contains("username") && message.toLowerCase().contains("exists")) {
            tilUsername.setError("This username is already taken");
            etUsername.requestFocus();
        }
    }
    
    private boolean isUserAdmin() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "admin".equals(userRole);
    }
}
