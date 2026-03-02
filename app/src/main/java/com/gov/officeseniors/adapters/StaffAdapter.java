package com.gov.officeseniors.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gov.officeseniors.R;
import com.gov.officeseniors.models.StaffMember;

import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.StaffViewHolder> {
    
    private List<StaffMember> staffList;
    private OnStaffClickListener listener;
    
    public interface OnStaffClickListener {
        void onStaffClick(StaffMember staff);
        void onStaffDeleteClick(StaffMember staff);
    }
    
    public StaffAdapter(List<StaffMember> staffList, OnStaffClickListener listener) {
        this.staffList = staffList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_staff_member, parent, false);
        return new StaffViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull StaffViewHolder holder, int position) {
        StaffMember staff = staffList.get(position);
        holder.bind(staff);
    }
    
    @Override
    public int getItemCount() {
        return staffList.size();
    }
    
    public void removeStaff(StaffMember staff) {
        int position = staffList.indexOf(staff);
        if (position != -1) {
            staffList.remove(position);
            notifyItemRemoved(position);
        }
    }
    
    class StaffViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvStaffInitials;
        private TextView tvStaffName;
        private TextView tvStaffUsername;
        private TextView tvStaffEmail;
        private TextView tvStaffPosition;
        private TextView tvStaffStatus;
        private ImageView ivDeleteStaff;
        
        public StaffViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvStaffInitials = itemView.findViewById(R.id.tv_staff_initials);
            tvStaffName = itemView.findViewById(R.id.tv_staff_name);
            tvStaffUsername = itemView.findViewById(R.id.tv_staff_username);
            tvStaffEmail = itemView.findViewById(R.id.tv_staff_email);
            tvStaffPosition = itemView.findViewById(R.id.tv_staff_position);
            tvStaffStatus = itemView.findViewById(R.id.tv_staff_status);
            ivDeleteStaff = itemView.findViewById(R.id.iv_delete_staff);
        }
        
        public void bind(StaffMember staff) {
            // Set staff initials
            tvStaffInitials.setText(staff.getInitials());
            
            // Set staff name
            tvStaffName.setText(staff.getFullName());
            
            // Set username with @ prefix
            tvStaffUsername.setText("@" + staff.getUsername());
            
            // Set email (hide if null or empty)
            if (staff.getEmail() != null && !staff.getEmail().isEmpty()) {
                tvStaffEmail.setText(staff.getEmail());
                tvStaffEmail.setVisibility(View.VISIBLE);
            } else {
                tvStaffEmail.setVisibility(View.GONE);
            }
            
            // Set position
            if (staff.getPosition() != null && !staff.getPosition().isEmpty()) {
                tvStaffPosition.setText(staff.getPosition());
                tvStaffPosition.setVisibility(View.VISIBLE);
            } else {
                tvStaffPosition.setVisibility(View.GONE);
            }
            
            // Set status
            tvStaffStatus.setText(staff.getStatusText());
            
            // Set status background based on active state
            if (staff.isActive()) {
                tvStaffStatus.setBackgroundResource(R.drawable.status_badge_active);
            } else {
                tvStaffStatus.setBackgroundResource(R.drawable.status_badge_inactive);
            }
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStaffClick(staff);
                }
            });
            
            ivDeleteStaff.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStaffDeleteClick(staff);
                }
            });
        }
    }
}
