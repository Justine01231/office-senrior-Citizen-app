package com.gov.officeseniors.utils;

import android.content.Context;
import android.util.Log;
import com.gov.officeseniors.models.Appointment;
import com.gov.officeseniors.models.AppointmentsResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Real-time appointment manager for syncing appointments across different activities
 */
public class AppointmentManager {
    private static final String TAG = "AppointmentManager";
    private static AppointmentManager instance;
    private final List<AppointmentUpdateListener> listeners = new CopyOnWriteArrayList<>();
    private final Context context;
    private ApiService apiService;
    
    public interface AppointmentUpdateListener {
        void onAppointmentsUpdated(List<Appointment> appointments);
        void onAppointmentStatusChanged(int appointmentId, String newStatus);
        void onNewAppointmentAdded(Appointment appointment);
    }
    
    private AppointmentManager(Context context) {
        this.context = context.getApplicationContext();
        this.apiService = RetrofitClient.getInstance(context).getApiService();
    }
    
    public static synchronized AppointmentManager getInstance(Context context) {
        if (instance == null) {
            instance = new AppointmentManager(context);
        }
        return instance;
    }
    
    /**
     * Register for real-time appointment updates
     */
    public void addListener(AppointmentUpdateListener listener) {
        listeners.add(listener);
        Log.d(TAG, "Listener added. Total listeners: " + listeners.size());
    }
    
    /**
     * Unregister from real-time appointment updates
     */
    public void removeListener(AppointmentUpdateListener listener) {
        listeners.remove(listener);
        Log.d(TAG, "Listener removed. Total listeners: " + listeners.size());
    }
    
    /**
     * Load and broadcast senior appointments in real-time
     */
    public void loadSeniorAppointments(int seniorId) {
        String token = AuthHelper.getAccessToken(context);
        if (token == null) {
            Log.e(TAG, "No auth token available");
            return;
        }
        
        Log.d(TAG, "Loading appointments for senior: " + seniorId);
        
        Call<AppointmentsResponse> call = apiService.getSeniorAppointments("Bearer " + token, seniorId);
        call.enqueue(new Callback<AppointmentsResponse>() {
            @Override
            public void onResponse(Call<AppointmentsResponse> call, Response<AppointmentsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AppointmentsResponse appointmentsResponse = response.body();
                    if (appointmentsResponse.isSuccess()) {
                        List<Appointment> appointments = appointmentsResponse.getAppointments();
                        Log.d(TAG, "Broadcasting appointment updates to " + listeners.size() + " listeners");
                        
                        // Broadcast to all listeners
                        for (AppointmentUpdateListener listener : listeners) {
                            try {
                                listener.onAppointmentsUpdated(appointments);
                            } catch (Exception e) {
                                Log.e(TAG, "Error notifying listener", e);
                            }
                        }
                    }
                }
            }
            
            @Override
            public void onFailure(Call<AppointmentsResponse> call, Throwable t) {
                Log.e(TAG, "Failed to load senior appointments", t);
            }
        });
    }
    
    /**
     * Load and broadcast all appointments (for staff)
     */
    public void loadAllAppointments() {
        String token = AuthHelper.getAccessToken(context);
        if (token == null) {
            Log.e(TAG, "No auth token available");
            return;
        }
        
        Log.d(TAG, "Loading all appointments for staff");
        
        Call<AppointmentsResponse> call = apiService.getAppointments("Bearer " + token);
        call.enqueue(new Callback<AppointmentsResponse>() {
            @Override
            public void onResponse(Call<AppointmentsResponse> call, Response<AppointmentsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AppointmentsResponse appointmentsResponse = response.body();
                    if (appointmentsResponse.isSuccess()) {
                        List<Appointment> appointments = appointmentsResponse.getData();
                        Log.d(TAG, "Broadcasting all appointments to " + listeners.size() + " listeners");
                        
                        // Broadcast to all listeners
                        for (AppointmentUpdateListener listener : listeners) {
                            try {
                                listener.onAppointmentsUpdated(appointments);
                            } catch (Exception e) {
                                Log.e(TAG, "Error notifying listener", e);
                            }
                        }
                    }
                }
            }
            
            @Override
            public void onFailure(Call<AppointmentsResponse> call, Throwable t) {
                Log.e(TAG, "Failed to load all appointments", t);
            }
        });
    }
    
    /**
     * Notify all listeners that an appointment status changed
     */
    public void notifyAppointmentStatusChanged(int appointmentId, String newStatus) {
        Log.d(TAG, "Broadcasting status change for appointment " + appointmentId + " to: " + newStatus);
        
        for (AppointmentUpdateListener listener : listeners) {
            try {
                listener.onAppointmentStatusChanged(appointmentId, newStatus);
            } catch (Exception e) {
                Log.e(TAG, "Error notifying listener of status change", e);
            }
        }
    }
    
    /**
     * Notify all listeners that a new appointment was added
     */
    public void notifyNewAppointmentAdded(Appointment appointment) {
        Log.d(TAG, "Broadcasting new appointment: " + appointment.getTitle());
        
        for (AppointmentUpdateListener listener : listeners) {
            try {
                listener.onNewAppointmentAdded(appointment);
            } catch (Exception e) {
                Log.e(TAG, "Error notifying listener of new appointment", e);
            }
        }
    }
    
    /**
     * Trigger real-time refresh for all connected screens
     */
    public void refreshAllAppointments() {
        Log.d(TAG, "Triggering real-time refresh for all appointments");
        String userRole = AuthHelper.getCurrentUserRole(context);
        
        if ("senior".equals(userRole)) {
            int seniorId = AuthHelper.getUserId(context);
            loadSeniorAppointments(seniorId);
        } else if ("staff".equals(userRole) || "health_coordinator".equals(userRole)) {
            loadAllAppointments();
        }
    }
}