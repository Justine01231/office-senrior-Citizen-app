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
import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.models.UserProfile;
import com.gov.officeseniors.models.UserProfileResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StaffSeniorDetailsActivity extends AppCompatActivity {
    
    private static final String TAG = "StaffSeniorDetails";
    public static final String EXTRA_SENIOR_ID = "senior_id";
    public static final String EXTRA_SENIOR_NAME = "senior_name";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvToolbarTitle;
    private ImageView ivProfileAvatar;
    private TextView tvSeniorName;
    private TextView tvSeniorAge;
    private TextView tvMemberSince;
    private TextView tvApprovalStatus;
    
    // Personal Information Card
    private MaterialCardView cardPersonalInfo;
    private TextView tvFirstName;
    private TextView tvLastName;
    private TextView tvDateOfBirth;
    private TextView tvGender;
    
    // Contact Information Card
    private MaterialCardView cardContactInfo;
    private TextView tvPhone;
    private TextView tvEmail;
    private TextView tvAddress;
    
    // Emergency Contact Card
    private MaterialCardView cardEmergencyContact;
    private TextView tvEmergencyName;
    private TextView tvEmergencyPhone;
    
    // Assignment Information Card
    private MaterialCardView cardAssignmentInfo;
    private TextView tvAssignedDate;
    private TextView tvAssignedBy;
    private TextView tvStaffName;
    
    // No action buttons needed - keeping it clean
    
    // Data
    private int seniorId;
    private String seniorName;
    private String seniorFirstName;
    private String seniorLastName;
    private String seniorPhone;
    private String seniorEmail;
    private String seniorAddress;
    private String seniorDateOfBirth;
    private String seniorStatus;
    private int assignmentId;
    private String assignedAt;
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_senior_details);
        
        // Get data from intent
        seniorId = getIntent().getIntExtra(EXTRA_SENIOR_ID, -1);
        seniorName = getIntent().getStringExtra(EXTRA_SENIOR_NAME);
        seniorFirstName = getIntent().getStringExtra("senior_first_name");
        seniorLastName = getIntent().getStringExtra("senior_last_name");
        seniorPhone = getIntent().getStringExtra("senior_phone");
        seniorEmail = getIntent().getStringExtra("senior_email");
        seniorAddress = getIntent().getStringExtra("senior_address");
        seniorDateOfBirth = getIntent().getStringExtra("senior_date_of_birth");
        seniorStatus = getIntent().getStringExtra("senior_status");
        assignmentId = getIntent().getIntExtra("assignment_id", -1);
        assignedAt = getIntent().getStringExtra("assigned_at");
        
        if (seniorId == -1) {
            Toast.makeText(this, "Senior information not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        setupClickListeners();
        fetchSeniorProfile();
        displaySeniorInfo();
    }
    
    private void initViews() {
        // Toolbar
        ivBack = findViewById(R.id.iv_back);
        tvToolbarTitle = findViewById(R.id.tv_toolbar_title);
        
        // Profile Header
        ivProfileAvatar = findViewById(R.id.iv_profile_avatar);
        tvSeniorName = findViewById(R.id.tv_senior_name);
        tvSeniorAge = findViewById(R.id.tv_senior_age);
        tvMemberSince = findViewById(R.id.tv_member_since);
        tvApprovalStatus = findViewById(R.id.tv_approval_status);
        
        // Information Cards
        cardPersonalInfo = findViewById(R.id.card_personal_info);
        tvFirstName = findViewById(R.id.tv_first_name);
        tvLastName = findViewById(R.id.tv_last_name);
        tvDateOfBirth = findViewById(R.id.tv_date_of_birth);
        tvGender = findViewById(R.id.tv_gender);
        
        cardContactInfo = findViewById(R.id.card_contact_info);
        tvPhone = findViewById(R.id.tv_phone);
        tvEmail = findViewById(R.id.tv_email);
        tvAddress = findViewById(R.id.tv_address);
        
        cardEmergencyContact = findViewById(R.id.card_emergency_contact);
        tvEmergencyName = findViewById(R.id.tv_emergency_name);
        tvEmergencyPhone = findViewById(R.id.tv_emergency_phone);
        
        cardAssignmentInfo = findViewById(R.id.card_assignment_info);
        tvAssignedDate = findViewById(R.id.tv_assigned_date);
        tvAssignedBy = findViewById(R.id.tv_assigned_by);
        tvStaffName = findViewById(R.id.tv_staff_name);
        
        // No action buttons - clean senior details view
        
        // Set toolbar title
        tvToolbarTitle.setText("Senior Details");
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        // Clean senior details - no action buttons needed
    }
    
    
    private void loadSeniorDetails() {
        // This would load senior details from server if we only have seniorId
        // For now, we'll use the assignedSenior data
        Log.d(TAG, "Loading senior details for ID: " + seniorId);
    }
    
    private void displaySeniorInfo() {
        // Display name and basic info
        String fullName = seniorFirstName + " " + seniorLastName;
        tvSeniorName.setText(fullName);
        
        // Calculate and display age
        if (seniorDateOfBirth != null && !seniorDateOfBirth.isEmpty()) {
            int age = calculateAge(seniorDateOfBirth);
            if (age > 0) {
                tvSeniorAge.setText(age + " years old");
            } else {
                tvSeniorAge.setText("Age unknown");
            }
        } else {
            tvSeniorAge.setText("Age unknown");
        }
        
        // Member since (use assigned date as fallback)
        if (assignedAt != null) {
            tvMemberSince.setText("👥 Assigned: " + formatDate(assignedAt));
        } else {
            tvMemberSince.setText("👥 Recently assigned");
        }
        
        // Status
        tvApprovalStatus.setText("✅ Active Senior");
        
        // Personal Information
        tvFirstName.setText(seniorFirstName != null ? seniorFirstName : "Not provided");
        tvLastName.setText(seniorLastName != null ? seniorLastName : "Not provided");
        tvDateOfBirth.setText(seniorDateOfBirth != null ? 
            formatDate(seniorDateOfBirth) : "Not provided");
        tvGender.setText("Not specified"); // This field might not be available
        
        // Contact Information
        tvPhone.setText(seniorPhone != null && !seniorPhone.isEmpty() ? 
            formatPhoneNumber(seniorPhone) : "Not provided");
        tvEmail.setText(seniorEmail != null && !seniorEmail.isEmpty() ? 
            seniorEmail : "Not provided");
        tvAddress.setText(seniorAddress != null && !seniorAddress.isEmpty() ? 
            seniorAddress : "Not provided");
        
        // Emergency Contact will be populated by fetchSeniorProfile()
        tvEmergencyName.setText("Loading...");
        tvEmergencyPhone.setText("Loading...");
        
        // Assignment Information
        tvAssignedDate.setText(assignedAt != null ? 
            formatDate(assignedAt) : "Unknown");
        tvAssignedBy.setText("System Administrator"); // This info might not be available
        
        // Get current staff name from AuthHelper
        String staffName = AuthHelper.getCurrentUserFirstName(this) + " " + AuthHelper.getCurrentUserLastName(this);
        tvStaffName.setText(staffName);
    }
    
    private String formatDate(String dateString) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            Date date = inputFormat.parse(dateString);
            return date != null ? outputFormat.format(date) : dateString;
        } catch (ParseException e) {
            return dateString;
        }
    }
    
    private String formatPhoneNumber(String phone) {
        if (phone != null && phone.length() == 11 && phone.startsWith("09")) {
            // Format Philippine mobile: 09123456789 -> (091) 234-56789
            return "(" + phone.substring(0, 3) + ") " + 
                   phone.substring(3, 6) + "-" + phone.substring(6);
        }
        return phone;
    }
    
    private int calculateAge(String dateOfBirth) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date birthDate = sdf.parse(dateOfBirth);
            if (birthDate != null) {
                Calendar birth = Calendar.getInstance();
                birth.setTime(birthDate);
                Calendar today = Calendar.getInstance();
                
                int age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR);
                if (today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
                    age--;
                }
                return age;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    private int getSeniorId() {
        return seniorId;
    }
    
    private String getSeniorName() {
        return seniorName != null ? seniorName : "Senior";
    }
    
    private void fetchSeniorProfile() {
        Log.d(TAG, "Fetching senior profile for ID: " + seniorId);
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Log.e(TAG, "No auth token found");
            updateEmergencyContactUI("Not available", "Not available");
            return;
        }
        
        Call<UserProfileResponse> call = apiService.getSeniorProfile(seniorId);
        call.enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileResponse profileResponse = response.body();
                    if (profileResponse.isSuccess() && profileResponse.getData() != null) {
                        Log.d(TAG, "✅ Senior profile fetched successfully");
                        updateUIWithProfileData(profileResponse.getData());
                    } else {
                        Log.e(TAG, "❌ Profile fetch failed: " + profileResponse.getMessage());
                        updateEmergencyContactUI("Not available", "Not available");
                    }
                } else {
                    Log.e(TAG, "❌ Profile fetch error: " + response.code() + " - " + response.message());
                    updateEmergencyContactUI("Not available", "Not available");
                }
            }
            
            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                Log.e(TAG, "❌ Profile fetch network error: " + t.getMessage());
                updateEmergencyContactUI("Not available", "Not available");
            }
        });
    }
    
    private void updateUIWithProfileData(UserProfile profile) {
        // Update emergency contact information
        String emergencyName = profile.getEmergencyContactName();
        String emergencyPhone = profile.getEmergencyContactPhone();
        
        updateEmergencyContactUI(
            emergencyName != null && !emergencyName.isEmpty() ? emergencyName : "Not provided",
            emergencyPhone != null && !emergencyPhone.isEmpty() ? formatPhoneNumber(emergencyPhone) : "Not provided"
        );
        
        // Update gender if available
        String gender = profile.getGender();
        if (gender != null && !gender.isEmpty()) {
            tvGender.setText(gender);
        }
        
        Log.d(TAG, "✅ UI updated with profile data - Emergency Contact: " + emergencyName + ", " + emergencyPhone);
    }
    
    private void updateEmergencyContactUI(String name, String phone) {
        tvEmergencyName.setText(name);
        tvEmergencyPhone.setText(phone);
    }
}
