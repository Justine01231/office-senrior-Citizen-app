package com.gov.officeseniors.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.HealthRecord;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HealthRecordsAdapter extends RecyclerView.Adapter<HealthRecordsAdapter.HealthRecordViewHolder> {
    
    private Context context;
    private List<HealthRecord> healthRecords;
    private OnHealthRecordClickListener listener;
    private PendingUpdateChecker pendingUpdateChecker;
    
    public interface OnHealthRecordClickListener {
        void onHealthRecordClick(HealthRecord healthRecord);
        void onViewDetails(HealthRecord healthRecord);
        void onRequestUpdate(HealthRecord healthRecord);
    }
    
    public interface PendingUpdateChecker {
        boolean needsUpdate(HealthRecord healthRecord);
    }
    
    public HealthRecordsAdapter(Context context, OnHealthRecordClickListener listener) {
        this.context = context;
        this.healthRecords = new ArrayList<>();
        this.listener = listener;
    }
    
    public void setPendingUpdateChecker(PendingUpdateChecker checker) {
        this.pendingUpdateChecker = checker;
    }
    
    @NonNull
    @Override
    public HealthRecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_health_record, parent, false);
        return new HealthRecordViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull HealthRecordViewHolder holder, int position) {
        Log.d("HealthRecordsAdapter", "🔗 Binding record at position " + position + " of " + healthRecords.size());
        HealthRecord healthRecord = healthRecords.get(position);
        Log.d("HealthRecordsAdapter", "📋 Binding record: " + healthRecord.getTitle());
        holder.bind(healthRecord);
    }
    
    @Override
    public int getItemCount() {
        return healthRecords.size();
    }
    
    public void updateHealthRecords(List<HealthRecord> newHealthRecords) {
        Log.d("HealthRecordsAdapter", "📝 Updating adapter with " + newHealthRecords.size() + " records");
        this.healthRecords.clear();
        this.healthRecords.addAll(newHealthRecords);
        Log.d("HealthRecordsAdapter", "✅ Adapter now has " + this.healthRecords.size() + " records");
        notifyDataSetChanged();
    }
    
    class HealthRecordViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvTypeIcon;
        private TextView tvTitle;
        private TextView tvType;
        private TextView tvPendingBadge;
        private TextView tvDateTime;
        private TextView tvDescription;
        private TextView tvReminderTime;
        private MaterialButton btnViewDetails;
        private MaterialButton btnRequestUpdate;
        private View statusIndicator;
        
        public HealthRecordViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvTypeIcon = itemView.findViewById(R.id.tv_type_icon);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvType = itemView.findViewById(R.id.tv_type);
            tvPendingBadge = itemView.findViewById(R.id.tv_pending_badge);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvReminderTime = itemView.findViewById(R.id.tv_reminder_time);
            btnViewDetails = itemView.findViewById(R.id.btn_view_details);
            btnRequestUpdate = itemView.findViewById(R.id.btn_request_update);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
        }
        
        public void bind(HealthRecord healthRecord) {
            // Set type icon and name
            tvTypeIcon.setText(healthRecord.getTypeIcon());
            tvType.setText(healthRecord.getTypeName());
            
            // Check if record needs update and show pending badge
            if (pendingUpdateChecker != null && pendingUpdateChecker.needsUpdate(healthRecord)) {
                tvPendingBadge.setVisibility(View.VISIBLE);
            } else {
                tvPendingBadge.setVisibility(View.GONE);
            }
            
            // Set title
            tvTitle.setText(healthRecord.getTitle());
            
            // Set description
            if (healthRecord.getDescription() != null && !healthRecord.getDescription().isEmpty()) {
                tvDescription.setText(healthRecord.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }
            
            // Set date and time
            if (healthRecord.getDateTime() != null && !healthRecord.getDateTime().isEmpty()) {
                String formattedDateTime = formatDateTime(healthRecord.getDateTime());
                tvDateTime.setText(formattedDateTime);
                tvDateTime.setVisibility(View.VISIBLE);
            } else {
                tvDateTime.setVisibility(View.GONE);
            }
            
            // Set reminder time
            if (healthRecord.getReminderTime() != null && !healthRecord.getReminderTime().isEmpty()) {
                tvReminderTime.setText("⏰ " + healthRecord.getReminderTime());
                tvReminderTime.setVisibility(View.VISIBLE);
            } else {
                tvReminderTime.setText("⏰ No reminder set");
                tvReminderTime.setVisibility(View.VISIBLE);
            }
            
            // Set status indicator color based on record status
            if (statusIndicator != null) {
                if (healthRecord.isActive()) {
                    statusIndicator.setBackgroundResource(R.drawable.circle_background_success);
                } else {
                    statusIndicator.setBackgroundResource(R.drawable.circle_background_light);
                }
            }
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHealthRecordClick(healthRecord);
                }
            });
            
            if (btnViewDetails != null) {
                btnViewDetails.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onViewDetails(healthRecord);
                    }
                });
            }
            
            if (btnRequestUpdate != null) {
                btnRequestUpdate.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onRequestUpdate(healthRecord);
                    }
                });
            }
            
            // Set card appearance based on status
            if (!healthRecord.isActive()) {
                itemView.setAlpha(0.7f);
            } else {
                itemView.setAlpha(1.0f);
            }
        }
        
        private String formatDateTime(String dateTimeString) {
            try {
                // Parse ISO date string
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
                
                Date date = inputFormat.parse(dateTimeString);
                if (date != null) {
                    return outputFormat.format(date);
                }
            } catch (ParseException e) {
                // If parsing fails, try simpler format
                try {
                    SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    
                    Date date = simpleFormat.parse(dateTimeString);
                    if (date != null) {
                        return outputFormat.format(date);
                    }
                } catch (ParseException ex) {
                    // Return original string if all parsing fails
                    return dateTimeString;
                }
            }
            
            return dateTimeString;
        }
    }
}
