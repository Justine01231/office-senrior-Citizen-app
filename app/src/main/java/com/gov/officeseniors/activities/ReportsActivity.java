package com.gov.officeseniors.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.ReportsResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;

public class ReportsActivity extends AppCompatActivity {

    private Spinner spinnerTimePeriod;
    private MaterialButton btnDetailedReport;
    private MaterialButton btnScheduleReport;
    private MaterialButton btnShareReport;
    private TextView tvTotalSeniors;
    private TextView tvActivePrograms;
    
    // API Service
    private ApiService apiService;
    private String currentPeriod = "30"; // Default to 30 days

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        initViews();
        setupToolbar();
        setupTimePeriodSpinner();
        setupClickListeners();
        loadReportsData();
    }

    private void initViews() {
        spinnerTimePeriod = findViewById(R.id.spinner_time_period);
        btnDetailedReport = findViewById(R.id.btn_detailed_report);
        btnScheduleReport = findViewById(R.id.btn_schedule_report);
        btnShareReport = findViewById(R.id.btn_share_report);
        tvTotalSeniors = findViewById(R.id.tv_total_seniors);
        tvActivePrograms = findViewById(R.id.tv_active_programs);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupTimePeriodSpinner() {
        String[] timePeriods = {
            "Last 7 Days",
            "Last 30 Days", 
            "Last 3 Months",
            "Last 6 Months",
            "Last Year",
            "Custom Range"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            timePeriods
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        
        spinnerTimePeriod.setAdapter(adapter);
        spinnerTimePeriod.setSelection(1); // Default to "Last 30 Days"
        
        spinnerTimePeriod.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                String selectedPeriod = timePeriods[position];
                // Convert display text to API period parameter
                currentPeriod = convertPeriodToApiParam(selectedPeriod);
                loadReportsData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void setupClickListeners() {
        btnDetailedReport.setOnClickListener(v -> {
            Toast.makeText(this, "Opening detailed report... (Coming Soon)", Toast.LENGTH_SHORT).show();
            // TODO: Open detailed report activity
        });

        btnScheduleReport.setOnClickListener(v -> {
            Toast.makeText(this, "Schedule report... (Coming Soon)", Toast.LENGTH_SHORT).show();
            // TODO: Open schedule report dialog
        });

        btnShareReport.setOnClickListener(v -> {
            Toast.makeText(this, "Sharing report... (Coming Soon)", Toast.LENGTH_SHORT).show();
            // TODO: Implement share functionality
        });
    }

    private void loadReportsData() {
        String authToken = "Bearer " + AuthHelper.getAccessToken(this);
        
        Call<ReportsResponse> call = apiService.getReports(authToken, currentPeriod);
        call.enqueue(new Callback<ReportsResponse>() {
            @Override
            public void onResponse(Call<ReportsResponse> call, Response<ReportsResponse> response) {
                android.util.Log.d("ReportsActivity", "API Response received. Success: " + response.isSuccessful());
                if (response.isSuccessful() && response.body() != null) {
                    ReportsResponse reportsResponse = response.body();
                    android.util.Log.d("ReportsActivity", "Response success: " + reportsResponse.isSuccess());
                    if (reportsResponse.isSuccess() && reportsResponse.getData() != null) {
                        android.util.Log.d("ReportsActivity", "Updating UI with reports data");
                        updateUIWithReportsData(reportsResponse.getData());
                    } else {
                        android.util.Log.e("ReportsActivity", "API Error: " + reportsResponse.getError());
                        Toast.makeText(ReportsActivity.this, 
                            "Error: " + reportsResponse.getError(), Toast.LENGTH_SHORT).show();
                        showDefaultData();
                    }
                } else {
                    android.util.Log.e("ReportsActivity", "API call failed. Code: " + response.code());
                    Toast.makeText(ReportsActivity.this, 
                        "Failed to load reports data", Toast.LENGTH_SHORT).show();
                    showDefaultData();
                }
            }

            @Override
            public void onFailure(Call<ReportsResponse> call, Throwable t) {
                Toast.makeText(ReportsActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showDefaultData();
            }
        });
    }
    
    private void updateUIWithReportsData(ReportsResponse.ReportsData data) {
        // Update overview statistics
        ReportsResponse.Overview overview = data.getOverview();
        if (overview != null) {
            tvTotalSeniors.setText(String.valueOf(overview.getTotalSeniors()));
            tvActivePrograms.setText(String.valueOf(overview.getActivePrograms()));
        }
        
        // Update health records chart with real data
        updateHealthRecordsChart(data.getHealthRecords());
        
        // Update other statistics displays
        updateStatisticsDisplay(data);
    }
    
    private void updateHealthRecordsChart(ReportsResponse.HealthRecords healthRecords) {
        if (healthRecords == null) {
            android.util.Log.d("ReportsActivity", "HealthRecords is null");
            return;
        }
        
        // Log the health records data
        android.util.Log.d("ReportsActivity", "Health Records Data:");
        android.util.Log.d("ReportsActivity", "Medications: " + healthRecords.getMedications());
        android.util.Log.d("ReportsActivity", "Checkups: " + healthRecords.getCheckups());
        android.util.Log.d("ReportsActivity", "Emergencies: " + healthRecords.getEmergencies());
        android.util.Log.d("ReportsActivity", "Home Visits: " + healthRecords.getHomeVisits());
        
        // Find the chart bar views and update their heights based on real data
        // Get the maximum value to calculate proportional heights
        int maxValue = Math.max(Math.max(healthRecords.getMedications(), healthRecords.getCheckups()),
                       Math.max(healthRecords.getEmergencies(), healthRecords.getHomeVisits()));
        
        if (maxValue == 0) maxValue = 1; // Avoid division by zero
        
        android.util.Log.d("ReportsActivity", "Max value for scaling: " + maxValue);
        
        // Update chart bars with proportional heights (max height = 120dp)
        updateChartBar(R.id.chart_bar_medications, healthRecords.getMedications(), maxValue);
        updateChartBar(R.id.chart_bar_checkups, healthRecords.getCheckups(), maxValue);
        updateChartBar(R.id.chart_bar_emergencies, healthRecords.getEmergencies(), maxValue);
        updateChartBar(R.id.chart_bar_home_visits, healthRecords.getHomeVisits(), maxValue);
        
        // Update chart labels with real data
        updateChartLabel(R.id.chart_label_medications, "Medications (" + healthRecords.getMedications() + ")");
        updateChartLabel(R.id.chart_label_checkups, "Checkups (" + healthRecords.getCheckups() + ")");
        updateChartLabel(R.id.chart_label_emergencies, "Emergencies (" + healthRecords.getEmergencies() + ")");
        updateChartLabel(R.id.chart_label_home_visits, "Home Visits (" + healthRecords.getHomeVisits() + ")");
        
        // Update chart legend with real data
        updateChartLabel(R.id.tv_legend_medications, healthRecords.getMedications() + " Medications");
        
        // Calculate total appointments for legend (sum of all health record types)
        int totalHealthAppointments = healthRecords.getMedications() + healthRecords.getCheckups() + 
                                    healthRecords.getEmergencies() + healthRecords.getHomeVisits();
        updateChartLabel(R.id.tv_legend_appointments, totalHealthAppointments + " Appointments");
    }
    
    private void updateChartBar(int barId, int value, int maxValue) {
        View chartBar = findViewById(barId);
        if (chartBar != null) {
            // Calculate proportional height (max 120dp)
            int maxHeightDp = 120;
            int heightDp = maxValue > 0 ? (value * maxHeightDp) / maxValue : 0;
            
            // Convert dp to pixels
            float density = getResources().getDisplayMetrics().density;
            int heightPx = (int) (heightDp * density);
            int finalHeight = Math.max(heightPx, (int) (8 * density)); // Minimum 8dp height
            
            android.util.Log.d("ReportsActivity", "Updating bar " + barId + " - Value: " + value + ", HeightDp: " + heightDp + ", HeightPx: " + finalHeight);
            
            // Update the height
            android.view.ViewGroup.LayoutParams params = chartBar.getLayoutParams();
            params.height = finalHeight;
            chartBar.setLayoutParams(params);
        } else {
            android.util.Log.d("ReportsActivity", "Chart bar not found for ID: " + barId);
        }
    }
    
    private void updateChartLabel(int labelId, String text) {
        TextView label = findViewById(labelId);
        if (label != null) {
            label.setText(text);
            android.util.Log.d("ReportsActivity", "Updated label " + labelId + " to: " + text);
        } else {
            android.util.Log.d("ReportsActivity", "Label not found for ID: " + labelId);
        }
    }
    
    private void updateStatisticsDisplay(ReportsResponse.ReportsData data) {
        // For now, we'll just focus on the main statistics
        // Additional UI elements can be added to the layout later
        ReportsResponse.Overview overview = data.getOverview();
        if (overview != null) {
            // Log the additional statistics for now
            android.util.Log.d("ReportsActivity", "Completion Rate: " + overview.getCompletionRate() + "%");
            android.util.Log.d("ReportsActivity", "Total Appointments: " + overview.getTotalAppointments());
        }
        
        // Update staff performance if available
        List<ReportsResponse.StaffPerformance> staffPerformance = data.getStaffPerformance();
        if (staffPerformance != null && !staffPerformance.isEmpty()) {
            android.util.Log.d("ReportsActivity", "🔥 REAL-TIME STAFF PERFORMANCE DATA RECEIVED FROM BACKEND:");
            for (int i = 0; i < staffPerformance.size() && i < 1; i++) { // Only show first staff member for now
                ReportsResponse.StaffPerformance staff = staffPerformance.get(i);
                android.util.Log.d("ReportsActivity", "📊 " + staff.getName() + ": " + staff.getCompletionRate() + "% (" + 
                    staff.getCompletedAppointments() + "/" + staff.getTotalAppointments() + ")");
                
                // Update UI with real data
                TextView staffName = findViewById(R.id.tv_staff_1_name);
                TextView staffRate = findViewById(R.id.tv_staff_1_rate);
                if (staffName != null && staffRate != null) {
                    staffName.setText(staff.getName());
                    staffRate.setText(staff.getCompletionRate() + "%");
                    android.util.Log.d("ReportsActivity", "✅ UPDATED UI WITH REAL STAFF DATA!");
                }
            }
        } else {
            android.util.Log.d("ReportsActivity", "❌ No staff performance data received from backend");
        }
        
        // Update trends if available
        ReportsResponse.Trends trends = data.getTrends();
        if (trends != null) {
            android.util.Log.d("ReportsActivity", "🔥 REAL-TIME TRENDS DATA RECEIVED FROM BACKEND:");
            android.util.Log.d("ReportsActivity", "📈 Seniors Growth: " + trends.getSeniorsGrowth() + "%");
            android.util.Log.d("ReportsActivity", "📈 Appointments Growth: " + trends.getAppointmentsGrowth() + "%");
            android.util.Log.d("ReportsActivity", "📈 Health Records Growth: " + trends.getHealthRecordsGrowth() + "%");
            
            // Update UI with real trends data
            TextView trendSeniors = findViewById(R.id.tv_trend_seniors);
            TextView trendHealthRecords = findViewById(R.id.tv_trend_health_records);
            TextView trendAppointments = findViewById(R.id.tv_trend_appointments);
            
            if (trendSeniors != null) {
                String seniorsText = (trends.getSeniorsGrowth() >= 0 ? "↗ +" : "↘ ") + trends.getSeniorsGrowth() + "%";
                trendSeniors.setText(seniorsText);
                trendSeniors.setTextColor(getResources().getColor(trends.getSeniorsGrowth() >= 0 ? R.color.success : R.color.error));
            }
            
            if (trendHealthRecords != null) {
                String healthText = (trends.getHealthRecordsGrowth() >= 0 ? "↗ +" : "↘ ") + trends.getHealthRecordsGrowth() + "%";
                trendHealthRecords.setText(healthText);
                trendHealthRecords.setTextColor(getResources().getColor(trends.getHealthRecordsGrowth() >= 0 ? R.color.success : R.color.error));
            }
            
            if (trendAppointments != null) {
                String appointmentsText = (trends.getAppointmentsGrowth() >= 0 ? "↗ +" : "↘ ") + trends.getAppointmentsGrowth() + "%";
                trendAppointments.setText(appointmentsText);
                trendAppointments.setTextColor(getResources().getColor(trends.getAppointmentsGrowth() >= 0 ? R.color.success : R.color.error));
            }
            
            android.util.Log.d("ReportsActivity", "✅ UPDATED UI WITH REAL TRENDS DATA!");
        } else {
            android.util.Log.d("ReportsActivity", "❌ No trends data received from backend");
        }
    }
    
    private void showDefaultData() {
        // Fallback to default values if API fails
        tvTotalSeniors.setText("0");
        tvActivePrograms.setText("0");
    }

    private String convertPeriodToApiParam(String displayPeriod) {
        // Convert display text to API period parameter
        switch (displayPeriod) {
            case "Last 7 Days":
                return "7";
            case "Last 30 Days":
                return "30";
            case "Last 3 Months":
                return "90";
            case "Last 6 Months":
                return "180";
            case "Last Year":
                return "365";
            case "Custom Range":
                Toast.makeText(this, "Custom date picker - Coming Soon", Toast.LENGTH_SHORT).show();
                return currentPeriod; // Keep current period
            default:
                return "30"; // Default to 30 days
        }
    }

    // Future implementation methods can be added here as needed
}
