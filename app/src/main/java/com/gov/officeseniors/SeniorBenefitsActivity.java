package com.gov.officeseniors;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.ApiClient;

public class SeniorBenefitsActivity extends AppCompatActivity {

    private static final String TAG = "SeniorBenefits";
    private static final String PREFS_BENEFITS = "benefits_prefs";

    // Benefit Cards
    private CardView cardHealthcare;
    private CardView cardTransportation;
    private CardView cardHousing;
    private CardView cardMealPrograms;
    private CardView cardPrescription;
    private CardView cardSocialServices;
    private CardView cardHomeCare;
    private CardView cardFinancialAssistance;

    // Status TextViews
    private TextView tvHealthcareStatus;
    private TextView tvTransportationStatus;
    private TextView tvHousingStatus;
    private TextView tvMealProgramsStatus;
    private TextView tvPrescriptionStatus;
    private TextView tvSocialServicesStatus;
    private TextView tvHomeCareStatus;
    private TextView tvFinancialAssistanceStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            Log.d(TAG, "Starting onCreate for SeniorBenefitsActivity");
            setContentView(R.layout.activity_senior_benefits);
            Log.d(TAG, "Layout set successfully");

            // Check if user is senior
            boolean isLoggedIn = AuthHelper.isLoggedIn(this);
            boolean isSenior = isUserSenior();
            Log.d(TAG, "Auth check - isLoggedIn: " + isLoggedIn + ", isSenior: " + isSenior);
            
            if (!isLoggedIn) {
                Log.w(TAG, "User not logged in, finishing activity");
                finish();
                return;
            }
            
            if (!isSenior) {
                Log.w(TAG, "User not a senior, finishing activity");
                finish();
                return;
            }

