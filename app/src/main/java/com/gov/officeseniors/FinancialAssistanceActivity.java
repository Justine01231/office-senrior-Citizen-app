package com.gov.officeseniors;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.text.Editable;
import android.text.TextWatcher;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.gov.officeseniors.adapters.FinancialDistributionAdapter;
import com.gov.officeseniors.models.FinancialDistribution;
import com.gov.officeseniors.models.FinancialDistributionRequest;
import com.gov.officeseniors.models.FinancialDistributionResponse;
import com.gov.officeseniors.models.FinancialStatsResponse;
import com.gov.officeseniors.models.Senior;
import com.gov.officeseniors.models.SeniorsResponse;
import com.gov.officeseniors.remote.ApiResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FinancialAssistanceActivity extends AppCompatActivity
        implements FinancialDistributionAdapter.OnDistributionClickListener {

    private static final String TAG = "FinancialAssistance";

    // UI Components
    private MaterialToolbar toolbar;
    private RecyclerView rvDistributions;
    private ProgressBar progressBar;
    private View layoutEmptyState;
    private MaterialButton btnNewDistribution;
    private AutoCompleteTextView spinnerFilter;
    private TextInputEditText etSearch;
    private ChipGroup chipGroupCategory;

    // Stats Cards
    private TextView tvTotalDistributed, tvTotalClaimed, tvTotalUnclaimed;

    // Data
    private ApiService apiService;
    private FinancialDistributionAdapter adapter;
    private List<FinancialDistribution> distributionList = new ArrayList<>();
    private List<FinancialDistribution> filteredList = new ArrayList<>();
    private String currentFilter = "all";
    private String currentCategory = "all";
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_financial_assistance);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupFilters();
        loadStatistics();
        loadDistributions();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvDistributions = findViewById(R.id.rv_distributions);
        progressBar = findViewById(R.id.progress_bar);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        btnNewDistribution = findViewById(R.id.btn_new_distribution);
        spinnerFilter = findViewById(R.id.spinner_filter);
        etSearch = findViewById(R.id.et_search);
        chipGroupCategory = findViewById(R.id.chip_group_category);

        // Stats
        tvTotalDistributed = findViewById(R.id.tv_total_distributed);
        tvTotalClaimed = findViewById(R.id.tv_total_claimed);
        tvTotalUnclaimed = findViewById(R.id.tv_total_unclaimed);

        apiService = RetrofitClient.getInstance().create(ApiService.class);

        // Button listeners
        btnNewDistribution.setOnClickListener(v -> showNewDistributionDialog());

        // Search listener
        setupSearchListener();

        // Category filter listener
        setupCategoryFilterListener();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Financial Assistance");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        Log.d(TAG, "════════════════════════════════════════");
        Log.d(TAG, "Setting up RecyclerView");
        Log.d(TAG, "RecyclerView null: " + (rvDistributions == null));
        Log.d(TAG, "Distribution list size: " + distributionList.size());

        adapter = new FinancialDistributionAdapter(this, distributionList, this);
        rvDistributions.setLayoutManager(new LinearLayoutManager(this));
        rvDistributions.setAdapter(adapter);

        Log.d(TAG, "Adapter set on RecyclerView");
        Log.d(TAG, "RecyclerView visibility: " + rvDistributions.getVisibility());
        Log.d(TAG, "RecyclerView width: " + rvDistributions.getWidth());
        Log.d(TAG, "RecyclerView height: " + rvDistributions.getHeight());
        Log.d(TAG, "════════════════════════════════════════");
    }

    private void setupFilters() {
        String[] filters = { "All", "Unclaimed", "Claimed" };
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, filters);
        spinnerFilter.setAdapter(filterAdapter);
        spinnerFilter.setText("All", false);

        spinnerFilter.setOnItemClickListener((parent, view, position, id) -> {
            String selected = filters[position];
            currentFilter = selected.toLowerCase();
            applyFilters();
        });
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().toLowerCase().trim();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupCategoryFilterListener() {
        chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty())
                return;

            int selectedId = checkedIds.get(0);
            if (selectedId == R.id.chip_all_categories) {
                currentCategory = "all";
            } else if (selectedId == R.id.chip_medical) {
                currentCategory = "Medical Subsidy";
            } else if (selectedId == R.id.chip_emergency) {
                currentCategory = "Emergency Aid";
            } else if (selectedId == R.id.chip_monthly) {
                currentCategory = "Monthly Allowance";
            } else if (selectedId == R.id.chip_other) {
                currentCategory = "Other";
            }
            applyFilters();
        });
    }

    private void applyFilters() {
        filteredList.clear();

        for (FinancialDistribution distribution : distributionList) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    distribution.getSeniorName().toLowerCase().contains(searchQuery);

            boolean matchesStatus = currentFilter.equals("all") ||
                    (currentFilter.equals("unclaimed") && distribution.isUnclaimed()) ||
                    (currentFilter.equals("claimed") && !distribution.isUnclaimed());

            boolean matchesCategory = currentCategory.equals("all") ||
                    distribution.getCategory().equals(currentCategory);

            if (matchesSearch && matchesStatus && matchesCategory) {
                filteredList.add(distribution);
            }
        }

        // Update adapter with filtered list
        adapter = new FinancialDistributionAdapter(this, filteredList, this);
        rvDistributions.setAdapter(adapter);

        // Update empty state
        if (filteredList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            rvDistributions.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvDistributions.setVisibility(View.VISIBLE);
        }

        Log.d(TAG, "Filters applied - Total: " + distributionList.size() +
                ", Filtered: " + filteredList.size());
    }

    private void loadStatistics() {
        String token = "Bearer " + AuthHelper.getAccessToken(this);

        apiService.getFinancialStats(token).enqueue(new Callback<FinancialStatsResponse>() {
            @Override
            public void onResponse(Call<FinancialStatsResponse> call, Response<FinancialStatsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    FinancialStatsResponse.StatsData stats = response.body().getData();
                    tvTotalDistributed.setText("₱" + stats.getTotalDistributed());
                    tvTotalClaimed.setText("₱" + stats.getTotalClaimed());
                    tvTotalUnclaimed.setText("₱" + stats.getTotalUnclaimed());
                    Log.d(TAG, "Stats loaded successfully");
                }
            }

            @Override
            public void onFailure(Call<FinancialStatsResponse> call, Throwable t) {
                Log.e(TAG, "Failed to load statistics", t);
            }
        });
    }

    private void loadDistributions() {
        Log.d(TAG, "════════════════════════════════════════");
        Log.d(TAG, "📋 loadDistributions() called");
        Log.d(TAG, "Current filter: " + currentFilter);

        progressBar.setVisibility(View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);

        String token = "Bearer " + AuthHelper.getAccessToken(this);
        String statusFilter = currentFilter.equals("all") ? null : currentFilter;

        Log.d(TAG, "Making API call with filter: " + statusFilter);

        apiService.getFinancialDistributions(statusFilter, null, token)
                .enqueue(new Callback<FinancialDistributionResponse>() {
                    @Override
                    public void onResponse(Call<FinancialDistributionResponse> call,
                            Response<FinancialDistributionResponse> response) {
                        progressBar.setVisibility(View.GONE);

                        Log.d(TAG, "API Response received");
                        Log.d(TAG, "Response code: " + response.code());
                        Log.d(TAG, "Response successful: " + response.isSuccessful());
                        Log.d(TAG, "Response body null: " + (response.body() == null));

                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Log.d(TAG, "✅ Response is successful");
                            Log.d(TAG, "Data from API: " + response.body().getData());
                            Log.d(TAG, "Data size: "
                                    + (response.body().getData() != null ? response.body().getData().size() : "null"));

                            distributionList.clear();
                            distributionList.addAll(response.body().getData());

                            Log.d(TAG, "Distribution list size after adding: " + distributionList.size());
                            Log.d(TAG, "Applying filters to update display");

                            // Apply filters to update the display
                            applyFilters();

                            Log.d(TAG, "✅ Loaded " + distributionList.size() + " distributions");
                            Log.d(TAG, "════════════════════════════════════════");
                        } else {
                            Log.e(TAG, "❌ API call failed");
                            Log.e(TAG, "Response code: " + response.code());
                            Log.e(TAG, "Response message: " + response.message());
                            if (response.body() != null) {
                                Log.e(TAG, "Response body success: " + response.body().isSuccess());
                                Log.e(TAG, "Response body message: " + response.body().getMessage());
                            }
                            Toast.makeText(FinancialAssistanceActivity.this,
                                    "Failed to load distributions", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<FinancialDistributionResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        layoutEmptyState.setVisibility(View.VISIBLE);

                        Log.e(TAG, "❌ API call failed with exception");
                        Log.e(TAG, "Error message: " + t.getMessage());
                        Log.e(TAG, "Error class: " + t.getClass().getName());
                        t.printStackTrace();

                        Toast.makeText(FinancialAssistanceActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Failed to load distributions", t);
                    }
                });
    }

    private void refreshData() {
        loadStatistics();
        loadDistributions();
    }

    private void showNewDistributionDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_new_distribution, null);

        // Dialog views
        AutoCompleteTextView spinnerSenior = dialogView.findViewById(R.id.spinner_senior);
        TextInputEditText etAmount = dialogView.findViewById(R.id.et_amount);
        AutoCompleteTextView spinnerCategory = dialogView.findViewById(R.id.spinner_category);
        TextInputEditText etDate = dialogView.findViewById(R.id.et_distribution_date);
        TextInputEditText etDescription = dialogView.findViewById(R.id.et_description);

        // Setup category spinner
        String[] categories = { "Emergency Aid", "Monthly Allowance", "Medical Subsidy",
                "Housing Support", "Other" };
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, categories);
        spinnerCategory.setAdapter(categoryAdapter);

        // Setup date picker
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        etDate.setText(dateFormat.format(calendar.getTime()));

        etDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {
                        calendar.set(year, month, day);
                        etDate.setText(dateFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        // Load seniors for dropdown
        loadSeniorsForDialog(spinnerSenior);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("New Financial Distribution")
                .setView(dialogView)
                .setPositiveButton("Create", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            MaterialButton btnCreate = (MaterialButton) dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnCreate.setOnClickListener(v -> {
                // Validate inputs
                String seniorText = spinnerSenior.getText().toString().trim();
                String amountText = etAmount.getText().toString().trim();
                String category = spinnerCategory.getText().toString().trim();
                String date = etDate.getText().toString().trim();
                String description = etDescription.getText().toString().trim();

                if (seniorText.isEmpty() || amountText.isEmpty() || category.isEmpty()) {
                    Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Extract senior ID from spinner text (format: "Name (ID: 5)")
                int seniorId = extractSeniorId(seniorText);
                if (seniorId == -1) {
                    Toast.makeText(this, "Invalid senior selection", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Create distribution
                createDistribution(seniorId, amountText, category, date, description, dialog);
            });
        });

        dialog.show();
    }

    private void loadSeniorsForDialog(AutoCompleteTextView spinner) {
        apiService.getAllSeniors().enqueue(new Callback<SeniorsResponse>() {
            @Override
            public void onResponse(Call<SeniorsResponse> call, Response<SeniorsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<String> seniorNames = new ArrayList<>();
                    for (Senior senior : response.body().getSeniors()) {
                        seniorNames.add(senior.getFirstName() + " " + senior.getLastName() +
                                " (ID: " + senior.getId() + ")");
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            FinancialAssistanceActivity.this,
                            android.R.layout.simple_dropdown_item_1line,
                            seniorNames);
                    spinner.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<SeniorsResponse> call, Throwable t) {
                Log.e(TAG, "Failed to load seniors", t);
            }
        });
    }

    private int extractSeniorId(String seniorText) {
        try {
            int start = seniorText.indexOf("ID: ") + 4;
            int end = seniorText.indexOf(")", start);
            return Integer.parseInt(seniorText.substring(start, end));
        } catch (Exception e) {
            return -1;
        }
    }

    private void createDistribution(int seniorId, String amount, String category,
            String date, String description, AlertDialog dialog) {
        String token = "Bearer " + AuthHelper.getAccessToken(this);
        FinancialDistributionRequest request = new FinancialDistributionRequest(
                seniorId, amount, category, date, description);

        apiService.createFinancialDistribution(request, token)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(FinancialAssistanceActivity.this,
                                    "Distribution created successfully", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                            refreshData();
                        } else {
                            Toast.makeText(FinancialAssistanceActivity.this,
                                    "Failed to create distribution", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(FinancialAssistanceActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Failed to create distribution", t);
                    }
                });
    }

    @Override
    public void onMarkClaimed(FinancialDistribution distribution) {
        new AlertDialog.Builder(this)
                .setTitle("Mark as Claimed")
                .setMessage("Mark this distribution as claimed?")
                .setPositiveButton("Yes", (dialog, which) -> updateStatus(distribution.getId(), "claimed"))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDelete(FinancialDistribution distribution) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Distribution")
                .setMessage("Are you sure you want to delete this distribution?")
                .setPositiveButton("Delete", (dialog, which) -> deleteDistribution(distribution.getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateStatus(int distributionId, String status) {
        String token = "Bearer " + AuthHelper.getAccessToken(this);
        com.gov.officeseniors.models.DistributionStatusRequest request = new com.gov.officeseniors.models.DistributionStatusRequest(
                status);

        apiService.updateDistributionStatus(distributionId, request, token)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(FinancialAssistanceActivity.this,
                                    "Status updated", Toast.LENGTH_SHORT).show();
                            refreshData();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(FinancialAssistanceActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteDistribution(int distributionId) {
        String token = "Bearer " + AuthHelper.getAccessToken(this);

        apiService.deleteDistribution(distributionId, token)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(FinancialAssistanceActivity.this,
                                    "Distribution deleted", Toast.LENGTH_SHORT).show();
                            refreshData();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(FinancialAssistanceActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
