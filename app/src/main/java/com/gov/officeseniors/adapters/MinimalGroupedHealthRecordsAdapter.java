package com.gov.officeseniors.adapters;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gov.officeseniors.R;
import com.gov.officeseniors.models.HealthRecord;
import com.gov.officeseniors.models.SeniorHealthGroup;
import com.gov.officeseniors.utils.InitialsHelper;
import com.gov.officeseniors.utils.RoleThemeHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MinimalGroupedHealthRecordsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private static final String TAG = "MinimalGroupedAdapter";
    private static final int VIEW_TYPE_SENIOR_HEADER = 0;
    private static final int VIEW_TYPE_HEALTH_RECORD = 1;
    
    private Context context;
    private List<Object> displayItems; // Mix of SeniorHealthGroup and HealthRecord
    private List<SeniorHealthGroup> seniorGroups;
    private OnHealthRecordClickListener listener;
    private PendingUpdateChecker pendingUpdateChecker;
    private String roleTheme;
    
    public interface OnHealthRecordClickListener {
        void onHealthRecordClick(HealthRecord healthRecord);
        void onHealthRecordDelete(HealthRecord healthRecord);
    }
    
    public interface PendingUpdateChecker {
        boolean needsUpdate(HealthRecord healthRecord);
    }
    
    public MinimalGroupedHealthRecordsAdapter(Context context, OnHealthRecordClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.displayItems = new ArrayList<>();
        this.seniorGroups = new ArrayList<>();
        this.roleTheme = null;
    }
    
    public MinimalGroupedHealthRecordsAdapter(Context context, String roleTheme, OnHealthRecordClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.displayItems = new ArrayList<>();
        this.seniorGroups = new ArrayList<>();
        this.roleTheme = roleTheme;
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
            View view = LayoutInflater.from(context).inflate(R.layout.item_health_record_minimal, parent, false);
            return new MinimalHealthRecordViewHolder(view);
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = displayItems.get(position);
        
        if (holder instanceof SeniorHeaderViewHolder && item instanceof SeniorHealthGroup) {
            ((SeniorHeaderViewHolder) holder).bind((SeniorHealthGroup) item);
        } else if (holder instanceof MinimalHealthRecordViewHolder && item instanceof HealthRecord) {
            ((MinimalHealthRecordViewHolder) holder).bind((HealthRecord) item);
        }
    }
    
    @Override
    public int getItemCount() {
        return displayItems.size();
    }
    
    public void updateHealthRecords(List<HealthRecord> healthRecords) {
        Log.d(TAG, "📝 Updating minimal grouped adapter with " + healthRecords.size() + " records");
        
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
            Log.d(TAG, "🔍 HealthRecord - ID: " + record.getSeniorId() + ", Name: '" + record.getSeniorName() + "', LastName: '" + record.getSeniorLastName() + "'");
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
        private TextView tvSeniorAvatar;
        private TextView tvSeniorName;
        private TextView tvRecordCount;
        private TextView tvPendingIndicator;
        private TextView tvPendingBadge;
        private ImageView ivExpandCollapse;
        
        public SeniorHeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeniorAvatar = itemView.findViewById(R.id.tv_senior_avatar);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvRecordCount = itemView.findViewById(R.id.tv_record_count);
            tvPendingIndicator = itemView.findViewById(R.id.tv_pending_indicator);
            tvPendingBadge = itemView.findViewById(R.id.tv_pending_badge);
            ivExpandCollapse = itemView.findViewById(R.id.iv_expand_collapse);
        }
        
        public void bind(SeniorHealthGroup group) {
            // Set senior name with fallback and avoid duplication
            String firstName = group.getSeniorName();
            String lastName = group.getSeniorLastName();
            String fullName;
            
            if (firstName == null || firstName.isEmpty() || "null".equals(firstName)) {
                fullName = "Senior " + group.getSeniorId();
            } else {
                fullName = firstName;
                // Only add last name if it's not already included in firstName and not null
                if (lastName != null && !lastName.isEmpty() && !"null".equals(lastName) 
                    && !lastName.equals(firstName) && !firstName.contains(lastName)) {
                    fullName += " " + lastName;
                }
            }
            tvSeniorName.setText(fullName);
            
            // Set initials avatar using our helper
            InitialsHelper.setInitialsAvatar(context, tvSeniorAvatar, fullName);
            
            // Apply role-based theming to the avatar
            applyRoleThemeToAvatar(tvSeniorAvatar);
            
            Log.d(TAG, "🏷️ Senior name: '" + firstName + "', Last: '" + lastName + "', Final: '" + fullName + "'");
            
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
        
        /**
         * Apply role-based theming to the senior avatar
         */
        private void applyRoleThemeToAvatar(TextView avatarView) {
            if (roleTheme == null || avatarView == null) {
                return; // Use default styling
            }
            
            // Get theme colors
            RoleThemeHelper.ThemeColors colors = RoleThemeHelper.getThemeColors(context, roleTheme);
            
            // Apply role theme color to the avatar background
            avatarView.setBackgroundTintList(android.content.res.ColorStateList.valueOf(colors.primaryColor));
            
            Log.d(TAG, "Applied role theme to avatar: " + roleTheme + " -> " + Integer.toHexString(colors.primaryColor));
        }
    }
    
    // Minimal Health Record ViewHolder
    class MinimalHealthRecordViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTypeEmoji;
        private ImageView ivTypeIcon;
        private TextView tvTitle;
        private TextView tvType;
        private TextView tvPendingBadge;
        private LinearLayout layoutTypeInfo;
        private LinearLayout layoutFooter;
        private TextView tvDateTime;
        private TextView tvReminderTime;
        private ImageView ivEdit;
        private ImageView ivDelete;
        
        public MinimalHealthRecordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTypeEmoji = itemView.findViewById(R.id.tv_type_emoji);
            ivTypeIcon = itemView.findViewById(R.id.iv_type_icon);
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
            // Set type icon based on health record type
            setTypeIcon(healthRecord.getType());
            
            // Set type name
            tvType.setText(healthRecord.getTypeName());
            
            // Check if record needs update and show pending badge
            if (pendingUpdateChecker != null && pendingUpdateChecker.needsUpdate(healthRecord)) {
                tvPendingBadge.setVisibility(View.VISIBLE);
            } else {
                tvPendingBadge.setVisibility(View.GONE);
            }
            
            // Set title - create descriptive titles for all health record types
            String displayTitle = generateDescriptiveTitle(healthRecord);
            tvTitle.setText(displayTitle);
            
            // Clear previous type-specific info
            layoutTypeInfo.removeAllViews();
            layoutTypeInfo.setVisibility(View.GONE); // Hide initially
            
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
        
        private void setTypeIcon(String type) {
            Log.d(TAG, "🎯 Setting emoji for type: '" + type + "'");
            String emoji;
            
            // Use the same emojis as in AddEditHealthRecordActivity
            if ("exercise".equals(type)) {
                emoji = "🏃‍♂️";
                Log.d(TAG, "🏃‍♂️ Exercise type - using running emoji");
            } else if ("emergency".equals(type)) {
                emoji = "🚨";
                Log.d(TAG, "🚨 Emergency type - using emergency emoji");
            } else if ("medication".equals(type)) {
                emoji = "💊";
                Log.d(TAG, "💊 Medication type - using pill emoji");
            } else if ("appointment".equals(type)) {
                emoji = "🏥";
                Log.d(TAG, "🏥 Appointment type - using hospital emoji");
            } else if ("vaccination".equals(type)) {
                emoji = "💉";
                Log.d(TAG, "💉 Vaccination type - using syringe emoji");
            } else if ("allergy".equals(type)) {
                emoji = "⚠️";
                Log.d(TAG, "⚠️ Allergy type - using warning emoji");
            } else if ("test".equals(type)) {
                emoji = "🧪";
                Log.d(TAG, "🧪 Test type - using test tube emoji");
            } else if ("condition".equals(type)) {
                emoji = "❤️";
                Log.d(TAG, "❤️ Condition type - using heart emoji");
            } else {
                emoji = "📋";
                Log.d(TAG, "📋 Unknown type '" + type + "' - using clipboard emoji as fallback");
            }
            
            Log.d(TAG, "🎨 Setting emoji: " + emoji + " for type: " + type);
            tvTypeEmoji.setText(emoji);
            
            // Show emoji, hide icon
            tvTypeEmoji.setVisibility(View.VISIBLE);
            ivTypeIcon.setVisibility(View.GONE);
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
            // Keep medication display compact like emergency contacts
            // No detailed fields shown - just title and type like emergency contacts
            Log.d(TAG, "🔍 Medication record displayed in compact style: " + record.getTitle());
        }
        
        private void addAppointmentInfo(HealthRecord record) {
            // Keep appointment display compact like emergency contacts and medications
            // No detailed fields shown - just title and type like other records
            Log.d(TAG, "🔍 Appointment record displayed in compact style: " + record.getTitle());
        }
        
        private void addEmergencyContactInfo(HealthRecord record) {
            // Don't add any contact details to the list view
            // The details will be shown in the edit form when clicked
        }
        
        private void addVaccinationInfo(HealthRecord record) {
            // Keep vaccination display compact like emergency contacts, medications, conditions, and tests
            // No detailed fields shown - just title and type like other records
            Log.d(TAG, "🔍 Vaccination record displayed in compact style: " + record.getTitle());
        }
        
        private void addAllergyInfo(HealthRecord record) {
            // Keep allergy display compact like emergency contacts, medications, conditions, tests, and vaccinations
            // No detailed fields shown - just title and type like other records
            Log.d(TAG, "🔍 Allergy record displayed in compact style: " + record.getTitle());
        }
        
        private void addTestInfo(HealthRecord record) {
            // Keep test display compact like emergency contacts, medications, and conditions
            // No detailed fields shown - just title and type like other records
            Log.d(TAG, "🔍 Test record displayed in compact style: " + record.getTitle());
        }
        
        private void addConditionInfo(HealthRecord record) {
            // Keep condition display compact like emergency contacts and medications
            // No detailed fields shown - just title and type like other records
            Log.d(TAG, "🔍 Condition record displayed in compact style: " + record.getTitle());
        }
        
        private void addExerciseInfo(HealthRecord record) {
            // Keep exercise display compact like emergency contacts, medications, conditions, tests, vaccinations, and allergies
            // No detailed fields shown - just title and type like other records
            Log.d(TAG, "🔍 Exercise record displayed in compact style: " + record.getTitle());
        }
        
        private void addInfoRow(String label, String value) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 6, 0, 6);
            
            // Create layout parameters for the row
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            row.setLayoutParams(rowParams);
            
            TextView labelView = new TextView(context);
            labelView.setText(label + ":");
            labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            labelView.setTextColor(getThemeColor(android.R.attr.textColorSecondary));
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f
            );
            labelView.setLayoutParams(labelParams);
            
            TextView valueView = new TextView(context);
            valueView.setText(value);
            valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            valueView.setTextColor(getThemeColor(android.R.attr.textColorPrimary));
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 2.8f
            );
            valueView.setLayoutParams(valueParams);
            
            row.addView(labelView);
            row.addView(valueView);
            layoutTypeInfo.addView(row);
            
            // Make sure the container is visible
            layoutTypeInfo.setVisibility(View.VISIBLE);
        }
        
        private String generateDescriptiveTitle(HealthRecord record) {
            String type = record.getType();
            
            switch (type) {
                case "emergency":
                    // Emergency Contact: "Son Emergency"
                    if (record.getRelationship() != null && !record.getRelationship().isEmpty() && !"null".equals(record.getRelationship())) {
                        return record.getRelationship() + " Emergency";
                    }
                    break;
                    
                case "medication":
                    // Medication: "Lisinopril Medication"
                    if (record.getMedicineName() != null && !record.getMedicineName().isEmpty() && !"null".equals(record.getMedicineName())) {
                        return record.getMedicineName() + " Medication";
                    }
                    break;
                    
                case "appointment":
                    // Medical Appointment: "Dr. Smith Appointment"
                    if (record.getDoctorName() != null && !record.getDoctorName().isEmpty() && !"null".equals(record.getDoctorName())) {
                        return "Dr. " + record.getDoctorName() + " Appointment";
                    }
                    break;
                    
                case "vaccination":
                    // Vaccination: "COVID-19 Vaccination"
                    if (record.getVaccineName() != null && !record.getVaccineName().isEmpty() && !"null".equals(record.getVaccineName())) {
                        return record.getVaccineName() + " Vaccination";
                    }
                    break;
                    
                case "allergy":
                    // Allergy: "Peanut Allergy"
                    if (record.getAllergen() != null && !record.getAllergen().isEmpty() && !"null".equals(record.getAllergen())) {
                        return record.getAllergen() + " Allergy";
                    }
                    break;
                    
                case "test":
                    // Medical Test: "Blood Test"
                    if (record.getTestType() != null && !record.getTestType().isEmpty() && !"null".equals(record.getTestType())) {
                        return record.getTestType() + " Test";
                    }
                    break;
                    
                case "condition":
                    // Health Condition: "Diabetes Condition"
                    if (record.getTitle() != null && !record.getTitle().isEmpty() && !"null".equals(record.getTitle())) {
                        return record.getTitle() + " Condition";
                    }
                    break;
                    
                case "exercise":
                    // Exercise/Therapy: "Physical Therapy"
                    if (record.getActivityType() != null && !record.getActivityType().isEmpty() && !"null".equals(record.getActivityType())) {
                        return record.getActivityType() + " Therapy";
                    }
                    break;
            }
            
            // Fallback to original title if no specific field is available
            return record.getTitle() != null ? record.getTitle() : "Health Record";
        }
        
        private int getThemeColor(int attr) {
            TypedValue typedValue = new TypedValue();
            context.getTheme().resolveAttribute(attr, typedValue, true);
            return typedValue.data;
        }
        
        private void setFooterInfo(HealthRecord healthRecord) {
            boolean hasFooterInfo = false;
            
            // Hide date/time for appointments to keep them clean
            if ("appointment".equals(healthRecord.getType())) {
                tvDateTime.setVisibility(View.GONE);
                Log.d(TAG, "🔍 Hiding date for appointment record: " + healthRecord.getTitle());
            } else {
                // Set date and time for other record types
                if (healthRecord.getDateTime() != null && !healthRecord.getDateTime().isEmpty()) {
                    String formattedDateTime = formatDateTime(healthRecord.getDateTime());
                    tvDateTime.setText(formattedDateTime);
                    tvDateTime.setVisibility(View.VISIBLE);
                    hasFooterInfo = true;
                } else {
                    tvDateTime.setVisibility(View.GONE);
                }
            }
            
            // Hide reminder time - keep UI clean and compact
            tvReminderTime.setVisibility(View.GONE);
            
            // Show/hide footer based on whether there's any footer info
            layoutFooter.setVisibility(hasFooterInfo ? View.VISIBLE : View.GONE);
        }
        
        private String formatDateTime(String dateTimeString) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                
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