            Log.d(TAG, "User validation passed, setting up UI");
            setupToolbar();
            initViews();
            loadBenefitStatuses();
            Log.d(TAG, "SeniorBenefitsActivity onCreate completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            // Show a user-friendly error and close the activity
            android.widget.Toast.makeText(this, "Error loading benefits page: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Benefits");
        }
    }

    private void initViews() {
        Log.d(TAG, "Initializing views");
        
        try {
            // Healthcare Assistance
            cardHealthcare = findViewById(R.id.card_healthcare);
            tvHealthcareStatus = findViewById(R.id.tv_healthcare_status);
            if (cardHealthcare == null) Log.w(TAG, "card_healthcare not found");
            if (tvHealthcareStatus == null) Log.w(TAG, "tv_healthcare_status not found");

            // Transportation Services
            cardTransportation = findViewById(R.id.card_transportation);
            tvTransportationStatus = findViewById(R.id.tv_transportation_status);

            // Housing Support
            cardHousing = findViewById(R.id.card_housing);
            tvHousingStatus = findViewById(R.id.tv_housing_status);

            // Meal Programs
            cardMealPrograms = findViewById(R.id.card_meal_programs);
            tvMealProgramsStatus = findViewById(R.id.tv_meal_programs_status);

            // Prescription Drug Coverage
            cardPrescription = findViewById(R.id.card_prescription);
            tvPrescriptionStatus = findViewById(R.id.tv_prescription_status);

            // Social Services
            cardSocialServices = findViewById(R.id.card_social_services);
            tvSocialServicesStatus = findViewById(R.id.tv_social_services_status);

            // Home Care Services
            cardHomeCare = findViewById(R.id.card_home_care);
            tvHomeCareStatus = findViewById(R.id.tv_home_care_status);

            // Financial Assistance
            cardFinancialAssistance = findViewById(R.id.card_financial_assistance);
            tvFinancialAssistanceStatus = findViewById(R.id.tv_financial_assistance_status);
            
            Log.d(TAG, "Views initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views", e);
            throw e; // Re-throw to be caught by onCreate
        }
    }

    private void loadBenefitStatuses() {
        Log.d(TAG, "Loading benefit statuses from API...");
        
        // Load benefits from API instead of SharedPreferences
        loadBenefitsFromAPI();
    }
    
    private void loadBenefitsFromAPI() {
        // Use the API client to fetch real-time benefit statuses with proper auth
        new Thread(() -> {
            try {
                ApiClient.init(this);
                ApiClient apiClient = new ApiClient(this);
                java.util.List<com.gov.officeseniors.models.CoreBenefit> benefits = apiClient.getCoreBenefits();
                
                if (benefits != null && !benefits.isEmpty()) {
                    // Parse response and update UI on main thread
                    Log.d(TAG, "Successfully loaded " + benefits.size() + " benefits from API");
                    runOnUiThread(() -> {
                        parseAndUpdateBenefits(benefits);
                    });
                } else {
                    Log.w(TAG, "Empty benefits response from API, using default all-active");
                    runOnUiThread(() -> {
                        // If empty, show all as active (default)
                        loadBenefitsFromPreferences();
                    });
                }
                
            } catch (Exception e) {
                Log.w(TAG, "Could not load benefits from API, using local defaults: " + e.getMessage());
                runOnUiThread(() -> {
                    // Fallback to SharedPreferences - this is normal if offline
                    loadBenefitsFromPreferences();
                });
            }
        }).start();
    }
    
    private void loadBenefitsFromPreferences() {
        SharedPreferences prefs = getSharedPreferences(PREFS_BENEFITS, MODE_PRIVATE);
        
        // Load benefit statuses from admin settings (default to true for all)
        updateBenefitCard(cardHealthcare, tvHealthcareStatus, 
            prefs.getBoolean("healthcare_active", true));
        updateBenefitCard(cardTransportation, tvTransportationStatus, 
            prefs.getBoolean("transportation_active", true));
        updateBenefitCard(cardHousing, tvHousingStatus, 
            prefs.getBoolean("housing_active", true));
        updateBenefitCard(cardMealPrograms, tvMealProgramsStatus, 
            prefs.getBoolean("meal_programs_active", true));
        updateBenefitCard(cardPrescription, tvPrescriptionStatus, 
            prefs.getBoolean("prescription_active", true));
        updateBenefitCard(cardSocialServices, tvSocialServicesStatus, 
            prefs.getBoolean("social_services_active", true));
        updateBenefitCard(cardHomeCare, tvHomeCareStatus, 
            prefs.getBoolean("home_care_active", true));
        updateBenefitCard(cardFinancialAssistance, tvFinancialAssistanceStatus, 
            prefs.getBoolean("financial_assistance_active", true));

        Log.d(TAG, "Loaded benefit statuses from SharedPreferences (fallback)");
    }
    
    private void parseAndUpdateBenefits(java.util.List<com.gov.officeseniors.models.CoreBenefit> benefits) {
        try {
            Log.d(TAG, "Parsing " + benefits.size() + " benefits from API");
            
            // Map benefits to their active status
            boolean healthcareActive = false;
            boolean transportationActive = false;
            boolean housingActive = false;
            boolean foodActive = false;
            boolean financialActive = false;
            boolean socialActive = false;
            boolean legalActive = false;
            boolean educationActive = false;
            
            // Parse each benefit from the API response
            for (com.gov.officeseniors.models.CoreBenefit benefit : benefits) {
                String name = benefit.getName().toLowerCase();
                
                if (name.contains("healthcare")) {
                    healthcareActive = benefit.isActive();
                    Log.d(TAG, "Healthcare Assistance: " + healthcareActive);
                } else if (name.contains("transportation")) {
                    transportationActive = benefit.isActive();
                    Log.d(TAG, "Transportation Services: " + transportationActive);
                } else if (name.contains("housing")) {
                    housingActive = benefit.isActive();
                    Log.d(TAG, "Housing Support: " + housingActive);
                } else if (name.contains("food")) {
                    foodActive = benefit.isActive();
                    Log.d(TAG, "Food Assistance: " + foodActive);
                } else if (name.contains("financial") && name.contains("aid")) {
                    financialActive = benefit.isActive();
                    Log.d(TAG, "Financial Aid: " + financialActive);
                } else if (name.contains("social")) {
                    socialActive = benefit.isActive();
                    Log.d(TAG, "Social Programs: " + socialActive);
                } else if (name.contains("legal")) {
                    legalActive = benefit.isActive();
                    Log.d(TAG, "Legal Services: " + legalActive);
                } else if (name.contains("education")) {
                    educationActive = benefit.isActive();
                    Log.d(TAG, "Education & Training: " + educationActive);
                }
            }
            
            // Update cards with real API data
            updateBenefitCard(cardHealthcare, tvHealthcareStatus, healthcareActive);
            updateBenefitCard(cardTransportation, tvTransportationStatus, transportationActive);
            updateBenefitCard(cardHousing, tvHousingStatus, housingActive);
            updateBenefitCard(cardMealPrograms, tvMealProgramsStatus, foodActive);
            updateBenefitCard(cardPrescription, tvPrescriptionStatus, financialActive);
            updateBenefitCard(cardSocialServices, tvSocialServicesStatus, socialActive);
            updateBenefitCard(cardHomeCare, tvHomeCareStatus, legalActive);
            updateBenefitCard(cardFinancialAssistance, tvFinancialAssistanceStatus, educationActive);
            
            Log.d(TAG, "Successfully updated benefits from API - Healthcare: " + healthcareActive + ", Transportation: " + transportationActive);
            
        } catch (Exception e) {
            Log.e(TAG, "Error parsing benefits", e);
            e.printStackTrace();
            // Fallback to SharedPreferences
            loadBenefitsFromPreferences();
        }
    }


    private void updateBenefitCard(CardView card, TextView statusView, boolean isActive) {
        if (isActive) {
            // Show card when benefit is active
            card.setVisibility(android.view.View.VISIBLE);
            card.setAlpha(1.0f);
            statusView.setText("✅ Available");
            statusView.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            // Completely hide card when benefit is deactivated by admin
            card.setVisibility(android.view.View.GONE);
        }
    }

    private boolean isUserSenior() {
        SharedPreferences prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "");
        Log.d(TAG, "Role check - using auth_prefs, role: '" + role + "'");
        
        // Also check the AuthHelper prefs as backup
        String authHelperRole = AuthHelper.getCurrentUserRole(this);
        Log.d(TAG, "Role check - using AuthHelper, role: '" + authHelperRole + "'");
        
        boolean isSeniorFromAuthPrefs = "senior".equals(role);
        boolean isSeniorFromAuthHelper = "senior".equals(authHelperRole);
        
        Log.d(TAG, "Role check results - auth_prefs: " + isSeniorFromAuthPrefs + ", AuthHelper: " + isSeniorFromAuthHelper);
        
        // Use AuthHelper as primary source since that's what other parts of the app use
        return isSeniorFromAuthHelper;
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}