package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gov.officeseniors.models.AuthResponse;
import com.gov.officeseniors.models.RegisterRequest;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.DashboardRouter;
import android.widget.ProgressBar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    
    private static final String TAG = "RegisterActivity";
    
    // UI Components
    private EditText etFirstName, etLastName, etUsername, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private ProgressBar progressBar;
    
    // API Service
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        initViews();
        setupClickListeners();
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).create(ApiService.class);
        // Initialize progress bar (will be found in layout)
    }
    
    private void initViews() {
        etFirstName = findViewById(R.id.et_first_name);
        etLastName = findViewById(R.id.et_last_name);
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        tvLogin = findViewById(R.id.tv_login);
        progressBar = findViewById(R.id.progress_bar);
    }
    
    
    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());
        
        tvLogin.setOnClickListener(v -> {
            finish(); // Go back to login
        });
    }
    
    private void attemptRegister() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String role = "senior"; // Auto-assign senior role for self-registration
        
        // Validate input
        if (TextUtils.isEmpty(firstName)) {
            etFirstName.setError("First name is required");
            etFirstName.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(lastName)) {
            etLastName.setError("Last name is required");
            etLastName.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            etUsername.requestFocus();
            return;
        }
        
        if (username.length() < 3) {
            etUsername.setError("Username must be at least 3 characters");
            etUsername.requestFocus();
            return;
        }
        
        // Email is optional now
        if (!TextUtils.isEmpty(email) && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }
        
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }
        
        // Role validation removed - auto-assigned as "senior"
        
        // Show loading
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Creating account...", Toast.LENGTH_SHORT).show();
        btnRegister.setEnabled(false);
        
        // Create register request
        RegisterRequest registerRequest = new RegisterRequest(username, email, password, firstName, lastName, role);
        
        // Make API call
        Call<AuthResponse> call = apiService.register(registerRequest);
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    
                    if (authResponse.isSuccess() && authResponse.getData() != null) {
                        // Store username for auto-fill in login
                        String username = etUsername.getText().toString().trim();
                        
                        android.content.SharedPreferences prefs = getSharedPreferences("office_seniors_auth", MODE_PRIVATE);
                        android.content.SharedPreferences.Editor editor = prefs.edit();
                        editor.putString("last_username", username);
                        editor.apply();
                        
                        Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                        
                        // Go to login screen with auto-filled username
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        intent.putExtra("auto_fill_username", username);
                        startActivity(intent);
                        finish();
                    } else {
                        String message = authResponse.getMessage() != null ? 
                            authResponse.getMessage() : "Registration failed";
                        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();
                    }
                } else {
                    String errorMessage = "Registration failed. ";
                    if (response.code() == 404) {
                        errorMessage += "Authentication endpoints not available on server.";
                    } else {
                        errorMessage += "Please try again.";
                    }
                    Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Registration failed: " + response.code() + " " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                
                Toast.makeText(RegisterActivity.this, "Network error. Please check your connection.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "Registration error: " + t.getMessage(), t);
            }
        });
    }
    
    private void navigateToMain() {
        // Route to appropriate dashboard based on role
        String userRole = AuthHelper.getCurrentUserRole(this);
        Intent intent;
        
        switch (userRole != null ? userRole : "senior") {
            case "admin":
                intent = new Intent(RegisterActivity.this, AdminDashboardActivity.class);
                break;
            case "staff":
                // Use DashboardRouter for role-based staff routing
                intent = DashboardRouter.getAppropriateIntent(RegisterActivity.this);
                break;
            case "senior":
                intent = new Intent(RegisterActivity.this, SeniorDashboardActivity.class);
                break;
            default:
                // Unknown role - go to login
                intent = new Intent(RegisterActivity.this, LoginActivity.class);
                break;
        }
        
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
