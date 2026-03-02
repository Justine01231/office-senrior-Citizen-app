package com.gov.officeseniors.adapters;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.BenefitApplication;

import java.util.ArrayList;
import java.util.List;

public class BenefitApplicationsAdapter extends RecyclerView.Adapter<BenefitApplicationsAdapter.ApplicationViewHolder> {
    
    private static final String TAG = "BenefitApplicationsAdapter";
    
    private Context context;
    private List<BenefitApplication> applications;
    private OnApplicationClickListener listener;
    
    public interface OnApplicationClickListener {
        void onApplicationClick(BenefitApplication application);
        void onUpdateStatusClick(BenefitApplication application);
        void onDeleteClick(BenefitApplication application);
    }
    
    public BenefitApplicationsAdapter(Context context, OnApplicationClickListener listener) {
        this.context = context;
        this.applications = new ArrayList<>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ApplicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_benefit_application, parent, false);
        return new ApplicationViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ApplicationViewHolder holder, int position) {
        BenefitApplication application = applications.get(position);
        Log.d(TAG, "🎯 onBindViewHolder() called for position " + position + " - " + application.getApplicationType());
        
        holder.bind(application);
    }
    
    @Override
    public int getItemCount() {
        int count = applications.size();
        Log.d(TAG, "📊 getItemCount() called - returning " + count);
        return count;
    }
    
    public void updateApplications(List<BenefitApplication> newApplications) {
        Log.d(TAG, "🔄 updateApplications() called with " + newApplications.size() + " applications");
        this.applications.clear();
        this.applications.addAll(newApplications);
        notifyDataSetChanged();
        Log.d(TAG, "✅ Applications updated successfully");
    }
    
    class ApplicationViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvApplicationIcon, tvApplicationType, tvSeniorName;
        private TextView tvPriority, tvStatus, tvSubmissionDate, tvExpectedDate;
        private TextView tvCompletionPercentage;
        private ProgressBar progressCompletion;
        private MaterialButton btnUpdateStatus, btnDelete;
        
        public ApplicationViewHolder(@NonNull View itemView) {
            super(itemView);
            
            // Header views
            tvApplicationIcon = itemView.findViewById(R.id.tv_application_icon);
            tvApplicationType = itemView.findViewById(R.id.tv_application_type);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvPriority = itemView.findViewById(R.id.tv_priority);
            tvStatus = itemView.findViewById(R.id.tv_status);
            
            // Content views
            tvSubmissionDate = itemView.findViewById(R.id.tv_submission_date);
            tvExpectedDate = itemView.findViewById(R.id.tv_expected_date);
            tvCompletionPercentage = itemView.findViewById(R.id.tv_completion_percentage);
            progressCompletion = itemView.findViewById(R.id.progress_completion);
            
            // Action buttons
            btnUpdateStatus = itemView.findViewById(R.id.btn_update_status);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
        
        public void bind(BenefitApplication application) {
            Log.d(TAG, "🔗 Binding application: " + application.getApplicationType() + " for " + application.getSeniorName());
            
            // Set header information
            tvApplicationIcon.setText(application.getApplicationIcon());
            tvApplicationType.setText(application.getApplicationType());
            tvSeniorName.setText(application.getSeniorName());
            
            // Set priority
            if (application.getPriority() != null) {
                tvPriority.setText(application.getPriority().toUpperCase());
                try {
                    int priorityColor = Color.parseColor(application.getPriorityColor());
                    tvPriority.setBackgroundColor(priorityColor);
                } catch (Exception e) {
                    Log.w(TAG, "⚠️ Invalid priority color: " + application.getPriorityColor());
                    tvPriority.setBackgroundColor(Color.parseColor("#2196F3")); // Default blue
                }
            } else {
                tvPriority.setText("NORMAL");
                tvPriority.setBackgroundColor(Color.parseColor("#2196F3"));
            }
            
            // Set status
            tvStatus.setText(application.getStatus());
            try {
                int statusColor = Color.parseColor(application.getStatusColor());
                tvStatus.setBackgroundColor(statusColor);
            } catch (Exception e) {
                Log.w(TAG, "⚠️ Invalid status color: " + application.getStatusColor());
                tvStatus.setBackgroundColor(Color.parseColor("#2196F3")); // Default blue
            }
            
            // Set dates
            if (application.getSubmissionDate() != null && !application.getSubmissionDate().isEmpty()) {
                tvSubmissionDate.setText(application.getSubmissionDate());
            } else {
                tvSubmissionDate.setText("Not submitted");
            }
            
            if (application.getExpectedDecisionDate() != null && !application.getExpectedDecisionDate().isEmpty()) {
                tvExpectedDate.setText(application.getExpectedDecisionDate());
            } else {
                tvExpectedDate.setText("TBD");
            }
            
            // Set completion progress (from backend - real-time)
            int completionPercentage = application.getCompletionPercentage();
            progressCompletion.setProgress(completionPercentage);
            tvCompletionPercentage.setText(completionPercentage + "%");
            
            Log.d(TAG, "📊 Completion percentage: " + completionPercentage + "% (from backend)");
            
            // Set click listeners
            btnUpdateStatus.setOnClickListener(v -> {
                Log.d(TAG, "🔄 Update status clicked for: " + application.getApplicationType());
                if (listener != null) {
                    listener.onUpdateStatusClick(application);
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                Log.d(TAG, "🗑️ Delete clicked for: " + application.getApplicationType());
                if (listener != null) {
                    listener.onDeleteClick(application);
                }
            });
            
            // Card click listener
            itemView.setOnClickListener(v -> {
                Log.d(TAG, "📋 Card clicked for: " + application.getApplicationType());
                if (listener != null) {
                    listener.onApplicationClick(application);
                }
            });
            
            Log.d(TAG, "✅ Application bound successfully: " + application.getApplicationType());
        }
    }
}
