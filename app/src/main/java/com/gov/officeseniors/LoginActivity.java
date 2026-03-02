package com.gov.officeseniors;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.gov.officeseniors.models.AuthResponse;
import com.gov.officeseniors.models.LoginRequest;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.DashboardRouter;
import android.widget.ProgressBar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    
    private static final String TAG = "LoginActivity";
    
    // UI Components
    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword;
    private ProgressBar progressBar;
    
    // API Service
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        // Check if user is already logged in
        if (AuthHelper.isLoggedIn(this)) {
            navigateToMain();
            return;
        }
        
        initViews();
        setupClickListeners();
        setupBackPressedCallback();
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).create(ApiService.class);
        // Initialize progress bar (will be found in layout)
    }
    
    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        progressBar = findViewById(R.id.progress_bar);
        
        // Auto-fill username from registration or last login
        loadLastUsername();
        
        // Check for auto-fill from registration
        String autoFillUsername = getIntent().getStringExtra("auto_fill_username");
        if (autoFillUsername != null) {
            etUsername.setText(autoFillUsername);
        }
    }
    
    private void loadLastUsername() {
        SharedPreferences prefs = getSharedPreferences("office_seniors_auth", MODE_PRIVATE);
        String lastUsername = prefs.getString("last_username", "");
        if (!lastUsername.isEmpty()) {
            etUsername.setText(lastUsername);
        }
    }
    
    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());
        
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
        
        tvForgotPassword.setOnClickListener(v -> {
            Toast.makeText(this, "Forgot password feature coming soon", Toast.LENGTH_SHORT).show();
        });
    }
    
    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        // Validate input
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
        
        // Show loading
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Logging in...", Toast.LENGTH_SHORT).show();
        btnLogin.setEnabled(false);
        
        // Create login request
        LoginRequest loginRequest = new LoginRequest(username, password);
        
        // Make API call
        Call<AuthResponse> call = apiService.login(loginRequest);
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    
                    if (authResponse.isSuccess() && authResponse.getData() != null) {
                        // Save auth data
                        AuthHelper.saveAuthData(LoginActivity.this, authResponse.getData());
                        
                        // Store last username for convenience (no password storage)
                        SharedPreferences prefs = getSharedPreferences("office_seniors_auth", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putString("last_username", username);
                        editor.apply();
                        
                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    } else {
                        String message = authResponse.getMessage() != null ? 
                            authResponse.getMessage() : "Login failed";
                        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                    }
                } else {
                    // Try to parse error response body for specific error message
                    String errorMessage = "Login failed. Please try again.";
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.d(TAG, "Error response body: " + errorBody);
                            
                            // Parse JSON error response
                            com.google.gson.Gson gson = new com.google.gson.Gson();
                            AuthResponse errorResponse = gson.fromJson(errorBody, AuthResponse.class);
                            if (errorResponse != null && errorResponse.getMessage() != null) {
                                errorMessage = errorResponse.getMessage();
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to parse error response", e);
                    }
                    
                    Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Login failed: " + response.code() + " " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                
                Toast.makeText(LoginActivity.this, "Network error. Please check your connection.", Toast.LENGTH_LONG).show();
                Log.e(TAG, "Login error: " + t.getMessage(), t);
            }
        });
    }
    
    private void navigateToMain() {
        // Use DashboardRouter for role-based navigation
        String userRole = AuthHelper.getCurrentUserRole(this);
        String userPosition = AuthHelper.getCurrentUserPosition(this);
        
        Log.d(TAG, "Navigating to dashboard - Role: " + userRole + ", Position: " + userPosition);
        
        // Use DashboardRouter to navigate to appropriate dashboard
        DashboardRouter.navigateToAppropriateActivity(this);
        finish();
    }
    
    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Disable back button on login screen
                moveTaskToBack(true);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }
}
