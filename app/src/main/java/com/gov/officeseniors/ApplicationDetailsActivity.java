package com.gov.officeseniors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.api.ApiResponse;
import com.gov.officeseniors.api.BenefitsApiService;
import com.gov.officeseniors.models.BenefitApplication;
import com.gov.officeseniors.utils.ApiClient;
import com.gov.officeseniors.utils.ApplicationStatusManager;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApplicationDetailsActivity extends AppCompatActivity {

    private static final String TAG = "ApplicationDetails";

    // UI
    private ImageView ivBack;
    private TextView tvTitle;
    private ProgressBar progressBar;

    private TextView tvApplicationType;
    private TextView tvSeniorName;
    private TextView tvPriority;
    private TextView tvStatus;
    private TextView tvSubmissionDate;
    private TextView tvExpectedDate;
    private TextView tvActualDate;
    private TextView tvAssignedWorker;
    private TextView tvNotes;
    private TextView tvCompletion;

    private LinearLayout layoutHistoryContainer;

    private MaterialButton btnViewDocuments;
    private MaterialButton btnUpdateStatus;
    private MaterialButton btnDeleteApplication;

    // Data
    private BenefitApplication application;
    private BenefitsApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application_details);

        Object extra = getIntent().getSerializableExtra("application");
        if (!(extra instanceof BenefitApplication)) {
            Toast.makeText(this, "Missing application details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        application = (BenefitApplication) extra;

        initViews();
        initApiService();
        setupClickListeners();
        
        // Try to fetch fresh application details from backend
        refreshApplicationDetails();
        
        bindApplication();
        loadHistory();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        progressBar = findViewById(R.id.progress_bar);

        tvTitle.setText("Application Details");

        tvApplicationType = findViewById(R.id.tv_application_type);
        tvSeniorName = findViewById(R.id.tv_senior_name);
        tvPriority = findViewById(R.id.tv_priority);
        tvStatus = findViewById(R.id.tv_status);
        tvSubmissionDate = findViewById(R.id.tv_submission_date);
        tvExpectedDate = findViewById(R.id.tv_expected_date);
        tvActualDate = findViewById(R.id.tv_actual_date);
        tvAssignedWorker = findViewById(R.id.tv_assigned_worker);
        tvNotes = findViewById(R.id.tv_notes);
        tvCompletion = findViewById(R.id.tv_completion);

        layoutHistoryContainer = findViewById(R.id.layout_history_container);

        btnViewDocuments = findViewById(R.id.btn_view_documents);
        btnUpdateStatus = findViewById(R.id.btn_update_status);
        btnDeleteApplication = findViewById(R.id.btn_delete_application);
    }

    private void initApiService() {
        apiService = ApiClient.getClient().create(BenefitsApiService.class);
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());

        btnViewDocuments.setOnClickListener(v -> {
            if (application == null) return;
            android.content.Intent intent = new android.content.Intent(this, DocumentManagementActivity.class);
            intent.putExtra("application_id", application.getId());
            intent.putExtra("application_type", application.getApplicationType());
            intent.putExtra("senior_name", application.getSeniorName());
            startActivity(intent);
        });

        btnUpdateStatus.setOnClickListener(v -> {
            if (application == null) return;

            ApplicationStatusManager.showStatusUpdateDialog(this, application,
                    (updatedApplication, newStatus) -> {
                        application = updatedApplication;
                        bindApplication();
                        loadHistory();
                    });
        });
        
        btnDeleteApplication.setOnClickListener(v -> {
            if (application == null) return;
            confirmDeleteApplication();
        });
    }
    
    private void refreshApplicationDetails() {
        if (application == null || application.getId() == null) {
            Log.d(TAG, "⚠️ Cannot refresh - no application ID");
            return;
        }
        
        int id;
        try {
            id = Integer.parseInt(application.getId());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid application ID: " + application.getId(), e);
            return;
        }
        
        Log.d(TAG, "🔄 [REFRESH] Fetching fresh application details from NEW endpoint: /api/benefits/applications/" + id);
        progressBar.setVisibility(View.VISIBLE);
        
        Call<ApiResponse<BenefitApplication>> call = apiService.getApplicationById(id);
        call.enqueue(new Callback<ApiResponse<BenefitApplication>>() {
            @Override
            public void onResponse(Call<ApiResponse<BenefitApplication>> call,
                                   Response<ApiResponse<BenefitApplication>> response) {
                progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    BenefitApplication freshApp = response.body().getData();
                    if (freshApp != null) {
                        application = freshApp;
                        bindApplication();
                        Log.d(TAG, "✅ [REFRESH] Application details refreshed from backend");
                        Log.d(TAG, "📊 [COMPLETION] Completion percentage from backend: " + freshApp.getCompletionPercentage() + "%");
                    }
                } else {
                    Log.e(TAG, "❌ Failed to refresh application details: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<BenefitApplication>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "❌ Error refreshing application details", t);
            }
        });
    }
    
    private void confirmDeleteApplication() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Application")
            .setMessage("Are you sure you want to delete this application? This action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> deleteApplication())
            .setNegativeButton("Cancel", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show();
    }
    
    private void deleteApplication() {
        if (application == null || application.getId() == null) {
            return;
        }
        
        int id;
        try {
            id = Integer.parseInt(application.getId());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid application ID for deletion: " + application.getId(), e);
            Toast.makeText(this, "Invalid application ID", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Log.d(TAG, "🗑️ [DELETE] Deleting application ID: " + id + " via NEW endpoint");
        progressBar.setVisibility(View.VISIBLE);
        
        Call<ApiResponse<Void>> call = apiService.deleteApplication(id);
        call.enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call,
                                   Response<ApiResponse<Void>> response) {
                progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Log.d(TAG, "✅ [DELETE] Application deleted successfully");
                    Toast.makeText(ApplicationDetailsActivity.this, 
                        "Application deleted successfully", Toast.LENGTH_SHORT).show();
                    
                    // Close this activity and return to list
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Log.e(TAG, "❌ [DELETE] Failed to delete: " + response.code() + " - " + response.message());
                    Toast.makeText(ApplicationDetailsActivity.this, 
                        "Failed to delete application", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "❌ [DELETE] Error deleting application", t);
                Toast.makeText(ApplicationDetailsActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindApplication() {
        if (application == null) return;

        tvApplicationType.setText(valueOrDash(application.getApplicationType()));
        tvSeniorName.setText(valueOrDash(application.getSeniorName()));

        // Priority badge
        tvPriority.setText(valueOrDash(application.getPriority()));
        try {
            int priorityColor = android.graphics.Color.parseColor(application.getPriorityColor());
            android.graphics.drawable.Drawable bg = tvPriority.getBackground();
            if (bg != null) {
                bg = bg.mutate();
                bg.setTint(priorityColor);
                tvPriority.setBackground(bg);
            } else {
                tvPriority.setBackgroundColor(priorityColor);
            }
            tvPriority.setTextColor(android.graphics.Color.WHITE);
        } catch (Exception e) {
            tvPriority.setBackgroundColor(android.graphics.Color.parseColor("#2196F3"));
            tvPriority.setTextColor(android.graphics.Color.WHITE);
        }

        // Status badge
        tvStatus.setText(valueOrDash(application.getStatus()));
        try {
            String statusColorHex = ApplicationStatusManager.getStatusColor(
                    application.getStatus() != null ? application.getStatus() : "");
            int statusColor = android.graphics.Color.parseColor(statusColorHex);
            android.graphics.drawable.Drawable bg = tvStatus.getBackground();
            if (bg != null) {
                bg = bg.mutate();
                bg.setTint(statusColor);
                tvStatus.setBackground(bg);
            } else {
                tvStatus.setBackgroundColor(statusColor);
            }
            tvStatus.setTextColor(android.graphics.Color.WHITE);
        } catch (Exception e) {
            tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#2196F3"));
            tvStatus.setTextColor(android.graphics.Color.WHITE);
        }

        tvSubmissionDate.setText(valueOrDash(application.getSubmissionDate()));
        tvExpectedDate.setText(valueOrDash(application.getExpectedDecisionDate()));
        tvActualDate.setText(valueOrDash(application.getActualDecisionDate()));

        tvAssignedWorker.setText(valueOrDash(application.getAssignedWorker()));

        String notes = application.getNotes();
        if (notes == null || notes.isEmpty()) {
            notes = "No additional notes";
        }
        tvNotes.setText(notes);

        int completion = application.getCompletionPercentage();
        tvCompletion.setText(completion + "%");
    }

    private void loadHistory() {
        if (application == null || application.getId() == null) {
            return;
        }

        int id;
        try {
            id = Integer.parseInt(application.getId());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid application ID for history: " + application.getId(), e);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        Call<ApiResponse<List<BenefitsApiService.StatusHistory>>> call = apiService.getApplicationHistory(id);
        call.enqueue(new Callback<ApiResponse<List<BenefitsApiService.StatusHistory>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<BenefitsApiService.StatusHistory>>> call,
                                   Response<ApiResponse<List<BenefitsApiService.StatusHistory>>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<BenefitsApiService.StatusHistory> history = response.body().getData();
                    bindHistory(history);
                } else {
                    Log.e(TAG, "Failed to load history: " + response.code() + " - " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<BenefitsApiService.StatusHistory>>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Error loading history", t);
            }
        });
    }

    private void bindHistory(List<BenefitsApiService.StatusHistory> history) {
        layoutHistoryContainer.removeAllViews();

        if (history == null || history.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No status changes yet.");
            tvEmpty.setTextSize(14f);
            tvEmpty.setTextColor(getResources().getColor(R.color.text_secondary));
            layoutHistoryContainer.addView(tvEmpty);
            return;
        }

        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault());

        for (BenefitsApiService.StatusHistory item : history) {
            View row = getLayoutInflater().inflate(R.layout.item_application_history, layoutHistoryContainer, false);

            TextView tvHistoryStatus = row.findViewById(R.id.tv_history_status);
            TextView tvHistoryMeta = row.findViewById(R.id.tv_history_meta);
            TextView tvHistoryReason = row.findViewById(R.id.tv_history_reason);

            String statusText = item.previousStatus + " → " + item.newStatus;
            tvHistoryStatus.setText(statusText);

            String dateText = item.updatedAt;
            String meta = item.updatedBy != null ? item.updatedBy : "";
            if (dateText != null && !dateText.isEmpty()) {
                meta = meta.isEmpty() ? dateText : meta + " • " + dateText;
            }
            tvHistoryMeta.setText(meta);

            if (item.reason != null && !item.reason.isEmpty()) {
                tvHistoryReason.setText(item.reason);
                tvHistoryReason.setVisibility(View.VISIBLE);
            } else {
                tvHistoryReason.setVisibility(View.GONE);
            }

            layoutHistoryContainer.addView(row);
        }
    }

    private String valueOrDash(String value) {
        return value != null && !value.isEmpty() ? value : "-";
    }
}
