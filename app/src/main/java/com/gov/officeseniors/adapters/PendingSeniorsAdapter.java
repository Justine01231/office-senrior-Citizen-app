package com.gov.officeseniors.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.Button;
import com.gov.officeseniors.R;
import com.gov.officeseniors.remote.AdminApprovalsResponse;

import java.util.List;

public class PendingSeniorsAdapter extends RecyclerView.Adapter<PendingSeniorsAdapter.PendingSeniorViewHolder> {
    
    private List<AdminApprovalsResponse.PendingSenior> pendingSeniors;
    private OnPendingSeniorActionListener listener;
    
    public interface OnPendingSeniorActionListener {
        void onAcceptSenior(AdminApprovalsResponse.PendingSenior senior);
        void onRejectSenior(AdminApprovalsResponse.PendingSenior senior);
        void onSeniorClick(AdminApprovalsResponse.PendingSenior senior);
    }
    
    public PendingSeniorsAdapter(List<AdminApprovalsResponse.PendingSenior> pendingSeniors, 
                                OnPendingSeniorActionListener listener) {
        this.pendingSeniors = pendingSeniors;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public PendingSeniorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pending_senior, parent, false);
        return new PendingSeniorViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PendingSeniorViewHolder holder, int position) {
        AdminApprovalsResponse.PendingSenior senior = pendingSeniors.get(position);
        holder.bind(senior, listener);
    }
    
    @Override
    public int getItemCount() {
        return pendingSeniors.size();
    }
    
    public void updateData(List<AdminApprovalsResponse.PendingSenior> newPendingSeniors) {
        this.pendingSeniors = newPendingSeniors;
        notifyDataSetChanged();
    }
    
    static class PendingSeniorViewHolder extends RecyclerView.ViewHolder {
        private TextView tvSeniorName;
        private TextView tvSeniorEmail;
        private TextView tvRegistrationDate;
        private TextView tvStatusBadge;
        private Button btnAccept;
        private Button btnReject;
        private View cardContent;
        private View statusIndicator;
        
        public PendingSeniorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvSeniorEmail = itemView.findViewById(R.id.tv_senior_email);
            tvRegistrationDate = itemView.findViewById(R.id.tv_registration_date);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
            btnAccept = itemView.findViewById(R.id.btn_accept);
            btnReject = itemView.findViewById(R.id.btn_reject);
            cardContent = itemView.findViewById(R.id.card_content);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
        }
        
        public void bind(AdminApprovalsResponse.PendingSenior senior, OnPendingSeniorActionListener listener) {
            // Set senior information
            tvSeniorName.setText(senior.getFullName());
            tvSeniorEmail.setText(senior.getEmail());
            tvRegistrationDate.setText("Registered: " + senior.getFormattedRegistrationDate());
            
            // Debug logging
            android.util.Log.d("PendingSeniorsAdapter", "🔍 Binding senior: " + senior.getFullName());
            android.util.Log.d("PendingSeniorsAdapter", "📊 Approval Status: '" + senior.getApprovalStatus() + "'");
            android.util.Log.d("PendingSeniorsAdapter", "🎯 isPending(): " + senior.isPending());
            
            // Set status badge and transparency based on status
            if (senior.isPending()) {
                cardContent.setAlpha(0.4f);
                tvStatusBadge.setText("PENDING");
                tvStatusBadge.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.warning_light));
                tvStatusBadge.setTextColor(
                    itemView.getContext().getColor(R.color.warning_dark));
                statusIndicator.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.warning));
                btnAccept.setVisibility(View.VISIBLE);
                btnReject.setVisibility(View.VISIBLE);
                android.util.Log.d("PendingSeniorsAdapter", "✅ Showing Accept/Reject buttons for PENDING senior");
            } else if (senior.isRejected()) {
                cardContent.setAlpha(0.4f);
                tvStatusBadge.setText("REJECTED");
                tvStatusBadge.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.error_light));
                tvStatusBadge.setTextColor(
                    itemView.getContext().getColor(R.color.error_dark));
                statusIndicator.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.error));
                btnAccept.setVisibility(View.GONE);
                btnReject.setVisibility(View.GONE);
            } else {
                cardContent.setAlpha(1.0f);
                tvStatusBadge.setText("APPROVED");
                tvStatusBadge.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.success_light));
                tvStatusBadge.setTextColor(
                    itemView.getContext().getColor(R.color.success_dark));
                statusIndicator.setBackgroundTintList(
                    itemView.getContext().getColorStateList(R.color.success));
                btnAccept.setVisibility(View.GONE);
                btnReject.setVisibility(View.GONE);
                android.util.Log.d("PendingSeniorsAdapter", "❌ Hiding Accept/Reject buttons - Status: " + senior.getApprovalStatus());
            }
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSeniorClick(senior);
                }
            });
            
            btnAccept.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAcceptSenior(senior);
                }
            });
            
            btnReject.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRejectSenior(senior);
                }
            });
        }
    }
}
