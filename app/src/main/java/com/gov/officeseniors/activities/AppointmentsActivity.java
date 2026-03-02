package com.gov.officeseniors.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.gov.officeseniors.R;
import com.gov.officeseniors.adapters.AppointmentsAdapter;
import com.gov.officeseniors.models.Appointment;
import com.gov.officeseniors.models.AppointmentsResponse;
import com.gov.officeseniors.models.AppointmentResponse;
import com.gov.officeseniors.models.AppointmentStatusUpdateRequest;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.AppointmentManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AppointmentsActivity extends AppCompatActivity implements AppointmentsAdapter.OnAppointmentClickListener, AppointmentManager.AppointmentUpdateListener {

    // UI Components
    private Toolbar toolbar;
    private TabLayout tabLayout;
    private RecyclerView rvAppointments;
    private FloatingActionButton fabAddAppointment;
    private LinearLayout layoutEmptyState;
    
    // Statistics TextViews
    private TextView tvTodayCount;
    private TextView tvThisWeekCount;
    private TextView tvPendingCount;
    
    // Empty State UI
    private TextView tvEmptyTitle;
    private TextView tvEmptySubtitle;
    private String currentTab = "All";
    
    // Adapter and API Service
    private AppointmentsAdapter appointmentsAdapter;
    private ApiService apiService;
    private AppointmentManager appointmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointments);
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        // Initialize real-time appointment manager
        appointmentManager = AppointmentManager.getInstance(this);
        appointmentManager.addListener(this);
        
        initViews();
        setupToolbar();
        setupRecyclerView();
        setupTabLayout();
        setupFAB();
        loadAppointments();
    }

    private void initViews() {
        rvAppointments = findViewById(R.id.rv_appointments);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        tabLayout = findViewById(R.id.tab_layout);
        fabAddAppointment = findViewById(R.id.fab_add_appointment);
        
        // Statistics TextViews
        tvTodayCount = findViewById(R.id.tv_today_count);
        tvThisWeekCount = findViewById(R.id.tv_this_week_count);
        tvPendingCount = findViewById(R.id.tv_pending_count);
        
        // Empty State UI
        tvEmptyTitle = findViewById(R.id.tv_empty_title);
        tvEmptySubtitle = findViewById(R.id.tv_empty_subtitle);
        
        // Load reschedule requests to populate the filter
        loadRescheduleRequestsCount();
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

    private void setupRecyclerView() {
        appointmentsAdapter = new AppointmentsAdapter(this, this);
        rvAppointments.setLayoutManager(new LinearLayoutManager(this));
        rvAppointments.setAdapter(appointmentsAdapter);
    }

    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getText().toString();
                appointmentsAdapter.filterAppointments(currentTab);
                updateEmptyStateForTab(currentTab);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupFAB() {
        fabAddAppointment.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddAppointmentActivity.class);
            // No need to pass senior_id anymore - AddAppointmentActivity will load assigned seniors
            startActivityForResult(intent, 1001);
        });
    }

    private void loadAppointments() {
        String authToken = "Bearer " + AuthHelper.getAccessToken(this);
        
        Call<AppointmentsResponse> call = apiService.getAppointments(authToken);
        call.enqueue(new Callback<AppointmentsResponse>() {
            @Override
            public void onResponse(Call<AppointmentsResponse> call, Response<AppointmentsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AppointmentsResponse appointmentsResponse = response.body();
                    if (appointmentsResponse.isSuccess()) {
                        List<Appointment> appointments = appointmentsResponse.getData();
                        appointmentsAdapter.updateAppointments(appointments != null ? appointments : new ArrayList<>());
                        updateStatistics(appointments != null ? appointments : new ArrayList<>());
                        updateEmptyState();
                    } else {
                        Toast.makeText(AppointmentsActivity.this, 
                            "Error: " + appointmentsResponse.getError(), Toast.LENGTH_SHORT).show();
                        showEmptyState();
                    }
                } else {
                    Toast.makeText(AppointmentsActivity.this, 
                        "Failed to load appointments", Toast.LENGTH_SHORT).show();
                    showEmptyState();
                }
            }

            @Override
            public void onFailure(Call<AppointmentsResponse> call, Throwable t) {
                Toast.makeText(AppointmentsActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showEmptyState();
            }
        });
    }
    

    private void updateEmptyState() {
        boolean isEmpty = appointmentsAdapter.getItemCount() == 0;
        if (isEmpty) {
            rvAppointments.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            // Update empty state message for current tab
            updateEmptyStateForTab(currentTab);
        } else {
            rvAppointments.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void showEmptyState() {
        appointmentsAdapter.updateAppointments(new ArrayList<>());
        updateStatistics(new ArrayList<>());
        updateEmptyState();
    }
    
    private void updateStatistics(List<Appointment> appointments) {
        // Get today's date for comparison
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayStr = dateFormat.format(new Date());
        
        // Get this week's date range
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        String weekStartStr = dateFormat.format(calendar.getTime());
        calendar.add(Calendar.DAY_OF_WEEK, 6);
        String weekEndStr = dateFormat.format(calendar.getTime());
        
        int todayCount = 0;
        int thisWeekCount = 0;
        int pendingCount = 0;
        
        for (Appointment appointment : appointments) {
            String appointmentDate = appointment.getDate();
            boolean isCompleted = "completed".equals(appointment.getStatus());
            
            // Count today's appointments (scheduled only)
            if (todayStr.equals(appointmentDate) && !isCompleted) {
                todayCount++;
            }
            
            // Count this week's appointments (scheduled only)
            if (isDateInRange(appointmentDate, weekStartStr, weekEndStr) && !isCompleted) {
                thisWeekCount++;
            }
            
            // Count pending appointments (scheduled status)
            if ("scheduled".equals(appointment.getStatus())) {
                pendingCount++;
            }
        }
        
        // Update the TextViews
        tvTodayCount.setText(String.valueOf(todayCount));
        tvThisWeekCount.setText(String.valueOf(thisWeekCount));
        tvPendingCount.setText(String.valueOf(pendingCount));
    }
    
    private boolean isDateInRange(String dateStr, String startStr, String endStr) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = dateFormat.parse(dateStr);
            Date start = dateFormat.parse(startStr);
            Date end = dateFormat.parse(endStr);
            
            return date != null && start != null && end != null && 
                   !date.before(start) && !date.after(end);
        } catch (Exception e) {
            return false;
        }
    }

    // AppointmentsAdapter.OnAppointmentClickListener implementation
    @Override
    public void onAppointmentClick(Appointment appointment) {
        // Open appointment update dialog - this allows staff to modify all appointment details
        showUpdateAppointmentDialog(appointment);
    }

    @Override
    public void onCompleteClick(Appointment appointment) {
        // Update status in backend first
        updateAppointmentStatus(appointment.getId(), "completed");
    }
    
    private void updateAppointmentStatus(int appointmentId, String newStatus) {
        String authToken = "Bearer " + AuthHelper.getAccessToken(this);
        
        // Create a simple status update request
        AppointmentStatusUpdateRequest statusRequest = new AppointmentStatusUpdateRequest(newStatus);
        
        Call<AppointmentResponse> call = apiService.updateAppointmentStatus(appointmentId, authToken, statusRequest);
        call.enqueue(new Callback<AppointmentResponse>() {
            @Override
            public void onResponse(Call<AppointmentResponse> call, Response<AppointmentResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AppointmentResponse appointmentResponse = response.body();
                    if (appointmentResponse.isSuccess()) {
                        // Update successful - refresh the appointments list
                        loadAppointments();
                        Toast.makeText(AppointmentsActivity.this, 
                            "✅ Appointment marked as completed", Toast.LENGTH_SHORT).show();
                        
                        // Trigger real-time update for all connected screens
                        appointmentManager.notifyAppointmentStatusChanged(appointmentId, newStatus);
                        appointmentManager.refreshAllAppointments();
                    } else {
                        Toast.makeText(AppointmentsActivity.this, 
                            "Failed to update appointment: " + appointmentResponse.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AppointmentsActivity.this, 
                        "Failed to update appointment status", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AppointmentResponse> call, Throwable t) {
                Toast.makeText(AppointmentsActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onCallSenior(Appointment appointment) {
        String phoneNumber = appointment.getSeniorPhone();
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(callIntent);
        } else {
            Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showUpdateAppointmentDialog(Appointment appointment) {
        com.gov.officeseniors.dialogs.UpdateAppointmentDialog dialog = 
            new com.gov.officeseniors.dialogs.UpdateAppointmentDialog(
                this,
                appointment,
                (title, type, date, time, location, notes) -> {
                    // Update appointment via API
                    updateAppointment(appointment.getId(), title, type, date, time, location, notes);
                }
            );
        dialog.show();
    }
    
    private void updateAppointment(int appointmentId, String title, String type, String date, String time, String location, String notes) {
        String authToken = "Bearer " + AuthHelper.getAccessToken(this);
        
        // Create update request
        com.gov.officeseniors.models.AppointmentUpdateRequest updateRequest = 
            new com.gov.officeseniors.models.AppointmentUpdateRequest(
                title, type, date, time, location, notes
            );
        
        Call<AppointmentResponse> call = apiService.updateAppointment(appointmentId, authToken, updateRequest);
        call.enqueue(new Callback<AppointmentResponse>() {
            @Override
            public void onResponse(Call<AppointmentResponse> call, Response<AppointmentResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AppointmentResponse appointmentResponse = response.body();
                    if (appointmentResponse.isSuccess()) {
                        // Update successful - refresh the appointments list
                        loadAppointments();
                        Toast.makeText(AppointmentsActivity.this, 
                            "✅ Appointment updated successfully", Toast.LENGTH_SHORT).show();
                        
                        // Trigger real-time update for all connected screens
                        appointmentManager.refreshAllAppointments();
                    } else {
                        Toast.makeText(AppointmentsActivity.this, 
                            "Failed to update appointment: " + appointmentResponse.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AppointmentsActivity.this, 
                        "Failed to update appointment", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AppointmentResponse> call, Throwable t) {
                Toast.makeText(AppointmentsActivity.this, 
                    "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            // Refresh appointments list when returning from AddAppointmentActivity
            loadAppointments();
            // Trigger real-time refresh for all connected screens
            appointmentManager.refreshAllAppointments();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Unregister from real-time updates
        if (appointmentManager != null) {
            appointmentManager.removeListener(this);
        }
    }
    
    // Real-time appointment update callbacks
    @Override
    public void onAppointmentsUpdated(List<Appointment> appointments) {
        runOnUiThread(() -> {
            if (appointments != null) {
                appointmentsAdapter.updateAppointments(appointments);
                updateStatistics(appointments);
                updateEmptyState();
            }
        });
    }
    
    @Override
    public void onAppointmentStatusChanged(int appointmentId, String newStatus) {
        runOnUiThread(() -> {
            // Refresh appointments to show updated status
            loadAppointments();
        });
    }
    
    @Override
    public void onNewAppointmentAdded(Appointment appointment) {
        runOnUiThread(() -> {
            // Refresh appointments to show the new appointment
            loadAppointments();
            Toast.makeText(this, "✅ New appointment created: " + appointment.getTitle(), Toast.LENGTH_SHORT).show();
        });
    }
    
    // Removed @Override since this method might not exist in interface
    public void onAppointmentUpdated(Appointment appointment) {
        // Refresh appointments when one is updated via real-time system
        loadAppointments();
    }
    
    private void loadRescheduleRequestsCount() {
        String authHeader = com.gov.officeseniors.utils.AuthHelper.getAuthorizationHeader(this);
        
        if (authHeader == null) {
            updateRescheduleRequestsWithAppointments(new ArrayList<>());
            return;
        }
        
        Call<com.gov.officeseniors.models.RescheduleRequestResponse> call = apiService.getRescheduleRequests(authHeader);

        call.enqueue(new Callback<com.gov.officeseniors.models.RescheduleRequestResponse>() {
            @Override
            public void onResponse(Call<com.gov.officeseniors.models.RescheduleRequestResponse> call,
                                 Response<com.gov.officeseniors.models.RescheduleRequestResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.gov.officeseniors.models.RescheduleRequestResponse rescheduleResponse = response.body();
                    
                    if (rescheduleResponse.isSuccess() && rescheduleResponse.getRequests() != null) {
                        // Extract appointment IDs from pending reschedule requests
                        List<Integer> appointmentIdsWithReschedules = new ArrayList<>();
                        for (com.gov.officeseniors.models.RescheduleRequest request : rescheduleResponse.getRequests()) {
                            if (request.isPending()) {
                                appointmentIdsWithReschedules.add(request.getAppointmentId());
                            }
                        }
                        updateRescheduleRequestsWithAppointments(appointmentIdsWithReschedules);
                    } else {
                        updateRescheduleRequestsWithAppointments(new ArrayList<>());
                    }
                } else {
                    updateRescheduleRequestsWithAppointments(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(Call<com.gov.officeseniors.models.RescheduleRequestResponse> call, Throwable t) {
                updateRescheduleRequestsWithAppointments(new ArrayList<>());
            }
        });
    }
    
    private void updateRescheduleRequestsWithAppointments(List<Integer> appointmentIds) {
        // Update the adapter with appointment IDs that have pending reschedule requests
        if (appointmentsAdapter != null) {
            appointmentsAdapter.setAppointmentsWithPendingReschedules(appointmentIds);
        }
    }
    
    private void updateEmptyStateForTab(String tab) {
        if (tvEmptyTitle == null || tvEmptySubtitle == null) return;
        
        switch (tab) {
            case "All":
                tvEmptyTitle.setText("No appointments scheduled");
                tvEmptySubtitle.setText("Tap the + button to schedule your first appointment");
                break;
            case "Today":
                tvEmptyTitle.setText("No appointments today");
                tvEmptySubtitle.setText("Your schedule is clear for today");
                break;
            case "Next":
                tvEmptyTitle.setText("No upcoming appointments");
                tvEmptySubtitle.setText("No appointments scheduled for the future");
                break;
            case "Done":
                tvEmptyTitle.setText("No completed appointments");
                tvEmptySubtitle.setText("Completed appointments will appear here");
                break;
            case "Reschedules":
                tvEmptyTitle.setText("No reschedule requests");
                tvEmptySubtitle.setText("Appointment reschedule requests will appear here");
                break;
            default:
                tvEmptyTitle.setText("No appointments found");
                tvEmptySubtitle.setText("Try selecting a different filter");
                break;
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh reschedule requests count when returning to this activity
        loadRescheduleRequestsCount();
        // Update empty state for current tab
        updateEmptyStateForTab(currentTab);
    }
}
