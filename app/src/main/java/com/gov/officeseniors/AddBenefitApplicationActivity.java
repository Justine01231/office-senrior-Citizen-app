package com.gov.officeseniors;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.gov.officeseniors.api.ApiResponse;
import com.gov.officeseniors.api.BenefitsApiService;
import com.gov.officeseniors.models.AssignedSeniorsResponse;
import com.gov.officeseniors.models.Senior;
import com.gov.officeseniors.models.SeniorOption;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.ApiClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddBenefitApplicationActivity extends AppCompatActivity {

    private static final String TAG = "AddBenefitApplication";

    // UI
    private TextView tvTitle;
    private ImageView ivBack, ivSave;
    private AutoCompleteTextView spinnerSenior, spinnerApplicationType, spinnerPriority, spinnerStatus;
    private TextInputEditText etApplicationDate, etExpectedDate, etEstimatedAmount, etNotes;
    private MaterialButton btnCancel, btnSave;

    // Data
    private BenefitsApiService apiService;
    private ApiService coreApiService;

    private final List<SeniorOption> availableSeniors = new ArrayList<>();
    private int selectedSeniorId = -1;

    private final String[] applicationTypes = new String[]{
            "Social Security Disability",
            "Medicare Enrollment",
            "Medicaid Application",
            "SNAP Benefits",
            "Housing Voucher",
            "Utility Assistance",
            "Transportation Assistance",
            "Prescription Assistance"
    };

    private final String[] priorities = new String[]{
            "Urgent",
            "High",
            "Medium",
            "Low"
    };

    // Explicit status options for new applications
    private final String[] statuses = new String[]{
            "Pending",
            "Under Review",
            "Incomplete",
            "Approved",
            "Rejected"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_benefit_application);

        initViews();
        initApiService();
        setupDropdowns();
        setupDatePickers();
        setupClickListeners();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tv_title);
        ivBack = findViewById(R.id.iv_back);
        ivSave = findViewById(R.id.iv_save);

        spinnerSenior = findViewById(R.id.spinner_senior);
        spinnerApplicationType = findViewById(R.id.spinner_application_type);
        spinnerPriority = findViewById(R.id.spinner_priority);
        spinnerStatus = findViewById(R.id.spinner_status);

        etApplicationDate = findViewById(R.id.et_application_date);
        etExpectedDate = findViewById(R.id.et_expected_date);
        etEstimatedAmount = findViewById(R.id.et_estimated_amount);
        etNotes = findViewById(R.id.et_notes);

        btnCancel = findViewById(R.id.btn_cancel);
        btnSave = findViewById(R.id.btn_save);

        tvTitle.setText("Add Benefit Application");
        btnSave.setText("SAVE APPLICATION");

        // Default application date to today
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
        etApplicationDate.setText(today);
    }

    private void initApiService() {
        apiService = ApiClient.getClient().create(BenefitsApiService.class);
        coreApiService = RetrofitClient.getInstance(this).getApiService();
    }

    private void setupDropdowns() {
        // Seniors from core API
        loadAssignedSeniors();

        // Application type dropdown
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, applicationTypes);
        spinnerApplicationType.setAdapter(typeAdapter);

        // Priority dropdown
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, priorities);
        spinnerPriority.setAdapter(priorityAdapter);
        spinnerPriority.setText("Medium", false);

        // Status dropdown (optional; defaults to Pending)
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, statuses);
        spinnerStatus.setAdapter(statusAdapter);
        spinnerStatus.setText("Pending", false);
    }

    private void setupDatePickers() {
        etApplicationDate.setOnClickListener(v -> showDatePicker(etApplicationDate, "Application Date"));
        etExpectedDate.setOnClickListener(v -> showDatePicker(etExpectedDate, "Expected Decision Date"));
    }

    private void showDatePicker(TextInputEditText target, String title) {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    String formatted = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            .format(calendar.getTime());
                    target.setText(formatted);
                    Log.d(TAG, title + " selected: " + formatted);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        dialog.setTitle(title);
        dialog.show();
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        ivSave.setOnClickListener(v -> saveApplication());
        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveApplication());
    }

    private void saveApplication() {
        if (!validateForm()) {
            return;
        }

        String seniorId = String.valueOf(selectedSeniorId);
        String type = spinnerApplicationType.getText().toString().trim();

        // Map selected status label to backend-friendly value; default to pending
        String selectedStatusLabel = spinnerStatus.getText().toString().trim();
        String status;
        if (TextUtils.isEmpty(selectedStatusLabel) || "Pending".equalsIgnoreCase(selectedStatusLabel)) {
            status = "pending";
        } else if ("Under Review".equalsIgnoreCase(selectedStatusLabel)) {
            status = "under_review";
        } else if ("Incomplete".equalsIgnoreCase(selectedStatusLabel)) {
            status = "incomplete";
        } else if ("Approved".equalsIgnoreCase(selectedStatusLabel)) {
            status = "approved";
        } else if ("Rejected".equalsIgnoreCase(selectedStatusLabel)) {
            status = "rejected";
        } else {
            status = "pending";
        }

        String priority = spinnerPriority.getText().toString().trim();
        String applicationDate = etApplicationDate.getText().toString().trim();
        String expectedDate = etExpectedDate.getText().toString().trim();
        String estimatedAmount = etEstimatedAmount.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        BenefitsApiService.CreateApplicationRequest request =
                new BenefitsApiService.CreateApplicationRequest(
                        seniorId,
                        type,
                        applicationDate,
                        status,
                        priority,
                        estimatedAmount,
                        notes,
                        null
                );

        Call<ApiResponse<com.gov.officeseniors.models.BenefitApplication>> call =
                apiService.createApplication(request);

        call.enqueue(new Callback<ApiResponse<com.gov.officeseniors.models.BenefitApplication>>() {
            @Override
            public void onResponse(Call<ApiResponse<com.gov.officeseniors.models.BenefitApplication>> call,
                                   Response<ApiResponse<com.gov.officeseniors.models.BenefitApplication>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(AddBenefitApplicationActivity.this,
                            "Application created successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : response.message();
                    Toast.makeText(AddBenefitApplicationActivity.this,
                            "Failed to create application: " + msg,
                            Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Create application failed: " + response.code() + " - " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<com.gov.officeseniors.models.BenefitApplication>> call, Throwable t) {
                Toast.makeText(AddBenefitApplicationActivity.this,
                        "Network error while creating application", Toast.LENGTH_LONG).show();
                Log.e(TAG, "Create application error", t);
            }
        });
    }

    private boolean validateForm() {
        if (spinnerSenior.getText().toString().trim().isEmpty() || selectedSeniorId == -1) {
            Toast.makeText(this, "Please select a senior", Toast.LENGTH_SHORT).show();
            spinnerSenior.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(spinnerApplicationType.getText().toString().trim())) {
            Toast.makeText(this, "Please select application type", Toast.LENGTH_SHORT).show();
            spinnerApplicationType.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(etApplicationDate.getText().toString().trim())) {
            Toast.makeText(this, "Please select application date", Toast.LENGTH_SHORT).show();
            etApplicationDate.requestFocus();
            return false;
        }

        return true;
    }

    private void loadAssignedSeniors() {
        if (coreApiService == null) {
            Log.e(TAG, "coreApiService is null - cannot load assigned seniors");
            return;
        }

        String authHeader = AuthHelper.getAuthorizationHeader(this);
        Call<AssignedSeniorsResponse> call = coreApiService.getAssignedSeniors(authHeader);
        call.enqueue(new Callback<AssignedSeniorsResponse>() {
            @Override
            public void onResponse(Call<AssignedSeniorsResponse> call, Response<AssignedSeniorsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AssignedSeniorsResponse assigned = response.body();
                    List<Senior> seniors = new ArrayList<>();

                    if (assigned.getSeniors() != null) {
                        for (AssignedSeniorsResponse.AssignedSenior as : assigned.getSeniors()) {
                            if (as.getSenior() != null) {
                                seniors.add(as.getSenior());
                            }
                        }
                    }

                    setupSeniorDropdown(seniors);
                } else {
                    Log.e(TAG, "Failed to load assigned seniors for applications: " + response.code());
                    setupSeniorDropdown(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(Call<AssignedSeniorsResponse> call, Throwable t) {
                Log.e(TAG, "Network error loading assigned seniors for applications", t);
                setupSeniorDropdown(new ArrayList<>());
            }
        });
    }

    private void setupSeniorDropdown(List<Senior> seniors) {
        availableSeniors.clear();

        if (seniors.isEmpty()) {
            spinnerSenior.setText("No seniors assigned", false);
            spinnerSenior.setEnabled(false);
            Toast.makeText(this, "No seniors assigned to you. Contact admin.", Toast.LENGTH_LONG).show();
            selectedSeniorId = -1;
            return;
        }

        for (Senior senior : seniors) {
            availableSeniors.add(new SeniorOption(
                    senior.getId(),
                    senior.getFirstName(),
                    senior.getLastName()
            ));
        }

        ArrayAdapter<SeniorOption> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                availableSeniors
        );
        spinnerSenior.setAdapter(adapter);

        // Auto-select first senior
        if (!availableSeniors.isEmpty()) {
            SeniorOption first = availableSeniors.get(0);
            spinnerSenior.setText(first.getDisplayName(), false);
            selectedSeniorId = first.getId();
        }

        spinnerSenior.setOnItemClickListener((parent, view, position, id) -> {
            SeniorOption selected = availableSeniors.get(position);
            selectedSeniorId = selected.getId();
        });
    }
}
