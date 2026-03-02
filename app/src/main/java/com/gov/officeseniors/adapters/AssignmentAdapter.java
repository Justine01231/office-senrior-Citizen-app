package com.gov.officeseniors.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.AssignmentListResponse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder> {

    private Context context;
    private List<AssignmentListResponse.Assignment> assignmentList;
    private OnAssignmentClickListener listener;

    public interface OnAssignmentClickListener {
        void onAssignmentClick(AssignmentListResponse.Assignment assignment);
        void onUnassignClick(AssignmentListResponse.Assignment assignment);
    }

    public AssignmentAdapter(Context context, List<AssignmentListResponse.Assignment> assignmentList, OnAssignmentClickListener listener) {
        this.context = context;
        this.assignmentList = assignmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_assignment, parent, false);
        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        AssignmentListResponse.Assignment assignment = assignmentList.get(position);
        holder.bind(assignment);
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    public void removeAssignment(AssignmentListResponse.Assignment assignment) {
        int position = assignmentList.indexOf(assignment);
        if (position != -1) {
            assignmentList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public class AssignmentViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvAssignmentTitle, tvAssignmentDate;
        private TextView tvStaffName, tvStaffPosition, tvStaffInitials;
        private TextView tvSeniorName, tvSeniorInitials;
        private ImageView ivUnassign;

        public AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvAssignmentTitle = itemView.findViewById(R.id.tv_assignment_title);
            tvAssignmentDate = itemView.findViewById(R.id.tv_assignment_date);
            tvStaffName = itemView.findViewById(R.id.tv_staff_name);
            tvStaffPosition = itemView.findViewById(R.id.tv_staff_position);
            tvStaffInitials = itemView.findViewById(R.id.tv_staff_initials);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvSeniorInitials = itemView.findViewById(R.id.tv_senior_initials);
            ivUnassign = itemView.findViewById(R.id.iv_unassign);
        }

        public void bind(AssignmentListResponse.Assignment assignment) {
            // Set assignment title
            tvAssignmentTitle.setText("Staff Assignment #" + assignment.getId());
            
            // Format and set assignment date
            String formattedDate = formatAssignmentDate(assignment.getAssignedAt());
            tvAssignmentDate.setText("Assigned on " + formattedDate);
            
            // Set staff information
            tvStaffName.setText(assignment.getStaffName());
            tvStaffPosition.setText(assignment.getStaffPosition());
            tvStaffInitials.setText(getInitials(assignment.getStaffName()));
            
            // Set senior information
            tvSeniorName.setText(assignment.getSeniorName());
            tvSeniorInitials.setText(getInitials(assignment.getSeniorName()));
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAssignmentClick(assignment);
                }
            });
            
            ivUnassign.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onUnassignClick(assignment);
                }
            });
        }

        private String formatAssignmentDate(String dateString) {
            try {
                // Parse ISO date string
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                
                Date date = inputFormat.parse(dateString);
                return outputFormat.format(date);
            } catch (Exception e) {
                // Fallback to original string if parsing fails
                return dateString.substring(0, Math.min(10, dateString.length()));
            }
        }

        private String getInitials(String fullName) {
            if (fullName == null || fullName.trim().isEmpty()) {
                return "??";
            }
            
            String[] nameParts = fullName.trim().split("\\s+");
            StringBuilder initials = new StringBuilder();
            
            // Take first letter of first name
            if (nameParts.length > 0 && !nameParts[0].isEmpty()) {
                initials.append(nameParts[0].charAt(0));
            }
            
            // Take first letter of last name if available
            if (nameParts.length > 1 && !nameParts[nameParts.length - 1].isEmpty()) {
                initials.append(nameParts[nameParts.length - 1].charAt(0));
            }
            
            return initials.toString().toUpperCase();
        }
    }
}
