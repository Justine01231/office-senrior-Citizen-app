package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.gov.officeseniors.models.UpdateSeniorRequest;
import com.gov.officeseniors.models.UpdateSeniorResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.models.Senior;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditSeniorActivity extends AppCompatActivity {
    
    private static final String TAG = "EditSeniorActivity";
    public static final String EXTRA_SENIOR = "extra_senior";
    
    // UI Components
    private MaterialToolbar toolbar;
    private TextInputEditText etFirstName;
    private TextInputEditText etLastName;
    private TextInputEditText etUsername;
    private TextInputEditText etEmail;
    private MaterialButton btnSaveChanges;
    private MaterialButton btnCancel;
    
    // Data
    private Senior senior;
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_senior);
        
        // Get senior data from intent
        senior = (Senior) getIntent().getSerializableExtra(EXTRA_SENIOR);
        if (senior == null) {
            Toast.makeText(this, "Senior data not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        setupToolbar();
        setupClickListeners();
        populateFields();
    }
    
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etFirstName = findViewById(R.id.et_first_name);
        etLastName = findViewById(R.id.et_last_name);
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        btnSaveChanges = findViewById(R.id.btn_save_changes);
        btnCancel = findViewById(R.id.btn_cancel);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Edit Senior");
        }
    }
    
    private void setupClickListeners() {
        btnSaveChanges.setOnClickListener(v -> saveChanges());
        btnCancel.setOnClickListener(v -> finish());
    }
    
    private void populateFields() {
        etFirstName.setText(senior.getFirstName());
        etLastName.setText(senior.getLastName());
        etUsername.setText(senior.getUsername());
        etEmail.setText(senior.getEmail());
    }
    
    private void saveChanges() {
        // Get updated values
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        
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
        
        // Email validation (optional field)
        if (!TextUtils.isEmpty(email) && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }
        
        // Disable button to prevent double submission
        btnSaveChanges.setEnabled(false);
        btnSaveChanges.setText("Saving...");
        
        // Create update request
        UpdateSeniorRequest updateRequest = new UpdateSeniorRequest(firstName, lastName, username, email);
        
        // Make API call
        Call<UpdateSeniorResponse> call = apiService.updateSenior(senior.getId(), updateRequest);
        call.enqueue(new Callback<UpdateSeniorResponse>() {
            @Override
            public void onResponse(Call<UpdateSeniorResponse> call, Response<UpdateSeniorResponse> response) {
                btnSaveChanges.setEnabled(true);
                btnSaveChanges.setText("Save Changes");
                
                if (response.isSuccessful() && response.body() != null) {
                    UpdateSeniorResponse updateResponse = response.body();
                    if (updateResponse.isSuccess()) {
                        Toast.makeText(EditSeniorActivity.this, "Senior updated successfully!", Toast.LENGTH_SHORT).show();
                        
                        // Update the senior object with new data
                        senior.setFirstName(firstName);
                        senior.setLastName(lastName);
                        senior.setUsername(username);
                        senior.setEmail(email);
                        
                        // Return to previous activity with success result and updated data
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("updated", true);
                        resultIntent.putExtra("updated_senior", senior);
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    } else {
                        Toast.makeText(EditSeniorActivity.this, 
                            updateResponse.getMessage() != null ? updateResponse.getMessage() : "Update failed", 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(EditSeniorActivity.this, "Failed to update senior", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<UpdateSeniorResponse> call, Throwable t) {
                btnSaveChanges.setEnabled(true);
                btnSaveChanges.setText("Save Changes");
                Toast.makeText(EditSeniorActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
