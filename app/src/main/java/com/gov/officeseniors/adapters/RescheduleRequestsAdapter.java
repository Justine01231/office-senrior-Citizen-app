package com.gov.officeseniors.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.RescheduleRequest;
import com.gov.officeseniors.utils.InitialsHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RescheduleRequestsAdapter extends RecyclerView.Adapter<RescheduleRequestsAdapter.ViewHolder> {

    private Context context;
    private List<RescheduleRequest> requests;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onApproveRequest(RescheduleRequest request, int position);
        void onRejectRequest(RescheduleRequest request, int position);
    }

    public RescheduleRequestsAdapter(Context context, List<RescheduleRequest> requests, OnRequestActionListener listener) {
        this.context = context;
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_reschedule_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RescheduleRequest request = requests.get(position);
        
        // Senior info
        holder.tvSeniorName.setText(request.getSeniorName());
        holder.tvSeniorInitials.setText(InitialsHelper.getInitials(request.getSeniorName()));
        
        // Appointment details
        holder.tvAppointmentTitle.setText(request.getAppointmentTitle());
        
        // Original appointment
        holder.tvOriginalDateTime.setText(formatDateTime(request.getOriginalDate(), request.getOriginalTime()));
        
        // Requested new time
        holder.tvRequestedDateTime.setText(formatDateTime(request.getRequestedDate(), request.getRequestedTime()));
        
        // Reason
        holder.tvReason.setText(request.getReason());
        
        // Request date
        holder.tvRequestDate.setText("Requested on " + formatDate(request.getRequestDate()));
        
        // Set urgency indicator based on how old the request is
        setUrgencyIndicator(holder, request.getRequestDate());
        
        // Button listeners
        holder.btnApprove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onApproveRequest(request, position);
            }
        });
        
        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRejectRequest(request, position);
            }
        });
        
        // Card animation
        holder.cardView.setOnClickListener(v -> {
            // Optional: Expand/collapse details
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    private String formatDateTime(String date, String time) {
        if (date == null || time == null) return "Not specified";
        
        try {
            // Parse and format date
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            Date parsedDate = inputFormat.parse(date);
            String formattedDate = outputFormat.format(parsedDate);
            
            return formattedDate + " at " + formatTime(time);
        } catch (ParseException e) {
            return date + " at " + time;
        }
    }
    
    private String formatDate(String date) {
        if (date == null) return "Unknown";
        
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
            Date parsedDate = inputFormat.parse(date);
            return outputFormat.format(parsedDate);
        } catch (ParseException e) {
            return date;
        }
    }
    
    private String formatTime(String time) {
        if (time == null) return "Unknown";
        
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
            Date parsedTime = inputFormat.parse(time);
            return outputFormat.format(parsedTime);
        } catch (ParseException e) {
            return time;
        }
    }
    
    private void setUrgencyIndicator(ViewHolder holder, String requestDate) {
        // Calculate days since request
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date requestDateParsed = format.parse(requestDate);
            Date today = new Date();
            
            long diffInMillies = today.getTime() - requestDateParsed.getTime();
            long diffInDays = diffInMillies / (1000 * 60 * 60 * 24);
            
            if (diffInDays >= 3) {
                // Urgent - red
                holder.urgencyIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.error));
                holder.tvUrgencyLabel.setText("URGENT");
                holder.tvUrgencyLabel.setTextColor(ContextCompat.getColor(context, R.color.error));
            } else if (diffInDays >= 1) {
                // Moderate - orange
                holder.urgencyIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.warning));
                holder.tvUrgencyLabel.setText("PENDING");
                holder.tvUrgencyLabel.setTextColor(ContextCompat.getColor(context, R.color.warning));
            } else {
                // New - green
                holder.urgencyIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.success));
                holder.tvUrgencyLabel.setText("NEW");
                holder.tvUrgencyLabel.setTextColor(ContextCompat.getColor(context, R.color.success));
            }
            
        } catch (ParseException e) {
            holder.urgencyIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.primary));
            holder.tvUrgencyLabel.setText("PENDING");
            holder.tvUrgencyLabel.setTextColor(ContextCompat.getColor(context, R.color.primary));
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvSeniorInitials;
        TextView tvSeniorName;
        TextView tvAppointmentTitle;
        TextView tvOriginalDateTime;
        TextView tvRequestedDateTime;
        TextView tvReason;
        TextView tvRequestDate;
        TextView tvUrgencyLabel;
        View urgencyIndicator;
        MaterialButton btnApprove;
        MaterialButton btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_view);
            tvSeniorInitials = itemView.findViewById(R.id.tv_senior_initials);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvAppointmentTitle = itemView.findViewById(R.id.tv_appointment_title);
            tvOriginalDateTime = itemView.findViewById(R.id.tv_original_datetime);
            tvRequestedDateTime = itemView.findViewById(R.id.tv_requested_datetime);
            tvReason = itemView.findViewById(R.id.tv_reason);
            tvRequestDate = itemView.findViewById(R.id.tv_request_date);
            tvUrgencyLabel = itemView.findViewById(R.id.tv_urgency_label);
            urgencyIndicator = itemView.findViewById(R.id.urgency_indicator);
            btnApprove = itemView.findViewById(R.id.btn_approve);
            btnReject = itemView.findViewById(R.id.btn_reject);
        }
    }
}