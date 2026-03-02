package com.gov.officeseniors.utils;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.gov.officeseniors.R;
import com.gov.officeseniors.api.ApiResponse;
import com.gov.officeseniors.api.BenefitsApiService;
import com.gov.officeseniors.models.BenefitApplication;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApplicationStatusManager {
    
    private static final String TAG = "ApplicationStatusManager";
    
    public interface StatusUpdateListener {
        void onStatusUpdated(BenefitApplication application, String newStatus);
    }
    
    public static void showStatusUpdateDialog(Context context, BenefitApplication application, 
                                            StatusUpdateListener listener) {
        Log.d(TAG, "🔄 Showing status update dialog for: " + application.getApplicationType());
        
        // Create dialog
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_update_application_status);
        dialog.getWindow().setLayout(
            (int) (context.getResources().getDisplayMetrics().widthPixels * 0.9),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        );
        
        // Initialize views
        TextView tvApplicationIcon = dialog.findViewById(R.id.tv_application_icon);
        TextView tvApplicationDetails = dialog.findViewById(R.id.tv_application_details);
        TextView tvCurrentStatus = dialog.findViewById(R.id.tv_current_status);
        AutoCompleteTextView spinnerNewStatus = dialog.findViewById(R.id.spinner_new_status);
        // Reason field removed to simplify workflow
        MaterialButton btnCancel = dialog.findViewById(R.id.btn_cancel);
        MaterialButton btnUpdate = dialog.findViewById(R.id.btn_update);
        
        // Set application details
        tvApplicationIcon.setText(application.getApplicationIcon());
        tvApplicationDetails.setText(application.getApplicationType() + " - " + application.getSeniorName());
        tvCurrentStatus.setText(application.getStatus());
        
        // Setup status dropdown
        setupStatusDropdown(context, spinnerNewStatus, application.getStatus());
        
        // Setup click listeners
        btnCancel.setOnClickListener(v -> {
            Log.d(TAG, "❌ Status update cancelled");
            dialog.dismiss();
        });
        
        btnUpdate.setOnClickListener(v -> {
            String newStatus = spinnerNewStatus.getText().toString().trim();

            if (!validateStatusUpdate(context, application.getStatus(), newStatus)) {
                return;
            }

            // Call backend to persist the status change
            sendStatusUpdateToBackend(context, application, newStatus, new StatusUpdateListener() {
                @Override
                public void onStatusUpdated(BenefitApplication updatedApplication, String statusFromServer) {
                    // Apply the change locally once backend confirms
                    updateApplicationStatus(updatedApplication, statusFromServer);
                    listener.onStatusUpdated(updatedApplication, statusFromServer);

                    dialog.dismiss();

                    Toast.makeText(context,
                            "Application status updated to " + statusFromServer,
                            Toast.LENGTH_SHORT).show();

                    Log.d(TAG, "✅ Status updated (server + local): " + application.getStatus() + " → " + statusFromServer);
                }
            });
        });
        
        dialog.show();
    }
    
    private static void setupStatusDropdown(Context context, AutoCompleteTextView spinner, String currentStatus) {
        Log.d(TAG, "🔧 Setting up status dropdown for current status: " + currentStatus);
        
        // Get available status transitions
        List<String> availableStatuses = getAvailableStatusTransitions(currentStatus);
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            context, android.R.layout.simple_dropdown_item_1line, availableStatuses);
        spinner.setAdapter(adapter);
        
        Log.d(TAG, "📋 Available status transitions: " + availableStatuses);
    }
    
    private static List<String> getAvailableStatusTransitions(String currentStatus) {
        List<String> transitions = new ArrayList<>();
        
        switch (currentStatus.toLowerCase()) {
            case "pending":
            case "submitted":
                transitions.addAll(Arrays.asList(
                    "Under Review",
                    "Incomplete", 
                    "Approved",
                    "Rejected"
                ));
                break;
                
            case "under review":
                transitions.addAll(Arrays.asList(
                    "Approved",
                    "Rejected",
                    "Incomplete",
                    "Pending"
                ));
                break;
                
            case "incomplete":
                transitions.addAll(Arrays.asList(
                    "Pending",
                    "Under Review",
                    "Rejected"
                ));
                break;
                
            case "approved":
                transitions.addAll(Arrays.asList(
                    "Active",
                    "Suspended",
                    "Expired"
                ));
                break;
                
            case "rejected":
                transitions.addAll(Arrays.asList(
                    "Pending",
                    "Under Review"
                ));
                break;
                
            case "active":
                transitions.addAll(Arrays.asList(
                    "Suspended",
                    "Expired",
                    "Cancelled"
                ));
                break;
                
            case "suspended":
                transitions.addAll(Arrays.asList(
                    "Active",
                    "Cancelled",
                    "Expired"
                ));
                break;
                
            default:
                // Default transitions for any status
                transitions.addAll(Arrays.asList(
                    "Pending",
                    "Under Review",
                    "Approved",
                    "Rejected",
                    "Active",
                    "Suspended",
                    "Expired"
                ));
                break;
        }
        
        return transitions;
    }
    
    private static boolean validateStatusUpdate(Context context, String currentStatus, String newStatus) {
        if (newStatus.isEmpty()) {
            Toast.makeText(context, "Please select a new status", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (currentStatus.equalsIgnoreCase(newStatus)) {
            Toast.makeText(context, "New status must be different from current status", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    private static void updateApplicationStatus(BenefitApplication application, String newStatus) {
        Log.d(TAG, "💾 Applying application status update locally");
        Log.d(TAG, "📋 Application: " + application.getApplicationType());
        Log.d(TAG, "👤 Senior: " + application.getSeniorName());
        Log.d(TAG, "🔄 Status: " + application.getStatus() + " → " + newStatus);
        
        // Update the application object
        application.setStatus(newStatus);
        
        // Update timestamps based on status
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        switch (newStatus.toLowerCase()) {
            case "approved":
                if (application.getActualDecisionDate() == null) {
                    application.setActualDecisionDate(currentDate);
                }
                break;
                
            case "rejected":
                if (application.getActualDecisionDate() == null) {
                    application.setActualDecisionDate(currentDate);
                }
                application.setRejectionReason("Application rejected");
                break;
                
            case "under review":
                // Could set review start date here
                break;
        }
        
        Log.d(TAG, "✅ Application status updated locally");
    }

    private static void sendStatusUpdateToBackend(
            Context context,
            BenefitApplication application,
            String newStatus,
            StatusUpdateListener callback
    ) {
        Log.d(TAG, "🌐 Sending status update to backend");

        BenefitsApiService apiService = com.gov.officeseniors.utils.ApiClient
                .getClient()
                .create(BenefitsApiService.class);

        int id;
        try {
            id = Integer.parseInt(application.getId());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid application ID: " + application.getId(), e);
            Toast.makeText(context, "Invalid application ID", Toast.LENGTH_SHORT).show();
            return;
        }

        BenefitsApiService.UpdateStatusRequest request =
                new BenefitsApiService.UpdateStatusRequest(newStatus, null);

        Call<ApiResponse<BenefitApplication>> call = apiService.updateApplicationStatus(id, request);
        call.enqueue(new Callback<ApiResponse<BenefitApplication>>() {
            @Override
            public void onResponse(Call<ApiResponse<BenefitApplication>> call,
                                   Response<ApiResponse<BenefitApplication>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Log.d(TAG, "✅ Backend status update succeeded");
                    // Use the local object but propagate server-confirmed values
                    callback.onStatusUpdated(application, newStatus);
                } else {
                    Log.e(TAG, "❌ Backend status update failed: " + response.code() + " - " + response.message());
                    Toast.makeText(context,
                            "Failed to update status on server",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<BenefitApplication>> call, Throwable t) {
                Log.e(TAG, "❌ Backend status update error", t);
                Toast.makeText(context,
                        "Network error while updating status",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    public static String getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case "approved":
            case "active":
                return "#4CAF50"; // Green
            case "pending":
            case "submitted":
            case "under review":
                return "#FF9800"; // Orange
            case "rejected":
            case "denied":
            case "cancelled":
                return "#F44336"; // Red
            case "incomplete":
                return "#9C27B0"; // Purple
            case "suspended":
            case "expired":
                return "#9E9E9E"; // Gray
            default:
                return "#2196F3"; // Blue
        }
    }
    
    public static String getStatusDescription(String status) {
        switch (status.toLowerCase()) {
            case "pending":
                return "Application submitted and waiting for review";
            case "under review":
                return "Application is being reviewed by staff";
            case "incomplete":
                return "Additional documents or information required";
            case "approved":
                return "Application has been approved";
            case "rejected":
                return "Application has been rejected";
            case "active":
                return "Benefit is currently active";
            case "suspended":
                return "Benefit has been temporarily suspended";
            case "expired":
                return "Benefit has expired and needs renewal";
            case "cancelled":
                return "Application or benefit has been cancelled";
            default:
                return "Status information not available";
        }
    }
}
