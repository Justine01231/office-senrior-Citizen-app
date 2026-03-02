package com.gov.officeseniors;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.gov.officeseniors.adapters.NotificationsAdapter;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.NotificationsResponse;
import com.gov.officeseniors.remote.Notification;
import com.gov.officeseniors.remote.ApiResponse;
import com.gov.officeseniors.remote.DeleteResponse;
import com.gov.officeseniors.remote.NotificationResponse;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationsActivity extends AppCompatActivity {

    private static final String TAG = "NotificationsActivity";

    // UI Components
    private RecyclerView rvNotifications;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyMessage;
    private ImageView ivBack;
    private TextView tvTitle;
    private MaterialButton btnMarkAllAsRead;
    private MaterialButtonToggleGroup filterGroup;
    private com.google.android.material.appbar.MaterialToolbar toolbar;

    // Data
    private NotificationsAdapter adapter;
    private ApiService apiService;
    private List<Notification> notifications = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        // Check if user is logged in
        if (!AuthHelper.isLoggedIn(this)) {
            redirectToLogin();
            return;
        }

        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();

        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadNotifications();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        rvNotifications = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmptyState);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        
        // Setup toolbar with back button
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationsAdapter(this, new NotificationsAdapter.OnNotificationClickListener() {
            @Override
            public void onNotificationClick(Notification notification) {
                // Handle notification click - navigate to related item if needed
                if (notification.getRelatedId() != null && notification.getRelatedId() > 0) {
                    handleNotificationNavigation(notification);
                }
            }

            @Override
            public void onMarkAsRead(Notification notification) {
                markNotificationAsRead(notification.getId());
            }

            @Override
            public void onDelete(Notification notification) {
                deleteNotification(notification.getId());
            }
        });
        rvNotifications.setAdapter(adapter);
    }

    private void setupClickListeners() {
        // Toolbar back navigation is handled by the MaterialToolbar
    }

    private void loadNotifications() {
        showLoading();

        String token = AuthHelper.getAuthorizationHeader(this);
        if (token == null) {
            showError("Authentication required");
            return;
        }

        Call<NotificationsResponse> call = apiService.getNotifications(token);

        call.enqueue(new Callback<NotificationsResponse>() {
            @Override
            public void onResponse(Call<NotificationsResponse> call, Response<NotificationsResponse> response) {
                hideLoading();

                if (response.isSuccessful() && response.body() != null) {
                    NotificationsResponse notificationsResponse = response.body();

                    if (notificationsResponse.isSuccess()) {
                        notifications = notificationsResponse.getData();
                        if (notifications != null && notifications.size() > 0) {
                            adapter.setNotifications(notifications);
                            showNotifications();
                        } else {
                            showEmpty("No notifications yet");
                        }

                        Log.d(TAG, "✅ Loaded " + (notifications != null ? notifications.size() : 0) + " notifications");
                    } else {
                        showError("Failed to load notifications");
                    }
                } else {
                    Log.e(TAG, "❌ Failed to load notifications: " + response.code());
                    showError("Failed to load notifications: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<NotificationsResponse> call, Throwable t) {
                hideLoading();
                Log.e(TAG, "❌ Error loading notifications", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }

    private void markNotificationAsRead(int notificationId) {
        String token = AuthHelper.getAuthorizationHeader(this);
        if (token == null) {
            showError("Authentication required");
            return;
        }

        Call<NotificationResponse> call = apiService.markNotificationAsRead(notificationId, token);

        call.enqueue(new Callback<NotificationResponse>() {
            @Override
            public void onResponse(Call<NotificationResponse> call, Response<NotificationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        // Reload notifications to reflect changes
                        loadNotifications();
                        Toast.makeText(NotificationsActivity.this, "✅ Marked as read", Toast.LENGTH_SHORT).show();
                    } else {
                        showError("Failed to mark notification as read");
                    }
                }
            }

            @Override
            public void onFailure(Call<NotificationResponse> call, Throwable t) {
                Log.e(TAG, "❌ Error marking notification as read", t);
                showError("Error: " + t.getMessage());
            }
        });
    }

    private void markAllAsRead() {
        String token = AuthHelper.getAuthorizationHeader(this);
        if (token == null) {
            showError("Authentication required");
            return;
        }

        Call<ApiResponse> call = apiService.markAllNotificationsAsRead(token);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        loadNotifications();
                        Toast.makeText(NotificationsActivity.this, "✅ All marked as read", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "❌ Failed to mark all as read");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Log.e(TAG, "❌ Error marking all as read", t);
                showError("Error: " + t.getMessage());
            }
        });
    }

    private void deleteNotification(int notificationId) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Notification")
            .setMessage("Are you sure you want to delete this notification?")
            .setPositiveButton("Delete", (dialog, which) -> {
                String token = AuthHelper.getAuthorizationHeader(this);
                if (token == null) {
                    showError("Authentication required");
                    return;
                }

                Call<DeleteResponse> call = apiService.deleteNotification(notificationId, token);

                call.enqueue(new Callback<DeleteResponse>() {
                    @Override
                    public void onResponse(Call<DeleteResponse> call, Response<DeleteResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            if (response.body().isSuccess()) {
                                loadNotifications();
                                Toast.makeText(NotificationsActivity.this, "✅ Notification deleted", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<DeleteResponse> call, Throwable t) {
                        Log.e(TAG, "❌ Error deleting notification", t);
                        showError("Error: " + t.getMessage());
                    }
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void applyFilter(int buttonId) {
        NotificationsAdapter.FilterOption filterOption = NotificationsAdapter.FilterOption.ALL;

        // Filtering can be added back if filter buttons are added to the layout
        if (adapter != null) {
            adapter.filterNotifications(filterOption);
            Log.d(TAG, "Applied filter: " + filterOption);
        }
    }

    private void handleNotificationNavigation(Notification notification) {
        // Navigate to related item based on notification type and relatedId
        if ("appointment".equalsIgnoreCase(notification.getType())) {
            // Navigate to appointment details
            Intent intent = new Intent(this, SeniorAppointmentsActivity.class);
            startActivity(intent);
        } else if ("medication".equalsIgnoreCase(notification.getType()) || 
                   "health".equalsIgnoreCase(notification.getType())) {
            // Navigate to health records
            Intent intent = new Intent(this, HealthRecordsActivity.class);
            startActivity(intent);
        }
    }

    private void showNotifications() {
        rvNotifications.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);
    }

    private void showEmpty(String message) {
        rvNotifications.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
        tvEmptyMessage.setText(message);
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        rvNotifications.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
    }

    private void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        showEmpty("Failed to load notifications");
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "📱 onResume: Refreshing notifications");
        loadNotifications();
    }
}
