package com.gov.officeseniors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.gov.officeseniors.adapters.SeniorAppointmentsAdapter;
import com.gov.officeseniors.models.Appointment;
import com.gov.officeseniors.models.AppointmentsResponse;
import com.gov.officeseniors.models.CreateRescheduleRequest;
import com.gov.officeseniors.models.RescheduleRequestResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.AppointmentManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeniorAppointmentsActivity extends AppCompatActivity implements AppointmentManager.AppointmentUpdateListener {

    // UI Components
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout tvEmptyState;
    private TextView tvAppointmentsCount;
    private ImageView ivBack;
    
    // Data
    private List<Appointment> appointmentsList = new ArrayList<>();
    private SeniorAppointmentsAdapter adapter;
    private ApiService apiService;
    private AppointmentManager appointmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_senior_appointments);

        initViews();
        setupRecyclerView();
        setupClickListeners();
        setupSwipeRefresh();
        
        // Initialize API service
        apiService = RetrofitClient.getInstance().create(ApiService.class);
        
        // Initialize real-time appointment manager
        appointmentManager = AppointmentManager.getInstance(this);
        appointmentManager.addListener(this);
        
        // Load appointments
        loadAppointments();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.rv_appointments);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        tvAppointmentsCount = findViewById(R.id.tv_appointments_count);
        ivBack = findViewById(R.id.iv_back);
    }

    private void setupRecyclerView() {
        adapter = new SeniorAppointmentsAdapter(appointmentsList, new SeniorAppointmentsAdapter.OnAppointmentClickListener() {
            @Override
            public void onAppointmentClick(Appointment appointment) {
                showAppointmentDetails(appointment);
            }

            @Override
            public void onRescheduleRequest(Appointment appointment) {
                handleRescheduleRequest(appointment);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> onBackPressed());
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadAppointments);
        swipeRefreshLayout.setColorSchemeResources(
            R.color.primary,
            R.color.success,
            R.color.warning
        );
    }

    private void loadAppointments() {
        swipeRefreshLayout.setRefreshing(true);
        
        // Get current senior ID
        int seniorId = AuthHelper.getUserId(this);
        String token = AuthHelper.getAccessToken(this);
        
        System.out.println("🔍 SENIOR APPOINTMENTS DEBUG:");
        System.out.println("📱 Senior ID: " + seniorId);
        System.out.println("🔑 Token: " + (token != null ? "Present" : "Missing"));
        
        if (token == null || seniorId == 0) {
            Toast.makeText(this, "Authentication error. Please login again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Call<AppointmentsResponse> call = apiService.getSeniorAppointments("Bearer " + token, seniorId);
        call.enqueue(new Callback<AppointmentsResponse>() {
            @Override
            public void onResponse(Call<AppointmentsResponse> call, Response<AppointmentsResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                
                System.out.println("📡 API Response Code: " + response.code());
                System.out.println("📡 API Response: " + response.toString());
                
                if (response.isSuccessful() && response.body() != null) {
                    AppointmentsResponse appointmentsResponse = response.body();
                    
                    System.out.println("✅ Response Success: " + appointmentsResponse.isSuccess());
                    System.out.println("📊 Appointments Count: " + (appointmentsResponse.getAppointments() != null ? appointmentsResponse.getAppointments().size() : "null"));
                    
                    if (appointmentsResponse.isSuccess()) {
                        if (appointmentsResponse.getAppointments() != null) {
                            System.out.println("📋 Raw appointments data: " + appointmentsResponse.getAppointments().toString());
                        }
                        updateAppointmentsList(appointmentsResponse.getAppointments());
                    } else {
                        System.out.println("❌ API Error: " + appointmentsResponse.getMessage());
                        showError("Failed to load appointments: " + appointmentsResponse.getMessage());
                    }
                } else {
                    System.out.println("❌ Response not successful: " + response.code() + " - " + response.message());
                    showError("Failed to load appointments. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<AppointmentsResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                System.out.println("💥 Network Error: " + t.getMessage());
                t.printStackTrace();
                showError("Network error: " + t.getMessage());
            }
        });
    }

    private void updateAppointmentsList(List<Appointment> appointments) {
        appointmentsList.clear();
        
        if (appointments != null && !appointments.isEmpty()) {
            appointmentsList.addAll(appointments);
            
            // Update UI
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            
            // Update count
            tvAppointmentsCount.setText(appointments.size() + " Appointments");
        } else {
            // Show empty state
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            tvAppointmentsCount.setText("No Appointments");
        }
        
        adapter.notifyDataSetChanged();
    }

    private void showAppointmentDetails(Appointment appointment) {
        // Create and show appointment details dialog
        Toast.makeText(this, "Appointment details: " + appointment.getTitle(), Toast.LENGTH_SHORT).show();
        // TODO: Implement detailed appointment view
    }

    private void handleRescheduleRequest(Appointment appointment) {
        // Show the beautiful reschedule request dialog with proper API integration
        com.gov.officeseniors.dialogs.RescheduleRequestDialog dialog = 
            new com.gov.officeseniors.dialogs.RescheduleRequestDialog(
                this, 
                appointment, 
                (reason, requestedDate, requestedTime) -> {
                    // Submit reschedule request to API
                    submitRescheduleRequest(appointment, reason, requestedDate, requestedTime);
                }
            );
        dialog.show();
    }

    private void submitRescheduleRequest(Appointment appointment, String reason, String requestedDate, String requestedTime) {
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication error. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create reschedule request
        CreateRescheduleRequest request = new CreateRescheduleRequest();
        request.setAppointmentId(appointment.getId());
        request.setReason(reason);
        request.setRequestedDate(requestedDate);
        request.setRequestedTime(requestedTime);

        Call<RescheduleRequestResponse> call = apiService.createRescheduleRequest(token, request);
        call.enqueue(new Callback<RescheduleRequestResponse>() {
            @Override
            public void onResponse(Call<RescheduleRequestResponse> call, Response<RescheduleRequestResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(SeniorAppointmentsActivity.this, 
                        "Reschedule request sent to your Health Coordinator", 
                        Toast.LENGTH_LONG).show();
                    
                    // Refresh appointments to show updated status
                    loadAppointments();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMessage() : "Failed to send request";
                    Toast.makeText(SeniorAppointmentsActivity.this, 
                        "Error: " + errorMsg, 
                        Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RescheduleRequestResponse> call, Throwable t) {
                Toast.makeText(SeniorAppointmentsActivity.this, 
                    "Network error: " + t.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("SeniorAppointments", "onResume: Enabling real-time appointment updates");
        // Refresh appointments when returning to screen
        loadAppointments();
        
        // Trigger real-time refresh through AppointmentManager
        appointmentManager.refreshAllAppointments();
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
            Log.d("SeniorAppointments", "Real-time update: " + appointments.size() + " appointments received");
            updateAppointmentsList(appointments);
        });
    }
    
    @Override
    public void onAppointmentStatusChanged(int appointmentId, String newStatus) {
        runOnUiThread(() -> {
            Log.d("SeniorAppointments", "Real-time status update: Appointment " + appointmentId + " -> " + newStatus);
            // Update specific appointment status in adapter
            if (adapter != null) {
                adapter.updateAppointmentStatus(appointmentId, newStatus);
            }
        });
    }
    
    @Override
    public void onNewAppointmentAdded(Appointment appointment) {
        runOnUiThread(() -> {
            Log.d("SeniorAppointments", "Real-time new appointment: " + appointment.getTitle());
            // Refresh the entire list to show the new appointment
            loadAppointments();
        });
    }
}