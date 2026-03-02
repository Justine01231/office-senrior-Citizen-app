package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.gov.officeseniors.models.StatusUpdateRequest;
import com.gov.officeseniors.models.UpdateSeniorResponse;
import com.gov.officeseniors.models.UpdateSeniorRequest;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.DeleteResponse;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.models.Senior;

import java.text.SimpleDateFormat;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeniorDetailsActivity extends AppCompatActivity {
    
    private static final String TAG = "SeniorDetailsActivity";
    public static final String EXTRA_SENIOR = "extra_senior";
    
    // UI Components
    private MaterialToolbar toolbar;
    private ImageView ivProfile;
    private TextView tvName;
    private TextView tvUsername;
    private TextView tvEmail;
    private TextView tvJoinDate;
    private TextView tvStatus;
    private MaterialCardView cardPersonalInfo;
    private MaterialCardView cardContactInfo;
    private SwitchMaterial switchActiveStatus;
    private MaterialButton btnEditSenior;
    private MaterialButton btnDeleteSenior;
    
    private Senior senior;
    private ApiService apiService;
    
    private static final int EDIT_SENIOR_REQUEST = 1001;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_senior_details);
        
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
        displaySeniorInfo();
    }
    
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        ivProfile = findViewById(R.id.iv_profile);
        tvName = findViewById(R.id.tv_name);
        tvUsername = findViewById(R.id.tv_username);
        tvEmail = findViewById(R.id.tv_email);
        tvJoinDate = findViewById(R.id.tv_join_date);
        switchActiveStatus = findViewById(R.id.switch_active_status);
        cardPersonalInfo = findViewById(R.id.card_personal_info);
        cardContactInfo = findViewById(R.id.card_contact_info);
        btnEditSenior = findViewById(R.id.btn_edit_senior);
        btnDeleteSenior = findViewById(R.id.btn_delete_senior);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Senior Details");
        }
    }
    
    private void setupClickListeners() {
        btnEditSenior.setOnClickListener(v -> {
            // Navigate to edit senior activity
            Intent intent = new Intent(this, EditSeniorActivity.class);
            intent.putExtra(EditSeniorActivity.EXTRA_SENIOR, senior);
            startActivityForResult(intent, EDIT_SENIOR_REQUEST);
        });
        
        btnDeleteSenior.setOnClickListener(v -> {
            showDeleteConfirmationDialog();
        });
        
        // Switch listener is now set in displaySeniorInfo() to avoid conflicts
    }
    
    private void displaySeniorInfo() {
        // Display basic info
        String fullName = senior.getFirstName() + " " + senior.getLastName();
        tvName.setText(fullName);
        tvUsername.setText("@" + senior.getUsername());
        tvEmail.setText(senior.getEmail() != null ? senior.getEmail() : "No email provided");
        
        // Format join date
        if (senior.getCreatedAt() != null) {
            tvJoinDate.setText("Joined: " + senior.getCreatedAt());
        } else {
            tvJoinDate.setText("Joined: Recently");
        }
        
        // Set status toggle based on senior's actual active status
        // Temporarily remove listener to prevent triggering API calls during initialization
        switchActiveStatus.setOnCheckedChangeListener(null);
        switchActiveStatus.setChecked(senior.isActive());
        // Re-attach the listener
        switchActiveStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateSeniorStatus(isChecked);
        });
        
        // Set profile image (placeholder for now)
        ivProfile.setImageResource(R.drawable.ic_person);
    }
    
    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Senior")
                .setMessage("Are you sure you want to delete " + senior.getFirstName() + " " + senior.getLastName() + "? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteSenior();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void deleteSenior() {
        // Show loading state
        btnDeleteSenior.setEnabled(false);
        btnDeleteSenior.setText("Deleting...");
        
        // Make API call to delete senior
        Call<DeleteResponse> call = apiService.deleteSenior(senior.getId());
        call.enqueue(new Callback<DeleteResponse>() {
            @Override
            public void onResponse(Call<DeleteResponse> call, Response<DeleteResponse> response) {
                btnDeleteSenior.setEnabled(true);
                btnDeleteSenior.setText("Delete");
                
                if (response.isSuccessful() && response.body() != null) {
                    DeleteResponse deleteResponse = response.body();
                    if (deleteResponse.isSuccess()) {
                        Toast.makeText(SeniorDetailsActivity.this, "Senior deleted successfully", Toast.LENGTH_SHORT).show();
                        
                        // Return to previous activity with result
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("deleted", true);
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    } else {
                        Toast.makeText(SeniorDetailsActivity.this, 
                            deleteResponse.getMessage() != null ? deleteResponse.getMessage() : "Delete failed", 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Handle HTTP error responses
                    String errorMessage = "Failed to delete senior";
                    if (response.code() == 500) {
                        errorMessage = "Server error: Senior not found or already deleted";
                    } else if (response.code() == 404) {
                        errorMessage = "Senior not found";
                    }
                    Toast.makeText(SeniorDetailsActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }
            
            @Override
            public void onFailure(Call<DeleteResponse> call, Throwable t) {
                btnDeleteSenior.setEnabled(true);
                btnDeleteSenior.setText("Delete");
                Toast.makeText(SeniorDetailsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void updateSeniorStatus(boolean isActive) {
        // Add debugging
        android.util.Log.d(TAG, "Updating senior status to: " + isActive + " for senior ID: " + senior.getId());
        
        // Create status update request
        StatusUpdateRequest statusRequest = new StatusUpdateRequest(isActive);
        
        // Make API call to update status
        Call<UpdateSeniorResponse> call = apiService.updateSeniorStatus(senior.getId(), statusRequest);
        call.enqueue(new Callback<UpdateSeniorResponse>() {
            @Override
            public void onResponse(Call<UpdateSeniorResponse> call, Response<UpdateSeniorResponse> response) {
                android.util.Log.d(TAG, "API Response - Code: " + response.code() + ", Success: " + response.isSuccessful());
                if (response.body() != null) {
                    android.util.Log.d(TAG, "Response body success: " + response.body().isSuccess());
                }
                
                if (response.isSuccessful() && response.body() != null) {
                    UpdateSeniorResponse updateResponse = response.body();
                    if (updateResponse.isSuccess()) {
                        // Update local senior object
                        senior.setActive(isActive);
                        
                        String statusText = isActive ? "activated" : "deactivated";
                        Toast.makeText(SeniorDetailsActivity.this, 
                            "Senior " + statusText + " successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        // Revert switch if API call failed (disable listener to prevent loop)
                        switchActiveStatus.setOnCheckedChangeListener(null);
                        switchActiveStatus.setChecked(!isActive);
                        switchActiveStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                            updateSeniorStatus(isChecked);
                        });
                        Toast.makeText(SeniorDetailsActivity.this, 
                            updateResponse.getMessage() != null ? updateResponse.getMessage() : "Status update failed", 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Revert switch if API call failed (disable listener to prevent loop)
                    switchActiveStatus.setOnCheckedChangeListener(null);
                    switchActiveStatus.setChecked(!isActive);
                    switchActiveStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        updateSeniorStatus(isChecked);
                    });
                    Toast.makeText(SeniorDetailsActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<UpdateSeniorResponse> call, Throwable t) {
                android.util.Log.e(TAG, "API Call Failed: " + t.getMessage(), t);
                // Revert switch if API call failed (disable listener to prevent loop)
                switchActiveStatus.setOnCheckedChangeListener(null);
                switchActiveStatus.setChecked(!isActive);
                switchActiveStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    updateSeniorStatus(isChecked);
                });
                Toast.makeText(SeniorDetailsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == EDIT_SENIOR_REQUEST && resultCode == RESULT_OK) {
            if (data != null && data.getBooleanExtra("updated", false)) {
                // Get updated senior data from intent
                Senior updatedSenior = (Senior) data.getSerializableExtra("updated_senior");
                if (updatedSenior != null) {
                    // Update the current senior object with new data
                    senior = updatedSenior;
                    // Refresh the UI with updated data
                    displaySeniorInfo();
                    Toast.makeText(this, "Senior updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    // Fallback: finish to refresh parent list
                    Toast.makeText(this, "Senior updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_senior_details, menu);
        return true;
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
