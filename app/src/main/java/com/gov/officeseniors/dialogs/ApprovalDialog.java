package com.gov.officeseniors.dialogs;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.RescheduleRequest;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ApprovalDialog extends Dialog {
    
    private RescheduleRequest request;
    private OnApprovalListener listener;
    
    // UI Components
    private TextView tvSeniorName;
    private TextView tvAppointmentTitle;
    private TextView tvOriginalDateTime;
    private TextView tvRequestedDateTime;
    private TextView tvReason;
    private MaterialCardView cardSelectedDate;
    private MaterialCardView cardSelectedTime;
    private TextView tvSelectedDate;
    private TextView tvSelectedTime;
    private EditText etNotes;
    private MaterialButton btnCancel;
    private MaterialButton btnApprove;
    
    // Selected values
    private String selectedDate;
    private String selectedTime;
    
    public interface OnApprovalListener {
        void onApprove(RescheduleRequest request, String newDate, String newTime, String notes);
    }
    
    public ApprovalDialog(@NonNull Context context, RescheduleRequest request, OnApprovalListener listener) {
        super(context);
        this.request = request;
        this.listener = listener;
        
        // Initialize with requested date/time
        this.selectedDate = request.getRequestedDate();
        this.selectedTime = request.getRequestedTime();
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_approval);
        
        initializeViews();
        populateData();
        setupClickListeners();
        
        // Set dialog properties
        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(R.drawable.bg_loading_dialog);
        }
    }
    
    private void initializeViews() {
        tvSeniorName = findViewById(R.id.tv_senior_name);
        tvAppointmentTitle = findViewById(R.id.tv_appointment_title);
        tvOriginalDateTime = findViewById(R.id.tv_original_datetime);
        tvRequestedDateTime = findViewById(R.id.tv_requested_datetime);
        tvReason = findViewById(R.id.tv_reason);
        cardSelectedDate = findViewById(R.id.card_selected_date);
        cardSelectedTime = findViewById(R.id.card_selected_time);
        tvSelectedDate = findViewById(R.id.tv_selected_date);
        tvSelectedTime = findViewById(R.id.tv_selected_time);
        etNotes = findViewById(R.id.et_notes);
        btnCancel = findViewById(R.id.btn_cancel);
        btnApprove = findViewById(R.id.btn_approve);
    }
    
    private void populateData() {
        tvSeniorName.setText(request.getSeniorName());
        tvAppointmentTitle.setText(request.getAppointmentTitle());
        tvOriginalDateTime.setText(request.getFormattedOriginalDateTime());
        tvRequestedDateTime.setText(request.getFormattedRequestedDateTime());
        tvReason.setText(request.getReason());
        
        updateSelectedDateTime();
    }
    
    private void setupClickListeners() {
        cardSelectedDate.setOnClickListener(v -> showDatePicker());
        cardSelectedTime.setOnClickListener(v -> showTimePicker());
        
        btnCancel.setOnClickListener(v -> dismiss());
        
        btnApprove.setOnClickListener(v -> {
            if (validateInput()) {
                String notes = etNotes.getText().toString().trim();
                if (listener != null) {
                    listener.onApprove(request, selectedDate, selectedTime, notes);
                }
                dismiss();
            }
        });
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        // Set minimum date to tomorrow
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            getContext(),
            (view, year, month, dayOfMonth) -> {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(year, month, dayOfMonth);
                
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                selectedDate = format.format(selectedCalendar.getTime());
                updateSelectedDateTime();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
        datePickerDialog.show();
    }
    
    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(
            getContext(),
            (view, hourOfDay, minute) -> {
                SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.getDefault());
                Calendar timeCalendar = Calendar.getInstance();
                timeCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                timeCalendar.set(Calendar.MINUTE, minute);
                
                selectedTime = format.format(timeCalendar.getTime());
                updateSelectedDateTime();
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        );
        
        timePickerDialog.show();
    }
    
    private void updateSelectedDateTime() {
        if (selectedDate != null) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                Date date = inputFormat.parse(selectedDate);
                tvSelectedDate.setText(outputFormat.format(date));
            } catch (Exception e) {
                tvSelectedDate.setText(selectedDate);
            }
        }
        
        if (selectedTime != null) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
                Date time = inputFormat.parse(selectedTime);
                tvSelectedTime.setText(outputFormat.format(time));
            } catch (Exception e) {
                tvSelectedTime.setText(selectedTime);
            }
        }
        
        // Enable approve button if both date and time are selected
        btnApprove.setEnabled(selectedDate != null && selectedTime != null);
    }
    
    private boolean validateInput() {
        if (TextUtils.isEmpty(selectedDate)) {
            Toast.makeText(getContext(), "Please select a date", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (TextUtils.isEmpty(selectedTime)) {
            Toast.makeText(getContext(), "Please select a time", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
}