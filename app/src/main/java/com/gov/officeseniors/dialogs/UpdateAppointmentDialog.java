package com.gov.officeseniors.dialogs;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.Appointment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class UpdateAppointmentDialog extends AppCompatDialog {

    private Appointment appointment;
    private OnAppointmentUpdateListener listener;

    // UI Components
    private TextInputEditText etTitle;
    private AutoCompleteTextView spinnerType;
    private TextInputEditText etDate;
    private TextInputEditText etTime;
    private TextInputEditText etLocation;
    private TextInputEditText etNotes;
    private MaterialButton btnCancel;
    private MaterialButton btnUpdate;

    // Date and Time
    private Calendar selectedDateTime = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private SimpleDateFormat displayDateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
    private SimpleDateFormat displayTimeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());

    public interface OnAppointmentUpdateListener {
        void onAppointmentUpdate(String title, String type, String date, String time, String location, String notes);
    }

    public UpdateAppointmentDialog(Context context, Appointment appointment, OnAppointmentUpdateListener listener) {
        super(context);
        this.appointment = appointment;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_update_appointment);

        initViews();
        setupAppointmentTypes();
        populateExistingData();
        setupClickListeners();
    }

    private void initViews() {
        etTitle = findViewById(R.id.et_appointment_title);
        spinnerType = findViewById(R.id.spinner_appointment_type);
        etDate = findViewById(R.id.et_appointment_date);
        etTime = findViewById(R.id.et_appointment_time);
        etLocation = findViewById(R.id.et_location);
        etNotes = findViewById(R.id.et_notes);
        btnCancel = findViewById(R.id.btn_cancel);
        btnUpdate = findViewById(R.id.btn_update);
    }

    private void setupAppointmentTypes() {
        String[] appointmentTypes = {
            "General Checkup",
            "Consultation",
            "Follow-up",
            "Screening",
            "Routine Visit",
            "Emergency",
            "Vaccination",
            "Lab Test",
            "Physical Therapy",
            "Mental Health",
            "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            getContext(),
            android.R.layout.simple_dropdown_item_1line,
            appointmentTypes
        );
        spinnerType.setAdapter(adapter);
    }

    private void populateExistingData() {
        // Populate with existing appointment data
        if (appointment != null) {
            if (appointment.getTitle() != null) {
                etTitle.setText(appointment.getTitle());
            }

            if (appointment.getType() != null) {
                spinnerType.setText(formatTypeForDisplay(appointment.getType()), false);
            }

            if (appointment.getDate() != null) {
                try {
                    selectedDateTime.setTime(dateFormat.parse(appointment.getDate()));
                    etDate.setText(displayDateFormat.format(selectedDateTime.getTime()));
                } catch (Exception e) {
                    etDate.setText(appointment.getDate());
                }
            }

            if (appointment.getTime() != null) {
                try {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(timeFormat.parse(appointment.getTime()));
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, cal.get(Calendar.HOUR_OF_DAY));
                    selectedDateTime.set(Calendar.MINUTE, cal.get(Calendar.MINUTE));
                    etTime.setText(displayTimeFormat.format(cal.getTime()));
                } catch (Exception e) {
                    etTime.setText(appointment.getTime());
                }
            }

            if (appointment.getLocation() != null) {
                etLocation.setText(appointment.getLocation());
            }

            if (appointment.getNotes() != null) {
                etNotes.setText(appointment.getNotes());
            }
        }
    }

    private String formatTypeForDisplay(String type) {
        if (type == null) return "";
        
        // Convert from backend format to display format
        switch (type.toLowerCase()) {
            case "checkup":
            case "check-up":
                return "General Checkup";
            case "consultation":
                return "Consultation";
            case "follow-up":
            case "followup":
                return "Follow-up";
            case "screening":
                return "Screening";
            case "routine":
                return "Routine Visit";
            case "emergency":
                return "Emergency";
            case "vaccination":
                return "Vaccination";
            case "lab test":
            case "labtest":
                return "Lab Test";
            case "physical therapy":
            case "physicaltherapy":
                return "Physical Therapy";
            case "mental health":
            case "mentalhealth":
                return "Mental Health";
            default:
                return type.substring(0, 1).toUpperCase() + type.substring(1).toLowerCase();
        }
    }

    private void setupClickListeners() {
        // Date picker
        etDate.setOnClickListener(v -> showDatePicker());
        etDate.setFocusable(false);
        etDate.setClickable(true);

        // Time picker
        etTime.setOnClickListener(v -> showTimePicker());
        etTime.setFocusable(false);
        etTime.setClickable(true);

        // Cancel button
        btnCancel.setOnClickListener(v -> dismiss());

        // Update button
        btnUpdate.setOnClickListener(v -> updateAppointment());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            getContext(),
            (view, year, month, dayOfMonth) -> {
                selectedDateTime.set(Calendar.YEAR, year);
                selectedDateTime.set(Calendar.MONTH, month);
                selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                etDate.setText(displayDateFormat.format(selectedDateTime.getTime()));
            },
            selectedDateTime.get(Calendar.YEAR),
            selectedDateTime.get(Calendar.MONTH),
            selectedDateTime.get(Calendar.DAY_OF_MONTH)
        );

        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
            getContext(),
            (view, hourOfDay, minute) -> {
                selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedDateTime.set(Calendar.MINUTE, minute);
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
                cal.set(Calendar.MINUTE, minute);
                etTime.setText(displayTimeFormat.format(cal.getTime()));
            },
            selectedDateTime.get(Calendar.HOUR_OF_DAY),
            selectedDateTime.get(Calendar.MINUTE),
            false // Use 12-hour format
        );
        timePickerDialog.show();
    }

    private void updateAppointment() {
        // Validate inputs
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String type = spinnerType.getText() != null ? spinnerType.getText().toString().trim() : "";
        String date = dateFormat.format(selectedDateTime.getTime());
        String time = timeFormat.format(selectedDateTime.getTime());
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";
        String notes = etNotes.getText() != null ? etNotes.getText().toString().trim() : "";

        // Validation
        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        if (type.isEmpty()) {
            spinnerType.setError("Please select appointment type");
            spinnerType.requestFocus();
            return;
        }

        if (etDate.getText() == null || etDate.getText().toString().isEmpty()) {
            etDate.setError("Date is required");
            etDate.requestFocus();
            return;
        }

        if (etTime.getText() == null || etTime.getText().toString().isEmpty()) {
            etTime.setError("Time is required");
            etTime.requestFocus();
            return;
        }

        if (location.isEmpty()) {
            etLocation.setError("Location is required");
            etLocation.requestFocus();
            return;
        }

        // Convert type back to backend format
        String backendType = convertTypeForBackend(type);

        // Callback with updated data
        if (listener != null) {
            listener.onAppointmentUpdate(title, backendType, date, time, location, notes);
        }

        dismiss();
    }

    private String convertTypeForBackend(String displayType) {
        switch (displayType) {
            case "General Checkup":
                return "checkup";
            case "Consultation":
                return "consultation";
            case "Follow-up":
                return "follow-up";
            case "Screening":
                return "screening";
            case "Routine Visit":
                return "routine";
            case "Emergency":
                return "emergency";
            case "Vaccination":
                return "vaccination";
            case "Lab Test":
                return "lab test";
            case "Physical Therapy":
                return "physical therapy";
            case "Mental Health":
                return "mental health";
            default:
                return displayType.toLowerCase();
        }
    }
}
