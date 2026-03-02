package com.gov.officeseniors;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.provider.MediaStore;
import android.net.Uri;
import android.graphics.Bitmap;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.models.AssignmentResponse;
import com.gov.officeseniors.models.AuthResponse;
import com.gov.officeseniors.models.UserProfileResponse;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.AccessControlHelper;
import com.gov.officeseniors.utils.SeniorStatus;
import com.gov.officeseniors.utils.AvatarUtils;
import com.gov.officeseniors.utils.AppointmentManager;
import com.google.android.material.card.MaterialCardView;

import android.app.AlertDialog;
import android.graphics.Color;
import android.view.View;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeniorDashboardActivity extends AppCompatActivity {
    
    private static final String TAG = "SeniorDashboardActivity";
    
    // UI Components
    private TextView tvWelcomeSenior;
    private TextView tvMemberSince;
    private TextView tvProfileInfo;
    private TextView tvStatusMessage;
    private MaterialCardView cvProfileAvatar;
    private TextView tvProfileInitials;
    private CardView cardPersonalProfile;
    private CardView cardHealthRecords;
    private CardView cardBenefits;
    private CardView cardFinancialAssistance;
    private CardView cardPrograms;
    private CardView cardNotifications;
    private CardView cardMyStaff;
    private CardView cardMyAppointments;
    
    // Appointments components
    private TextView tvAppointmentsCount;
    private ImageView ivSettings;
    
    // Enhanced UI Components
    private LinearLayout statusBanner;
    private TextView tvStatusBannerMessage;
    private View statusIndicator;
    
    // Notification bell components
    private FrameLayout flNotificationBell;
    private ImageView ivNotificationBell;
    private TextView tvNotificationBadge;
    
    // Status and Access Control
    private SeniorStatus currentStatus;
    private boolean hasStaffAssignment = false;
    
    // API Service
    private ApiService apiService;
    
    // Photo upload constants
    private static final int REQUEST_CAMERA = 1001;
    private static final int REQUEST_GALLERY = 1002;
    private static final int PERMISSION_REQUEST_CAMERA = 1003;
    private static final int PERMISSION_REQUEST_STORAGE = 1004;
    
    // Photo storage
    private Uri photoUri;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_senior_dashboard);
        
        // Check if user is senior
        if (!AuthHelper.isLoggedIn(this) || !isUserSenior()) {
            redirectToLogin();
            return;
        }
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        checkSeniorStatus(); // This will handle status update and access control after server refresh
        setupClickListeners();
        loadDashboardData();
    }
    
    private void initViews() {
        tvWelcomeSenior = findViewById(R.id.tv_welcome_senior);
        tvMemberSince = findViewById(R.id.tv_member_since);
        tvProfileInfo = findViewById(R.id.tv_profile_info);
        cvProfileAvatar = findViewById(R.id.cv_profile_avatar);
        tvProfileInitials = findViewById(R.id.tv_profile_initials);
        cardPersonalProfile = findViewById(R.id.card_personal_profile);
        cardHealthRecords = findViewById(R.id.card_health_records);
        cardMyAppointments = findViewById(R.id.card_my_appointments);
        cardBenefits = findViewById(R.id.card_benefits);
        cardFinancialAssistance = findViewById(R.id.card_financial_assistance);
        cardPrograms = findViewById(R.id.card_programs);
        cardNotifications = findViewById(R.id.card_notifications);
        cardMyStaff = findViewById(R.id.card_my_staff);
        
        // Initialize appointments components
        tvAppointmentsCount = findViewById(R.id.tv_appointments_count);
        ivSettings = findViewById(R.id.iv_settings);
        
        // Enhanced UI Components
        statusBanner = findViewById(R.id.status_banner);
        tvStatusBannerMessage = findViewById(R.id.tv_status_banner_message);
        statusIndicator = findViewById(R.id.status_indicator);
        
        // Notification bell components
        flNotificationBell = findViewById(R.id.fl_notification_bell);
        ivNotificationBell = findViewById(R.id.iv_notification_bell);
        tvNotificationBadge = findViewById(R.id.tv_notification_badge);
        
        // Set welcome message
        String seniorName = AuthHelper.getUserFullName(this);
        tvWelcomeSenior.setText("Hello, " + (seniorName != null ? seniorName : "Senior") + "!");
        
        // Set up profile avatar with initials
        setupProfileAvatar();
        
        // Load and set default profile photo
        loadDefaultProfilePhoto();
    }
    
    private void setupClickListeners() {
        // Profile - always accessible
        cardPersonalProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });
        
        // Health Records - always accessible
        cardHealthRecords.setOnClickListener(v -> {
            Intent intent = new Intent(this, HealthRecordsActivity.class);
            startActivity(intent);
        });

        cardMyAppointments.setOnClickListener(v -> {
            Intent intent = new Intent(this, SeniorAppointmentsActivity.class);
            startActivity(intent);
        });
        
        // Benefits - always accessible
        cardBenefits.setOnClickListener(v -> {
            Log.d(TAG, "Benefits card clicked");
            try {
                Intent intent = new Intent(this, SeniorBenefitsActivity.class);
                Log.d(TAG, "Starting SeniorBenefitsActivity");
                startActivity(intent);
                Log.d(TAG, "SeniorBenefitsActivity started successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error starting SeniorBenefitsActivity", e);
                Toast.makeText(this, "Error opening Benefits: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        
        // Financial Assistance - always accessible
        cardFinancialAssistance.setOnClickListener(v -> {
            Log.d(TAG, "Financial Assistance card clicked");
            try {
                Intent intent = new Intent(this, SeniorFinancialAssistanceActivity.class);
                Log.d(TAG, "Starting SeniorFinancialAssistanceActivity");
                startActivity(intent);
                Log.d(TAG, "SeniorFinancialAssistanceActivity started successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error starting SeniorFinancialAssistanceActivity", e);
                Toast.makeText(this, "Error opening Financial Assistance: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        
        // Community Programs - always accessible
        cardPrograms.setOnClickListener(v -> {
            Intent intent = new Intent(this, SeniorProgramsActivity.class);
            startActivity(intent);
        });
        
        // Notifications - always accessible
        cardNotifications.setOnClickListener(v -> {
            openNotifications();
        });
        
        // Notification bell click
        flNotificationBell.setOnClickListener(v -> {
            openNotifications();
        });
        
        // My Staff - always accessible
        cardMyStaff.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyStaffActivity.class);
            startActivity(intent);
        });
        
        ivSettings.setOnClickListener(v -> showSettingsMenu());
        
        // Photo upload click listener
        cvProfileAvatar.setOnClickListener(v -> {
            showPhotoUploadOptions();
        });
    }
    
    private void loadDashboardData() {
        loadUserProfile();
        loadNotificationCount();
        loadAppointmentCount();
    }
    
    private void openNotifications() {
        Intent intent = new Intent(this, NotificationsActivity.class);
        startActivity(intent);
    }
    
    private void loadNotificationCount() {
        String token = AuthHelper.getAuthorizationHeader(this);
        if (token == null) {
            Log.w(TAG, "⚠️ No auth token for notification count");
            updateNotificationBadge(0);
            return;
        }

        Call<com.gov.officeseniors.remote.NotificationCountResponse> call = apiService.getNotificationCount(token);
        call.enqueue(new Callback<com.gov.officeseniors.remote.NotificationCountResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.remote.NotificationCountResponse> call, Response<com.gov.officeseniors.remote.NotificationCountResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.remote.NotificationCountResponse countResponse = response.body();
                    if (countResponse.isSuccess() && countResponse.getData() != null) {
                        int unreadCount = countResponse.getData().getUnread();
                        updateNotificationBadge(unreadCount);
                        Log.d(TAG, "✅ Loaded notification count: " + unreadCount + " unread");
                    } else {
                        updateNotificationBadge(0);
                    }
                } else {
                    Log.w(TAG, "⚠️ Failed to load notification count: " + response.code());
                    updateNotificationBadge(0);
                }
            }

            @Override
            public void onFailure(Call<com.gov.officeseniors.remote.NotificationCountResponse> call, Throwable t) {
                Log.e(TAG, "❌ Error loading notification count", t);
                updateNotificationBadge(0);
            }
        });
    }
    
    private void updateNotificationBadge(int unreadCount) {
        if (unreadCount > 0) {
            tvNotificationBadge.setText(String.valueOf(unreadCount > 99 ? "99+" : unreadCount));
            tvNotificationBadge.setVisibility(View.VISIBLE);
        } else {
            tvNotificationBadge.setVisibility(View.GONE);
        }
    }
    
    private void loadAppointmentCount() {
        // Get current senior ID
        int seniorId = AuthHelper.getUserId(this);
        String token = AuthHelper.getAccessToken(this);
        
        if (token == null || seniorId == 0) {
            Log.w(TAG, "No auth token or user ID available for appointment count");
            return;
        }

        Call<com.gov.officeseniors.models.AppointmentsResponse> call = apiService.getSeniorAppointments("Bearer " + token, seniorId);
        call.enqueue(new Callback<com.gov.officeseniors.models.AppointmentsResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.AppointmentsResponse> call, Response<com.gov.officeseniors.models.AppointmentsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.AppointmentsResponse appointmentsResponse = response.body();
                    
                    if (appointmentsResponse.isSuccess()) {
                        int appointmentCount = appointmentsResponse.getAppointments() != null ? 
                            appointmentsResponse.getAppointments().size() : 0;
                        updateAppointmentBadge(appointmentCount);
                        Log.d(TAG, "Loaded appointment count: " + appointmentCount);
                    } else {
                        Log.w(TAG, "Appointments API returned error: " + appointmentsResponse.getMessage());
                    }
                } else {
                    Log.w(TAG, "Failed to load appointment count: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<com.gov.officeseniors.models.AppointmentsResponse> call, Throwable t) {
                Log.e(TAG, "Error loading appointment count", t);
            }
        });
    }
    
    private void updateAppointmentBadge(int appointmentCount) {
        if (appointmentCount > 0) {
            tvAppointmentsCount.setText(String.valueOf(appointmentCount));
            tvAppointmentsCount.setVisibility(View.VISIBLE);
        } else {
            tvAppointmentsCount.setVisibility(View.GONE);
        }
    }
    
    private void loadDefaultProfilePhoto() {
        // Profile photo removed - now using initials avatar system
        Log.d(TAG, "Default profile photo not needed - using initials avatar system");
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
                        com.gov.officeseniors.models.UserProfile profile = profileResponse.getData();
                        
                        // Update personalized welcome message
                        String firstName = profile.getFirstName() != null ? profile.getFirstName() : "User";
                        tvWelcomeSenior.setText("Hello, " + firstName + "!");
                        
                        // Show profile information with better formatting
                        StringBuilder profileInfo = new StringBuilder();
                        if (profile.getAddress() != null && !profile.getAddress().isEmpty()) {
                            profileInfo.append("📍 ").append(profile.getAddress());
                        }
                        if (profile.getPhone() != null && !profile.getPhone().isEmpty()) {
                            if (profileInfo.length() > 0) profileInfo.append("\n");
                            profileInfo.append("📞 ").append(profile.getPhone());
                        }
                        tvProfileInfo.setText(profileInfo.toString());
                        
                        // Avatar is now handled by setupProfileAvatar() - no need for default image
                        
                        // Check if profile is completed
                        Log.d(TAG, "Profile completion status: " + profile.isProfileCompleted());
                        if (!profile.isProfileCompleted()) {
                            Log.d(TAG, "Profile not completed, redirecting to CompleteProfileActivity");
                            // Redirect to profile completion
                            Intent intent = new Intent(SeniorDashboardActivity.this, CompleteProfileActivity.class);
                            startActivity(intent);
                            finish();
                            return;
                        } else {
                            Log.d(TAG, "Profile is completed, showing dashboard");
                        }
                        
                        // Update status based on approval and assignment
                        updateSeniorStatus(profile.getApprovalStatus());
                        updateStatusDisplay();
                        
                        Log.d(TAG, "Profile loaded successfully for: " + firstName);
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
                // Fallback to default values
                tvMemberSince.setText("Member since 2024");
            }
        });
    }
    
    private String formatDate(String dateString) {
        // Simple date formatting - you can enhance this
        try {
            return dateString.substring(0, 10); // Extract YYYY-MM-DD
        } catch (Exception e) {
            return "Recently";
        }
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    private boolean isUserSenior() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "senior".equals(userRole);
    }
    
    private void checkSeniorStatus() {
        // First refresh user data from server, then check status
        refreshUserStatusFromServer();
    }
    
    private void updateStatusAfterServerRefresh() {
        currentStatus = AccessControlHelper.getCurrentStatus(this);
        hasStaffAssignment = AccessControlHelper.hasAssignedStaff(this);
        
        Log.d(TAG, "Current senior status: " + currentStatus.getStatusCode());
        Log.d(TAG, "Has staff assignment: " + hasStaffAssignment);
        
        // Update UI after getting fresh data
        updateStatusDisplay();
        // All sections are now always accessible - no access control needed
    }
    
    private void refreshUserStatusFromServer() {
        String token = AuthHelper.getAuthorizationHeader(this);
        if (token == null) {
            Log.w(TAG, "No auth token available for status refresh");
            return;
        }
        
        Call<AuthResponse> call = apiService.getCurrentUser();
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    if (authResponse.isSuccess() && authResponse.getData() != null) {
                        // Update stored user data with fresh server data
                        AuthHelper.saveAuthData(SeniorDashboardActivity.this, authResponse.getData());
                        
                        Log.d(TAG, "User status refreshed from server - isActive: " + 
                            authResponse.getData().getUser().isActive() + 
                            ", hasAssignment: " + authResponse.getData().getUser().hasAssignment());
                        
                        // Update status after getting fresh data
                        updateStatusAfterServerRefresh();
                        
                        // Also check assignment status
                        checkAssignmentStatus();
                    }
                } else {
                    Log.w(TAG, "Failed to refresh user status from server");
                }
            }
            
            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Log.e(TAG, "Error refreshing user status", t);
            }
        });
    }
    
    private void checkAssignmentStatus() {
        Call<AssignmentResponse> call = apiService.getMyAssignment();
        call.enqueue(new Callback<AssignmentResponse>() {
            @Override
            public void onResponse(Call<AssignmentResponse> call, Response<AssignmentResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AssignmentResponse assignmentResponse = response.body();
                    if (assignmentResponse.isSuccess()) {
                        boolean hasAssignment = assignmentResponse.hasAssignment();
                        
                        Log.d(TAG, "Assignment status from server - hasAssignment: " + hasAssignment);
                        
                        // Save assignment status to AuthHelper SharedPreferences for consistent access
                        SharedPreferences authPrefs = getSharedPreferences("office_seniors_auth", MODE_PRIVATE);
                        authPrefs.edit().putBoolean("has_assignment", hasAssignment).apply();
                        
                        if (hasAssignment && assignmentResponse.getAssignment() != null) {
                            // Update local assignment data
                            int staffId = assignmentResponse.getAssignment().getStaffId();
                            AccessControlHelper.setAssignedStaff(SeniorDashboardActivity.this, staffId);
                            
                            Log.d(TAG, "Updated assignment - staffId: " + staffId);
                        } else {
                            // Clear assignment data if no assignment
                            AccessControlHelper.clearAssignmentData(SeniorDashboardActivity.this);
                        }
                        
                        // Update UI after assignment refresh
                        runOnUiThread(() -> {
                            currentStatus = AccessControlHelper.getCurrentStatus(SeniorDashboardActivity.this);
                            updateStatusDisplay();
                            // All sections are now always accessible - no access control needed
                        });
                    }
                } else {
                    Log.w(TAG, "Failed to refresh assignment status from server");
                }
            }
            
            @Override
            public void onFailure(Call<AssignmentResponse> call, Throwable t) {
                Log.e(TAG, "Error refreshing assignment status", t);
            }
        });
    }
    
    private void updateSeniorStatus(String approvalStatus) {
        if ("pending".equals(approvalStatus)) {
            AccessControlHelper.updateStatus(this, SeniorStatus.PENDING_APPROVAL);
        } else if ("rejected".equals(approvalStatus)) {
            AccessControlHelper.updateStatus(this, SeniorStatus.REJECTED);
        } else if ("approved".equals(approvalStatus)) {
            if (AccessControlHelper.hasAssignedStaff(this)) {
                AccessControlHelper.updateStatus(this, SeniorStatus.ACTIVE_WITH_STAFF);
            } else {
                AccessControlHelper.updateStatus(this, SeniorStatus.APPROVED_NO_ASSIGNMENT);
            }
        }
        
        // Refresh current status
        currentStatus = AccessControlHelper.getCurrentStatus(this);
    }
    
    private void updateStatusDisplay() {
        switch (currentStatus) {
            case PENDING_APPROVAL:
                // Show status banner for pending approval
                statusBanner.setVisibility(View.VISIBLE);
                tvStatusBannerMessage.setText("⏳ Your registration is pending admin approval");
                
                // Update main status
                tvMemberSince.setText("⏳ Pending Admin Approval");
                tvMemberSince.setTextColor(Color.parseColor("#FF9800")); // Orange
                
                // Update status indicator
                statusIndicator.setBackgroundResource(R.drawable.circle_background_red_light);
                break;
                
            case REJECTED:
                // Show status banner for rejection
                statusBanner.setVisibility(View.VISIBLE);
                statusBanner.setBackgroundColor(Color.parseColor("#FFEBEE")); // Light red background
                tvStatusBannerMessage.setText("❌ Your registration has been declined. Please contact our office.");
                tvStatusBannerMessage.setTextColor(Color.parseColor("#C62828")); // Dark red text
                
                tvMemberSince.setText("❌ Registration Declined");
                tvMemberSince.setTextColor(Color.parseColor("#F44336")); // Red
                
                statusIndicator.setBackgroundResource(R.drawable.circle_background_red_light);
                break;
                
            case APPROVED_NO_ASSIGNMENT:
                // Show status banner for approved but no assignment
                statusBanner.setVisibility(View.VISIBLE);
                statusBanner.setBackgroundColor(Color.parseColor("#E3F2FD")); // Light blue background
                tvStatusBannerMessage.setText("✅ Approved! Awaiting staff assignment for your intake meeting.");
                tvStatusBannerMessage.setTextColor(Color.parseColor("#1976D2")); // Blue text
                
                tvMemberSince.setText("✅ Approved - Awaiting Assignment");
                tvMemberSince.setTextColor(Color.parseColor("#2196F3")); // Blue
                
                statusIndicator.setBackgroundResource(R.drawable.circle_background_blue_light);
                break;
                
            case ACTIVE_WITH_STAFF:
                // Hide status banner for active users
                statusBanner.setVisibility(View.GONE);
                
                // Show active status - all features accessible
                tvMemberSince.setText("✅ Active Account");
                tvMemberSince.setTextColor(Color.parseColor("#4CAF50")); // Green
                
                statusIndicator.setBackgroundResource(R.drawable.circle_background_success);
                break;
        }
    }
    
    private void showHealthRecordsAccessDialog(SeniorStatus status) {
        String title;
        String message;
        
        switch (status) {
            case PENDING_APPROVAL:
                title = "⏳ Pending Admin Approval";
                message = "Your registration is being reviewed by our admin team.\n\n" +
                         "Health records will be available after:\n" +
                         "• Admin approval\n" +
                         "• Staff assignment\n" +
                         "• Intake meeting\n\n" +
                         "Please wait for approval notification.";
                break;
                
            case APPROVED_NO_ASSIGNMENT:
                title = "👥 Awaiting Staff Assignment";
                message = "You've been approved! Waiting for case worker assignment.\n\n" +
                         "Health records will be added by your assigned case worker during your intake meeting.\n\n" +
                         "Please wait for staff assignment notification.";
                break;
                
            default:
                title = "Access Restricted";
                message = "Health records are not yet available.\n\n" +
                         "Please contact our office for assistance.";
                break;
        }
        
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }
    
    private void showAccessDeniedDialog(String moduleName) {
        SeniorStatus currentStatus = AccessControlHelper.getCurrentStatus(this);
        
        new AlertDialog.Builder(this)
            .setTitle("Access Restricted")
            .setMessage(currentStatus.getMessage())
            .setPositiveButton("OK", null)
            .setNeutralButton("Contact Office", (dialog, which) -> {
                showContactInfoDialog();
            })
            .show();
    }
    
    private void showContactInfoDialog() {
        SeniorStatus currentStatus = AccessControlHelper.getCurrentStatus(this);
        
        if (currentStatus == SeniorStatus.ACTIVE_WITH_STAFF) {
            // Show assigned staff contact info
            showAssignedStaffDialog();
        } else {
            // Show generic office contact
            new AlertDialog.Builder(this)
                .setTitle("Contact Information")
                .setMessage("Office of Senior Affairs\n\n" +
                           "📧 Email: seniors@gov.office\n" +
                           "📍 Address: 123 Government St.\n" +
                           "🕒 Hours: Mon-Fri 8AM-5PM\n\n" +
                           "Please wait for staff assignment to get your case worker's contact information.")
                .setPositiveButton("OK", null)
                .show();
        }
    }
    
    private void showAssignedStaffDialog() {
        // TODO: Get assigned staff info from API
        // For now, show placeholder with staff info structure
        new AlertDialog.Builder(this)
            .setTitle("Your Assigned Case Worker")
            .setMessage("👨‍⚕️ Dr. John Rodriguez\n" +
                       "🏢 Health Coordinator\n\n" +
                       "📧 john.rodriguez@office.gov\n" +
                       "📍 Office of Senior Affairs\n" +
                       "🕒 Office Hours: Mon-Fri 8AM-5PM\n\n" +
                       "Contact your case worker for:\n" +
                       "• Health record updates\n" +
                       "• Appointment scheduling\n" +
                       "• Medical information changes")
            .setPositiveButton("OK", null)
            .show();
    }
    
    private void showSettingsMenu() {
        String[] options;
        
        if (currentStatus == SeniorStatus.PENDING_APPROVAL) {
            // Limited options for pending users
            options = new String[]{"Logout"};
        } else if (currentStatus == SeniorStatus.APPROVED_NO_ASSIGNMENT) {
            // Options for approved but unassigned users
            options = new String[]{"Contact Office", "Logout"};
        } else {
            // Options for active users - removed "Contact My Case Worker" (use My Staff card instead)
            options = new String[]{"Settings", "Logout"};
        }
        
        new AlertDialog.Builder(this)
            .setTitle("Settings")
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0:
                        if (currentStatus == SeniorStatus.PENDING_APPROVAL) {
                            logout();
                        } else if (currentStatus == SeniorStatus.APPROVED_NO_ASSIGNMENT) {
                            showContactInfoDialog();
                        } else {
                            // ACTIVE_WITH_STAFF - Settings
                            Toast.makeText(this, "Settings - Coming Soon!", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    case 1:
                        logout();
                        break;
                }
            })
            .show();
    }
    
    
    private void logout() {
        AccessControlHelper.clearStatusData(this);
        AuthHelper.logout(this);
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void showPhotoUploadOptions() {
        new AlertDialog.Builder(this)
            .setTitle("Upload Your Photo")
            .setMessage("Select how you would like to add your profile photo:")
            .setPositiveButton("Take Photo", (dialog, which) -> {
                if (checkCameraPermission()) {
                    openCamera();
                } else {
                    requestCameraPermission();
                }
            })
            .setNeutralButton("Choose from Gallery", (dialog, which) -> {
                if (checkStoragePermission()) {
                    openGallery();
                } else {
                    requestStoragePermission();
                }
            })
            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
            .show();
    }
    
    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            == PackageManager.PERMISSION_GRANTED;
    }
    
    private boolean checkStoragePermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
            == PackageManager.PERMISSION_GRANTED;
    }
    
    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, 
            new String[]{Manifest.permission.CAMERA}, 
            PERMISSION_REQUEST_CAMERA);
    }
    
    private void requestStoragePermission() {
        ActivityCompat.requestPermissions(this, 
            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 
            PERMISSION_REQUEST_STORAGE);
    }
    
    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            // Create the File where the photo should go
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Log.e(TAG, "Error occurred while creating the file", ex);
                Toast.makeText(this, "Error creating photo file", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Continue only if the File was successfully created
            if (photoFile != null) {
                photoUri = FileProvider.getUriForFile(this,
                    "com.gov.officeseniors.fileprovider",
                    photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                startActivityForResult(takePictureIntent, REQUEST_CAMERA);
            }
        } else {
            Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQUEST_GALLERY);
        } else {
            Toast.makeText(this, "No gallery app available", Toast.LENGTH_SHORT).show();
        }
    }
    
    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir("Pictures");
        File image = File.createTempFile(
            imageFileName,  /* prefix */
            ".jpg",         /* suffix */
            storageDir      /* directory */
        );
        return image;
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        switch (requestCode) {
            case PERMISSION_REQUEST_CAMERA:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show();
                }
                break;
            case PERMISSION_REQUEST_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openGallery();
                } else {
                    Toast.makeText(this, "Storage permission is required to access photos", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CAMERA:
                    if (photoUri != null) {
                        // Photo functionality removed - now using initials avatar system
                        Toast.makeText(this, "Avatar uses your initials - photo upload not needed", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Photo upload skipped - using initials avatar system");
                    }
                    break;
                case REQUEST_GALLERY:
                    if (data != null && data.getData() != null) {
                        // Photo functionality removed - now using initials avatar system
                        Toast.makeText(this, "Avatar uses your initials - photo upload not needed", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Photo upload skipped - using initials avatar system");
                    }
                    break;
            }
        }
    }
    
    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Refreshing dashboard with real-time data");
        // Refresh status and data when returning to dashboard
        checkSeniorStatus(); // This will handle status update and access control after server refresh
        loadDashboardData();
        // Trigger real-time appointment refresh
        refreshAppointmentDataRealTime();
    }
    
    /**
     * Real-time appointment data refresh
     */
    private void refreshAppointmentDataRealTime() {
        Log.d(TAG, "Triggering real-time appointment data refresh");
        loadAppointmentCount(); // Refresh appointment count with latest backend data
        
        // Also trigger AppointmentManager refresh if needed
        com.gov.officeseniors.utils.AppointmentManager.getInstance(this).refreshAllAppointments();
    }
    
    /**
     * Set up the profile avatar with user initials and consistent styling
     */
    private void setupProfileAvatar() {
        // Get current user's name from AuthHelper
        String firstName = AuthHelper.getCurrentUserFirstName(this);
        String lastName = AuthHelper.getCurrentUserLastName(this);
        
        // Fallback to full name if individual names are not available
        if ((firstName == null || firstName.isEmpty()) && (lastName == null || lastName.isEmpty())) {
            String fullName = AuthHelper.getUserFullName(this);
            if (fullName != null && !fullName.isEmpty()) {
                String[] nameParts = fullName.split(" ");
                firstName = nameParts.length > 0 ? nameParts[0] : "";
                lastName = nameParts.length > 1 ? nameParts[nameParts.length - 1] : "";
            }
        }
        
        // Set up avatar using AvatarUtils for consistency
        AvatarUtils.setupAvatar(this, cvProfileAvatar, tvProfileInitials, 
                              firstName, lastName, AvatarUtils.ROLE_SENIOR);
        
        Log.d(TAG, "Profile avatar set up with initials for: " + firstName + " " + lastName);
    }
}
