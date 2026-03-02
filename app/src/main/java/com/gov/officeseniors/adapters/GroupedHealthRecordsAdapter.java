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

import com.gov.officeseniors.R;
import com.gov.officeseniors.models.HealthRecord;
import com.gov.officeseniors.models.SeniorHealthGroup;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GroupedHealthRecordsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private static final String TAG = "GroupedHealthAdapter";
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
    
    public GroupedHealthRecordsAdapter(Context context, OnHealthRecordClickListener listener) {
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
            View view = LayoutInflater.from(context).inflate(R.layout.item_health_record, parent, false);
            return new HealthRecordViewHolder(view);
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = displayItems.get(position);
        
        if (holder instanceof SeniorHeaderViewHolder && item instanceof SeniorHealthGroup) {
            ((SeniorHeaderViewHolder) holder).bind((SeniorHealthGroup) item);
        } else if (holder instanceof HealthRecordViewHolder && item instanceof HealthRecord) {
            ((HealthRecordViewHolder) holder).bind((HealthRecord) item);
        }
    }
    
    @Override
    public int getItemCount() {
        return displayItems.size();
    }
    
    public void updateHealthRecords(List<HealthRecord> healthRecords) {
        Log.d(TAG, "📝 Updating grouped adapter with " + healthRecords.size() + " records");
        
        // Group health records by senior
        groupHealthRecordsBySenior(healthRecords);
        
        // Rebuild display items
        rebuildDisplayItems();
        
        Log.d(TAG, "✅ Grouped adapter now has " + seniorGroups.size() + " senior groups and " + displayItems.size() + " display items");
        notifyDataSetChanged();
    }
    
    private void groupHealthRecordsBySenior(List<HealthRecord> healthRecords) {
        seniorGroups.clear();
        
        // Group records by seniorId
        for (HealthRecord record : healthRecords) {
            // Use the full senior name from the health record
            String seniorName = record.getFullSeniorName();
            SeniorHealthGroup group = findOrCreateSeniorGroup(record.getSeniorId(), seniorName);
            group.addHealthRecord(record);
        }
        
        // Calculate pending counts for each group
        for (SeniorHealthGroup group : seniorGroups) {
            if (pendingUpdateChecker != null) {
                // Convert our PendingUpdateChecker to SeniorHealthGroup.PendingUpdateChecker
                SeniorHealthGroup.PendingUpdateChecker checker = (record) -> pendingUpdateChecker.needsUpdate(record);
                group.calculatePendingCount(checker);
            }
        }
        
        Log.d(TAG, "📊 Created " + seniorGroups.size() + " senior groups");
        for (SeniorHealthGroup group : seniorGroups) {
            Log.d(TAG, "👤 " + group.getSeniorName() + ": " + group.getRecordCount() + " records, " + group.getPendingCount() + " pending");
        }
    }
    
    private SeniorHealthGroup findOrCreateSeniorGroup(int seniorId, String seniorName) {
        // Find existing group
        for (SeniorHealthGroup group : seniorGroups) {
            if (group.getSeniorId() == seniorId) {
                return group;
            }
        }
        
        // Create new group
        SeniorHealthGroup newGroup = new SeniorHealthGroup(seniorId, seniorName);
        seniorGroups.add(newGroup);
        return newGroup;
    }
    
    private void rebuildDisplayItems() {
        displayItems.clear();
        
        for (SeniorHealthGroup group : seniorGroups) {
            // Add senior header
            displayItems.add(group);
            
            // Add health records if expanded
            if (group.isExpanded()) {
                displayItems.addAll(group.getHealthRecords());
            }
        }
        
        Log.d(TAG, "🔄 Rebuilt display items: " + displayItems.size() + " total items");
    }
    
    private void toggleSeniorGroup(SeniorHealthGroup group) {
        group.toggleExpanded();
        Log.d(TAG, "🔄 Toggled " + group.getSeniorName() + " - now " + (group.isExpanded() ? "expanded" : "collapsed"));
        rebuildDisplayItems();
        notifyDataSetChanged();
    }
    
    // Senior Header ViewHolder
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
            // Set senior name
            tvSeniorName.setText(group.getSeniorName());
            
            // Set avatar with first letter of first name
            String avatarText = "👤";
            if (group.getSeniorFirstName() != null && !group.getSeniorFirstName().isEmpty()) {
                avatarText = group.getSeniorFirstName().substring(0, 1).toUpperCase();
            }
            tvSeniorAvatar.setText(avatarText);
            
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
    
    // Health Record ViewHolder (reuse from original adapter)
    class HealthRecordViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTypeIcon;
        private TextView tvTitle;
        private TextView tvType;
        private TextView tvPendingBadge;
        private TextView tvDateTime;
        private TextView tvDescription;
        private TextView tvReminderTime;
        private ImageView ivEdit;
        private ImageView ivDelete;
        
        public HealthRecordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTypeIcon = itemView.findViewById(R.id.tv_type_icon);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvType = itemView.findViewById(R.id.tv_type);
            tvPendingBadge = itemView.findViewById(R.id.tv_pending_badge);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvReminderTime = itemView.findViewById(R.id.tv_reminder_time);
            ivEdit = itemView.findViewById(R.id.iv_edit);
            ivDelete = itemView.findViewById(R.id.iv_delete);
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
                tvReminderTime.setVisibility(View.GONE);
            }
            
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
    }
}
