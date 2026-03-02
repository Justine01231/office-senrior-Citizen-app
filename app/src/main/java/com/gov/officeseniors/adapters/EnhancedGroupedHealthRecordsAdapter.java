package com.gov.officeseniors.adapters;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.gov.officeseniors.R;
import com.gov.officeseniors.models.HealthRecord;
import com.gov.officeseniors.models.SeniorHealthGroup;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EnhancedGroupedHealthRecordsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private static final String TAG = "EnhancedGroupedAdapter";
    private static final int VIEW_TYPE_SENIOR_HEADER = 0;
    private static final int VIEW_TYPE_HEALTH_RECORD = 1;
    
    private Context context;
    private List<Object> displayItems; // Mix of SeniorHealthGroup and HealthRecord
    private List<SeniorHealthGroup> seniorGroups;
    private OnHealthRecordClickListener listener;
    private PendingUpdateChecker pendingUpdateChecker;
    
    public interface OnHealthRecordClickListener {
        void onHealthRecordClick(HealthRecord healthRecord);
        void onHealthRecordDelete(HealthRecord healthRecord);
    }
    
    public interface PendingUpdateChecker {
        boolean needsUpdate(HealthRecord healthRecord);
    }
    
    public EnhancedGroupedHealthRecordsAdapter(Context context, OnHealthRecordClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.displayItems = new ArrayList<>();
        this.seniorGroups = new ArrayList<>();
    }
    
    public void setPendingUpdateChecker(PendingUpdateChecker checker) {
        this.pendingUpdateChecker = checker;
    }
    
    @Override
    public int getItemViewType(int position) {
        Object item = displayItems.get(position);
        if (item instanceof SeniorHealthGroup) {
            return VIEW_TYPE_SENIOR_HEADER;
        } else {
            return VIEW_TYPE_HEALTH_RECORD;
        }
    }
    
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENIOR_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_senior_health_group_header, parent, false);
            return new SeniorHeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_health_record_enhanced, parent, false);
            return new EnhancedHealthRecordViewHolder(view);
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = displayItems.get(position);
        
        if (holder instanceof SeniorHeaderViewHolder && item instanceof SeniorHealthGroup) {
            ((SeniorHeaderViewHolder) holder).bind((SeniorHealthGroup) item);
        } else if (holder instanceof EnhancedHealthRecordViewHolder && item instanceof HealthRecord) {
            ((EnhancedHealthRecordViewHolder) holder).bind((HealthRecord) item);
        }
    }
    
    @Override
    public int getItemCount() {
        return displayItems.size();
    }
    
    public void updateHealthRecords(List<HealthRecord> healthRecords) {
        Log.d(TAG, "📝 Updating enhanced grouped adapter with " + healthRecords.size() + " records");
        
        // Group health records by senior
        groupHealthRecordsBySenior(healthRecords);
        
        // Build display items list
        buildDisplayItems();
        
        notifyDataSetChanged();
    }
    
    private void groupHealthRecordsBySenior(List<HealthRecord> healthRecords) {
        seniorGroups.clear();
        
        // Group by senior ID
        for (HealthRecord record : healthRecords) {
            SeniorHealthGroup group = findOrCreateGroup(record.getSeniorId(), record.getSeniorName(), record.getSeniorLastName());
            group.addHealthRecord(record);
            
            // Check if record needs update
            if (pendingUpdateChecker != null && pendingUpdateChecker.needsUpdate(record)) {
                group.incrementPendingCount();
            }
        }
        
        Log.d(TAG, "📊 Grouped into " + seniorGroups.size() + " senior groups");
    }
    
    private SeniorHealthGroup findOrCreateGroup(int seniorId, String firstName, String lastName) {
        for (SeniorHealthGroup group : seniorGroups) {
            if (group.getSeniorId() == seniorId) {
                return group;
            }
        }
        
        // Create new group
        SeniorHealthGroup newGroup = new SeniorHealthGroup(seniorId, firstName, lastName);
        seniorGroups.add(newGroup);
        return newGroup;
    }
    
    private void buildDisplayItems() {
        displayItems.clear();
        
        for (SeniorHealthGroup group : seniorGroups) {
            // Add senior header
            displayItems.add(group);
            
            // Add health records if expanded
            if (group.isExpanded()) {
                displayItems.addAll(group.getHealthRecords());
            }
        }
        
        Log.d(TAG, "📋 Built " + displayItems.size() + " display items");
    }
    
    private void toggleSeniorGroup(SeniorHealthGroup group) {
        group.setExpanded(!group.isExpanded());
        buildDisplayItems();
        notifyDataSetChanged();
        
        Log.d(TAG, "🔄 Toggled group for senior " + group.getSeniorName() + " - expanded: " + group.isExpanded());
    }
    
    // Senior Header ViewHolder (reuse existing)
    class SeniorHeaderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvSeniorName;
        private TextView tvRecordCount;
        private TextView tvPendingIndicator;
        private TextView tvPendingBadge;
        private ImageView ivExpandCollapse;
        
        public SeniorHeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvRecordCount = itemView.findViewById(R.id.tv_record_count);
            tvPendingIndicator = itemView.findViewById(R.id.tv_pending_indicator);
            tvPendingBadge = itemView.findViewById(R.id.tv_pending_badge);
            ivExpandCollapse = itemView.findViewById(R.id.iv_expand_collapse);
        }
        
        public void bind(SeniorHealthGroup group) {
            // Set senior name
            String fullName = group.getSeniorName();
            if (group.getSeniorLastName() != null && !group.getSeniorLastName().isEmpty()) {
                fullName += " " + group.getSeniorLastName();
            }
            tvSeniorName.setText(fullName);
            
            // Set record count
            int recordCount = group.getRecordCount();
            tvRecordCount.setText(recordCount + (recordCount == 1 ? " record" : " records"));
            
            // Set pending indicator and badge
            int pendingCount = group.getPendingCount();
            if (pendingCount > 0) {
                tvPendingIndicator.setText("• " + pendingCount + " need updates");
                tvPendingIndicator.setVisibility(View.VISIBLE);
                tvPendingBadge.setText(String.valueOf(pendingCount));
                tvPendingBadge.setVisibility(View.VISIBLE);
            } else {
                tvPendingIndicator.setVisibility(View.GONE);
                tvPendingBadge.setVisibility(View.GONE);
            }
            
            // Set expand/collapse icon
            ivExpandCollapse.setImageResource(group.isExpanded() ? 
                R.drawable.ic_expand_less : R.drawable.ic_expand_more);
            
            // Set click listener for expand/collapse
            itemView.setOnClickListener(v -> toggleSeniorGroup(group));
        }
    }
    
    // Enhanced Health Record ViewHolder
    class EnhancedHealthRecordViewHolder extends RecyclerView.ViewHolder {
        private LinearLayout layoutTypeIcon;
        private TextView tvTypeIcon;
        private TextView tvTitle;
        private TextView tvType;
        private TextView tvPendingBadge;
        private LinearLayout layoutTypeInfo;
        private LinearLayout layoutFooter;
        private TextView tvDateTime;
        private TextView tvReminderTime;
        private ImageView ivEdit;
        private ImageView ivDelete;
        
        public EnhancedHealthRecordViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutTypeIcon = itemView.findViewById(R.id.layout_type_icon);
            tvTypeIcon = itemView.findViewById(R.id.tv_type_icon);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvType = itemView.findViewById(R.id.tv_type);
            tvPendingBadge = itemView.findViewById(R.id.tv_pending_badge);
            layoutTypeInfo = itemView.findViewById(R.id.layout_type_info);
            layoutFooter = itemView.findViewById(R.id.layout_footer);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvReminderTime = itemView.findViewById(R.id.tv_reminder_time);
            ivEdit = itemView.findViewById(R.id.iv_edit);
            ivDelete = itemView.findViewById(R.id.iv_delete);
        }
        
        public void bind(HealthRecord healthRecord) {
            // Set type icon and styling
            setTypeIconAndStyling(healthRecord);
            
            // Set type name
            tvType.setText(healthRecord.getTypeName());
            
            // Check if record needs update and show pending badge
            if (pendingUpdateChecker != null && pendingUpdateChecker.needsUpdate(healthRecord)) {
                tvPendingBadge.setVisibility(View.VISIBLE);
            } else {
                tvPendingBadge.setVisibility(View.GONE);
            }
            
            // Set title
            tvTitle.setText(healthRecord.getTitle());
            
            // Clear previous type-specific info
            layoutTypeInfo.removeAllViews();
            
            // Add type-specific information
            addTypeSpecificInfo(healthRecord);
            
            // Set footer information (dates, reminders)
            setFooterInfo(healthRecord);
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHealthRecordClick(healthRecord);
                }
            });
            
            ivEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHealthRecordClick(healthRecord);
                }
            });
            
            ivDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHealthRecordDelete(healthRecord);
                }
            });
            
            // Set background based on status
            if (!healthRecord.isActive()) {
                itemView.setAlpha(0.6f);
            } else {
                itemView.setAlpha(1.0f);
            }
        }
        
        private void setTypeIconAndStyling(HealthRecord healthRecord) {
            String type = healthRecord.getType();
            
            // Set icon and background color based on type
            switch (type) {
                case "medication":
                    tvTypeIcon.setText("💊");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_medication);
                    break;
                case "appointment":
                    tvTypeIcon.setText("🏥");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_appointment);
                    break;
                case "emergency":
                    tvTypeIcon.setText("🚨");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_emergency);
                    break;
                case "vaccination":
                    tvTypeIcon.setText("💉");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_vaccination);
                    break;
                case "allergy":
                    tvTypeIcon.setText("⚠️");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_allergy);
                    break;
                case "test":
                    tvTypeIcon.setText("🧪");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_test);
                    break;
                case "condition":
                    tvTypeIcon.setText("🩺");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_condition);
                    break;
                case "exercise":
                    tvTypeIcon.setText("🏃‍♂️");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_exercise);
                    break;
                default:
                    tvTypeIcon.setText("📋");
                    layoutTypeIcon.setBackgroundResource(R.drawable.circle_background_primary);
                    break;
            }
        }
        
        private void addTypeSpecificInfo(HealthRecord healthRecord) {
            String type = healthRecord.getType();
            
            switch (type) {
                case "medication":
                    addMedicationInfo(healthRecord);
                    break;
                case "appointment":
                    addAppointmentInfo(healthRecord);
                    break;
                case "emergency":
                    addEmergencyContactInfo(healthRecord);
                    break;
                case "vaccination":
                    addVaccinationInfo(healthRecord);
                    break;
                case "allergy":
                    addAllergyInfo(healthRecord);
                    break;
                case "test":
                    addTestInfo(healthRecord);
                    break;
                case "condition":
                    addConditionInfo(healthRecord);
                    break;
                case "exercise":
                    addExerciseInfo(healthRecord);
                    break;
            }
        }
        
        private void addMedicationInfo(HealthRecord record) {
            if (record.getMedicineName() != null && !record.getMedicineName().isEmpty()) {
                addInfoRow("💊 Medicine", record.getMedicineName());
            }
            if (record.getDosage() != null && !record.getDosage().isEmpty()) {
                addInfoRow("📏 Dosage", record.getDosage());
            }
            if (record.getFrequency() != null && !record.getFrequency().isEmpty()) {
                addInfoRow("🔄 Frequency", record.getFrequency());
            }
        }
        
        private void addAppointmentInfo(HealthRecord record) {
            if (record.getDoctorName() != null && !record.getDoctorName().isEmpty()) {
                addInfoRow("👨‍⚕️ Doctor", record.getDoctorName());
            }
            if (record.getLocation() != null && !record.getLocation().isEmpty()) {
                addInfoRow("📍 Location", record.getLocation());
            }
        }
        
        private void addEmergencyContactInfo(HealthRecord record) {
            if (record.getContactName() != null && !record.getContactName().isEmpty()) {
                addInfoRow("👤 Contact", record.getContactName());
            }
            if (record.getContactPhone() != null && !record.getContactPhone().isEmpty()) {
                addInfoRow("📞 Phone", record.getContactPhone());
            }
            if (record.getRelationship() != null && !record.getRelationship().isEmpty()) {
                addInfoRow("👥 Relationship", record.getRelationship());
            }
        }
        
        private void addVaccinationInfo(HealthRecord record) {
            if (record.getVaccineName() != null && !record.getVaccineName().isEmpty()) {
                addInfoRow("💉 Vaccine", record.getVaccineName());
            }
            if (record.getVaccineProvider() != null && !record.getVaccineProvider().isEmpty()) {
                addInfoRow("🏥 Provider", record.getVaccineProvider());
            }
            if (record.getNextDueDate() != null && !record.getNextDueDate().isEmpty()) {
                addInfoRow("📅 Next Due", formatDate(record.getNextDueDate()));
            }
        }
        
        private void addAllergyInfo(HealthRecord record) {
            if (record.getAllergen() != null && !record.getAllergen().isEmpty()) {
                addInfoRow("⚠️ Allergen", record.getAllergen());
            }
            if (record.getReaction() != null && !record.getReaction().isEmpty()) {
                addInfoRow("🔴 Reaction", record.getReaction());
            }
            if (record.getAllergySeverity() != null && !record.getAllergySeverity().isEmpty()) {
                addInfoRow("📊 Severity", record.getAllergySeverity());
            }
        }
        
        private void addTestInfo(HealthRecord record) {
            if (record.getTestType() != null && !record.getTestType().isEmpty()) {
                addInfoRow("🧪 Test Type", record.getTestType());
            }
            if (record.getLabFacility() != null && !record.getLabFacility().isEmpty()) {
                addInfoRow("🏥 Lab", record.getLabFacility());
            }
            if (record.getTestResults() != null && !record.getTestResults().isEmpty()) {
                addInfoRow("📋 Results", record.getTestResults());
            }
        }
        
        private void addConditionInfo(HealthRecord record) {
            if (record.getSeverity() != null && !record.getSeverity().isEmpty()) {
                addInfoRow("📊 Severity", record.getSeverity());
            }
            if (record.getTreatment() != null && !record.getTreatment().isEmpty()) {
                addInfoRow("💊 Treatment", record.getTreatment());
            }
            if (record.getDiagnosedDate() != null && !record.getDiagnosedDate().isEmpty()) {
                addInfoRow("📅 Diagnosed", formatDate(record.getDiagnosedDate()));
            }
        }
        
        private void addExerciseInfo(HealthRecord record) {
            if (record.getActivityType() != null && !record.getActivityType().isEmpty()) {
                addInfoRow("🏃‍♂️ Activity", record.getActivityType());
            }
            if (record.getDuration() != null && !record.getDuration().isEmpty()) {
                addInfoRow("⏱️ Duration", record.getDuration());
            }
            if (record.getTherapist() != null && !record.getTherapist().isEmpty()) {
                addInfoRow("👨‍⚕️ Therapist", record.getTherapist());
            }
        }
        
        private void addInfoRow(String label, String value) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 4, 0, 4);
            
            TextView labelView = new TextView(context);
            labelView.setText(label);
            labelView.setTextSize(12);
            labelView.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            labelView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            
            TextView valueView = new TextView(context);
            valueView.setText(value);
            valueView.setTextSize(12);
            valueView.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
            valueView.setTypeface(null, android.graphics.Typeface.BOLD);
            valueView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2));
            
            row.addView(labelView);
            row.addView(valueView);
            layoutTypeInfo.addView(row);
        }
        
        private void setFooterInfo(HealthRecord healthRecord) {
            boolean hasFooterInfo = false;
            
            // Set date and time
            if (healthRecord.getDateTime() != null && !healthRecord.getDateTime().isEmpty()) {
                String formattedDateTime = formatDateTime(healthRecord.getDateTime());
                tvDateTime.setText("📅 " + formattedDateTime);
                tvDateTime.setVisibility(View.VISIBLE);
                hasFooterInfo = true;
            } else {
                tvDateTime.setVisibility(View.GONE);
            }
            
            // Set reminder time
            if (healthRecord.getReminderTime() != null && !healthRecord.getReminderTime().isEmpty()) {
                tvReminderTime.setText("⏰ " + healthRecord.getReminderTime());
                tvReminderTime.setVisibility(View.VISIBLE);
                hasFooterInfo = true;
            } else {
                tvReminderTime.setVisibility(View.GONE);
            }
            
            // Show/hide footer based on whether there's any footer info
            layoutFooter.setVisibility(hasFooterInfo ? View.VISIBLE : View.GONE);
        }
        
        private String formatDateTime(String dateTimeString) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
                
                Date date = inputFormat.parse(dateTimeString);
                if (date != null) {
                    return outputFormat.format(date);
                }
            } catch (ParseException e) {
                try {
                    SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    
                    Date date = simpleFormat.parse(dateTimeString);
                    if (date != null) {
                        return outputFormat.format(date);
                    }
                } catch (ParseException ex) {
                    Log.e(TAG, "Error parsing date: " + dateTimeString, ex);
                }
            }
            return dateTimeString;
        }
        
        private String formatDate(String dateString) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                
                Date date = inputFormat.parse(dateString);
                if (date != null) {
                    return outputFormat.format(date);
                }
            } catch (ParseException e) {
                Log.e(TAG, "Error parsing date: " + dateString, e);
            }
            return dateString;
        }
    }
}
