package com.gov.officeseniors;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.content.ContextCompat;
import com.gov.officeseniors.models.Senior;
import com.gov.officeseniors.models.SeniorCountsResponse;
import com.gov.officeseniors.utils.AvatarUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SeniorOverviewAdapter extends RecyclerView.Adapter<SeniorOverviewAdapter.SeniorViewHolder> {
    
    private List<Senior> seniors;
    private List<Senior> seniorsFiltered;
    private List<SeniorCountsResponse.SeniorWithCounts> seniorCounts;
    private OnSeniorClickListener listener;
    
    public interface OnSeniorClickListener {
        void onSeniorClick(Senior senior);
    }
    
    public SeniorOverviewAdapter(OnSeniorClickListener listener) {
        this.seniors = new ArrayList<>();
        this.seniorsFiltered = new ArrayList<>();
        this.seniorCounts = new ArrayList<>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public SeniorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_senior_overview, parent, false);
        return new SeniorViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SeniorViewHolder holder, int position) {
        Senior senior = seniorsFiltered.get(position);
        holder.bind(senior);
    }
    
    @Override
    public int getItemCount() {
        return seniorsFiltered.size();
    }
    
    public void updateSeniors(List<Senior> newSeniors) {
        this.seniors.clear();
        this.seniors.addAll(newSeniors);
        this.seniorsFiltered.clear();
        this.seniorsFiltered.addAll(newSeniors);
        notifyDataSetChanged();
    }
    
    /**
     * Update the adapter with realtime counts data
     * @param newCounts List of seniors with their realtime counts
     */
    public void updateSeniorCounts(List<SeniorCountsResponse.SeniorWithCounts> newCounts) {
        this.seniorCounts.clear();
        this.seniorCounts.addAll(newCounts);
        notifyDataSetChanged();
    }
    
    public void filter(String query) {
        seniorsFiltered.clear();
        
        if (query.isEmpty()) {
            seniorsFiltered.addAll(seniors);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (Senior senior : seniors) {
                String fullName = (senior.getFirstName() + " " + senior.getLastName()).toLowerCase();
                if (fullName.contains(lowerCaseQuery) || 
                    (senior.getPhone() != null && senior.getPhone().contains(lowerCaseQuery))) {
                    seniorsFiltered.add(senior);
                }
            }
        }
        notifyDataSetChanged();
    }
    
    public void filterByStatus(String status) {
        seniorsFiltered.clear();
        
        if (status.equals("all")) {
            seniorsFiltered.addAll(seniors);
        } else if (status.equals("active")) {
            for (Senior senior : seniors) {
                // Check if senior is active using isActive() method
                if (senior.isActive()) {
                    seniorsFiltered.add(senior);
                }
            }
        } else if (status.equals("programs")) {
            for (Senior senior : seniors) {
                // Filter seniors with programs (placeholder logic)
                seniorsFiltered.add(senior);
            }
        }
        notifyDataSetChanged();
    }
    
    /**
     * Helper method to find counts for a specific senior by ID
     * @param seniorId The ID of the senior
     * @return SeniorWithCounts object or null if not found
     */
    private SeniorCountsResponse.SeniorWithCounts findCountsForSenior(int seniorId) {
        for (SeniorCountsResponse.SeniorWithCounts counts : seniorCounts) {
            if (counts.getId() == seniorId) {
                return counts;
            }
        }
        return null;
    }
    
    // generateInitials method removed - now using AvatarUtils for consistency
    
    class SeniorViewHolder extends RecyclerView.ViewHolder {
        
        private com.google.android.material.card.MaterialCardView cvAvatar;
        private TextView tvInitials;
        private TextView tvName;
        private TextView tvAge;
        private TextView tvStatus;
        private TextView tvProgramsCount;
        private TextView tvBenefitsCount;
        
        public SeniorViewHolder(@NonNull View itemView) {
            super(itemView);
            
            cvAvatar = itemView.findViewById(R.id.cv_avatar);
            tvInitials = itemView.findViewById(R.id.tv_initials);
            tvName = itemView.findViewById(R.id.tv_name);
            tvAge = itemView.findViewById(R.id.tv_age);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvProgramsCount = itemView.findViewById(R.id.tv_programs_count);
            tvBenefitsCount = itemView.findViewById(R.id.tv_benefits_count);
            
            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onSeniorClick(seniorsFiltered.get(getAdapterPosition()));
                }
            });
        }
        
        public void bind(Senior senior) {
            // Set name
            String fullName = senior.getFirstName() + " " + senior.getLastName();
            tvName.setText(fullName);
            
            // Set up avatar using AvatarUtils for consistency
            AvatarUtils.setupAvatar(itemView.getContext(), cvAvatar, tvInitials, 
                                  senior.getFirstName(), senior.getLastName(), AvatarUtils.ROLE_SENIOR);
            
            // Calculate and set age
            if (senior.getDateOfBirth() != null) {
                int age = calculateAge(senior.getDateOfBirth());
                tvAge.setText(age + " years old");
            } else {
                tvAge.setText("Age unknown");
            }
            
            // Phone and address removed for simplified view
            
            // Set status based on isActive field
            String status = senior.isActive() ? "Active" : "Inactive";
            tvStatus.setText(status);
            
            // Set status color
            if (senior.isActive()) {
                tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
            } else {
                tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
            }
            
            // Set realtime counts from API
            SeniorCountsResponse.SeniorWithCounts counts = findCountsForSenior(senior.getId());
            if (counts != null) {
                // Use realtime counts
                if (counts.getProgramsCount() > 0) {
                    tvProgramsCount.setText(counts.getProgramsCount() + " Programs");
                } else {
                    tvProgramsCount.setText("Programs");
                }
                
                if (counts.getBenefitsCount() > 0) {
                    tvBenefitsCount.setText(counts.getBenefitsCount() + " Benefits");
                } else {
                    tvBenefitsCount.setText("Benefits");
                }
            } else {
                // Fallback if no counts available
                tvProgramsCount.setText("Programs");
                tvBenefitsCount.setText("Benefits");
            }
            
            // Set profile image (placeholder for now)
            // Profile image removed - now using initials avatar system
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
            } catch (Exception e) {
                e.printStackTrace();
            }
            return 0;
        }
    }
}
