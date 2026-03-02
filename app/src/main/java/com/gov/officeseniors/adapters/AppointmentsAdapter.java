package com.gov.officeseniors.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.Appointment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import java.util.ArrayList;
import java.util.List;

public class AppointmentsAdapter extends RecyclerView.Adapter<AppointmentsAdapter.AppointmentViewHolder> {

    private Context context;
    private List<Appointment> appointments;
    private List<Appointment> filteredAppointments;
    private OnAppointmentClickListener listener;
    private List<Integer> appointmentsWithPendingReschedules = new ArrayList<>(); // Track appointments with pending reschedule requests

    public interface OnAppointmentClickListener {
        void onAppointmentClick(Appointment appointment);
        void onCompleteClick(Appointment appointment);
        void onCallSenior(Appointment appointment);
    }

    public enum SortOption {
        DATE_ASC, DATE_DESC, STATUS, SENIOR_NAME
    }

    public enum FilterOption {
        ALL, TODAY, UPCOMING, COMPLETED, CANCELLED, SCHEDULED
    }

    public AppointmentsAdapter(Context context, OnAppointmentClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.appointments = new ArrayList<>();
        this.filteredAppointments = new ArrayList<>();
    }

    public void setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
        this.filteredAppointments = new ArrayList<>(appointments);
        notifyDataSetChanged();
    }

    public void filterAppointments(FilterOption filterOption) {
        filteredAppointments.clear();
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = dateFormat.format(new Date());
        
        for (Appointment appointment : appointments) {
            boolean include = false;
            
            switch (filterOption) {
                case ALL:
                    include = true;
                    break;
                case TODAY:
                    String appointmentDate = appointment.getAppointmentDate() != null ? 
                        appointment.getAppointmentDate() : appointment.getDate();
                    include = today.equals(appointmentDate);
                    break;
                case UPCOMING:
                    include = isUpcoming(appointment);
                    break;
                case COMPLETED:
                    include = "completed".equalsIgnoreCase(appointment.getStatus());
                    break;
                case CANCELLED:
                    include = "cancelled".equalsIgnoreCase(appointment.getStatus());
                    break;
                case SCHEDULED:
                    include = "scheduled".equalsIgnoreCase(appointment.getStatus());
                    break;
            }
            
            if (include) {
                filteredAppointments.add(appointment);
            }
        }
        
        notifyDataSetChanged();
    }

    public void sortAppointments(SortOption sortOption) {
        switch (sortOption) {
            case DATE_ASC:
                filteredAppointments.sort((a1, a2) -> {
                    String date1 = a1.getAppointmentDate() != null ? a1.getAppointmentDate() : a1.getDate();
                    String date2 = a2.getAppointmentDate() != null ? a2.getAppointmentDate() : a2.getDate();
                    return date1.compareTo(date2);
                });
                break;
            case DATE_DESC:
                filteredAppointments.sort((a1, a2) -> {
                    String date1 = a1.getAppointmentDate() != null ? a1.getAppointmentDate() : a1.getDate();
                    String date2 = a2.getAppointmentDate() != null ? a2.getAppointmentDate() : a2.getDate();
                    return date2.compareTo(date1);
                });
                break;
            case STATUS:
                filteredAppointments.sort((a1, a2) -> {
                    String status1 = a1.getStatus() != null ? a1.getStatus() : "scheduled";
                    String status2 = a2.getStatus() != null ? a2.getStatus() : "scheduled";
                    return status1.compareTo(status2);
                });
                break;
            case SENIOR_NAME:
                filteredAppointments.sort((a1, a2) -> {
                    String name1 = a1.getSeniorName() != null ? a1.getSeniorName() : "";
                    String name2 = a2.getSeniorName() != null ? a2.getSeniorName() : "";
                    return name1.compareTo(name2);
                });
                break;
        }
        notifyDataSetChanged();
    }

    public void searchAppointments(String query) {
        if (query == null || query.trim().isEmpty()) {
            filteredAppointments = new ArrayList<>(appointments);
        } else {
            filteredAppointments.clear();
            String searchQuery = query.toLowerCase().trim();
            
            for (Appointment appointment : appointments) {
                boolean matches = false;
                
                // Search in senior name
                if (appointment.getSeniorName() != null && 
                    appointment.getSeniorName().toLowerCase().contains(searchQuery)) {
                    matches = true;
                }
                
                // Search in appointment title
                if (appointment.getTitle() != null && 
                    appointment.getTitle().toLowerCase().contains(searchQuery)) {
                    matches = true;
                }
                
                // Search in appointment type
                if (appointment.getType() != null && 
                    appointment.getType().toLowerCase().contains(searchQuery)) {
                    matches = true;
                }
                
                // Search in location
                if (appointment.getLocation() != null && 
                    appointment.getLocation().toLowerCase().contains(searchQuery)) {
                    matches = true;
                }
                
                if (matches) {
                    filteredAppointments.add(appointment);
                }
            }
        }
        notifyDataSetChanged();
    }

    private boolean isUpcoming(Appointment appointment) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String appointmentDate = appointment.getAppointmentDate() != null ? 
                appointment.getAppointmentDate() : appointment.getDate();
            Date appDate = dateFormat.parse(appointmentDate);
            Date today = new Date();
            return appDate != null && appDate.after(today);
        } catch (Exception e) {
            return false;
        }
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_appointment_enhanced, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = filteredAppointments.get(position);
        holder.bind(appointment);
    }

    @Override
    public int getItemCount() {
        return filteredAppointments.size();
    }

    public void updateAppointments(List<Appointment> newAppointments) {
        this.appointments.clear();
        this.appointments.addAll(newAppointments);
        this.filteredAppointments.clear();
        this.filteredAppointments.addAll(newAppointments);
        notifyDataSetChanged();
    }

    // Method to automatically remove completed appointments from senior's view
    public void removeCompletedAppointments() {
        appointments.removeIf(Appointment::isCompleted);
        filteredAppointments.removeIf(Appointment::isCompleted);
        notifyDataSetChanged();
    }

    // Method to handle real-time appointment status updates
    public void updateAppointmentStatus(int appointmentId, String newStatus) {
        for (Appointment appointment : appointments) {
            if (appointment.getId() == appointmentId) {
                appointment.setStatus(newStatus);
                break;
            }
        }
        
        for (Appointment appointment : filteredAppointments) {
            if (appointment.getId() == appointmentId) {
                appointment.setStatus(newStatus);
                break;
            }
        }
        
        // If the appointment is completed, remove it from senior's view
        if ("completed".equals(newStatus)) {
            removeCompletedAppointments();
        } else {
            notifyDataSetChanged();
        }
    }

    public void filterAppointments(String filter) {
        filteredAppointments.clear();
        
        // Get today's date for comparison
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayStr = dateFormat.format(new Date());
        
        switch (filter.toLowerCase()) {
            case "all":
                // Show all appointments (both scheduled and completed)
                filteredAppointments.addAll(appointments);
                break;
            case "today":
                for (Appointment appointment : appointments) {
                    // Only show scheduled appointments for today
                    if (todayStr.equals(appointment.getDate()) && !appointment.isCompleted()) {
                        filteredAppointments.add(appointment);
                    }
                }
                break;
            case "upcoming":
            case "next":
                for (Appointment appointment : appointments) {
                    // Show future appointments that are not completed
                    if (isDateAfter(appointment.getDate(), todayStr) && !appointment.isCompleted()) {
                        filteredAppointments.add(appointment);
                    }
                }
                break;
            case "completed":
            case "done":
                for (Appointment appointment : appointments) {
                    if (appointment.isCompleted()) {
                        filteredAppointments.add(appointment);
                    }
                }
                break;
            case "reschedules":
                // Show appointments that have pending reschedule requests
                for (Appointment appointment : appointments) {
                    if (appointmentsWithPendingReschedules.contains(appointment.getId())) {
                        filteredAppointments.add(appointment);
                    }
                }
                break;
        }
        
        notifyDataSetChanged();
    }
    
    // Method to set which appointments have pending reschedule requests
    public void setAppointmentsWithPendingReschedules(List<Integer> appointmentIds) {
        this.appointmentsWithPendingReschedules = appointmentIds != null ? appointmentIds : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    private boolean isDateAfter(String appointmentDate, String todayDate) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date apptDate = dateFormat.parse(appointmentDate);
            Date today = dateFormat.parse(todayDate);
            return apptDate != null && today != null && apptDate.after(today);
        } catch (Exception e) {
            return false;
        }
    }

    class AppointmentViewHolder extends RecyclerView.ViewHolder {
        private TextView tvAppointmentTime;
        private TextView tvAppointmentPeriod;
        private TextView tvAppointmentTitle;
        private TextView tvAppointmentType;
        private TextView tvStatusBadge;
        private TextView tvPriorityBadge;
        private TextView tvSeniorAvatar;
        private TextView tvSeniorName;
        private TextView tvSeniorPhone;
        private TextView tvSeniorAge;
        private MaterialButton btnCallSenior;
        private TextView tvAppointmentDate;
        private TextView tvAppointmentLocation;
        private TextView tvAppointmentNotes;
        private LinearLayout notesSection;
        private LinearLayout rescheduleRequestIndicator;
        private LinearLayout completionOverlay;
        private MaterialButton btnUpdate;
        private MaterialButton btnComplete;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAppointmentTime = itemView.findViewById(R.id.tv_appointment_time);
            tvAppointmentPeriod = itemView.findViewById(R.id.tv_appointment_period);
            tvAppointmentTitle = itemView.findViewById(R.id.tv_appointment_title);
            tvAppointmentType = itemView.findViewById(R.id.tv_appointment_type);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
            tvPriorityBadge = itemView.findViewById(R.id.tv_priority_badge);
            tvSeniorAvatar = itemView.findViewById(R.id.tv_senior_avatar);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvSeniorPhone = itemView.findViewById(R.id.tv_senior_phone);
            tvSeniorAge = itemView.findViewById(R.id.tv_senior_age);
            btnCallSenior = itemView.findViewById(R.id.btn_call_senior);
            tvAppointmentDate = itemView.findViewById(R.id.tv_appointment_date);
            tvAppointmentLocation = itemView.findViewById(R.id.tv_appointment_location);
            tvAppointmentNotes = itemView.findViewById(R.id.tv_appointment_notes);
            notesSection = itemView.findViewById(R.id.notes_section);
            rescheduleRequestIndicator = itemView.findViewById(R.id.reschedule_request_indicator);
            completionOverlay = itemView.findViewById(R.id.completion_overlay);
            btnUpdate = itemView.findViewById(R.id.btn_reschedule); // Using existing btn_reschedule ID but as update button
            btnComplete = itemView.findViewById(R.id.btn_complete);
        }

        public void bind(Appointment appointment) {
            // Set time
            tvAppointmentTime.setText(appointment.getTimeOnly());
            tvAppointmentPeriod.setText(appointment.getPeriodOnly());

            // Set appointment info
            tvAppointmentTitle.setText(appointment.getTitle());
            tvAppointmentType.setText(appointment.getType());

            // Set senior info
            tvSeniorAvatar.setText(appointment.getSeniorInitials());
            tvSeniorName.setText(appointment.getSeniorName());
            tvSeniorPhone.setText(appointment.getSeniorPhone());
            
            // Set senior age if available (you can add this field to Appointment model)
            if (tvSeniorAge != null) {
                // For now, hide the age field - you can add this data later
                tvSeniorAge.setVisibility(View.GONE);
            }

            // Set appointment details
            tvAppointmentDate.setText(appointment.getDate());
            tvAppointmentLocation.setText(appointment.getLocation());

            // Enhanced notes handling
            if (appointment.getNotes() != null && !appointment.getNotes().isEmpty()) {
                tvAppointmentNotes.setText(appointment.getNotes());
                notesSection.setVisibility(View.VISIBLE);
            } else {
                notesSection.setVisibility(View.GONE);
            }

            // Set status badge and priority
            setStatusBadge(appointment.getStatus());
            setPriorityBadge(appointment);

            // Show/hide reschedule request indicator
            updateRescheduleIndicator(appointment);

            // Set completion overlay
            updateCompletionOverlay(appointment);

            // Set button states based on status
            updateButtonStates(appointment);

            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAppointmentClick(appointment);
                }
            });

            btnCallSenior.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCallSenior(appointment);
                }
            });

            btnUpdate.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAppointmentClick(appointment);
                }
            });

            btnComplete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCompleteClick(appointment);
                }
            });
        }

        private void setStatusBadge(String status) {
            int color;
            switch (status.toLowerCase()) {
                case "completed":
                    color = ContextCompat.getColor(context, R.color.success);
                    break;
                case "cancelled":
                    color = ContextCompat.getColor(context, R.color.error);
                    break;
                case "rescheduled":
                    color = ContextCompat.getColor(context, R.color.warning);
                    break;
                case "scheduled":
                default:
                    color = ContextCompat.getColor(context, R.color.primary);
                    break;
            }
            
            tvStatusBadge.setTextColor(color);
        }

        private void setPriorityBadge(Appointment appointment) {
            if (tvPriorityBadge != null) {
                if (appointment.isHighPriority()) {
                    tvPriorityBadge.setText(appointment.getPriority().toUpperCase());
                    tvPriorityBadge.setVisibility(View.VISIBLE);
                } else {
                    tvPriorityBadge.setVisibility(View.GONE);
                }
            }
        }

        private void updateRescheduleIndicator(Appointment appointment) {
            if (rescheduleRequestIndicator != null) {
                if (appointment.hasRescheduleRequest()) {
                    rescheduleRequestIndicator.setVisibility(View.VISIBLE);
                } else {
                    rescheduleRequestIndicator.setVisibility(View.GONE);
                }
            }
        }

        private void updateCompletionOverlay(Appointment appointment) {
            if (completionOverlay != null) {
                if (appointment.isCompleted()) {
                    completionOverlay.setVisibility(View.VISIBLE);
                } else {
                    completionOverlay.setVisibility(View.GONE);
                }
            }
        }

        private void updateButtonStates(Appointment appointment) {
            if (btnUpdate != null && btnComplete != null) {
                if (appointment.isCompleted()) {
                    btnUpdate.setVisibility(View.GONE);
                    btnComplete.setVisibility(View.GONE);
                } else if (appointment.isCancelled()) {
                    btnUpdate.setVisibility(View.VISIBLE);
                    btnUpdate.setText("Update");
                    btnComplete.setVisibility(View.GONE);
                } else {
                    btnUpdate.setVisibility(View.VISIBLE);
                    btnComplete.setVisibility(View.VISIBLE);
                    btnUpdate.setText("Update");
                    btnComplete.setText("Mark Complete");
                }
            }
        }
    }
}
