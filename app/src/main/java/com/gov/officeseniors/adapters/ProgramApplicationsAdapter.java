package com.gov.officeseniors.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.gov.officeseniors.R;
import com.gov.officeseniors.remote.ProgramApplicationsResponse;

import java.util.List;

public class ProgramApplicationsAdapter extends RecyclerView.Adapter<ProgramApplicationsAdapter.ViewHolder> {
    
    private List<ProgramApplicationsResponse.ProgramApplication> applications;
    private OnApplicationClickListener listener;
    
    public interface OnApplicationClickListener {
        void onApplicationClick(ProgramApplicationsResponse.ProgramApplication application);
    }
    
    public ProgramApplicationsAdapter(List<ProgramApplicationsResponse.ProgramApplication> applications, 
                                     OnApplicationClickListener listener) {
        this.applications = applications;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_program_application, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProgramApplicationsResponse.ProgramApplication application = applications.get(position);
        holder.bind(application, listener);
    }
    
    @Override
    public int getItemCount() {
        return applications.size();
    }
    
    public void updateApplications(List<ProgramApplicationsResponse.ProgramApplication> newApplications) {
        this.applications = newApplications;
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        private CardView cardView;
        private TextView tvSeniorName;
        private TextView tvProgramName;
        private TextView tvProgramCategory;
        private TextView tvApplicationDate;
        private TextView tvStatus;
        private TextView tvMotivation;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvProgramName = itemView.findViewById(R.id.tv_program_name);
            tvProgramCategory = itemView.findViewById(R.id.tv_program_category);
            tvApplicationDate = itemView.findViewById(R.id.tv_application_date);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvMotivation = itemView.findViewById(R.id.tv_motivation);
        }
        
        void bind(ProgramApplicationsResponse.ProgramApplication application, OnApplicationClickListener listener) {
            tvSeniorName.setText(application.getSeniorFirstName() + " " + application.getSeniorLastName());
            tvProgramName.setText(application.getProgramName());
            tvProgramCategory.setText(application.getProgramCategory());
            tvApplicationDate.setText("Applied: " + formatDate(application.getApplicationDate()));
            
            // Set status with color - using white text for better visibility on colored backgrounds
            String status = application.getStatus();
            tvStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1));
            
            // Always use white text color for visibility on colored badge backgrounds
            tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.white));
            
            // Show motivation if available
            if (application.getMotivation() != null && !application.getMotivation().isEmpty()) {
                tvMotivation.setVisibility(View.VISIBLE);
                String motivation = application.getMotivation();
                if (motivation.length() > 100) {
                    motivation = motivation.substring(0, 100) + "...";
                }
                tvMotivation.setText("\"" + motivation + "\"");
            } else {
                tvMotivation.setVisibility(View.GONE);
            }
            
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onApplicationClick(application);
                }
            });
        }
        
        private String formatDate(String dateString) {
            if (dateString == null) return "";
            try {
                // Simple date formatting - just return the date part
                if (dateString.contains("T")) {
                    return dateString.split("T")[0];
                }
                return dateString;
            } catch (Exception e) {
                return dateString;
            }
        }
    }
}
