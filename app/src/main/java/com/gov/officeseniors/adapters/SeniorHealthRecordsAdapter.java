package com.gov.officeseniors.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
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

public class SeniorHealthRecordsAdapter extends RecyclerView.Adapter<SeniorHealthRecordsAdapter.SeniorHealthRecordViewHolder> {
    
    private Context context;
    private List<HealthRecord> healthRecords;
    private OnSeniorHealthRecordClickListener listener;
    
    public interface OnSeniorHealthRecordClickListener {
        void onViewDetailsClick(HealthRecord healthRecord);
        void onRequestUpdateClick(HealthRecord healthRecord);
    }
    
    public SeniorHealthRecordsAdapter(Context context, OnSeniorHealthRecordClickListener listener) {
        this.context = context;
        this.healthRecords = new ArrayList<>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public SeniorHealthRecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_health_record_senior, parent, false);
        return new SeniorHealthRecordViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SeniorHealthRecordViewHolder holder, int position) {
        HealthRecord healthRecord = healthRecords.get(position);
        holder.bind(healthRecord);
    }
    
    @Override
    public int getItemCount() {
        return healthRecords.size();
    }
    
    public void updateHealthRecords(List<HealthRecord> newHealthRecords) {
        this.healthRecords.clear();
        this.healthRecords.addAll(newHealthRecords);
        notifyDataSetChanged();
    }
    
    class SeniorHealthRecordViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvTypeIcon;
        private TextView tvTitle;
        private TextView tvType;
        private TextView tvDescription;
        private TextView tvDateTime;
        private TextView tvReminderTime;
        private LinearLayout layoutDateTime;
        private LinearLayout layoutReminder;
        private MaterialButton btnViewDetails;
        private MaterialButton btnRequestUpdate;
        
        public SeniorHealthRecordViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvTypeIcon = itemView.findViewById(R.id.tv_type_icon);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvType = itemView.findViewById(R.id.tv_type);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvReminderTime = itemView.findViewById(R.id.tv_reminder_time);
            layoutDateTime = itemView.findViewById(R.id.layout_date_time);
            layoutReminder = itemView.findViewById(R.id.layout_reminder);
            btnViewDetails = itemView.findViewById(R.id.btn_view_details);
            btnRequestUpdate = itemView.findViewById(R.id.btn_request_update);
        }
        
        public void bind(HealthRecord healthRecord) {
            // Set type icon based on health record type
            String icon = getTypeIcon(healthRecord.getTypeName());
            tvTypeIcon.setText(icon);
            
            // Set type name (uppercase for badge effect)
            tvType.setText(healthRecord.getTypeName().toUpperCase());
            
            // Set title
            tvTitle.setText(healthRecord.getTitle());
            
            // Set description with enhanced formatting
            String description = healthRecord.getDescription();
            if (healthRecord.getNotes() != null && !healthRecord.getNotes().isEmpty()) {
                description += "\n\n" + healthRecord.getNotes();
            }
            
            if (description != null && !description.isEmpty()) {
                tvDescription.setText(description);
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setText("No additional details available");
                tvDescription.setVisibility(View.VISIBLE);
            }
            
            // Set date and time with better formatting
            if (healthRecord.getDateTime() != null && !healthRecord.getDateTime().isEmpty()) {
                String formattedDateTime = formatDateTime(healthRecord.getDateTime());
                tvDateTime.setText(formattedDateTime);
                layoutDateTime.setVisibility(View.VISIBLE);
            } else {
                layoutDateTime.setVisibility(View.GONE);
            }
            
            // Set reminder time
            if (healthRecord.getReminderTime() != null && !healthRecord.getReminderTime().isEmpty()) {
                tvReminderTime.setText(healthRecord.getReminderTime());
                layoutReminder.setVisibility(View.VISIBLE);
            } else {
                layoutReminder.setVisibility(View.GONE);
            }
            
            // Set click listeners for buttons
            btnViewDetails.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onViewDetailsClick(healthRecord);
                }
            });
            
            btnRequestUpdate.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRequestUpdateClick(healthRecord);
                }
            });
            
            // Set background based on status
            if (!healthRecord.isActive()) {
                itemView.setAlpha(0.7f);
            } else {
                itemView.setAlpha(1.0f);
            }
        }
        
        private String getTypeIcon(String typeName) {
            if (typeName == null) return "📋";

            switch (typeName.toLowerCase()) {
                case "medication":
                    return "💊";
                case "appointment":
                    return "📅";
                case "checkup":
                    return "🩺";
                case "prescription":
                    return "📝";
                case "test":
                    return "🧪";
                case "surgery":
                    return "🏥";
                case "vaccination":
                    return "💉";
                case "therapy":
                    return "🧘";
                case "emergency":
                    return "🚨";
                default:
                    return "📋";
            }
        }
        
        private String formatDateTime(String dateTimeString) {
            try {
                // Parse ISO date string
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
                
                Date date = inputFormat.parse(dateTimeString);
                if (date != null) {
                    return outputFormat.format(date);
                }
            } catch (ParseException e) {
                // If parsing fails, try simpler format
                try {
                    SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
                    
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
