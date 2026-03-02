package com.gov.officeseniors.adapters;

import java.util.Iterator;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.Appointment;
import com.gov.officeseniors.dialogs.RescheduleRequestDialog;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SeniorAppointmentsAdapter extends RecyclerView.Adapter<SeniorAppointmentsAdapter.AppointmentViewHolder> {

    private List<Appointment> appointments;
    private OnAppointmentClickListener clickListener;

    public interface OnAppointmentClickListener {
        void onAppointmentClick(Appointment appointment);
        void onRescheduleRequest(Appointment appointment);
    }

    public SeniorAppointmentsAdapter(List<Appointment> appointments, OnAppointmentClickListener clickListener) {
        this.appointments = appointments;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_senior_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointments.get(position);
        holder.bind(appointment);
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    // Method to update appointments and automatically remove completed ones
    public void updateAppointments(List<Appointment> newAppointments) {
        this.appointments.clear();
        // Filter out completed appointments for seniors
        for (Appointment appointment : newAppointments) {
            if (!appointment.isCompleted()) {
                this.appointments.add(appointment);
            }
        }
        notifyDataSetChanged();
    }

    // Method to handle real-time appointment status updates for seniors
    public void updateAppointmentStatus(int appointmentId, String newStatus) {
        Iterator<Appointment> iterator = appointments.iterator();
        while (iterator.hasNext()) {
            Appointment appointment = iterator.next();
            if (appointment.getId() == appointmentId) {
                appointment.setStatus(newStatus);
                
                // If appointment is completed, remove it immediately from senior's view
                if (appointment.isCompleted()) {
                    iterator.remove();
                    notifyDataSetChanged();
                    return;
                }
                break;
            }
        }
        notifyDataSetChanged();
    }

    // Method to remove completed appointments
    public void removeCompletedAppointments() {
        Iterator<Appointment> iterator = appointments.iterator();
        boolean removed = false;
        while (iterator.hasNext()) {
            Appointment appointment = iterator.next();
            if (appointment.isCompleted()) {
                iterator.remove();
                removed = true;
            }
        }
        if (removed) {
            notifyDataSetChanged();
        }
    }

    class AppointmentViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardView;
        private TextView tvTitle;
        private TextView tvType;
        private TextView tvDateTime;
        private TextView tvLocation;
        private TextView tvDoctorName;
        private TextView tvStatus;
        private TextView tvDescription;
        private TextView tvTimeOnly;
        private TextView tvTimePeriod;
        private MaterialButton btnRescheduleRequest;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvTitle = itemView.findViewById(R.id.tv_appointment_title);
            tvType = itemView.findViewById(R.id.tv_appointment_type);
            tvDateTime = itemView.findViewById(R.id.tv_appointment_datetime);
            tvLocation = itemView.findViewById(R.id.tv_appointment_location);
            tvDoctorName = itemView.findViewById(R.id.tv_doctor_name);
            tvStatus = itemView.findViewById(R.id.tv_appointment_status);
            tvDescription = itemView.findViewById(R.id.tv_appointment_description);
            tvTimeOnly = itemView.findViewById(R.id.tv_time_only);
            tvTimePeriod = itemView.findViewById(R.id.tv_time_period);
            btnRescheduleRequest = itemView.findViewById(R.id.btn_reschedule_request);

            itemView.setOnClickListener(v -> {
                if (clickListener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    clickListener.onAppointmentClick(appointments.get(getAdapterPosition()));
                }
            });

            btnRescheduleRequest.setOnClickListener(v -> {
                if (clickListener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    Appointment appointment = appointments.get(getAdapterPosition());
                    showRescheduleDialog(appointment);
                }
            });
        }

        public void bind(Appointment appointment) {
            // Set title
            tvTitle.setText(appointment.getTitle() != null ? appointment.getTitle() : "Medical Appointment");

            // Set time in header badge
            String time = appointment.getAppointmentTime() != null ? appointment.getAppointmentTime() : appointment.getTime();
            if (time != null && !time.isEmpty()) {
                String[] timeParts = parseTime(time);
                tvTimeOnly.setText(timeParts[0]);
                tvTimePeriod.setText(timeParts[1]);
            } else {
                tvTimeOnly.setText("--");
                tvTimePeriod.setText("--");
            }

            // Set type with proper formatting (in header)
            String type = appointment.getType();
            if (type != null && !type.isEmpty()) {
                tvType.setText(formatAppointmentType(type));
                tvType.setVisibility(View.VISIBLE);
            } else {
                tvType.setVisibility(View.GONE);
            }

            // Set formatted date
            String date = appointment.getAppointmentDate() != null ? appointment.getAppointmentDate() : appointment.getDate();
            String formattedDate = formatDateOnly(date);
            tvDateTime.setText(formattedDate);

            // Set location
            if (appointment.getLocation() != null && !appointment.getLocation().isEmpty()) {
                tvLocation.setText("📍 " + appointment.getLocation());
                tvLocation.setVisibility(View.VISIBLE);
            } else {
                tvLocation.setVisibility(View.GONE);
            }

            // Set doctor name
            if (appointment.getDoctorName() != null && !appointment.getDoctorName().isEmpty()) {
                tvDoctorName.setText("👩‍⚕️ Dr. " + appointment.getDoctorName());
                tvDoctorName.setVisibility(View.VISIBLE);
            } else {
                tvDoctorName.setVisibility(View.GONE);
            }

            // Set description
            if (appointment.getDescription() != null && !appointment.getDescription().isEmpty()) {
                tvDescription.setText(appointment.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            // Set status with appropriate styling
            setAppointmentStatus(appointment.getStatus());
            
            // Update button visibility based on status
            updateButtonVisibility(appointment.getStatus());
        }
        
        private void updateButtonVisibility(String status) {
            if (status == null) status = "scheduled";
            
            switch (status.toLowerCase()) {
                case "completed":
                    btnRescheduleRequest.setVisibility(View.GONE);
                    break;
                case "cancelled":
                    btnRescheduleRequest.setVisibility(View.VISIBLE);
                    btnRescheduleRequest.setText("Request New Appointment");
                    break;
                case "confirmed":
                case "scheduled":
                default:
                    btnRescheduleRequest.setVisibility(View.VISIBLE);
                    btnRescheduleRequest.setText("Request Reschedule");
                    break;
            }
        }

        private String formatAppointmentType(String type) {
            // Add emoji and format type
            switch (type.toLowerCase()) {
                case "checkup":
                case "check-up":
                    return "🩺 General Checkup";
                case "consultation":
                    return "💬 Consultation";
                case "follow-up":
                case "followup":
                    return "🔄 Follow-up";
                case "emergency":
                    return "🚨 Emergency";
                case "routine":
                    return "📋 Routine Visit";
                case "screening":
                    return "🔍 Health Screening";
                default:
                    return "🏥 " + type.substring(0, 1).toUpperCase() + type.substring(1).toLowerCase();
            }
        }

        private String formatDateOnly(String date) {
            if (date == null || date.isEmpty()) {
                return "Date not specified";
            }
            
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
                Date appointmentDate = inputFormat.parse(date);
                return outputFormat.format(appointmentDate);
            } catch (ParseException e) {
                return date; // Return original if parsing fails
            }
        }

        private String[] parseTime(String time) {
            if (time == null || time.isEmpty()) {
                return new String[]{"--", "--"};
            }
            
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("h:mm", Locale.getDefault());
                Date timeDate = inputFormat.parse(time);
                
                String formattedTime = outputFormat.format(timeDate);
                String period = Integer.parseInt(time.split(":")[0]) >= 12 ? "PM" : "AM";
                
                return new String[]{formattedTime, period};
            } catch (Exception e) {
                // If parsing fails, try to handle direct format
                if (time.contains("AM") || time.contains("PM")) {
                    String[] parts = time.split(" ");
                    if (parts.length == 2) {
                        return new String[]{parts[0], parts[1]};
                    }
                }
                return new String[]{time, ""};
            }
        }

        private void setAppointmentStatus(String status) {
            if (status == null) status = "scheduled";
            
            switch (status.toLowerCase()) {
                case "scheduled":
                    tvStatus.setText("📋");
                    break;
                    
                case "confirmed":
                    tvStatus.setText("✅");
                    break;
                    
                case "cancelled":
                    tvStatus.setText("❌");
                    break;
                    
                case "completed":
                    tvStatus.setText("✅");
                    break;
                    
                case "rescheduled":
                    tvStatus.setText("🔄");
                    break;
                    
                default:
                    tvStatus.setText("📋");
                    break;
            }
        }
        
        private void showRescheduleDialog(Appointment appointment) {
            // Let the activity handle the reschedule request with proper API integration
            if (clickListener != null) {
                clickListener.onRescheduleRequest(appointment);
            }
        }
    }
}