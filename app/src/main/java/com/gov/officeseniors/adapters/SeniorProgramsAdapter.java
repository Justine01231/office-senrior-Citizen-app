package com.gov.officeseniors.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.ProgramWithStatus;

import java.util.List;

public class SeniorProgramsAdapter extends RecyclerView.Adapter<SeniorProgramsAdapter.ViewHolder> {
    private List<ProgramWithStatus> programs;
    private OnProgramActionListener listener;
    
    public interface OnProgramActionListener {
        void onApplyClicked(ProgramWithStatus program);
    }
    
    public SeniorProgramsAdapter(List<ProgramWithStatus> programs, OnProgramActionListener listener) {
        this.programs = programs;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_senior_program, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProgramWithStatus program = programs.get(position);
        
        holder.tvProgramName.setText(program.getName());
        holder.tvDescription.setText(program.getDescription());
        holder.tvCategory.setText(program.getCategory());
        holder.tvLocation.setText("📍 " + (program.getLocation() != null ? program.getLocation() : "TBA"));
        holder.tvInstructor.setText("👨‍🏫 " + (program.getInstructor() != null ? program.getInstructor() : "TBA"));
        holder.tvSchedule.setText("📅 " + (program.getScheduleDays() != null ? program.getScheduleDays() : "TBA"));
        holder.tvCost.setText("💰 " + (program.getCost() != null ? program.getCost() : "TBA"));
        holder.tvCapacity.setText("👥 " + (program.getCapacity() != null ? program.getCapacity() : "TBA") + " participants");
        
        // Status and button handling
        String status = program.getStatusDisplay();
        String buttonText = program.getButtonText();
        
        holder.tvStatus.setText(status);
        holder.btnAction.setText(buttonText);
        
        // Set status color and button state
        if (program.isIsEnrolled()) {
            holder.tvStatus.setTextColor(Color.WHITE); // White text for better visibility
            holder.btnAction.setEnabled(false);
            holder.btnAction.setBackgroundColor(Color.parseColor("#E0E0E0")); // Gray
        } else if (program.getApplicationStatus() != null) {
            switch (program.getApplicationStatus().toLowerCase()) {
                case "pending":
                    holder.tvStatus.setTextColor(Color.WHITE); // White text for better visibility
                    holder.btnAction.setEnabled(false);
                    holder.btnAction.setBackgroundColor(Color.parseColor("#E0E0E0")); // Gray
                    break;
                case "approved":
                    holder.tvStatus.setTextColor(Color.WHITE); // White text for better visibility
                    holder.btnAction.setEnabled(false);
                    holder.btnAction.setBackgroundColor(Color.parseColor("#E0E0E0")); // Gray
                    break;
                case "rejected":
                    holder.tvStatus.setTextColor(Color.WHITE); // White text for better visibility
                    holder.btnAction.setEnabled(false);
                    holder.btnAction.setBackgroundColor(Color.parseColor("#E0E0E0")); // Gray
                    break;
            }
        } else if (program.isCanApply()) {
            holder.tvStatus.setTextColor(Color.WHITE); // White text - Changed from blue for better visibility
            holder.btnAction.setEnabled(true);
            // Use default button color
        } else {
            holder.tvStatus.setTextColor(Color.WHITE); // White text for better visibility
            holder.btnAction.setEnabled(false);
            holder.btnAction.setBackgroundColor(Color.parseColor("#E0E0E0")); // Gray
        }
        
        holder.btnAction.setOnClickListener(v -> {
            if (listener != null) {
                listener.onApplyClicked(program);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return programs.size();
    }
    
    public void updatePrograms(List<ProgramWithStatus> newPrograms) {
        this.programs = newPrograms;
        notifyDataSetChanged();
    }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvProgramName;
        TextView tvDescription;
        TextView tvCategory;
        TextView tvLocation;
        TextView tvInstructor;
        TextView tvSchedule;
        TextView tvCost;
        TextView tvCapacity;
        TextView tvStatus;
        Button btnAction;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardProgram);
            tvProgramName = itemView.findViewById(R.id.tvProgramName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvInstructor = itemView.findViewById(R.id.tvInstructor);
            tvSchedule = itemView.findViewById(R.id.tvSchedule);
            tvCost = itemView.findViewById(R.id.tvCost);
            tvCapacity = itemView.findViewById(R.id.tvCapacity);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnAction = itemView.findViewById(R.id.btnAction);
        }
    }
}