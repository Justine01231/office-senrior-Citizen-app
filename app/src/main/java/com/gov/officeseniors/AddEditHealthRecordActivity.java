package com.gov.officeseniors;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.gov.officeseniors.models.HealthRecord;
import com.gov.officeseniors.models.HealthRecordResponse;
import com.gov.officeseniors.models.HealthRecordsResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditHealthRecordActivity extends AppCompatActivity {
    
    private static final String TAG = "AddEditHealthRecord";
    
    // UI Components
    private MaterialToolbar toolbar;
    private AutoCompleteTextView spinnerType;
    private TextInputEditText etTitle;
    private Button btnSave;
    private Button btnCancel;
    
    // Form Sections
    private LinearLayout sectionMedication;
    private LinearLayout sectionAppointment;
    private LinearLayout sectionGeneric;
    private LinearLayout dynamicFormContainer;
    
    // Dynamic form sections (loaded from separate XML files)
    private View currentDynamicForm;
    
    // Medication Fields
    private TextInputEditText etMedicineName;
    private TextInputEditText etDosage;
    private AutoCompleteTextView spinnerFrequency;
    private TextInputEditText etMedReminderTime;
    private TextInputEditText etInstructions;
    private TextInputEditText etRefillDate;
    
    // Appointment Fields
    private TextInputEditText etDoctorName;
    private TextInputEditText etClinic;
    private TextInputEditText etAppointmentDate;
    private TextInputEditText etAppointmentTime;
    private TextInputEditText etPurpose;
    private TextInputEditText etPreparation;
    
    // Generic Fields
    private TextInputEditText etDescription;
    private TextInputEditText etDateTime;
    private TextInputEditText etNotes;
    
    // Some fields still needed for tracking state
    private String currentSelectedType = "";
    private Calendar selectedRefillDate = Calendar.getInstance();
    private Calendar selectedAppointmentDate = Calendar.getInstance();
    
    // Data
    private ApiService apiService;
    private HealthRecord healthRecord;
    private boolean isEditMode = false;
    private boolean isStaffMode = false;
    private int targetSeniorId = -1;
    private String targetSeniorName = "";
    private Calendar selectedDateTime = Calendar.getInstance();
    
    // Health record types
    private final String[] healthTypes = {
        "medication", "appointment", "condition", "test", 
        "vaccination", "emergency", "allergy", "exercise"
    };
    
    private final String[] healthTypeNames = {
        "💊 Medication", "🏥 Medical Appointment", "🩺 Health Condition", "🧪 Medical Test",
        "💉 Vaccination", "🚨 Emergency Contact", "⚠️ Allergy", "🏃‍♂️ Exercise/Therapy"
    };
    
    // Medication frequency options
    private final String[] frequencyOptions = {
        "Once daily", "Twice daily", "Three times daily", "Four times daily",
        "As needed", "Weekly", "Every other day", "Custom schedule"
    };
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_health_record);
        
        // Check authentication
        if (!AuthHelper.isLoggedIn(this)) {
            redirectToLogin();
            return;
        }
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        // Check mode and get data from intent
        Intent intent = getIntent();
        String actionMode = intent.getStringExtra("action_mode");
        isEditMode = "edit".equals(actionMode) || intent.getBooleanExtra("is_edit_mode", false);
        isStaffMode = intent.getBooleanExtra("staff_mode", false) || intent.getBooleanExtra("is_staff_mode", false);
        targetSeniorId = intent.getIntExtra("senior_id", -1);
        targetSeniorName = intent.getStringExtra("senior_name");
        
        // Get health record ID for edit mode
        int healthRecordId = intent.getIntExtra("health_record_id", -1);
        
        // Debug logging
        Log.d(TAG, "Intent extras - actionMode: " + actionMode + ", isEditMode: " + isEditMode + ", isStaffMode: " + isStaffMode + ", targetSeniorId: " + targetSeniorId + ", healthRecordId: " + healthRecordId);
        
        if (isEditMode) {
            healthRecord = (HealthRecord) intent.getSerializableExtra("health_record");
            Log.d(TAG, "🔍 Edit mode - healthRecord from intent: " + (healthRecord != null ? "found" : "null"));
            if (healthRecord != null) {
                Log.d(TAG, "🔍 Intent health record - Type: '" + healthRecord.getType() + "', Title: '" + healthRecord.getTitle() + "'");
                Log.d(TAG, "🔍 Intent emergency fields - Name: '" + healthRecord.getContactName() + "', Phone: '" + healthRecord.getContactPhone() + "', Relationship: '" + healthRecord.getRelationship() + "'");
            }
            // If no health record object passed, load it by ID
            if (healthRecord == null && healthRecordId != -1) {
                Log.d(TAG, "🔍 No health record in intent, loading by ID: " + healthRecordId);
                loadHealthRecordForEdit(healthRecordId);
            }
        }
        
        initViews();
        setupToolbar();
        setupTypeSpinner();
        setupFrequencySpinner();
        setupDateTimePickers();
        setupClickListeners();
        setupTypeChangeListener();
        // setupRecurrenceCheckboxes() - now handled dynamically in exercise form
        
        if (isEditMode && healthRecord != null) {
            Log.d(TAG, "🔍 Calling populateFields() with health record from intent");
            populateFields();
        }
    }
    
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        spinnerType = findViewById(R.id.spinner_type);
        etTitle = findViewById(R.id.et_title);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
        
        // Form sections
        sectionMedication = findViewById(R.id.section_medication);
        sectionAppointment = findViewById(R.id.section_appointment);
        sectionGeneric = findViewById(R.id.section_generic);
        dynamicFormContainer = findViewById(R.id.dynamic_form_container);
        
        // Medication fields
        etMedicineName = findViewById(R.id.et_medicine_name);
        etDosage = findViewById(R.id.et_dosage);
        spinnerFrequency = findViewById(R.id.spinner_frequency);
        etMedReminderTime = findViewById(R.id.et_med_reminder_time);
        etInstructions = findViewById(R.id.et_instructions);
        etRefillDate = findViewById(R.id.et_refill_date);
        
        // Appointment fields
        etDoctorName = findViewById(R.id.et_doctor_name);
        etClinic = findViewById(R.id.et_clinic);
        etAppointmentDate = findViewById(R.id.et_appointment_date);
        etAppointmentTime = findViewById(R.id.et_appointment_time);
        etPurpose = findViewById(R.id.et_purpose);
        etPreparation = findViewById(R.id.et_preparation);
        
        // Generic fields
        etDescription = findViewById(R.id.et_description);
        etDateTime = findViewById(R.id.et_date_time);
        etNotes = findViewById(R.id.et_notes);
        
        // Exercise/Therapy fields (now handled dynamically in loadDynamicForm)
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            
            String title;
            if (isStaffMode) {
                title = (isEditMode ? "Edit" : "Add") + " Health Record";
                if (targetSeniorName != null && !targetSeniorName.isEmpty()) {
                    title += " for " + targetSeniorName;
                }
            } else {
                title = isEditMode ? "Edit Health Record" : "Add Health Record";
            }
            getSupportActionBar().setTitle(title);
        }
        
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }
    
    private void setupTypeSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, healthTypeNames);
        spinnerType.setAdapter(adapter);
    }
    
    private void setupFrequencySpinner() {
        // Medication frequency spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, frequencyOptions);
        spinnerFrequency.setAdapter(adapter);
        
        // Exercise frequency spinner removed - now handled dynamically
    }
    
    private void setupTypeChangeListener() {
        spinnerType.setOnItemClickListener((parent, view, position, id) -> {
            String selectedType = healthTypes[position];
            showFormForType(selectedType);
        });
    }
    
    // Old recurrence setup methods removed - now handled dynamically in setupExerciseFormLogic()
    
    private void setupDateTimePickers() {
        // Generic fields
        if (etDateTime != null) {
            etDateTime.setOnClickListener(v -> showDateTimePicker());
        }
        
        // Medication fields
        if (etMedReminderTime != null) {
            etMedReminderTime.setOnClickListener(v -> showMedicationReminderTimePicker());
        }
        if (etRefillDate != null) {
            etRefillDate.setOnClickListener(v -> showRefillDatePicker());
        }
        
        // Appointment fields
        if (etAppointmentDate != null) {
            etAppointmentDate.setOnClickListener(v -> showAppointmentDatePicker());
        }
        
        // Exercise fields - handled dynamically in setupDynamicFormClickListeners()
        if (etAppointmentTime != null) {
            etAppointmentTime.setOnClickListener(v -> showAppointmentTimePicker());
        }
    }
    
    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveHealthRecord());
        btnCancel.setOnClickListener(v -> finish());
        
        // Date pickers and recurrence listeners handled dynamically in setupDynamicFormClickListeners()
    }
    
    private void populateFields() {
        if (healthRecord == null) return;
        
        Log.d(TAG, "🔍 populateFields() called - Type: '" + healthRecord.getType() + "', Title: '" + healthRecord.getTitle() + "'");
        Log.d(TAG, "🔍 populateFields() emergency fields - Name: '" + healthRecord.getContactName() + "', Phone: '" + healthRecord.getContactPhone() + "', Relationship: '" + healthRecord.getRelationship() + "'");
        
        // Set type and show appropriate form
        String typeName = healthRecord.getTypeIcon() + " " + healthRecord.getTypeName();
        spinnerType.setText(typeName, false);
        currentSelectedType = healthRecord.getType();
        showFormForType(currentSelectedType);
        
        // Set common fields
        etTitle.setText(healthRecord.getTitle());
        
        // Set type-specific fields based on current type
        // Use a delay to ensure dynamic form fields are created first
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            Log.d(TAG, "🔄 Delayed populateTypeSpecificFields() call");
            populateTypeSpecificFields();
        });
    }
    
    private void populateTypeSpecificFields() {
        if (healthRecord == null) return;
        
        Log.d(TAG, "🔍 populateTypeSpecificFields() - Health Record Data:");
        Log.d(TAG, "  - Type: " + healthRecord.getType());
        Log.d(TAG, "  - Title: " + healthRecord.getTitle());
        
        // Show type-specific fields in debug log
        if ("appointment".equals(currentSelectedType)) {
            Log.d(TAG, "  - Doctor Name: " + healthRecord.getDoctorName());
            Log.d(TAG, "  - Clinic/Location: " + healthRecord.getLocation());
            Log.d(TAG, "  - Appointment Date: " + healthRecord.getAppointmentDate());
            Log.d(TAG, "  - DateTime: " + healthRecord.getDateTime());
            Log.d(TAG, "  - Notes: " + healthRecord.getNotes());
        } else if ("medication".equals(currentSelectedType)) {
            Log.d(TAG, "  - Medicine Name: " + healthRecord.getMedicineName());
            Log.d(TAG, "  - Dosage: " + healthRecord.getDosage());
            Log.d(TAG, "  - Frequency: " + healthRecord.getFrequency());
            Log.d(TAG, "  - Reminder Time: " + healthRecord.getReminderTime());
            Log.d(TAG, "  - Notes: " + healthRecord.getNotes());
        } else if ("emergency".equals(currentSelectedType)) {
            Log.d(TAG, "  - Contact Name: " + healthRecord.getContactName());
            Log.d(TAG, "  - Contact Phone: " + healthRecord.getContactPhone());
            Log.d(TAG, "  - Relationship: " + healthRecord.getRelationship());
        } else if ("condition".equals(currentSelectedType)) {
            Log.d(TAG, "  - Severity: " + healthRecord.getSeverity());
            Log.d(TAG, "  - Diagnosed Date: " + healthRecord.getDiagnosedDate());
            Log.d(TAG, "  - Treatment: " + healthRecord.getTreatment());
            Log.d(TAG, "  - Description: " + healthRecord.getDescription());
        } else if ("test".equals(currentSelectedType)) {
            Log.d(TAG, "  - Test Type: " + healthRecord.getTestType());
            Log.d(TAG, "  - Test Date: " + healthRecord.getTestDate());
            Log.d(TAG, "  - Lab Facility: " + healthRecord.getLabFacility());
            Log.d(TAG, "  - Test Results: " + healthRecord.getTestResults());
        } else if ("vaccination".equals(currentSelectedType)) {
            Log.d(TAG, "  - Vaccine Name: " + healthRecord.getVaccineName());
            Log.d(TAG, "  - Vaccination Date: " + healthRecord.getVaccinationDate());
            Log.d(TAG, "  - Next Due Date: " + healthRecord.getNextDueDate());
            Log.d(TAG, "  - Vaccine Provider: " + healthRecord.getVaccineProvider());
        } else if ("allergy".equals(currentSelectedType)) {
            Log.d(TAG, "  - Allergen: " + healthRecord.getAllergen());
            Log.d(TAG, "  - Reaction: " + healthRecord.getReaction());
            Log.d(TAG, "  - Allergy Severity: " + healthRecord.getAllergySeverity());
        } else if ("exercise".equals(currentSelectedType) || "therapy".equals(currentSelectedType)) {
            Log.d(TAG, "  - Activity Type: " + healthRecord.getActivityType());
            Log.d(TAG, "  - Duration: " + healthRecord.getDuration());
            Log.d(TAG, "  - Therapist: " + healthRecord.getTherapist());
            Log.d(TAG, "  - Exercise Time: " + healthRecord.getRecurrenceTime());
            Log.d(TAG, "  - Start Date: " + healthRecord.getStartDate());
            Log.d(TAG, "  - End Date: " + healthRecord.getEndDate());
            Log.d(TAG, "  - Recurrence Pattern: " + healthRecord.getRecurrencePattern());
            Log.d(TAG, "  - Weekly Days: " + healthRecord.getRecurrenceDays());
        } else {
            Log.d(TAG, "  - Description: " + healthRecord.getDescription());
            Log.d(TAG, "  - Notes: " + healthRecord.getNotes());
        }
        
        switch (currentSelectedType) {
            case "medication":
                Log.d(TAG, "🔍 populateTypeSpecificFields() - Medication case");
                // Populate medication fields from the specific medication fields
                if (etMedicineName != null && healthRecord.getMedicineName() != null) {
                    etMedicineName.setText(healthRecord.getMedicineName());
                    Log.d(TAG, "✅ Set medicine name: " + healthRecord.getMedicineName());
                }
                if (etDosage != null && healthRecord.getDosage() != null) {
                    etDosage.setText(healthRecord.getDosage());
                    Log.d(TAG, "✅ Set dosage: " + healthRecord.getDosage());
                }
                if (spinnerFrequency != null && healthRecord.getFrequency() != null) {
                    spinnerFrequency.setText(healthRecord.getFrequency());
                    Log.d(TAG, "✅ Set frequency: " + healthRecord.getFrequency());
                }
                if (etMedReminderTime != null && healthRecord.getReminderTime() != null) {
                    etMedReminderTime.setText(healthRecord.getReminderTime());
                    Log.d(TAG, "✅ Set reminder time: " + healthRecord.getReminderTime());
                }
                if (etInstructions != null && healthRecord.getNotes() != null) {
                    etInstructions.setText(healthRecord.getNotes());
                    Log.d(TAG, "✅ Set instructions: " + healthRecord.getNotes());
                }
                // Handle refill date if available
                if (etRefillDate != null && healthRecord.getRefillDate() != null) {
                    etRefillDate.setText(healthRecord.getRefillDate());
                    Log.d(TAG, "✅ Set refill date: " + healthRecord.getRefillDate());
                }
                break;
                
            case "appointment":
                Log.d(TAG, "🔍 populateTypeSpecificFields() - Appointment case");
                // Populate appointment fields from specific fields, not description
                if (etDoctorName != null && healthRecord.getDoctorName() != null) {
                    etDoctorName.setText(healthRecord.getDoctorName());
                    Log.d(TAG, "✅ Set doctor name: " + healthRecord.getDoctorName());
                }
                if (etClinic != null && healthRecord.getLocation() != null) {
                    etClinic.setText(healthRecord.getLocation());
                    Log.d(TAG, "✅ Set clinic/location: " + healthRecord.getLocation());
                }
                if (etAppointmentDate != null && healthRecord.getAppointmentDate() != null) {
                    // Format the appointment date from ISO to display format
                    try {
                        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                        SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                        Date date = isoFormat.parse(healthRecord.getAppointmentDate());
                        if (date != null) {
                            etAppointmentDate.setText(displayFormat.format(date));
                            Log.d(TAG, "✅ Set appointment date: " + displayFormat.format(date));
                        }
                    } catch (Exception e) {
                        // Fallback to original value if parsing fails
                        etAppointmentDate.setText(healthRecord.getAppointmentDate());
                        Log.d(TAG, "✅ Set appointment date (fallback): " + healthRecord.getAppointmentDate());
                    }
                }
                
                // Extract and set appointment time from dateTime field
                if (etAppointmentTime != null && healthRecord.getDateTime() != null) {
                    try {
                        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                        SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
                        Date dateTime = isoFormat.parse(healthRecord.getDateTime());
                        if (dateTime != null) {
                            etAppointmentTime.setText(timeFormat.format(dateTime));
                            Log.d(TAG, "✅ Set appointment time: " + timeFormat.format(dateTime));
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing appointment time from dateTime", e);
                    }
                }
                
                // Set purpose from notes field
                if (etPurpose != null && healthRecord.getNotes() != null) {
                    etPurpose.setText(healthRecord.getNotes());
                    Log.d(TAG, "✅ Set purpose: " + healthRecord.getNotes());
                }
                
                // Set preparation notes from description field
                TextInputEditText etPreparation = findViewById(R.id.et_preparation);
                Log.d(TAG, "🔍 Preparation notes field found: " + (etPreparation != null ? "YES" : "NO"));
                Log.d(TAG, "🔍 Health record description: " + healthRecord.getDescription());
                if (etPreparation != null && healthRecord.getDescription() != null) {
                    etPreparation.setText(healthRecord.getDescription());
                    Log.d(TAG, "✅ Set preparation notes: " + healthRecord.getDescription());
                } else {
                    Log.d(TAG, "📝 No preparation notes to populate (description is null or field not found)");
                }
                break;
                
            case "condition":
                Log.d(TAG, "🔍 populateTypeSpecificFields() - Condition case");
                // Populate condition fields from the dynamic form
                if (currentDynamicForm != null) {
                    AutoCompleteTextView spinnerSeverity = currentDynamicForm.findViewById(R.id.spinner_severity);
                    TextInputEditText etDiagnosedDate = currentDynamicForm.findViewById(R.id.et_diagnosed_date);
                    TextInputEditText etTreatment = currentDynamicForm.findViewById(R.id.et_treatment);
                    
                    if (spinnerSeverity != null && healthRecord.getSeverity() != null) {
                        spinnerSeverity.setText(healthRecord.getSeverity());
                        Log.d(TAG, "✅ Set severity: " + healthRecord.getSeverity());
                    }
                    if (etDiagnosedDate != null && healthRecord.getDiagnosedDate() != null) {
                        etDiagnosedDate.setText(healthRecord.getDiagnosedDate());
                        Log.d(TAG, "✅ Set diagnosed date: " + healthRecord.getDiagnosedDate());
                    }
                    if (etTreatment != null && healthRecord.getTreatment() != null) {
                        etTreatment.setText(healthRecord.getTreatment());
                        Log.d(TAG, "✅ Set treatment: " + healthRecord.getTreatment());
                    }
                } else {
                    Log.d(TAG, "⚠️ Dynamic form not loaded yet for condition populate");
                }
                break;
                
            case "test":
                Log.d(TAG, "🔍 populateTypeSpecificFields() - Test case");
                // Populate test fields from the dynamic form
                if (currentDynamicForm != null) {
                    TextInputEditText etTestType = currentDynamicForm.findViewById(R.id.et_test_type);
                    TextInputEditText etTestDate = currentDynamicForm.findViewById(R.id.et_test_date);
                    TextInputEditText etLabFacility = currentDynamicForm.findViewById(R.id.et_lab_facility);
                    TextInputEditText etTestResults = currentDynamicForm.findViewById(R.id.et_test_results);
                    
                    if (etTestType != null && healthRecord.getTestType() != null) {
                        etTestType.setText(healthRecord.getTestType());
                        Log.d(TAG, "✅ Set test type: " + healthRecord.getTestType());
                    }
                    if (etTestDate != null && healthRecord.getTestDate() != null) {
                        etTestDate.setText(healthRecord.getTestDate());
                        Log.d(TAG, "✅ Set test date: " + healthRecord.getTestDate());
                    }
                    if (etLabFacility != null && healthRecord.getLabFacility() != null) {
                        etLabFacility.setText(healthRecord.getLabFacility());
                        Log.d(TAG, "✅ Set lab facility: " + healthRecord.getLabFacility());
                    }
                    if (etTestResults != null && healthRecord.getTestResults() != null) {
                        etTestResults.setText(healthRecord.getTestResults());
                        Log.d(TAG, "✅ Set test results: " + healthRecord.getTestResults());
                    }
                } else {
                    Log.d(TAG, "⚠️ Dynamic form not loaded yet for test populate");
                }
                break;
                
            case "vaccination":
                Log.d(TAG, "🔍 populateTypeSpecificFields() - Vaccination case");
                // Populate vaccination fields from the dynamic form
                if (currentDynamicForm != null) {
                    TextInputEditText etVaccineName = currentDynamicForm.findViewById(R.id.et_vaccine_name);
                    TextInputEditText etVaccinationDate = currentDynamicForm.findViewById(R.id.et_vaccination_date);
                    TextInputEditText etNextDueDate = currentDynamicForm.findViewById(R.id.et_next_due_date);
                    TextInputEditText etVaccineProvider = currentDynamicForm.findViewById(R.id.et_vaccine_provider);
                    
                    if (etVaccineName != null && healthRecord.getVaccineName() != null) {
                        etVaccineName.setText(healthRecord.getVaccineName());
                        Log.d(TAG, "✅ Set vaccine name: " + healthRecord.getVaccineName());
                    }
                    if (etVaccinationDate != null && healthRecord.getVaccinationDate() != null) {
                        etVaccinationDate.setText(healthRecord.getVaccinationDate());
                        Log.d(TAG, "✅ Set vaccination date: " + healthRecord.getVaccinationDate());
                    }
                    if (etNextDueDate != null && healthRecord.getNextDueDate() != null) {
                        etNextDueDate.setText(healthRecord.getNextDueDate());
                        Log.d(TAG, "✅ Set next due date: " + healthRecord.getNextDueDate());
                    }
                    if (etVaccineProvider != null && healthRecord.getVaccineProvider() != null) {
                        etVaccineProvider.setText(healthRecord.getVaccineProvider());
                        Log.d(TAG, "✅ Set vaccine provider: " + healthRecord.getVaccineProvider());
                    }
                } else {
                    Log.d(TAG, "⚠️ Dynamic form not loaded yet for vaccination populate");
                }
                break;
                
            case "allergy":
                Log.d(TAG, "🔍 populateTypeSpecificFields() - Allergy case");
                // Populate allergy fields from the dynamic form
                if (currentDynamicForm != null) {
                    TextInputEditText etAllergen = currentDynamicForm.findViewById(R.id.et_allergen);
                    TextInputEditText etReaction = currentDynamicForm.findViewById(R.id.et_reaction);
                    AutoCompleteTextView spinnerAllergySeverity = currentDynamicForm.findViewById(R.id.spinner_allergy_severity);
                    
                    if (etAllergen != null && healthRecord.getAllergen() != null) {
                        etAllergen.setText(healthRecord.getAllergen());
                        Log.d(TAG, "✅ Set allergen: " + healthRecord.getAllergen());
                    }
                    if (etReaction != null && healthRecord.getReaction() != null) {
                        etReaction.setText(healthRecord.getReaction());
                        Log.d(TAG, "✅ Set reaction: " + healthRecord.getReaction());
                    }
                    if (spinnerAllergySeverity != null && healthRecord.getAllergySeverity() != null) {
                        spinnerAllergySeverity.setText(healthRecord.getAllergySeverity());
                        Log.d(TAG, "✅ Set allergy severity: " + healthRecord.getAllergySeverity());
                    }
                } else {
                    Log.d(TAG, "⚠️ Dynamic form not loaded yet for allergy populate");
                }
                break;
                
            case "exercise":
            case "therapy":
                Log.d(TAG, "🔍 populateTypeSpecificFields() - Exercise/Therapy case");
                // Populate exercise/therapy fields from the dynamic form
                if (currentDynamicForm != null) {
                    TextInputEditText etActivityType = currentDynamicForm.findViewById(R.id.et_activity_type);
                    TextInputEditText etDuration = currentDynamicForm.findViewById(R.id.et_duration);
                    TextInputEditText etTherapist = currentDynamicForm.findViewById(R.id.et_therapist);
                    TextInputEditText etExerciseTime = currentDynamicForm.findViewById(R.id.et_exercise_time);
                    TextInputEditText etStartDate = currentDynamicForm.findViewById(R.id.et_start_date);
                    TextInputEditText etEndDate = currentDynamicForm.findViewById(R.id.et_end_date);
                    TextInputEditText etWeeklyDays = currentDynamicForm.findViewById(R.id.et_weekly_days);
                    
                    // Populate text fields
                    if (etActivityType != null && healthRecord.getActivityType() != null) {
                        etActivityType.setText(healthRecord.getActivityType());
                        Log.d(TAG, "✅ Set activity type: " + healthRecord.getActivityType());
                    }
                    if (etDuration != null && healthRecord.getDuration() != null) {
                        etDuration.setText(healthRecord.getDuration());
                        Log.d(TAG, "✅ Set duration: " + healthRecord.getDuration());
                    }
                    if (etTherapist != null && healthRecord.getTherapist() != null) {
                        etTherapist.setText(healthRecord.getTherapist());
                        Log.d(TAG, "✅ Set therapist: " + healthRecord.getTherapist());
                    }
                    if (etExerciseTime != null && healthRecord.getRecurrenceTime() != null) {
                        etExerciseTime.setText(healthRecord.getRecurrenceTime());
                        Log.d(TAG, "✅ Set exercise time: " + healthRecord.getRecurrenceTime());
                    }
                    if (etStartDate != null && healthRecord.getStartDate() != null) {
                        etStartDate.setText(healthRecord.getStartDate());
                        Log.d(TAG, "✅ Set start date: " + healthRecord.getStartDate());
                    }
                    if (etEndDate != null && healthRecord.getEndDate() != null) {
                        etEndDate.setText(healthRecord.getEndDate());
                        Log.d(TAG, "✅ Set end date: " + healthRecord.getEndDate());
                    }
                    if (etWeeklyDays != null && healthRecord.getRecurrenceDays() != null) {
                        etWeeklyDays.setText(healthRecord.getRecurrenceDays());
                        Log.d(TAG, "✅ Set weekly days: " + healthRecord.getRecurrenceDays());
                    }
                    
                    // Populate checkboxes based on recurrence pattern
                    populateExerciseRecurrenceCheckboxes(healthRecord.getRecurrencePattern());
                } else {
                    Log.d(TAG, "⚠️ Dynamic form not loaded yet for exercise populate");
                }
                break;
                
            case "emergency":
            case "emergency contact":
                Log.d(TAG, "🔍 populateTypeSpecificFields() - Emergency contact case");
                // For emergency contacts, populate from the specific fields
                TextInputEditText etContactName = findViewById(R.id.et_contact_name);
                TextInputEditText etContactPhone = findViewById(R.id.et_contact_phone);
                TextInputEditText etRelationship = findViewById(R.id.et_relationship);
                
                Log.d(TAG, "🔍 populateTypeSpecificFields() form fields - etContactName: " + (etContactName != null ? "found" : "null") + 
                          ", etContactPhone: " + (etContactPhone != null ? "found" : "null") + 
                          ", etRelationship: " + (etRelationship != null ? "found" : "null"));
                
                if (etContactName != null && healthRecord.getContactName() != null) {
                    etContactName.setText(healthRecord.getContactName());
                    Log.d(TAG, "✅ populateTypeSpecificFields() set contact name: " + healthRecord.getContactName());
                }
                if (etContactPhone != null && healthRecord.getContactPhone() != null) {
                    etContactPhone.setText(healthRecord.getContactPhone());
                    Log.d(TAG, "✅ populateTypeSpecificFields() set contact phone: " + healthRecord.getContactPhone());
                }
                if (etRelationship != null && healthRecord.getRelationship() != null) {
                    etRelationship.setText(healthRecord.getRelationship());
                    Log.d(TAG, "✅ populateTypeSpecificFields() set relationship: " + healthRecord.getRelationship());
                }
                break;
                
            default:
                // Generic fields
                if (etDescription != null) {
                    etDescription.setText(healthRecord.getDescription());
                }
                if (etNotes != null) {
                    etNotes.setText(healthRecord.getNotes());
                }
                break;
        }
    }
    
    private void showFormForType(String type) {
        // Hide all static sections first
        if (sectionMedication != null) sectionMedication.setVisibility(View.GONE);
        if (sectionAppointment != null) sectionAppointment.setVisibility(View.GONE);
        if (sectionGeneric != null) sectionGeneric.setVisibility(View.GONE);
        
        // Clear dynamic form container
        if (dynamicFormContainer != null) {
            dynamicFormContainer.removeAllViews();
            currentDynamicForm = null;
        }
        
        // Show appropriate section based on type
        switch (type.toLowerCase()) {
            case "medication":
                if (sectionMedication != null) {
                    sectionMedication.setVisibility(View.VISIBLE);
                }
                break;
            case "appointment":
                if (sectionAppointment != null) {
                    sectionAppointment.setVisibility(View.VISIBLE);
                }
                break;
            case "condition":
                loadDynamicForm(R.layout.form_condition);
                setupConditionFormLogic();
                break;
            case "test":
                loadDynamicForm(R.layout.form_test);
                setupTestFormLogic();
                break;
            case "vaccination":
                loadDynamicForm(R.layout.form_vaccination);
                setupVaccinationFormLogic();
                break;
            case "emergency":
                loadDynamicForm(R.layout.form_emergency);
                break;
            case "allergy":
                loadDynamicForm(R.layout.form_allergy);
                setupAllergyFormLogic();
                break;
            case "exercise":
                loadDynamicForm(R.layout.form_exercise);
                setupExerciseFormLogic();
                break;
            default:
                if (sectionGeneric != null) {
                    sectionGeneric.setVisibility(View.VISIBLE);
                }
                break;
        }
    }
    
    private void loadDynamicForm(int layoutResId) {
        if (dynamicFormContainer != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            currentDynamicForm = inflater.inflate(layoutResId, dynamicFormContainer, false);
            currentDynamicForm.setVisibility(View.VISIBLE);
            dynamicFormContainer.addView(currentDynamicForm);
            
            // Setup click listeners for date/time fields in the dynamic form
            setupDynamicFormClickListeners();
        }
    }
    
    private void setupExerciseFormLogic() {
        if (currentDynamicForm != null) {
            // Find checkboxes in the exercise form
            CheckBox cbDaily = currentDynamicForm.findViewById(R.id.cb_daily);
            CheckBox cbWeekly = currentDynamicForm.findViewById(R.id.cb_weekly);
            CheckBox cbMonthly = currentDynamicForm.findViewById(R.id.cb_monthly);
            CheckBox cbOneTime = currentDynamicForm.findViewById(R.id.cb_one_time);
            com.google.android.material.textfield.TextInputLayout layoutWeeklyDays = 
                currentDynamicForm.findViewById(R.id.layout_weekly_days);
            
            // Setup checkbox logic
            if (cbDaily != null) {
                cbDaily.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        uncheckOtherExerciseBoxes(cbDaily, cbWeekly, cbMonthly, cbOneTime);
                        if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.GONE);
                    }
                });
            }
            
            if (cbWeekly != null) {
                cbWeekly.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        uncheckOtherExerciseBoxes(cbWeekly, cbDaily, cbMonthly, cbOneTime);
                        if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.VISIBLE);
                    } else {
                        if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.GONE);
                    }
                });
            }
            
            if (cbMonthly != null) {
                cbMonthly.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        uncheckOtherExerciseBoxes(cbMonthly, cbDaily, cbWeekly, cbOneTime);
                        if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.GONE);
                    }
                });
            }
            
            if (cbOneTime != null) {
                cbOneTime.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        uncheckOtherExerciseBoxes(cbOneTime, cbDaily, cbWeekly, cbMonthly);
                        if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.GONE);
                    }
                });
            }
        }
    }
    
    private void uncheckOtherExerciseBoxes(CheckBox checkedBox, CheckBox... otherBoxes) {
        for (CheckBox box : otherBoxes) {
            if (box != null && box != checkedBox) {
                box.setChecked(false);
            }
        }
    }
    
    private void setupConditionFormLogic() {
        if (currentDynamicForm != null) {
            // Setup severity dropdown
            AutoCompleteTextView spinnerSeverity = currentDynamicForm.findViewById(R.id.spinner_severity);
            if (spinnerSeverity != null) {
                String[] severityOptions = {"Mild", "Moderate", "Severe", "Critical"};
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                    android.R.layout.simple_dropdown_item_1line, severityOptions);
                spinnerSeverity.setAdapter(adapter);
                Log.d(TAG, "✅ Severity dropdown setup with " + severityOptions.length + " options");
            }
        }
    }
    
    private void setupTestFormLogic() {
        if (currentDynamicForm != null) {
            // Medical Test form doesn't have dropdowns, but we can add any setup logic here if needed
            Log.d(TAG, "✅ Medical Test form setup completed");
            
            // All fields are text inputs with date picker for test date (handled in setupDynamicFormClickListeners)
            // Test Type - Text input
            // Test Date - Date picker (already handled)
            // Lab/Facility - Text input  
            // Test Results - Multi-line text input
        }
    }
    
    private void setupVaccinationFormLogic() {
        if (currentDynamicForm != null) {
            // Vaccination form doesn't have dropdowns, but we can add any setup logic here if needed
            Log.d(TAG, "✅ Vaccination form setup completed");
            
            // All fields are text inputs with date pickers (handled in setupDynamicFormClickListeners)
            // Vaccine Name - Text input
            // Vaccination Date - Date picker (already handled)
            // Next Due Date - Date picker (already handled)
            // Vaccine Provider - Text input
        }
    }
    
    private void setupAllergyFormLogic() {
        if (currentDynamicForm != null) {
            // Setup allergy severity dropdown
            AutoCompleteTextView spinnerAllergySeverity = currentDynamicForm.findViewById(R.id.spinner_allergy_severity);
            if (spinnerAllergySeverity != null) {
                String[] severityOptions = {"Mild", "Moderate", "Severe", "Life-threatening"};
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                    android.R.layout.simple_dropdown_item_1line, severityOptions);
                spinnerAllergySeverity.setAdapter(adapter);
                Log.d(TAG, "✅ Allergy severity dropdown setup with " + severityOptions.length + " options");
            }
            
            // Other fields are text inputs
            // Allergen - Text input
            // Reaction - Multi-line text input
            // Severity - Dropdown (setup above)
        }
    }
    
    private void populateExerciseRecurrenceCheckboxes(String recurrencePattern) {
        if (currentDynamicForm != null && recurrencePattern != null) {
            CheckBox cbDaily = currentDynamicForm.findViewById(R.id.cb_daily);
            CheckBox cbWeekly = currentDynamicForm.findViewById(R.id.cb_weekly);
            CheckBox cbMonthly = currentDynamicForm.findViewById(R.id.cb_monthly);
            CheckBox cbOneTime = currentDynamicForm.findViewById(R.id.cb_one_time);
            com.google.android.material.textfield.TextInputLayout layoutWeeklyDays = 
                currentDynamicForm.findViewById(R.id.layout_weekly_days);
            
            // Clear all checkboxes first
            if (cbDaily != null) cbDaily.setChecked(false);
            if (cbWeekly != null) cbWeekly.setChecked(false);
            if (cbMonthly != null) cbMonthly.setChecked(false);
            if (cbOneTime != null) cbOneTime.setChecked(false);
            
            // Set the appropriate checkbox based on recurrence pattern
            switch (recurrencePattern.toLowerCase()) {
                case "daily":
                    if (cbDaily != null) cbDaily.setChecked(true);
                    if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.GONE);
                    Log.d(TAG, "✅ Set recurrence: Daily");
                    break;
                case "weekly":
                    if (cbWeekly != null) cbWeekly.setChecked(true);
                    if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.VISIBLE);
                    Log.d(TAG, "✅ Set recurrence: Weekly");
                    break;
                case "monthly":
                    if (cbMonthly != null) cbMonthly.setChecked(true);
                    if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.GONE);
                    Log.d(TAG, "✅ Set recurrence: Monthly");
                    break;
                case "one-time":
                case "onetime":
                    if (cbOneTime != null) cbOneTime.setChecked(true);
                    if (layoutWeeklyDays != null) layoutWeeklyDays.setVisibility(View.GONE);
                    Log.d(TAG, "✅ Set recurrence: One-time");
                    break;
                default:
                    Log.d(TAG, "⚠️ Unknown recurrence pattern: " + recurrencePattern);
                    break;
            }
        }
    }
    
    private String getSelectedRecurrencePattern() {
        if (currentDynamicForm != null) {
            CheckBox cbDaily = currentDynamicForm.findViewById(R.id.cb_daily);
            CheckBox cbWeekly = currentDynamicForm.findViewById(R.id.cb_weekly);
            CheckBox cbMonthly = currentDynamicForm.findViewById(R.id.cb_monthly);
            CheckBox cbOneTime = currentDynamicForm.findViewById(R.id.cb_one_time);
            
            if (cbDaily != null && cbDaily.isChecked()) {
                return "daily";
            } else if (cbWeekly != null && cbWeekly.isChecked()) {
                return "weekly";
            } else if (cbMonthly != null && cbMonthly.isChecked()) {
                return "monthly";
            } else if (cbOneTime != null && cbOneTime.isChecked()) {
                return "one-time";
            }
        }
        return null; // No pattern selected
    }
    
    private void setupDynamicFormClickListeners() {
        if (currentDynamicForm != null) {
            // Exercise form time and date pickers
            TextInputEditText etExerciseTime = currentDynamicForm.findViewById(R.id.et_exercise_time);
            TextInputEditText etStartDate = currentDynamicForm.findViewById(R.id.et_start_date);
            TextInputEditText etEndDate = currentDynamicForm.findViewById(R.id.et_end_date);
            
            if (etExerciseTime != null) {
                etExerciseTime.setOnClickListener(v -> showExerciseTimePicker());
            }
            if (etStartDate != null) {
                etStartDate.setOnClickListener(v -> showStartDatePicker());
            }
            if (etEndDate != null) {
                etEndDate.setOnClickListener(v -> showEndDatePicker());
            }
            
            // Vaccination form date pickers
            TextInputEditText etVaccinationDate = currentDynamicForm.findViewById(R.id.et_vaccination_date);
            TextInputEditText etNextDueDate = currentDynamicForm.findViewById(R.id.et_next_due_date);
            
            if (etVaccinationDate != null) {
                etVaccinationDate.setOnClickListener(v -> showVaccinationDatePicker());
            }
            if (etNextDueDate != null) {
                etNextDueDate.setOnClickListener(v -> showNextDueDatePicker());
            }
            
            // Test form date picker
            TextInputEditText etTestDate = currentDynamicForm.findViewById(R.id.et_test_date);
            if (etTestDate != null) {
                etTestDate.setOnClickListener(v -> showTestDatePicker());
            }
            
            // Condition form date picker
            TextInputEditText etDiagnosedDate = currentDynamicForm.findViewById(R.id.et_diagnosed_date);
            if (etDiagnosedDate != null) {
                etDiagnosedDate.setOnClickListener(v -> showDiagnosedDatePicker());
            }
        }
    }
    
    private void showDateTimePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                selectedDateTime.set(Calendar.YEAR, year);
                selectedDateTime.set(Calendar.MONTH, month);
                selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                
                // Show time picker after date is selected
                TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (timeView, hourOfDay, minute) -> {
                        selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedDateTime.set(Calendar.MINUTE, minute);
                        
                        // Update the text field with 12-hour format
                        String timeString = formatTimeTo12Hour(hourOfDay, minute);
                        SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy 'at' ", Locale.getDefault());
                        etDateTime.setText(displayFormat.format(selectedDateTime.getTime()) + timeString);
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    false); // false = 12-hour format
                timePickerDialog.show();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.show();
    }
    
    private void showMedicationReminderTimePicker() {
        Calendar calendar = Calendar.getInstance();
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
            (view, hourOfDay, minute) -> {
                String timeString = formatTimeTo12Hour(hourOfDay, minute);
                etMedReminderTime.setText(timeString);
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false); // false = 12-hour format
        
        timePickerDialog.show();
    }
    
    private void showRefillDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                selectedRefillDate.set(Calendar.YEAR, year);
                selectedRefillDate.set(Calendar.MONTH, month);
                selectedRefillDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                
                SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                etRefillDate.setText(displayFormat.format(selectedRefillDate.getTime()));
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.show();
    }
    
    private void showAppointmentDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                selectedAppointmentDate.set(Calendar.YEAR, year);
                selectedAppointmentDate.set(Calendar.MONTH, month);
                selectedAppointmentDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                
                SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                etAppointmentDate.setText(displayFormat.format(selectedAppointmentDate.getTime()));
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.show();
    }
    
    private void showAppointmentTimePicker() {
        Calendar calendar = Calendar.getInstance();
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
            (view, hourOfDay, minute) -> {
                String timeString = formatTimeTo12Hour(hourOfDay, minute);
                if (etAppointmentTime != null) {
                    etAppointmentTime.setText(timeString);
                }
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false); // false = 12-hour format
        
        timePickerDialog.show();
    }
    
    private void showExerciseTimePicker() {
        Calendar calendar = Calendar.getInstance();
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
            (view, hourOfDay, minute) -> {
                // Convert to 12-hour format with AM/PM
                String amPm = hourOfDay >= 12 ? "PM" : "AM";
                int hour12 = hourOfDay;
                if (hour12 == 0) {
                    hour12 = 12; // 12 AM
                } else if (hour12 > 12) {
                    hour12 = hour12 - 12; // Convert to 12-hour format
                }
                
                String time = String.format(Locale.getDefault(), "%d:%02d %s", hour12, minute, amPm);
                if (currentDynamicForm != null) {
                    TextInputEditText etExerciseTime = currentDynamicForm.findViewById(R.id.et_exercise_time);
                    if (etExerciseTime != null) {
                        etExerciseTime.setText(time);
                        Log.d(TAG, "✅ Set exercise time (12-hour format): " + time);
                    }
                }
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false); // false = 12-hour format
        
        timePickerDialog.show();
    }
    
    private void showStartDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                if (currentDynamicForm != null) {
                    TextInputEditText etStartDate = currentDynamicForm.findViewById(R.id.et_start_date);
                    if (etStartDate != null) {
                        etStartDate.setText(date);
                    }
                }
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.show();
    }
    
    private void showEndDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                if (currentDynamicForm != null) {
                    TextInputEditText etEndDate = currentDynamicForm.findViewById(R.id.et_end_date);
                    if (etEndDate != null) {
                        etEndDate.setText(date);
                    }
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }
    
    private void saveHealthRecord() {
        if (!validateFields()) {
            return;
        }
        
        // Create or update health record object
        HealthRecord record = isEditMode ? healthRecord : new HealthRecord();
        
        // Get selected type
        String selectedTypeName = spinnerType.getText().toString();
        String selectedType = getTypeFromDisplayName(selectedTypeName);
        // Set type
        record.setType(selectedType);
        currentSelectedType = selectedType; // Update currentSelectedType for the switch statement
        Log.d(TAG, "🔍 SAVE: Set record type to '" + selectedType + "', currentSelectedType = '" + currentSelectedType + "'");
        
        // Set title
        record.setTitle(etTitle.getText().toString().trim());
        Log.d(TAG, "🔍 SAVE: Set record title to '" + etTitle.getText().toString().trim() + "'");
        
        // Set senior ID if in staff mode
        if (isStaffMode && targetSeniorId > 0) {
            record.setSeniorId(targetSeniorId);
            Log.d(TAG, "Setting senior ID: " + targetSeniorId + " for staff mode");
        } else {
            Log.d(TAG, "NOT setting senior ID - isStaffMode: " + isStaffMode + ", targetSeniorId: " + targetSeniorId);
        }
        
        // Set fields based on type
        Log.d(TAG, "🔍 SAVE: currentSelectedType = '" + currentSelectedType + "'");
        switch (currentSelectedType) {
            case "medication":
                // Medication fields are set from the static form fields
                Log.d(TAG, "🔍 SAVE: Setting medication fields");
                
                if (etMedicineName != null && !etMedicineName.getText().toString().trim().isEmpty()) {
                    record.setMedicineName(etMedicineName.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set medicine name: " + etMedicineName.getText().toString().trim());
                }
                
                if (etDosage != null && !etDosage.getText().toString().trim().isEmpty()) {
                    record.setDosage(etDosage.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set dosage: " + etDosage.getText().toString().trim());
                }
                
                if (spinnerFrequency != null && !spinnerFrequency.getText().toString().trim().isEmpty()) {
                    record.setFrequency(spinnerFrequency.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set frequency: " + spinnerFrequency.getText().toString().trim());
                }
                
                if (etMedReminderTime != null && !etMedReminderTime.getText().toString().trim().isEmpty()) {
                    record.setReminderTime(etMedReminderTime.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set reminder time: " + etMedReminderTime.getText().toString().trim());
                }
                
                if (etInstructions != null && !etInstructions.getText().toString().trim().isEmpty()) {
                    record.setNotes(etInstructions.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set instructions: " + etInstructions.getText().toString().trim());
                }
                
                // Handle refill date if available
                if (etRefillDate != null && !etRefillDate.getText().toString().trim().isEmpty()) {
                    record.setRefillDate(etRefillDate.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set refill date: " + etRefillDate.getText().toString().trim());
                }
                break;
                
            case "appointment":
                Log.d(TAG, "🔍 SAVE: Setting appointment fields");
                
                if (etDoctorName != null && !etDoctorName.getText().toString().trim().isEmpty()) {
                    record.setDoctorName(etDoctorName.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set doctor name: " + etDoctorName.getText().toString().trim());
                }
                
                if (etClinic != null && !etClinic.getText().toString().trim().isEmpty()) {
                    record.setLocation(etClinic.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set clinic/location: " + etClinic.getText().toString().trim());
                }
                
                if (etAppointmentDate != null && !etAppointmentDate.getText().toString().trim().isEmpty()) {
                    record.setAppointmentDate(etAppointmentDate.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set appointment date: " + etAppointmentDate.getText().toString().trim());
                }
                
                if (etPurpose != null && !etPurpose.getText().toString().trim().isEmpty()) {
                    record.setNotes(etPurpose.getText().toString().trim());
                    Log.d(TAG, "✅ SAVE: Set purpose: " + etPurpose.getText().toString().trim());
                }
                
                // Save preparation notes to description field
                TextInputEditText etPreparation = findViewById(R.id.et_preparation);
                Log.d(TAG, "🔍 SAVE: Preparation notes field found: " + (etPreparation != null ? "YES" : "NO"));
                if (etPreparation != null) {
                    String prepNotes = etPreparation.getText().toString().trim();
                    Log.d(TAG, "🔍 SAVE: Preparation notes content: '" + prepNotes + "'");
                    if (!prepNotes.isEmpty()) {
                        record.setDescription(prepNotes);
                        Log.d(TAG, "✅ SAVE: Set preparation notes: " + prepNotes);
                    } else {
                        Log.d(TAG, "📝 SAVE: Preparation notes field is empty");
                    }
                } else {
                    Log.d(TAG, "❌ SAVE: Preparation notes field not found!");
                }
                
                // Set appointment date/time as the main datetime if available
                if (etAppointmentDate != null && etAppointmentTime != null && 
                    !etAppointmentDate.getText().toString().trim().isEmpty() && 
                    !etAppointmentTime.getText().toString().trim().isEmpty()) {
                    try {
                        String dateTimeString = etAppointmentDate.getText().toString() + " " + etAppointmentTime.getText().toString();
                        SimpleDateFormat inputFormat = new SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault());
                        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                        record.setDateTime(isoFormat.format(inputFormat.parse(dateTimeString)));
                        Log.d(TAG, "✅ SAVE: Set appointment datetime: " + record.getDateTime());
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing appointment date/time", e);
                    }
                }
                break;
                
            case "condition":
                Log.d(TAG, "🔍 SAVE: Setting condition fields");
                // Save condition fields from the dynamic form
                if (currentDynamicForm != null) {
                    AutoCompleteTextView spinnerSeverity = currentDynamicForm.findViewById(R.id.spinner_severity);
                    TextInputEditText etDiagnosedDate = currentDynamicForm.findViewById(R.id.et_diagnosed_date);
                    TextInputEditText etTreatment = currentDynamicForm.findViewById(R.id.et_treatment);
                    
                    if (spinnerSeverity != null && !spinnerSeverity.getText().toString().trim().isEmpty()) {
                        record.setSeverity(spinnerSeverity.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set severity: " + spinnerSeverity.getText().toString().trim());
                    }
                    if (etDiagnosedDate != null && !etDiagnosedDate.getText().toString().trim().isEmpty()) {
                        record.setDiagnosedDate(etDiagnosedDate.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set diagnosed date: " + etDiagnosedDate.getText().toString().trim());
                    }
                    if (etTreatment != null && !etTreatment.getText().toString().trim().isEmpty()) {
                        record.setTreatment(etTreatment.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set treatment: " + etTreatment.getText().toString().trim());
                    }
                }
                break;
                
            case "test":
                Log.d(TAG, "🔍 SAVE: Setting test fields");
                // Save test fields from the dynamic form
                if (currentDynamicForm != null) {
                    TextInputEditText etTestType = currentDynamicForm.findViewById(R.id.et_test_type);
                    TextInputEditText etTestDate = currentDynamicForm.findViewById(R.id.et_test_date);
                    TextInputEditText etLabFacility = currentDynamicForm.findViewById(R.id.et_lab_facility);
                    TextInputEditText etTestResults = currentDynamicForm.findViewById(R.id.et_test_results);
                    
                    if (etTestType != null && !etTestType.getText().toString().trim().isEmpty()) {
                        record.setTestType(etTestType.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set test type: " + etTestType.getText().toString().trim());
                    }
                    if (etTestDate != null && !etTestDate.getText().toString().trim().isEmpty()) {
                        record.setTestDate(etTestDate.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set test date: " + etTestDate.getText().toString().trim());
                    }
                    if (etLabFacility != null && !etLabFacility.getText().toString().trim().isEmpty()) {
                        record.setLabFacility(etLabFacility.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set lab facility: " + etLabFacility.getText().toString().trim());
                    }
                    if (etTestResults != null && !etTestResults.getText().toString().trim().isEmpty()) {
                        record.setTestResults(etTestResults.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set test results: " + etTestResults.getText().toString().trim());
                    }
                }
                break;
                
            case "vaccination":
                Log.d(TAG, "🔍 SAVE: Setting vaccination fields");
                // Save vaccination fields from the dynamic form
                if (currentDynamicForm != null) {
                    TextInputEditText etVaccineName = currentDynamicForm.findViewById(R.id.et_vaccine_name);
                    TextInputEditText etVaccinationDate = currentDynamicForm.findViewById(R.id.et_vaccination_date);
                    TextInputEditText etNextDueDate = currentDynamicForm.findViewById(R.id.et_next_due_date);
                    TextInputEditText etVaccineProvider = currentDynamicForm.findViewById(R.id.et_vaccine_provider);
                    
                    if (etVaccineName != null && !etVaccineName.getText().toString().trim().isEmpty()) {
                        record.setVaccineName(etVaccineName.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set vaccine name: " + etVaccineName.getText().toString().trim());
                    }
                    if (etVaccinationDate != null && !etVaccinationDate.getText().toString().trim().isEmpty()) {
                        record.setVaccinationDate(etVaccinationDate.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set vaccination date: " + etVaccinationDate.getText().toString().trim());
                    }
                    if (etNextDueDate != null && !etNextDueDate.getText().toString().trim().isEmpty()) {
                        record.setNextDueDate(etNextDueDate.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set next due date: " + etNextDueDate.getText().toString().trim());
                    }
                    if (etVaccineProvider != null && !etVaccineProvider.getText().toString().trim().isEmpty()) {
                        record.setVaccineProvider(etVaccineProvider.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set vaccine provider: " + etVaccineProvider.getText().toString().trim());
                    }
                }
                break;
                
            case "allergy":
                Log.d(TAG, "🔍 SAVE: Setting allergy fields");
                // Save allergy fields from the dynamic form
                if (currentDynamicForm != null) {
                    TextInputEditText etAllergen = currentDynamicForm.findViewById(R.id.et_allergen);
                    TextInputEditText etReaction = currentDynamicForm.findViewById(R.id.et_reaction);
                    AutoCompleteTextView spinnerAllergySeverity = currentDynamicForm.findViewById(R.id.spinner_allergy_severity);
                    
                    if (etAllergen != null && !etAllergen.getText().toString().trim().isEmpty()) {
                        record.setAllergen(etAllergen.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set allergen: " + etAllergen.getText().toString().trim());
                    }
                    if (etReaction != null && !etReaction.getText().toString().trim().isEmpty()) {
                        record.setReaction(etReaction.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set reaction: " + etReaction.getText().toString().trim());
                    }
                    if (spinnerAllergySeverity != null && !spinnerAllergySeverity.getText().toString().trim().isEmpty()) {
                        record.setAllergySeverity(spinnerAllergySeverity.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set allergy severity: " + spinnerAllergySeverity.getText().toString().trim());
                    }
                }
                break;
                
            case "exercise":
            case "therapy":
                Log.d(TAG, "🔍 SAVE: Setting exercise/therapy fields");
                // Save exercise/therapy fields from the dynamic form
                if (currentDynamicForm != null) {
                    TextInputEditText etActivityType = currentDynamicForm.findViewById(R.id.et_activity_type);
                    TextInputEditText etDuration = currentDynamicForm.findViewById(R.id.et_duration);
                    TextInputEditText etTherapist = currentDynamicForm.findViewById(R.id.et_therapist);
                    TextInputEditText etExerciseTime = currentDynamicForm.findViewById(R.id.et_exercise_time);
                    TextInputEditText etStartDate = currentDynamicForm.findViewById(R.id.et_start_date);
                    TextInputEditText etEndDate = currentDynamicForm.findViewById(R.id.et_end_date);
                    TextInputEditText etWeeklyDays = currentDynamicForm.findViewById(R.id.et_weekly_days);
                    
                    // Save text fields
                    if (etActivityType != null && !etActivityType.getText().toString().trim().isEmpty()) {
                        record.setActivityType(etActivityType.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set activity type: " + etActivityType.getText().toString().trim());
                    }
                    if (etDuration != null && !etDuration.getText().toString().trim().isEmpty()) {
                        record.setDuration(etDuration.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set duration: " + etDuration.getText().toString().trim());
                    }
                    if (etTherapist != null && !etTherapist.getText().toString().trim().isEmpty()) {
                        record.setTherapist(etTherapist.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set therapist: " + etTherapist.getText().toString().trim());
                    }
                    if (etExerciseTime != null && !etExerciseTime.getText().toString().trim().isEmpty()) {
                        record.setRecurrenceTime(etExerciseTime.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set exercise time: " + etExerciseTime.getText().toString().trim());
                    }
                    if (etStartDate != null && !etStartDate.getText().toString().trim().isEmpty()) {
                        record.setStartDate(etStartDate.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set start date: " + etStartDate.getText().toString().trim());
                    }
                    if (etEndDate != null && !etEndDate.getText().toString().trim().isEmpty()) {
                        record.setEndDate(etEndDate.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set end date: " + etEndDate.getText().toString().trim());
                    }
                    if (etWeeklyDays != null && !etWeeklyDays.getText().toString().trim().isEmpty()) {
                        record.setRecurrenceDays(etWeeklyDays.getText().toString().trim());
                        Log.d(TAG, "✅ SAVE: Set weekly days: " + etWeeklyDays.getText().toString().trim());
                    }
                    
                    // Save recurrence pattern from checkboxes
                    String recurrencePattern = getSelectedRecurrencePattern();
                    if (recurrencePattern != null) {
                        record.setRecurrencePattern(recurrencePattern);
                        Log.d(TAG, "✅ SAVE: Set recurrence pattern: " + recurrencePattern);
                    }
                }
                break;
                
            case "emergency":
                Log.d(TAG, "🔍 SAVE: Processing emergency contact case");
                // Get emergency contact fields from the dynamic form
                TextInputEditText etContactName = findViewById(R.id.et_contact_name);
                TextInputEditText etContactPhone = findViewById(R.id.et_contact_phone);
                TextInputEditText etRelationship = findViewById(R.id.et_relationship);
                
                Log.d(TAG, "🔍 SAVE: Form fields - etContactName: " + (etContactName != null ? "found" : "null") + 
                          ", etContactPhone: " + (etContactPhone != null ? "found" : "null") + 
                          ", etRelationship: " + (etRelationship != null ? "found" : "null"));
                
                if (etContactName != null && etContactPhone != null && etRelationship != null) {
                    String contactName = etContactName.getText().toString().trim();
                    String contactPhone = etContactPhone.getText().toString().trim();
                    String relationship = etRelationship.getText().toString().trim();
                    
                    Log.d(TAG, "🔍 SAVE: Emergency contact data - Name: '" + contactName + "', Phone: '" + contactPhone + "', Relationship: '" + relationship + "'");
                    
                    record.setContactName(contactName);
                    record.setContactPhone(contactPhone);
                    record.setRelationship(relationship);
                    
                    Log.d(TAG, "✅ SAVE: Emergency contact fields set on record");
                } else {
                    Log.e(TAG, "❌ SAVE: Emergency contact fields not found in form");
                    Log.e(TAG, "etContactName: " + (etContactName != null ? "found" : "null"));
                    Log.e(TAG, "etContactPhone: " + (etContactPhone != null ? "found" : "null"));
                    Log.e(TAG, "etRelationship: " + (etRelationship != null ? "found" : "null"));
                    
                    // Set empty strings instead of leaving null
                    record.setContactName("");
                    record.setContactPhone("");
                    record.setRelationship("");
                }
                
                // Emergency contacts don't need description, notes, dateTime, or isRecurring
                // Only send the 3 specific fields: contactName, contactPhone, relationship
                break;
                
                
            default:
                record.setDescription(etDescription.getText().toString().trim());
                record.setNotes(etNotes.getText().toString().trim());
                
                // Set date time in ISO format for generic types
                if (selectedDateTime != null) {
                    SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                    record.setDateTime(isoFormat.format(selectedDateTime.getTime()));
                }
                break;
        }
        
        // Save to API
        if (isEditMode) {
            updateHealthRecord(record);
        } else {
            createHealthRecord(record);
        }
    }
    
    private boolean validateFields() {
        String title = etTitle.getText().toString().trim();
        String type = spinnerType.getText().toString().trim();
        
        if (type.isEmpty()) {
            spinnerType.setError("Please select a type");
            return false;
        }
        
        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            return false;
        }
        
        // Type-specific validation
        switch (currentSelectedType) {
            case "medication":
                if (etMedicineName.getText().toString().trim().isEmpty()) {
                    etMedicineName.setError("Medicine name is required");
                    return false;
                }
                break;
                
            case "appointment":
                if (etDoctorName.getText().toString().trim().isEmpty()) {
                    etDoctorName.setError("Doctor name is required");
                    return false;
                }
                if (etAppointmentDate.getText().toString().trim().isEmpty()) {
                    etAppointmentDate.setError("Appointment date is required");
                    return false;
                }
                if (etAppointmentTime.getText().toString().trim().isEmpty()) {
                    etAppointmentTime.setError("Appointment time is required");
                    return false;
                }
                break;
                
            case "emergency":
                TextInputEditText etContactName = findViewById(R.id.et_contact_name);
                TextInputEditText etContactPhone = findViewById(R.id.et_contact_phone);
                TextInputEditText etRelationship = findViewById(R.id.et_relationship);
                
                if (etContactName != null && etContactName.getText().toString().trim().isEmpty()) {
                    etContactName.setError("Contact name is required");
                    return false;
                }
                if (etContactPhone != null && etContactPhone.getText().toString().trim().isEmpty()) {
                    etContactPhone.setError("Phone number is required");
                    return false;
                }
                if (etRelationship != null && etRelationship.getText().toString().trim().isEmpty()) {
                    etRelationship.setError("Relationship is required");
                    return false;
                }
                break;
                
            case "vaccination":
                TextInputEditText etVaccineName = findViewById(R.id.et_vaccine_name);
                if (etVaccineName != null && etVaccineName.getText().toString().trim().isEmpty()) {
                    etVaccineName.setError("Vaccine name is required");
                    return false;
                }
                break;
                
            case "condition":
                // No required fields for condition - all are optional
                break;
                
            case "test":
                TextInputEditText etTestType = findViewById(R.id.et_test_type);
                if (etTestType != null && etTestType.getText().toString().trim().isEmpty()) {
                    etTestType.setError("Test type is required");
                    return false;
                }
                break;
                
            case "allergy":
                TextInputEditText etAllergen = findViewById(R.id.et_allergen);
                if (etAllergen != null && etAllergen.getText().toString().trim().isEmpty()) {
                    etAllergen.setError("Allergen is required");
                    return false;
                }
                break;
                
            case "exercise":
                TextInputEditText etActivityType = findViewById(R.id.et_activity_type);
                if (etActivityType != null && etActivityType.getText().toString().trim().isEmpty()) {
                    etActivityType.setError("Activity type is required");
                    return false;
                }
                break;
        }
        
        return true;
    }
    
    private String getTypeFromDisplayName(String displayName) {
        for (int i = 0; i < healthTypeNames.length; i++) {
            if (healthTypeNames[i].equals(displayName)) {
                return healthTypes[i];
            }
        }
        return "medication"; // default
    }
    
    private void createHealthRecord(HealthRecord record) {
        Log.d(TAG, "Creating health record: " + record.getTitle());
        Log.d(TAG, "Record details - seniorId: " + record.getSeniorId() + ", type: " + record.getType() + ", title: " + record.getTitle());
        
        // Log emergency contact fields specifically
        if ("emergency".equals(record.getType())) {
            Log.d(TAG, "📤 Sending emergency contact - Name: '" + record.getContactName() + "', Phone: '" + record.getContactPhone() + "', Relationship: '" + record.getRelationship() + "'");
            Log.d(TAG, "📤 Full record object - Type: '" + record.getType() + "', Title: '" + record.getTitle() + "', SeniorId: " + record.getSeniorId());
            
            // Check if fields are null
            Log.d(TAG, "📤 Field null check - contactName is null: " + (record.getContactName() == null) + 
                      ", contactPhone is null: " + (record.getContactPhone() == null) + 
                      ", relationship is null: " + (record.getRelationship() == null));
        }
        
        Call<HealthRecordResponse> call = apiService.createHealthRecord(record);
        call.enqueue(new Callback<HealthRecordResponse>() {
            @Override
            public void onResponse(Call<HealthRecordResponse> call, Response<HealthRecordResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    HealthRecordResponse createResponse = response.body();
                    if (createResponse.isSuccess()) {
                        String message = "Health record created successfully!";
                        if (isStaffMode && targetSeniorName != null && !targetSeniorName.isEmpty()) {
                            message = "Health record created for " + targetSeniorName + "!";
                        }
                        Toast.makeText(AddEditHealthRecordActivity.this, message, Toast.LENGTH_SHORT).show();
                        
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        showError("Failed to create health record: " + createResponse.getMessage());
                    }
                } else {
                    showError("Failed to create health record. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<HealthRecordResponse> call, Throwable t) {
                Log.e(TAG, "Error creating health record", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void updateHealthRecord(HealthRecord record) {
        Log.d(TAG, "Updating health record: " + record.getId());
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Call<HealthRecordsResponse> call = apiService.updateHealthRecord("Bearer " + token, record.getId(), record);
        call.enqueue(new Callback<HealthRecordsResponse>() {
            @Override
            public void onResponse(Call<HealthRecordsResponse> call, Response<HealthRecordsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    HealthRecordsResponse updateResponse = response.body();
                    if (updateResponse.isSuccess()) {
                        Toast.makeText(AddEditHealthRecordActivity.this, 
                            "Health record updated successfully!", Toast.LENGTH_SHORT).show();
                        
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        showError("Failed to update health record: " + updateResponse.getMessage());
                    }
                } else {
                    showError("Failed to update health record. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<HealthRecordsResponse> call, Throwable t) {
                Log.e(TAG, "Error updating health record", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private String formatDateTimeForDisplay(String isoDateTime) {
        try {
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault());
            
            return displayFormat.format(isoFormat.parse(isoDateTime));
        } catch (Exception e) {
            return isoDateTime;
        }
    }
    
    private void loadHealthRecordForEdit(int healthRecordId) {
        Log.d(TAG, "Loading health record for edit: " + healthRecordId);
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            showError("Authentication required");
            return;
        }
        
        Call<HealthRecordResponse> call = apiService.getHealthRecord("Bearer " + token, healthRecordId);
        call.enqueue(new Callback<HealthRecordResponse>() {
            @Override
            public void onResponse(Call<HealthRecordResponse> call, Response<HealthRecordResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    HealthRecordResponse healthResponse = response.body();
                    if (healthResponse.isSuccess() && healthResponse.getData() != null) {
                        healthRecord = healthResponse.getData();
                        Log.d(TAG, "✅ Health record loaded for edit: " + healthRecord.getTitle());
                        
                        // Pre-fill the form with existing data
                        Log.d(TAG, "🔍 Health record loaded - Type: '" + healthRecord.getType() + "', Title: '" + healthRecord.getTitle() + "'");
                        Log.d(TAG, "🔍 Emergency fields in loaded record - Name: '" + healthRecord.getContactName() + "', Phone: '" + healthRecord.getContactPhone() + "', Relationship: '" + healthRecord.getRelationship() + "'");
                        populateFormWithHealthRecord();
                    } else {
                        Log.e(TAG, "Failed to load health record: " + healthResponse.getMessage());
                        showError("Failed to load health record: " + healthResponse.getMessage());
                    }
                } else {
                    Log.e(TAG, "Failed to load health record: " + response.code());
                    showError("Failed to load health record. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<HealthRecordResponse> call, Throwable t) {
                Log.e(TAG, "Network error loading health record", t);
                showError("Network error. Please check your connection.");
            }
        });
    }
    
    private void populateFormWithHealthRecord() {
        if (healthRecord == null) return;
        
        Log.d(TAG, "Populating form with health record data");
        
        // Set type and trigger form section visibility
        if (healthRecord.getType() != null) {
            String type = capitalizeFirst(healthRecord.getType());
            spinnerType.setText(type, false);
            
            // Show appropriate form sections based on type
            showFormForType(healthRecord.getType().toLowerCase());
            
            // Post the field population to ensure form fields are created first
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                Log.d(TAG, "🔄 Delayed population of type-specific fields");
                populateTypeSpecificFieldsDelayed();
            });
        }
        
        // Set title
        if (healthRecord.getTitle() != null) {
            etTitle.setText(healthRecord.getTitle());
        }
        
        // Parse and populate type-specific fields from description and notes
        if (healthRecord.getDescription() != null) {
            String description = healthRecord.getDescription();
            String type = healthRecord.getType() != null ? healthRecord.getType().toLowerCase() : "";
            
            switch (type) {
                case "medication":
                    // For medication records, description often contains medicine name and dosage
                    if (description.contains(" - ")) {
                        String[] parts = description.split(" - ");
                        if (parts.length >= 2) {
                            // First part is usually medicine name
                            if (etMedicineName != null) {
                                etMedicineName.setText(parts[0].trim());
                            }
                            // Second part is usually dosage
                            if (etDosage != null) {
                                etDosage.setText(parts[1].trim());
                            }
                        }
                    } else {
                        // If no clear separation, put whole description as medicine name
                        if (etMedicineName != null) {
                            etMedicineName.setText(description);
                        }
                    }
                    break;
                    
                case "medical appointment":
                case "appointment":
                    // For appointments, description might contain doctor and clinic info
                    if (description.contains(" at ")) {
                        String[] parts = description.split(" at ");
                        if (parts.length >= 2) {
                            if (etDoctorName != null) {
                                etDoctorName.setText(parts[0].trim());
                            }
                            if (etClinic != null) {
                                etClinic.setText(parts[1].trim());
                            }
                        }
                    } else {
                        if (etDoctorName != null) {
                            etDoctorName.setText(description);
                        }
                    }
                    break;
                    
                case "emergency contact":
                case "emergency":
                    Log.d(TAG, "🔍 Populating emergency contact fields");
                    Log.d(TAG, "🔍 Health record type: '" + type + "'");
                    Log.d(TAG, "🔍 Contact data - Name: '" + healthRecord.getContactName() + "', Phone: '" + healthRecord.getContactPhone() + "', Relationship: '" + healthRecord.getRelationship() + "'");
                    
                    // For emergency contacts, populate from the specific fields
                    TextInputEditText etContactName = findViewById(R.id.et_contact_name);
                    TextInputEditText etContactPhone = findViewById(R.id.et_contact_phone);
                    TextInputEditText etRelationship = findViewById(R.id.et_relationship);
                    
                    Log.d(TAG, "🔍 Form fields - etContactName: " + (etContactName != null ? "found" : "null") + 
                              ", etContactPhone: " + (etContactPhone != null ? "found" : "null") + 
                              ", etRelationship: " + (etRelationship != null ? "found" : "null"));
                    
                    if (etContactName != null && healthRecord.getContactName() != null) {
                        etContactName.setText(healthRecord.getContactName());
                        Log.d(TAG, "✅ Set contact name: " + healthRecord.getContactName());
                    }
                    if (etContactPhone != null && healthRecord.getContactPhone() != null) {
                        etContactPhone.setText(healthRecord.getContactPhone());
                        Log.d(TAG, "✅ Set contact phone: " + healthRecord.getContactPhone());
                    }
                    if (etRelationship != null && healthRecord.getRelationship() != null) {
                        etRelationship.setText(healthRecord.getRelationship());
                        Log.d(TAG, "✅ Set relationship: " + healthRecord.getRelationship());
                    }
                    break;
                    
                case "vaccination":
                case "medical test":
                case "health condition":
                case "allergy":
                case "exercise/therapy":
                default:
                    // For generic types, put description in the generic description field
                    if (etDescription != null) {
                        etDescription.setText(description);
                    }
                    break;
            }
        }
        
        // Parse notes for frequency and instructions
        if (healthRecord.getNotes() != null) {
            String notes = healthRecord.getNotes();
            
            // Extract frequency if present
            if (notes.contains("Frequency:")) {
                String[] lines = notes.split("\n");
                for (String line : lines) {
                    if (line.startsWith("Frequency:")) {
                        String frequency = line.replace("Frequency:", "").trim();
                        if (spinnerFrequency != null) {
                            // Map common frequencies to spinner options
                            if (frequency.toLowerCase().contains("once daily") || frequency.toLowerCase().contains("daily")) {
                                spinnerFrequency.setText("Once daily", false);
                            } else if (frequency.toLowerCase().contains("twice daily")) {
                                spinnerFrequency.setText("Twice daily", false);
                            } else if (frequency.toLowerCase().contains("three times")) {
                                spinnerFrequency.setText("Three times daily", false);
                            } else {
                                spinnerFrequency.setText(frequency, false);
                            }
                        }
                        break;
                    }
                }
            }
            
            // Extract instructions if present
            if (notes.contains("Instructions:")) {
                String[] lines = notes.split("\n");
                for (String line : lines) {
                    if (line.startsWith("Instructions:")) {
                        String instructions = line.replace("Instructions:", "").trim();
                        if (etInstructions != null) {
                            etInstructions.setText(instructions);
                        }
                        break;
                    }
                }
            }
            
            // Put full notes in notes field
            if (etNotes != null) {
                etNotes.setText(notes);
            }
        }
        
        // Set reminder time
        if (healthRecord.getReminderTime() != null) {
            if (etMedReminderTime != null) {
                etMedReminderTime.setText(healthRecord.getReminderTime());
            }
        }
        
        // Update toolbar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Edit Health Record");
        }
        
        Log.d(TAG, "✅ Form populated with existing health record data");
    }
    
    // Old showFormSectionForType method removed - now using showFormForType with dynamic forms
    
    private void populateTypeSpecificFieldsDelayed() {
        if (healthRecord == null) return;
        
        String type = healthRecord.getType() != null ? healthRecord.getType().toLowerCase() : "";
        Log.d(TAG, "🔄 Delayed population for type: " + type);
        
        switch (type) {
            case "emergency contact":
            case "emergency":
                Log.d(TAG, "🔍 Delayed populating emergency contact fields");
                Log.d(TAG, "🔍 Contact data - Name: '" + healthRecord.getContactName() + "', Phone: '" + healthRecord.getContactPhone() + "', Relationship: '" + healthRecord.getRelationship() + "'");
                
                // For emergency contacts, populate from the specific fields
                TextInputEditText etContactName = findViewById(R.id.et_contact_name);
                TextInputEditText etContactPhone = findViewById(R.id.et_contact_phone);
                TextInputEditText etRelationship = findViewById(R.id.et_relationship);
                
                Log.d(TAG, "🔍 Delayed form fields - etContactName: " + (etContactName != null ? "found" : "null") + 
                          ", etContactPhone: " + (etContactPhone != null ? "found" : "null") + 
                          ", etRelationship: " + (etRelationship != null ? "found" : "null"));
                
                if (etContactName != null && healthRecord.getContactName() != null) {
                    etContactName.setText(healthRecord.getContactName());
                    Log.d(TAG, "✅ Delayed set contact name: " + healthRecord.getContactName());
                }
                if (etContactPhone != null && healthRecord.getContactPhone() != null) {
                    etContactPhone.setText(healthRecord.getContactPhone());
                    Log.d(TAG, "✅ Delayed set contact phone: " + healthRecord.getContactPhone());
                }
                if (etRelationship != null && healthRecord.getRelationship() != null) {
                    etRelationship.setText(healthRecord.getRelationship());
                    Log.d(TAG, "✅ Delayed set relationship: " + healthRecord.getRelationship());
                }
                break;
                
            // Add other cases if needed for other types
            default:
                Log.d(TAG, "No delayed population needed for type: " + type);
                break;
        }
    }
    
    private void showVaccinationDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                if (currentDynamicForm != null) {
                    TextInputEditText etVaccinationDate = currentDynamicForm.findViewById(R.id.et_vaccination_date);
                    if (etVaccinationDate != null) {
                        etVaccinationDate.setText(date);
                    }
                }
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.show();
    }
    
    private void showNextDueDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                if (currentDynamicForm != null) {
                    TextInputEditText etNextDueDate = currentDynamicForm.findViewById(R.id.et_next_due_date);
                    if (etNextDueDate != null) {
                        etNextDueDate.setText(date);
                    }
                }
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.show();
    }
    
    private void showTestDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                if (currentDynamicForm != null) {
                    TextInputEditText etTestDate = currentDynamicForm.findViewById(R.id.et_test_date);
                    if (etTestDate != null) {
                        etTestDate.setText(date);
                    }
                }
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.show();
    }
    
    private void showDiagnosedDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                if (currentDynamicForm != null) {
                    TextInputEditText etDiagnosedDate = currentDynamicForm.findViewById(R.id.et_diagnosed_date);
                    if (etDiagnosedDate != null) {
                        etDiagnosedDate.setText(date);
                    }
                }
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        
        datePickerDialog.show();
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    /**
     * Formats time from 24-hour format to 12-hour format with AM/PM
     */
    private String formatTimeTo12Hour(int hourOfDay, int minute) {
        String amPm = hourOfDay >= 12 ? "PM" : "AM";
        int hour12 = hourOfDay == 0 ? 12 : (hourOfDay > 12 ? hourOfDay - 12 : hourOfDay);
        return String.format(Locale.getDefault(), "%d:%02d %s", hour12, minute, amPm);
    }
    
    /**
     * Capitalizes the first letter of a string
     */
    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}
