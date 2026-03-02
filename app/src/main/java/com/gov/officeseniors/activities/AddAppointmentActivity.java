package com.gov.officeseniors.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.CreateAppointmentRequest;
import com.gov.officeseniors.models.AppointmentResponse;
import com.gov.officeseniors.models.SeniorOption;
import com.gov.officeseniors.models.AssignedSeniorsResponse;
import com.gov.officeseniors.models.Senior;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.AppointmentManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddAppointmentActivity extends AppCompatActivity {

    // UI Components
    private TextInputEditText etTitle, etLocation, etDoctorName, etContactPhone, etNotes;
    private TextInputLayout tilTitle, tilType, tilDate, tilTime, tilLocation, tilDoctorName, tilContactPhone, tilNotes, tilSeniorSelection;
    private AutoCompleteTextView actvType, actvSeniorSelection;
    private TextInputEditText etDate, etTime;
    private MaterialButton btnSaveAppointment, btnCancel;
    
    // Data
    private ApiService apiService;
    private Calendar selectedDate = Calendar.getInstance();
    private Calendar selectedTime = Calendar.getInstance();
    private List<SeniorOption> availableSeniors = new ArrayList<>();
    private int selectedSeniorId = -1;
    
    // Appointment Types
    private final String[] appointmentTypes = {
        "Medical Consultation",
        "Follow-up Visit", 
        "Wellness Check",
        "Home Visit",
        "Phone Consultation",
        "Health Assessment",
        "Medication Review",
        "Benefits Review"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_appointment);

        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();

        initViews();
        setupToolbar();
        loadAssignedSeniors();
        setupTypeDropdown();
        setupDateTimePickers();
        setupClickListeners();
    }

    private void initViews() {
        // Text Input Fields
        etTitle = findViewById(R.id.et_title);
        etLocation = findViewById(R.id.et_location);
        etDoctorName = findViewById(R.id.et_doctor_name);
        etContactPhone = findViewById(R.id.et_contact_phone);
        etNotes = findViewById(R.id.et_notes);
        etDate = findViewById(R.id.et_date);
        etTime = findViewById(R.id.et_time);
        
        // Text Input Layouts
        tilTitle = findViewById(R.id.til_title);
        tilType = findViewById(R.id.til_type);
        tilDate = findViewById(R.id.til_date);
        tilTime = findViewById(R.id.til_time);
        tilLocation = findViewById(R.id.til_location);
        tilDoctorName = findViewById(R.id.til_doctor_name);
        tilContactPhone = findViewById(R.id.til_contact_phone);
        tilNotes = findViewById(R.id.til_notes);
        tilSeniorSelection = findViewById(R.id.til_senior_selection);
        
        // Dropdown and Buttons
        actvType = findViewById(R.id.actv_type);
        actvSeniorSelection = findViewById(R.id.actv_senior_selection);
        btnSaveAppointment = findViewById(R.id.btn_save_appointment);
        btnCancel = findViewById(R.id.btn_cancel);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Add Appointment");
        }
        
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadAssignedSeniors() {
        String authToken = "Bearer " + AuthHelper.getAccessToken(this);
        
        Call<AssignedSeniorsResponse> call = apiService.getAssignedSeniors(authToken);
        call.enqueue(new Callback<AssignedSeniorsResponse>() {
            @Override
            public void onResponse(Call<AssignedSeniorsResponse> call, Response<AssignedSeniorsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AssignedSeniorsResponse assignedSeniorsResponse = response.body();
                    if (assignedSeniorsResponse.isSuccess() && assignedSeniorsResponse.getSeniors() != null) {
                        // Extract Senior objects from AssignedSenior objects
                        List<Senior> seniors = new ArrayList<>();
                        for (AssignedSeniorsResponse.AssignedSenior assignedSenior : assignedSeniorsResponse.getSeniors()) {
                            if (assignedSenior.getSenior() != null) {
                                seniors.add(assignedSenior.getSenior());
                            }
                        }
                        setupSeniorDropdown(seniors);
                    } else {
                        // No seniors assigned
                        setupSeniorDropdown(new ArrayList<>());
                    }
                } else {
                    Toast.makeText(AddAppointmentActivity.this, 
                        "Failed to load assigned seniors", Toast.LENGTH_SHORT).show();
                    setupSeniorDropdown(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(Call<AssignedSeniorsResponse> call, Throwable t) {
                Toast.makeText(AddAppointmentActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                setupSeniorDropdown(new ArrayList<>());
            }
        });
    }

    private void setupSeniorDropdown(List<Senior> seniors) {
        availableSeniors.clear();
        
        if (seniors.isEmpty()) {
            // No seniors assigned
            actvSeniorSelection.setText("No seniors assigned");
            actvSeniorSelection.setEnabled(false);
            tilSeniorSelection.setError("No seniors assigned to you. Contact admin.");
            return;
        }

        // Convert seniors to SeniorOption objects
        for (Senior senior : seniors) {
            availableSeniors.add(new SeniorOption(
                senior.getId(), 
                senior.getFirstName(), 
                senior.getLastName()
            ));
        }

        // Setup dropdown adapter
        ArrayAdapter<SeniorOption> adapter = new ArrayAdapter<>(
            this, 
            android.R.layout.simple_dropdown_item_1line, 
            availableSeniors
        );
        actvSeniorSelection.setAdapter(adapter);

        // Smart auto-selection logic
        if (availableSeniors.size() == 1) {
            // Only one senior - auto select
            SeniorOption selectedSenior = availableSeniors.get(0);
            actvSeniorSelection.setText(selectedSenior.getDisplayName());
            selectedSeniorId = selectedSenior.getId();
            Toast.makeText(this, "Auto-selected: " + selectedSenior.getDisplayName(), 
                Toast.LENGTH_SHORT).show();
        } else {
            // Multiple seniors - auto select first one (lowest ID)
            SeniorOption firstSenior = availableSeniors.get(0);
            actvSeniorSelection.setText(firstSenior.getDisplayName());
            selectedSeniorId = firstSenior.getId();
            Toast.makeText(this, "Auto-selected: " + firstSenior.getDisplayName() + 
                " (you can change this)", Toast.LENGTH_SHORT).show();
        }

        // Setup selection listener
        actvSeniorSelection.setOnItemClickListener((parent, view, position, id) -> {
            SeniorOption selected = availableSeniors.get(position);
            selectedSeniorId = selected.getId();
            tilSeniorSelection.setError(null);
        });
    }

    private void setupTypeDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, 
            android.R.layout.simple_dropdown_item_1line, 
            appointmentTypes
        );
        actvType.setAdapter(adapter);
    }

    private void setupDateTimePickers() {
        // Date Picker
        etDate.setOnClickListener(v -> showDatePicker());
        etDate.setFocusable(false);
        etDate.setClickable(true);
        
        // Time Picker
        etTime.setOnClickListener(v -> showTimePicker());
        etTime.setFocusable(false);
        etTime.setClickable(true);
    }

    private void setupClickListeners() {
        // Ensure button is enabled initially
        btnSaveAppointment.setEnabled(true);
        btnSaveAppointment.setOnClickListener(v -> saveAppointment());
        btnCancel.setOnClickListener(v -> onBackPressed());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                selectedDate.set(Calendar.YEAR, year);
                selectedDate.set(Calendar.MONTH, month);
                selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                etDate.setText(dateFormat.format(selectedDate.getTime()));
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        
        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
            this,
            (view, hourOfDay, minute) -> {
                selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedTime.set(Calendar.MINUTE, minute);
                
                // Format with AM/PM (12-hour format)
                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                etTime.setText(timeFormat.format(selectedTime.getTime()));
            },
            selectedTime.get(Calendar.HOUR_OF_DAY),
            selectedTime.get(Calendar.MINUTE),
            false // 12-hour format with AM/PM
        );
        timePickerDialog.show();
    }

    private void saveAppointment() {
        if (!validateInput()) {
            return;
        }

        // Use the selected senior ID from dropdown
        if (selectedSeniorId == -1) {
            Toast.makeText(this, "Please select a senior", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create appointment request
        CreateAppointmentRequest request = new CreateAppointmentRequest(
            selectedSeniorId,
            etTitle.getText().toString().trim(),
            actvType.getText().toString().trim(),
            etDate.getText().toString().trim(),
            etTime.getText().toString().trim()
        );
        
        // Set optional fields
        String location = etLocation.getText().toString().trim();
        if (!location.isEmpty()) {
            request.setLocation(location);
        }
        
        String doctorName = etDoctorName.getText().toString().trim();
        if (!doctorName.isEmpty()) {
            request.setDoctorName(doctorName);
        }
        
        String contactPhone = etContactPhone.getText().toString().trim();
        if (!contactPhone.isEmpty()) {
            request.setContactPhone(contactPhone);
        }
        
        String notes = etNotes.getText().toString().trim();
        if (!notes.isEmpty()) {
            request.setNotes(notes);
        }

        // Make API call
        String authToken = "Bearer " + AuthHelper.getAccessToken(this);
        Call<AppointmentResponse> call = apiService.createAppointment(authToken, request);
        
        // Disable button to prevent double submission
        btnSaveAppointment.setEnabled(false);
        btnSaveAppointment.setText("Saving...");
        
        call.enqueue(new Callback<AppointmentResponse>() {
            @Override
            public void onResponse(Call<AppointmentResponse> call, Response<AppointmentResponse> response) {
                btnSaveAppointment.setEnabled(true);
                btnSaveAppointment.setText("Save Appointment");
                
                if (response.isSuccessful() && response.body() != null) {
                    AppointmentResponse appointmentResponse = response.body();
                    if (appointmentResponse.isSuccess()) {
                        Toast.makeText(AddAppointmentActivity.this, 
                            "✅ Appointment created successfully!", Toast.LENGTH_SHORT).show();
                        
                        // Trigger real-time notifications for all connected screens
                        AppointmentManager appointmentManager = AppointmentManager.getInstance(AddAppointmentActivity.this);
                        if (appointmentResponse.getData() != null) {
                            appointmentManager.notifyNewAppointmentAdded(appointmentResponse.getData());
                        }
                        appointmentManager.refreshAllAppointments();
                        
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(AddAppointmentActivity.this, 
                            "Error: " + appointmentResponse.getError(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AddAppointmentActivity.this, 
                        "Failed to create appointment", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AppointmentResponse> call, Throwable t) {
                btnSaveAppointment.setEnabled(true);
                btnSaveAppointment.setText("Save Appointment");
                Toast.makeText(AddAppointmentActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateInput() {
        boolean isValid = true;

        // Clear previous errors
        tilSeniorSelection.setError(null);
        tilTitle.setError(null);
        tilType.setError(null);
        tilDate.setError(null);
        tilTime.setError(null);

        // Validate senior selection
        if (selectedSeniorId == -1) {
            tilSeniorSelection.setError("Please select a senior");
            isValid = false;
        }

        // Validate title
        if (etTitle.getText().toString().trim().isEmpty()) {
            tilTitle.setError("Title is required");
            isValid = false;
        }

        // Validate type
        if (actvType.getText().toString().trim().isEmpty()) {
            tilType.setError("Appointment type is required");
            isValid = false;
        }

        // Validate date
        if (etDate.getText().toString().trim().isEmpty()) {
            tilDate.setError("Date is required");
            isValid = false;
        }

        // Validate time
        if (etTime.getText().toString().trim().isEmpty()) {
            tilTime.setError("Time is required");
            isValid = false;
        }

        return isValid;
    }
}
