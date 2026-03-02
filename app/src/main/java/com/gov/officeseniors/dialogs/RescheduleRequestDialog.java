package com.gov.officeseniors.dialogs;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.Appointment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RescheduleRequestDialog {
    
    private Context context;
    private Appointment appointment;
    private OnRescheduleRequestListener listener;
    private Dialog dialog;
    
    // UI Components
    private TextView tvCurrentTitle;
    private TextView tvCurrentDateTime;
    private TextInputEditText etReason;
    private CardView cvDateSelector;
    private CardView cvTimeSelector;
    private TextView tvSelectedDate;
    private TextView tvSelectedTime;
    private MaterialButton btnCancel;
    private MaterialButton btnSubmitRequest;
    private ImageView ivCloseDialog;
    
    // Selected values
    private String selectedDate = "";
    private String selectedTime = "";
    private Calendar selectedCalendar;
    
    public interface OnRescheduleRequestListener {
        void onRescheduleRequested(String reason, String requestedDate, String requestedTime);
    }
    
    public RescheduleRequestDialog(Context context, Appointment appointment, OnRescheduleRequestListener listener) {
        this.context = context;
        this.appointment = appointment;
        this.listener = listener;
        this.selectedCalendar = Calendar.getInstance();
    }
    
    public void show() {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_reschedule_request, null);
        
        initViews(dialogView);
        setupCurrentAppointmentInfo();
        setupClickListeners();
        
        dialog = new AlertDialog.Builder(context)
                .setView(dialogView)
                .setCancelable(true)
                .create();
        
        dialog.show();
    }
    
    private void initViews(View dialogView) {
        tvCurrentTitle = dialogView.findViewById(R.id.tv_current_title);
        tvCurrentDateTime = dialogView.findViewById(R.id.tv_current_datetime);
        etReason = dialogView.findViewById(R.id.et_reason);
        cvDateSelector = dialogView.findViewById(R.id.cv_date_selector);
        cvTimeSelector = dialogView.findViewById(R.id.cv_time_selector);
        tvSelectedDate = dialogView.findViewById(R.id.tv_selected_date);
        tvSelectedTime = dialogView.findViewById(R.id.tv_selected_time);
        btnCancel = dialogView.findViewById(R.id.btn_cancel);
        btnSubmitRequest = dialogView.findViewById(R.id.btn_submit_request);
        ivCloseDialog = dialogView.findViewById(R.id.iv_close_dialog);
    }
    
    private void setupCurrentAppointmentInfo() {
        if (appointment != null) {
            tvCurrentTitle.setText(appointment.getTitle());
            
            // Format current date and time
            String currentDateTime = formatCurrentDateTime();
            tvCurrentDateTime.setText(currentDateTime);
        }
    }
    
    private String formatCurrentDateTime() {
        StringBuilder dateTime = new StringBuilder();
        
        if (appointment.getDate() != null) {
            dateTime.append(appointment.getDate());
        }
        
        if (appointment.getTime() != null) {
            if (dateTime.length() > 0) {
                dateTime.append(" at ");
            }
            dateTime.append(appointment.getTime());
        }
        
        return dateTime.toString();
    }
    
    private void setupClickListeners() {
        // Close dialog
        ivCloseDialog.setOnClickListener(v -> dismiss());
        btnCancel.setOnClickListener(v -> dismiss());
        
        // Date selector
        cvDateSelector.setOnClickListener(v -> showDatePicker());
        
        // Time selector
        cvTimeSelector.setOnClickListener(v -> showTimePicker());
        
        // Submit request
        btnSubmitRequest.setOnClickListener(v -> submitRescheduleRequest());
        
        // Add text change listener for reason field
        etReason.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateForm();
            }
            
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
        
        // Initial form validation
        validateForm();
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        // Set minimum date to tomorrow
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        long minDate = calendar.getTimeInMillis();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> {
                    selectedCalendar.set(Calendar.YEAR, year);
                    selectedCalendar.set(Calendar.MONTH, month);
                    selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    
                    // Format and display selected date
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    selectedDate = dateFormat.format(selectedCalendar.getTime());
                    
                    SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    String displayDate = displayFormat.format(selectedCalendar.getTime());
                    
                    tvSelectedDate.setText(displayDate);
                    validateForm();
                },
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.getDatePicker().setMinDate(minDate);
        datePickerDialog.show();
    }
    
    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                context,
                (view, hourOfDay, minute) -> {
                    selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedCalendar.set(Calendar.MINUTE, minute);
                    
                    // Format and display selected time
                    SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                    selectedTime = timeFormat.format(selectedCalendar.getTime());
                    
                    SimpleDateFormat displayFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
                    String displayTime = displayFormat.format(selectedCalendar.getTime());
                    
                    tvSelectedTime.setText(displayTime);
                    validateForm();
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );
        
        timePickerDialog.show();
    }
    
    private void validateForm() {
        String reasonText = etReason.getText() != null ? etReason.getText().toString().trim() : "";
        
        boolean hasReason = !reasonText.isEmpty();
        boolean hasDate = !selectedDate.isEmpty();
        boolean hasTime = !selectedTime.isEmpty();
        
        boolean isValid = hasReason && hasDate && hasTime;
        
        System.out.println("🔍 FORM VALIDATION DEBUG:");
        System.out.println("📝 Has Reason: " + hasReason + " ('" + reasonText + "')");
        System.out.println("📅 Has Date: " + hasDate + " ('" + selectedDate + "')");
        System.out.println("🕐 Has Time: " + hasTime + " ('" + selectedTime + "')");
        System.out.println("✅ Form Valid: " + isValid);
        
        btnSubmitRequest.setEnabled(isValid);
        btnSubmitRequest.setAlpha(isValid ? 1.0f : 0.6f);
        
        // Update button text to show what's missing
        if (!isValid) {
            if (!hasReason) {
                btnSubmitRequest.setText("Enter Reason");
            } else if (!hasDate) {
                btnSubmitRequest.setText("Select Date");
            } else if (!hasTime) {
                btnSubmitRequest.setText("Select Time");
            }
        } else {
            btnSubmitRequest.setText("Submit Request");
        }
    }
    
    private void submitRescheduleRequest() {
        String reason = etReason.getText() != null ? etReason.getText().toString().trim() : "";
        
        if (reason.isEmpty()) {
            Toast.makeText(context, "Please provide a reason for reschedule", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(context, "Please select both date and time", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Show confirmation dialog
        showConfirmationDialog(reason);
    }
    
    private void showConfirmationDialog(String reason) {
        String message = String.format(
                "Request reschedule for:\n\n" +
                "📅 New Date: %s\n" +
                "🕐 New Time: %s\n" +
                "📝 Reason: %s\n\n" +
                "Send this request to Health Coordinator?",
                tvSelectedDate.getText().toString(),
                tvSelectedTime.getText().toString(),
                reason
        );
        
        new AlertDialog.Builder(context)
                .setTitle("Confirm Reschedule Request")
                .setMessage(message)
                .setPositiveButton("Send Request", (dialog, which) -> {
                    if (listener != null) {
                        listener.onRescheduleRequested(reason, selectedDate, selectedTime);
                    }
                    dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void dismiss() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }
    
    public void setOnRescheduleRequestListener(OnRescheduleRequestListener listener) {
        this.listener = listener;
    }
}