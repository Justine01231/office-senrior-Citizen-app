package com.gov.officeseniors;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.gov.officeseniors.adapters.SeniorFinancialAssistanceAdapter;
import com.gov.officeseniors.models.FinancialDistribution;
import com.gov.officeseniors.remote.ApiResponse;
import com.gov.officeseniors.remote.ApiService;
import com.gov.officeseniors.remote.RetrofitClient;
import com.gov.officeseniors.utils.AuthHelper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeniorFinancialAssistanceActivity extends AppCompatActivity
        implements SeniorFinancialAssistanceAdapter.OnClaimClickListener {

    private static final String TAG = "SeniorFinancialAssist";

    // UI Components
    private MaterialToolbar toolbar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private MaterialCardView cardSummary;
    private TextView tvTotalUnclaimed, tvTotalReceived;
    private RecyclerView rvUnclaimed, rvClaimed;
    private ProgressBar progressBar;
    private View layoutEmptyState, sectionUnclaimed, sectionClaimed;
    private TextView tvEmptyMessage;

    // Data
    private ApiService apiService;
    private SeniorFinancialAssistanceAdapter unclaimedAdapter;
    private SeniorFinancialAssistanceAdapter claimedAdapter;
    private List<FinancialDistribution> unclaimedList = new ArrayList<>();
    private List<FinancialDistribution> claimedList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_senior_financial_assistance);

        initViews();
        setupToolbar();
        setupRecyclerViews();
        loadFinancialAssistance();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        cardSummary = findViewById(R.id.card_summary);
        tvTotalUnclaimed = findViewById(R.id.tv_total_unclaimed);
        tvTotalReceived = findViewById(R.id.tv_total_received);
        rvUnclaimed = findViewById(R.id.rv_unclaimed);
        rvClaimed = findViewById(R.id.rv_claimed);
        progressBar = findViewById(R.id.progress_bar);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        sectionUnclaimed = findViewById(R.id.section_unclaimed);
        sectionClaimed = findViewById(R.id.section_claimed);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);

        apiService = RetrofitClient.getInstance().create(ApiService.class);

        swipeRefreshLayout.setOnRefreshListener(this::loadFinancialAssistance);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Financial Assistance");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerViews() {
        // Unclaimed adapter - removed claim button per professor's request
        unclaimedAdapter = new SeniorFinancialAssistanceAdapter(
                this, unclaimedList, false, this); // Changed to false - seniors can only view
        rvUnclaimed.setLayoutManager(new LinearLayoutManager(this));
        rvUnclaimed.setAdapter(unclaimedAdapter);

        // Claimed adapter (no claim button)
        claimedAdapter = new SeniorFinancialAssistanceAdapter(
                this, claimedList, false, this);
        rvClaimed.setLayoutManager(new LinearLayoutManager(this));
        rvClaimed.setAdapter(claimedAdapter);
    }

    private void loadFinancialAssistance() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);
        cardSummary.setVisibility(View.GONE);
        sectionUnclaimed.setVisibility(View.GONE);
        sectionClaimed.setVisibility(View.GONE);

        String token = "Bearer " + AuthHelper.getAccessToken(this);

        apiService.getMyFinancialAssistance(token).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    try {
                        // Parse the nested data structure
                        Gson gson = new Gson();
                        JsonObject dataObj = gson.toJsonTree(response.body().getData()).getAsJsonObject();

                        // Parse unclaimed list
                        unclaimedList.clear();
                        if (dataObj.has("unclaimed")) {
                            FinancialDistribution[] unclaimed = gson.fromJson(
                                    dataObj.get("unclaimed"), FinancialDistribution[].class);
                            if (unclaimed != null) {
                                for (FinancialDistribution dist : unclaimed) {
                                    unclaimedList.add(dist);
                                }
                            }
                        }

                        // Parse claimed list
                        claimedList.clear();
                        if (dataObj.has("claimed")) {
                            FinancialDistribution[] claimed = gson.fromJson(
                                    dataObj.get("claimed"), FinancialDistribution[].class);
                            if (claimed != null) {
                                for (FinancialDistribution dist : claimed) {
                                    claimedList.add(dist);
                                }
                            }
                        }

                        // Get totals
                        String totalUnclaimed = dataObj.has("totalUnclaimed")
                                ? dataObj.get("totalUnclaimed").getAsString()
                                : "0.00";
                        String totalReceived = dataObj.has("totalReceived") ? dataObj.get("totalReceived").getAsString()
                                : "0.00";

                        // Update UI
                        tvTotalUnclaimed.setText("₱" + totalUnclaimed);
                        tvTotalReceived.setText("₱" + totalReceived);

                        unclaimedAdapter.notifyDataSetChanged();
                        claimedAdapter.notifyDataSetChanged();

                        // Show/hide sections
                        if (unclaimedList.isEmpty() && claimedList.isEmpty()) {
                            layoutEmptyState.setVisibility(View.VISIBLE);
                            tvEmptyMessage.setText("No financial assistance yet");
                        } else {
                            cardSummary.setVisibility(View.VISIBLE);
                            if (!unclaimedList.isEmpty()) {
                                sectionUnclaimed.setVisibility(View.VISIBLE);
                            }
                            if (!claimedList.isEmpty()) {
                                sectionClaimed.setVisibility(View.VISIBLE);
                            }
                        }

                        Log.d(TAG, "Loaded: " + unclaimedList.size() + " unclaimed, " +
                                claimedList.size() + " claimed");

                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing financial assistance data", e);
                        showError("Error loading data");
                    }
                } else {
                    showError("Failed to load financial assistance");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                layoutEmptyState.setVisibility(View.VISIBLE);
                tvEmptyMessage.setText("Error: " + t.getMessage());
                Log.e(TAG, "Failed to load financial assistance", t);
            }
        });
    }

    @Override
    public void onClaimClick(FinancialDistribution distribution) {
        new AlertDialog.Builder(this)
                .setTitle("Claim Financial Assistance")
                .setMessage("Claim $" + distribution.getAmount() + " " + distribution.getCategory() + "?")
                .setPositiveButton("Claim", (dialog, which) -> claimAssistance(distribution.getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void claimAssistance(int distributionId) {
        String token = "Bearer " + AuthHelper.getAccessToken(this);

        apiService.claimFinancialAssistance(distributionId, token)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(SeniorFinancialAssistanceActivity.this,
                                    "Financial assistance claimed successfully!", Toast.LENGTH_SHORT).show();
                            loadFinancialAssistance(); // Reload data
                        } else {
                            Toast.makeText(SeniorFinancialAssistanceActivity.this,
                                    "Failed to claim assistance", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Toast.makeText(SeniorFinancialAssistanceActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Failed to claim assistance", t);
                    }
                });
    }

    private void showError(String message) {
        layoutEmptyState.setVisibility(View.VISIBLE);
        tvEmptyMessage.setText(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
