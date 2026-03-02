package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.adapters.MySeniorsAdapter;
import com.gov.officeseniors.models.AssignedSeniorsResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.RoleThemeHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddHealthRecordActivity extends AppCompatActivity {
    
    private static final String TAG = "AddHealthRecord";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private TextView tvInstructions;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView rvSeniors;
    private LinearLayout layoutEmptyState;
    private TextView tvEmptyMessage;
    
    // Data
    private ApiService apiService;
    private MySeniorsAdapter mySeniorsAdapter;
    private List<AssignedSeniorsResponse.AssignedSenior> assignedSeniors;
    private int currentStaffId;
    
    // Theme context
    private String roleTheme = null;
    private String roleDisplayName = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_health_record);
        
        // Check if user is staff
        if (!AuthHelper.isLoggedIn(this) || !isUserStaff()) {
            finish();
            return;
        }
        
        currentStaffId = AuthHelper.getCurrentUserId(this);
        
        // Get role theme from intent
        Intent intent = getIntent();
        if (intent != null) {
            roleTheme = intent.getStringExtra("role_theme");
            roleDisplayName = intent.getStringExtra("role_display_name");
        }
        
        // If no role theme provided, try to get from current user position
        if (roleTheme == null) {
            String userPosition = AuthHelper.getCurrentUserPosition(this);
            roleTheme = RoleThemeHelper.getRoleThemeFromPosition(userPosition);
        }
        
        initViews();
        applyRoleTheme();
        setupRecyclerView();
        setupClickListeners();
        loadAssignedSeniors();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvSubtitle = findViewById(R.id.tv_subtitle);
        tvInstructions = findViewById(R.id.tv_instructions);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        rvSeniors = findViewById(R.id.rv_seniors);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        
        tvTitle.setText("Add Health Record");
        tvSubtitle.setText("Select a senior to add health record");
        tvInstructions.setText("Choose from your assigned seniors below:");
        
        apiService = RetrofitClient.getInstance(this).getApiService();
        assignedSeniors = new ArrayList<>();
    }
    
    private void setupRecyclerView() {
        mySeniorsAdapter = new MySeniorsAdapter(assignedSeniors, roleTheme, new MySeniorsAdapter.OnSeniorClickListener() {
            @Override
            public void onSeniorClick(AssignedSeniorsResponse.AssignedSenior senior) {
                navigateToAddHealthRecordForm(senior);
            }
            
            @Override
            public void onAddHealthRecord(AssignedSeniorsResponse.AssignedSenior senior) {
                navigateToAddHealthRecordForm(senior);
            }
        }, true); // Show Add Health Record button for quick access to add records for each senior
        
        rvSeniors.setLayoutManager(new LinearLayoutManager(this));
        rvSeniors.setAdapter(mySeniorsAdapter);
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        swipeRefreshLayout.setOnRefreshListener(this::loadAssignedSeniors);
    }
    
    /**
     * Apply consistent blue theme to Add Health Record (matches dashboard design)
     */
    private void applyRoleTheme() {
        Log.d(TAG, "Applying consistent blue theme for Add Health Record");
        
        // Use consistent blue color (matching dashboard design)
        int blueColor = ContextCompat.getColor(this, R.color.primary);
        int lightBlue = ContextCompat.getColor(this, R.color.primary_light);
        int darkBlue = ContextCompat.getColor(this, R.color.primary_dark);
        
        // Apply blue theme to header layout
        View headerLayout = findViewById(R.id.header_layout);
        if (headerLayout != null) {
            headerLayout.setBackgroundColor(blueColor);
        }
        
        // Apply white text for visibility on blue background
        if (tvTitle != null) {
            tvTitle.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply white text to subtitle
        if (tvSubtitle != null) {
            tvSubtitle.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            tvSubtitle.setAlpha(0.9f);
        }
        
        // Apply white tint to back button
        if (ivBack != null) {
            ivBack.setColorFilter(ContextCompat.getColor(this, android.R.color.white));
        }
        
        // Apply blue theme to swipe refresh
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setColorSchemeColors(
                blueColor,
                lightBlue,
                darkBlue
            );
        }
        
        Log.d(TAG, "Consistent blue theme applied successfully for Add Health Record");
    }
    
    private void loadAssignedSeniors() {
        swipeRefreshLayout.setRefreshing(true);
        
        Call<AssignedSeniorsResponse> call = apiService.getAssignedSeniors(
            AuthHelper.getAuthorizationHeader(this)
        );
        
        call.enqueue(new Callback<AssignedSeniorsResponse>() {
            @Override
            public void onResponse(Call<AssignedSeniorsResponse> call, Response<AssignedSeniorsResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    AssignedSeniorsResponse assignedSeniorsResponse = response.body();
                    
                    if (assignedSeniorsResponse.isSuccess()) {
                        assignedSeniors.clear();
                        if (assignedSeniorsResponse.getSeniors() != null) {
                            assignedSeniors.addAll(assignedSeniorsResponse.getSeniors());
                        }
                        mySeniorsAdapter.notifyDataSetChanged();
                        
                        if (assignedSeniors.isEmpty()) {
                            showEmptyState("No assigned seniors found.\nContact your administrator.");
                        } else {
                            showSeniorsList();
                        }
                    } else {
                        showError("Failed to load assigned seniors: " + assignedSeniorsResponse.getMessage());
                    }
                } else {
                    showError("Failed to load assigned seniors. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<AssignedSeniorsResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "Error loading assigned seniors", t);
                showError("Network error. Please check your connection.");
            }
        });
    }
    
    private void showEmptyState(String message) {
        layoutEmptyState.setVisibility(View.VISIBLE);
        rvSeniors.setVisibility(View.GONE);
        tvEmptyMessage.setText(message);
    }
    
    private void showSeniorsList() {
        layoutEmptyState.setVisibility(View.GONE);
        rvSeniors.setVisibility(View.VISIBLE);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    private void navigateToAddHealthRecordForm(AssignedSeniorsResponse.AssignedSenior senior) {
        Intent intent = new Intent(this, AddEditHealthRecordActivity.class);
        intent.putExtra("senior_id", senior.getSeniorId());
        intent.putExtra("senior_name", senior.getFirstName() + " " + senior.getLastName());
        intent.putExtra("action_mode", "add");
        intent.putExtra("staff_mode", true);
        startActivity(intent);
        
        // Close this activity after selection
        finish();
    }
    
    private boolean isUserStaff() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "staff".equals(userRole);
    }
}
