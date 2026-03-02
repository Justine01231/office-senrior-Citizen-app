package com.gov.officeseniors.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.AssignedSeniorsResponse;
import com.gov.officeseniors.utils.RoleThemeHelper;

import androidx.core.content.ContextCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MySeniorsAdapter extends RecyclerView.Adapter<MySeniorsAdapter.SeniorViewHolder> {
    
    private List<AssignedSeniorsResponse.AssignedSenior> seniors;
    private OnSeniorClickListener listener;
    private boolean showAddHealthRecordButton;
    private String roleTheme;
    
    public interface OnSeniorClickListener {
        void onSeniorClick(AssignedSeniorsResponse.AssignedSenior senior);
        void onAddHealthRecord(AssignedSeniorsResponse.AssignedSenior senior);
    }
    
    public MySeniorsAdapter(List<AssignedSeniorsResponse.AssignedSenior> seniors, OnSeniorClickListener listener) {
        this.seniors = seniors;
        this.listener = listener;
        this.showAddHealthRecordButton = true; // Default to show button
    }
    
    public MySeniorsAdapter(List<AssignedSeniorsResponse.AssignedSenior> seniors, OnSeniorClickListener listener, boolean showAddHealthRecordButton) {
        this.seniors = seniors;
        this.listener = listener;
        this.showAddHealthRecordButton = showAddHealthRecordButton;
        this.roleTheme = null;
    }
    
    public MySeniorsAdapter(List<AssignedSeniorsResponse.AssignedSenior> seniors, String roleTheme, OnSeniorClickListener listener, boolean showAddHealthRecordButton) {
        this.seniors = seniors;
        this.listener = listener;
        this.showAddHealthRecordButton = showAddHealthRecordButton;
        this.roleTheme = roleTheme;
    }
    
    @NonNull
    @Override
    public SeniorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_senior, parent, false);
        return new SeniorViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SeniorViewHolder holder, int position) {
        AssignedSeniorsResponse.AssignedSenior senior = seniors.get(position);
        holder.bind(senior, listener, showAddHealthRecordButton);
    }
    
    @Override
    public int getItemCount() {
        return seniors.size();
    }
    
    static class SeniorViewHolder extends RecyclerView.ViewHolder {
        private TextView tvSeniorName;
        private TextView tvSeniorNameAge;
        private TextView tvSeniorPhone;
        private TextView tvSeniorAddress;
        private TextView tvAssignedDate;
        private TextView tvSeniorAge;
        private View statusIndicator;
        private LinearLayout btnAddHealthRecord;
        
        // Avatar components
        private MaterialCardView cvSeniorAvatar;
        private TextView tvSeniorInitials;
        
        public SeniorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvSeniorNameAge = itemView.findViewById(R.id.tv_senior_name_age);
            tvSeniorPhone = itemView.findViewById(R.id.tv_senior_phone);
            tvSeniorAddress = itemView.findViewById(R.id.tv_senior_address);
            tvAssignedDate = itemView.findViewById(R.id.tv_assigned_date);
            tvSeniorAge = itemView.findViewById(R.id.tv_senior_age);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
            btnAddHealthRecord = itemView.findViewById(R.id.btn_department_action);
            
            // Initialize avatar components
            cvSeniorAvatar = itemView.findViewById(R.id.cv_senior_avatar);
            tvSeniorInitials = itemView.findViewById(R.id.tv_senior_initials);
        }
        
        public void bind(AssignedSeniorsResponse.AssignedSenior senior, OnSeniorClickListener listener, boolean showAddHealthRecordButton) {
            // Debug logging
            android.util.Log.d("MySeniorsAdapter", "Binding senior - FirstName: '" + senior.getFirstName() + "', LastName: '" + senior.getLastName() + "'");
            if (senior.getSenior() != null) {
                android.util.Log.d("MySeniorsAdapter", "Senior object - Name: '" + senior.getSenior().getName() + "', FirstName: '" + senior.getSenior().getFirstName() + "', LastName: '" + senior.getSenior().getLastName() + "'");
            } else {
                android.util.Log.d("MySeniorsAdapter", "Senior object is NULL!");
            }
            
            // Set senior name
            String fullName = senior.getFirstName() + " " + senior.getLastName();
            if (fullName.trim().isEmpty()) {
                // Fallback to direct senior object access
                if (senior.getSenior() != null && senior.getSenior().getName() != null) {
                    fullName = senior.getSenior().getName();
                } else {
                    fullName = "Name not available";
                }
            }
            tvSeniorName.setText(fullName);
            
            // Set up avatar with initials (consistent green background)
            setupSeniorAvatar(fullName);
            
            // Calculate and display age in name
            if (senior.getDateOfBirth() != null && !senior.getDateOfBirth().isEmpty()) {
                int age = calculateAge(senior.getDateOfBirth());
                if (age > 0) {
                    tvSeniorNameAge.setText(", " + age);
                    tvSeniorAge.setText(age + " years");
                } else {
                    tvSeniorNameAge.setText("");
                    tvSeniorAge.setText("Age unknown");
                }
            } else {
                tvSeniorNameAge.setText("");
                tvSeniorAge.setText("Age unknown");
            }
            
            // Format contact info
            String phone = senior.getPhone();
            if (phone != null && !phone.isEmpty()) {
                // Format phone number nicely
                if (phone.length() == 11 && phone.startsWith("09")) {
                    // Format Philippine mobile: 09123456789 -> (091) 234-56789
                    tvSeniorPhone.setText("(" + phone.substring(0, 3) + ") " + 
                                        phone.substring(3, 6) + "-" + phone.substring(6));
                } else {
                    tvSeniorPhone.setText(phone);
                }
            } else {
                tvSeniorPhone.setText("Phone not available");
            }
            
            tvSeniorAddress.setText(senior.getAddress() != null && !senior.getAddress().isEmpty() ? 
                                  senior.getAddress() : "Address not available");
            
            // Format assigned date
            if (senior.getAssignedAt() != null) {
                tvAssignedDate.setText("Assigned: " + formatDate(senior.getAssignedAt()));
            } else {
                tvAssignedDate.setText("Recently assigned");
            }
            
            // Apply consistent blue theme to all elements
            applyBlueTheme();
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSeniorClick(senior);
                }
            });
            
            // Show/hide Add Health Record button based on mode
            if (showAddHealthRecordButton) {
                btnAddHealthRecord.setVisibility(View.VISIBLE);
                btnAddHealthRecord.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onAddHealthRecord(senior);
                    }
                });
            } else {
                btnAddHealthRecord.setVisibility(View.GONE);
            }
        }
        
        /**
         * Apply consistent blue theme to the senior card elements
         */
        private void applyBlueTheme() {
            // Get blue colors from resources
            int primaryBlue = ContextCompat.getColor(itemView.getContext(), R.color.primary);
            int primaryDarkBlue = ContextCompat.getColor(itemView.getContext(), R.color.primary_dark);
            
            // Apply blue background to the action button
            if (btnAddHealthRecord != null) {
                btnAddHealthRecord.setBackgroundTintList(
                    ContextCompat.getColorStateList(itemView.getContext(), R.color.primary));
            }
            
            // Ensure status indicator uses blue theme
            if (statusIndicator != null) {
                statusIndicator.setBackgroundTintList(
                    ContextCompat.getColorStateList(itemView.getContext(), R.color.primary));
            }
        }
        
        private String formatDate(String dateString) {
            try {
                return dateString.substring(0, 10); // Just show YYYY-MM-DD
            } catch (Exception e) {
                return "Unknown date";
            }
        }
        
        /**
         * Set up senior avatar with initials - consistent green background style
         */
        private void setupSeniorAvatar(String fullName) {
            if (tvSeniorInitials != null && cvSeniorAvatar != null) {
                String initials = generateInitials(fullName);
                tvSeniorInitials.setText(initials);
                
                // Ensure consistent green background
                cvSeniorAvatar.setCardBackgroundColor(
                    ContextCompat.getColor(itemView.getContext(), R.color.success)
                );
            }
        }
        
        /**
         * Generate initials from full name (e.g., "Justine Embudo" -> "JE", "James Paul" -> "JP")
         */
        private String generateInitials(String fullName) {
            if (fullName == null || fullName.trim().isEmpty()) {
                return "??";
            }
            
            String[] nameParts = fullName.trim().split("\\s+");
            StringBuilder initials = new StringBuilder();
            
            // Get first letter of first name
            if (nameParts.length > 0 && !nameParts[0].isEmpty()) {
                initials.append(nameParts[0].charAt(0));
            }
            
            // Get first letter of last name
            if (nameParts.length > 1 && !nameParts[nameParts.length - 1].isEmpty()) {
                initials.append(nameParts[nameParts.length - 1].charAt(0));
            } else if (initials.length() == 1 && nameParts[0].length() > 1) {
                // If only one name part, use first two letters
                initials.append(nameParts[0].charAt(1));
            }
            
            return initials.toString().toUpperCase();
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
    }
}
