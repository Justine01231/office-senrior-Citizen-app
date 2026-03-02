package com.gov.officeseniors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.gov.officeseniors.adapters.RescheduleRequestsAdapter;
import com.gov.officeseniors.dialogs.ApprovalDialog;
import com.gov.officeseniors.dialogs.RejectionDialog;
import com.gov.officeseniors.models.ApproveRescheduleRequest;
import com.gov.officeseniors.models.RejectRescheduleRequest;
import com.gov.officeseniors.models.RescheduleRequest;
import com.gov.officeseniors.models.RescheduleRequestResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RescheduleRequestsActivity extends AppCompatActivity implements RescheduleRequestsAdapter.OnRequestActionListener {
    
    private static final String TAG = "RescheduleRequestsActivity";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private TextView tvEmptyState;
    private View emptyStateLayout;
    
    // Data
    private RescheduleRequestsAdapter adapter;
    private List<RescheduleRequest> requestsList;
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reschedule_requests);
        
        initializeViews();
        setupRecyclerView();
        setupSwipeRefresh();
        setupClickListeners();
        
        // Initialize API service
        apiService = RetrofitClient.getInstance(this).getApiService();
        
        // Load initial data
        loadRescheduleRequests();
    }
    
    private void initializeViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        recyclerView = findViewById(R.id.recycler_view);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        emptyStateLayout = findViewById(R.id.empty_state_layout);
        
        tvTitle.setText("Reschedule Requests");
    }
    
    private void setupRecyclerView() {
        requestsList = new ArrayList<>();
        adapter = new RescheduleRequestsAdapter(this, requestsList, this);
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }
    
    private void setupSwipeRefresh() {
        swipeRefreshLayout.setColorSchemeResources(
            R.color.primary,
            R.color.primary_dark,
            R.color.accent
        );
        
        swipeRefreshLayout.setOnRefreshListener(this::loadRescheduleRequests);
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
    }
    
    private void loadRescheduleRequests() {
        swipeRefreshLayout.setRefreshing(true);
        
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        Call<RescheduleRequestResponse> call = apiService.getRescheduleRequests("Bearer " + token);
        call.enqueue(new Callback<RescheduleRequestResponse>() {
            @Override
            public void onResponse(Call<RescheduleRequestResponse> call, Response<RescheduleRequestResponse> response) {
                swipeRefreshLayout.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    RescheduleRequestResponse apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getRequests() != null) {
                        updateRequestsList(apiResponse.getRequests());
                    } else {
                        showError("Failed to load requests: " + apiResponse.getMessage());
                    }
                } else {
                    showError("Failed to load reschedule requests");
                }
            }
            
            @Override
            public void onFailure(Call<RescheduleRequestResponse> call, Throwable t) {
                swipeRefreshLayout.setRefreshing(false);
                Log.e(TAG, "Error loading requests", t);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void updateRequestsList(List<RescheduleRequest> requests) {
        requestsList.clear();
        
        // Filter for pending requests only
        for (RescheduleRequest request : requests) {
            if (request.isPending()) {
                requestsList.add(request);
            }
        }
        
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }
    
    private void updateEmptyState() {
        if (requestsList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateLayout.setVisibility(View.GONE);
        }
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        updateEmptyState();
    }
    
    // Interface implementations
    @Override
    public void onApproveRequest(RescheduleRequest request, int position) {
        // Show approval dialog
        ApprovalDialog dialog = new ApprovalDialog(this, request, new ApprovalDialog.OnApprovalListener() {
            @Override
            public void onApprove(RescheduleRequest request, String newDate, String newTime, String notes) {
                approveRequest(request, newDate, newTime, notes, position);
            }
        });
        dialog.show();
    }
    
    @Override
    public void onRejectRequest(RescheduleRequest request, int position) {
        // Show rejection dialog
        RejectionDialog dialog = new RejectionDialog(this, request, new RejectionDialog.OnRejectionListener() {
            @Override
            public void onReject(RescheduleRequest request, String reason) {
                rejectRequest(request, reason, position);
            }
        });
        dialog.show();
    }
    
    private void approveRequest(RescheduleRequest request, String newDate, String newTime, String notes, int position) {
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        ApproveRescheduleRequest approveRequest = new ApproveRescheduleRequest(newDate, newTime, notes);
        
        Call<RescheduleRequestResponse> call = apiService.approveRescheduleRequest(
            request.getId(), 
            "Bearer " + token, 
            approveRequest
        );
        
        call.enqueue(new Callback<RescheduleRequestResponse>() {
            @Override
            public void onResponse(Call<RescheduleRequestResponse> call, Response<RescheduleRequestResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(RescheduleRequestsActivity.this, "Request approved successfully", Toast.LENGTH_SHORT).show();
                    requestsList.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateEmptyState();
                } else {
                    Toast.makeText(RescheduleRequestsActivity.this, "Failed to approve request", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<RescheduleRequestResponse> call, Throwable t) {
                Log.e(TAG, "Error approving request", t);
                Toast.makeText(RescheduleRequestsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void rejectRequest(RescheduleRequest request, String reason, int position) {
        String token = AuthHelper.getAccessToken(this);
        if (token == null) {
            Toast.makeText(this, "Authentication required", Toast.LENGTH_SHORT).show();
            return;
        }
        
        RejectRescheduleRequest rejectRequest = new RejectRescheduleRequest(reason);
        
        Call<RescheduleRequestResponse> call = apiService.rejectRescheduleRequest(
            request.getId(), 
            "Bearer " + token, 
            rejectRequest
        );
        
        call.enqueue(new Callback<RescheduleRequestResponse>() {
            @Override
            public void onResponse(Call<RescheduleRequestResponse> call, Response<RescheduleRequestResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(RescheduleRequestsActivity.this, "Request rejected", Toast.LENGTH_SHORT).show();
                    requestsList.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateEmptyState();
                } else {
                    Toast.makeText(RescheduleRequestsActivity.this, "Failed to reject request", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<RescheduleRequestResponse> call, Throwable t) {
                Log.e(TAG, "Error rejecting request", t);
                Toast.makeText(RescheduleRequestsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}