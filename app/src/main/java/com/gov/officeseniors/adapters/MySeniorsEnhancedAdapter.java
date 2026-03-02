package com.gov.officeseniors.adapters;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.AssignedSeniorsResponse;
import com.gov.officeseniors.utils.RoleThemeHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MySeniorsEnhancedAdapter extends RecyclerView.Adapter<MySeniorsEnhancedAdapter.SeniorViewHolder> {
    
    private List<AssignedSeniorsResponse.AssignedSenior> seniors;
    private String roleTheme;
    private OnSeniorActionListener listener;
    
    public interface OnSeniorActionListener {
        void onSeniorClick(AssignedSeniorsResponse.AssignedSenior senior);
        void onViewDetails(AssignedSeniorsResponse.AssignedSenior senior);
    }
    
    public MySeniorsEnhancedAdapter(List<AssignedSeniorsResponse.AssignedSenior> seniors, String roleTheme, OnSeniorActionListener listener) {
        this.seniors = seniors;
        this.roleTheme = roleTheme;
        this.listener = listener;
    }
    
    // Backward compatibility constructor
    public MySeniorsEnhancedAdapter(List<AssignedSeniorsResponse.AssignedSenior> seniors, OnSeniorActionListener listener) {
        this.seniors = seniors;
        this.roleTheme = null;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public SeniorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_senior_enhanced, parent, false);
        return new SeniorViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SeniorViewHolder holder, int position) {
        AssignedSeniorsResponse.AssignedSenior senior = seniors.get(position);
        holder.bind(senior, roleTheme, listener);
    }
    
    @Override
    public int getItemCount() {
        return seniors.size();
    }
    
    static class SeniorViewHolder extends RecyclerView.ViewHolder {
        private TextView tvSeniorName;
        private TextView tvSeniorAge;
        private TextView tvSeniorPhone;
        private TextView tvSeniorAddress;
        private TextView tvHealthRecordsCount;
        private TextView tvLastVisit;
        private TextView tvPriorityLevel;
        private TextView tvAssignedDate;
        private TextView tvPriorityBadge;
        private TextView tvProfileInitials;
        private View profileBackground;
        private View statusIndicator;
        private MaterialButton btnViewDetails;
        
        public SeniorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvSeniorAge = itemView.findViewById(R.id.tv_senior_age);
            tvSeniorPhone = itemView.findViewById(R.id.tv_senior_phone);
            tvSeniorAddress = itemView.findViewById(R.id.tv_senior_address);
            tvHealthRecordsCount = itemView.findViewById(R.id.tv_health_records_count);
            tvLastVisit = itemView.findViewById(R.id.tv_last_visit);
            tvPriorityLevel = itemView.findViewById(R.id.tv_priority_level);
            tvAssignedDate = itemView.findViewById(R.id.tv_assigned_date);
            tvPriorityBadge = itemView.findViewById(R.id.tv_priority_badge);
            tvProfileInitials = itemView.findViewById(R.id.tv_profile_initials);
            profileBackground = itemView.findViewById(R.id.profile_background);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
            btnViewDetails = itemView.findViewById(R.id.btn_view_details);
        }
        
        public void bind(AssignedSeniorsResponse.AssignedSenior senior, String roleTheme, OnSeniorActionListener listener) {
            // Set senior name
            String fullName = senior.getFirstName() + " " + senior.getLastName();
            if (fullName.trim().isEmpty()) {
                if (senior.getSenior() != null && senior.getSenior().getName() != null) {
                    fullName = senior.getSenior().getName();
                } else {
                    fullName = "Name not available";
                }
            }
            tvSeniorName.setText(fullName);
            
            // Set profile initials with consistent green background
            String initials = generateInitials(fullName);
            if (tvProfileInitials != null) {
                tvProfileInitials.setText(initials);
                tvProfileInitials.setVisibility(View.VISIBLE);
                android.util.Log.d("MySeniorsAdapter", "Setting initials: " + initials + " for " + fullName);
            } else {
                android.util.Log.e("MySeniorsAdapter", "tvProfileInitials is null!");
            }
            
            // Ensure consistent green background
            if (profileBackground != null) {
                profileBackground.setBackgroundTintList(
                    androidx.core.content.ContextCompat.getColorStateList(itemView.getContext(), R.color.success)
                );
            }
            
            // Set senior age and display age
            if (senior.getDateOfBirth() != null && !senior.getDateOfBirth().isEmpty()) {
                int age = calculateAge(senior.getDateOfBirth());
                if (age > 0) {
                    tvSeniorAge.setText(", " + String.valueOf(age));
                } else {
                    tvSeniorAge.setText("");
                }
            } else {
                tvSeniorAge.setText("");
            }
            
            // Format contact info
            String phone = senior.getPhone();
            if (phone != null && !phone.isEmpty()) {
                // Format Philippine mobile: 09123456789 -> (091) 234-56789
                if (phone.length() == 11 && phone.startsWith("09")) {
                    tvSeniorPhone.setText("(" + phone.substring(0, 3) + ") " + 
                                        phone.substring(3, 6) + "-" + phone.substring(6));
                } else {
                    tvSeniorPhone.setText(phone);
                }
            } else {
                tvSeniorPhone.setText("Phone not available");
            }
            
            // Set address
            tvSeniorAddress.setText(senior.getAddress() != null && !senior.getAddress().isEmpty() ? 
                                  senior.getAddress() : "Address not available");
            
            // Set mock data for enhanced features (you can replace with real data later)
            tvHealthRecordsCount.setText(String.valueOf((int)(Math.random() * 20) + 1));
            tvLastVisit.setText(getRandomLastContact());
            
            // Set priority level
            String[] priorities = {"LOW", "NORMAL", "HIGH", "URGENT"};
            String priority = priorities[(int)(Math.random() * priorities.length)];
            tvPriorityLevel.setText(priority);
            
            // Set priority colors
            int priorityColor;
            switch (priority) {
                case "HIGH":
                case "URGENT":
                    priorityColor = itemView.getContext().getColor(R.color.error);
                    tvPriorityBadge.setVisibility(View.VISIBLE);
                    tvPriorityBadge.setText(priority);
                    break;
                case "NORMAL":
                    priorityColor = itemView.getContext().getColor(R.color.warning);
                    tvPriorityBadge.setVisibility(View.GONE);
                    break;
                default:
                    priorityColor = itemView.getContext().getColor(R.color.success);
                    tvPriorityBadge.setVisibility(View.GONE);
                    break;
            }
            tvPriorityLevel.setTextColor(priorityColor);
            
            // Format assigned date
            if (senior.getAssignedAt() != null) {
                tvAssignedDate.setText("Assigned: " + formatDate(senior.getAssignedAt()));
            } else {
                tvAssignedDate.setText("Recently assigned");
            }
            
            // Apply role-based theming to the card
            applyRoleTheme(roleTheme);
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSeniorClick(senior);
                }
            });
            
            btnViewDetails.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onViewDetails(senior);
                }
            });
        }
        
        /**
         * Apply role-based theming to the senior card (now all roles use blue theme)
         */
        private void applyRoleTheme(String roleTheme) {
            if (roleTheme == null) {
                return; // Use default styling
            }
            
            // Get theme colors (now all staff roles return blue colors)
            RoleThemeHelper.ThemeColors colors = RoleThemeHelper.getThemeColors(itemView.getContext(), roleTheme);
            
            // Apply theme to card header (the gradient background area)
            View headerLayout = itemView.findViewById(R.id.card_header_layout);
            if (headerLayout != null) {
                headerLayout.setBackgroundColor(colors.primaryColor);
            }
            
            // Apply theme to profile background circle
            if (profileBackground != null) {
                profileBackground.setBackgroundTintList(android.content.res.ColorStateList.valueOf(colors.primaryColor));
                android.util.Log.d("MySeniorsAdapter", "Applied theme color to profile background: " + Integer.toHexString(colors.primaryColor));
            } else {
                android.util.Log.e("MySeniorsAdapter", "profileBackground is null!");
            }
            
            // Apply theme to the "VIEW DETAILS" button
            if (btnViewDetails != null) {
                btnViewDetails.setBackgroundColor(colors.primaryColor);
                btnViewDetails.setTextColor(itemView.getContext().getColor(android.R.color.white));
            }
            
            // Apply theme to status indicator
            if (statusIndicator != null) {
                statusIndicator.setBackgroundTintList(android.content.res.ColorStateList.valueOf(colors.lightColor));
            }
        }
        
        /**
         * Generate initials from full name
         */
        private String generateInitials(String fullName) {
            if (fullName == null || fullName.trim().isEmpty() || "Name not available".equals(fullName)) {
                return "??";
            }
            
            String[] nameParts = fullName.trim().split("\\s+");
            StringBuilder initials = new StringBuilder();
            
            // Get first letter of first name
            if (nameParts.length > 0 && !nameParts[0].isEmpty()) {
                initials.append(nameParts[0].charAt(0));
            }
            
            // Get first letter of last name (if exists)
            if (nameParts.length > 1 && !nameParts[nameParts.length - 1].isEmpty()) {
                initials.append(nameParts[nameParts.length - 1].charAt(0));
            } else if (nameParts.length == 1 && nameParts[0].length() > 1) {
                // If only one name, use first two letters
                initials.append(nameParts[0].charAt(1));
            }
            
            return initials.toString().toUpperCase();
        }
        
        private String formatDate(String dateString) {
            try {
                return dateString.substring(0, 10); // Just show YYYY-MM-DD
            } catch (Exception e) {
                return "Unknown date";
            }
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
        
        private String getRandomLastContact() {
            String[] contacts = {"2 days", "1 week", "3 days", "5 days", "1 day", "2 weeks"};
            return contacts[(int)(Math.random() * contacts.length)];
        }
    }
}
