package com.gov.officeseniors;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.ApiClient;
import com.gov.officeseniors.models.CoreBenefit;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import androidx.appcompat.app.AlertDialog;

public class BenefitsManagementActivity extends AppCompatActivity {

    private static final String TAG = "BenefitsManagement";
    private ApiClient apiClient;
    private List<CoreBenefit> benefitsList;

    // Benefit Switches
    private Switch switchHealthcare;
    private Switch switchTransportation;
    private Switch switchHousing;
    private Switch switchMealPrograms;
    private Switch switchPrescription;
    private Switch switchSocialServices;
    private Switch switchHomeCare;
    private Switch switchFinancialAssistance;

    // Benefit Cards
    private CardView cardHealthcare;
    private CardView cardTransportation;
    private CardView cardHousing;
    private CardView cardMealPrograms;
    private CardView cardPrescription;
    private CardView cardSocialServices;
    private CardView cardHomeCare;
    private CardView cardFinancialAssistance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "BenefitsManagementActivity onCreate() called");
        super.onCreate(savedInstanceState);
        
        try {
            Log.d(TAG, "Setting content view");
            setContentView(R.layout.activity_benefits_management);
            Log.d(TAG, "Content view set successfully");

            // Check if user is admin
            boolean isLoggedIn = AuthHelper.isLoggedIn(this);
            boolean isAdmin = isUserAdmin();
            Log.d(TAG, "Authorization check - isLoggedIn: " + isLoggedIn + ", isAdmin: " + isAdmin);
            
            // Log Benefits Management access
            if (isAdmin) {
                Log.i(TAG, "════════════════════════════════════════════════════════");
                Log.i(TAG, "📋 BENEFITS MANAGEMENT ACCESSED");
                Log.i(TAG, "👤 Admin User: " + AuthHelper.getCurrentUserName(this));
                Log.i(TAG, "⏰ Timestamp: " + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
                Log.i(TAG, "════════════════════════════════════════════════════════");
            }
            
            if (!isLoggedIn || !isAdmin) {
                Log.e(TAG, "User not authorized - isLoggedIn: " + isLoggedIn + ", isAdmin: " + isAdmin + " - finishing activity");
                finish();
                return;
            }
            Log.d(TAG, "User authorization check passed");
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            Toast.makeText(this, "Error loading Benefits Management: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupToolbar();
        initViews();
        
        // Initialize API client
        apiClient = new ApiClient(this);
        
        loadCoreBenefitsFromApi();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Benefits Management");
        }
    }

    private void initViews() {
        // Healthcare Assistance
        cardHealthcare = findViewById(R.id.card_healthcare);
        switchHealthcare = findViewById(R.id.switch_healthcare);

        // Transportation Services
        cardTransportation = findViewById(R.id.card_transportation);
        switchTransportation = findViewById(R.id.switch_transportation);

        // Housing Support
        cardHousing = findViewById(R.id.card_housing);
        switchHousing = findViewById(R.id.switch_housing);

        // Meal Programs
        cardMealPrograms = findViewById(R.id.card_meal_programs);
        switchMealPrograms = findViewById(R.id.switch_meal_programs);

        // Prescription Drug Coverage
        cardPrescription = findViewById(R.id.card_prescription);
        switchPrescription = findViewById(R.id.switch_prescription);

        // Social Services
        cardSocialServices = findViewById(R.id.card_social_services);
        switchSocialServices = findViewById(R.id.switch_social_services);

        // Home Care Services
        cardHomeCare = findViewById(R.id.card_home_care);
        switchHomeCare = findViewById(R.id.switch_home_care);

        // Financial Assistance
        cardFinancialAssistance = findViewById(R.id.card_financial_assistance);
        switchFinancialAssistance = findViewById(R.id.switch_financial_assistance);
    }

    private void loadCoreBenefitsFromApi() {
        Log.d(TAG, "Loading core benefits from API");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.getCoreBenefits();
            } catch (Exception e) {
                Log.e(TAG, "Error loading core benefits", e);
                return null;
            }
        }).thenAccept(benefits -> {
            runOnUiThread(() -> {
                if (benefits != null) {
                    this.benefitsList = benefits;
                    populateBenefitSwitches();
                    setupSwitchListeners();
                    Log.d(TAG, "Successfully loaded " + benefits.size() + " benefits");
                } else {
                    Toast.makeText(this, "Failed to load benefits", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to load benefits from API");
                }
            });
        });
    }
    
    private void populateBenefitSwitches() {
        // Map API benefits to switches based on name
        for (CoreBenefit benefit : benefitsList) {
            String benefitName = benefit.getName().toLowerCase();
            
            if (benefitName.contains("healthcare")) {
                switchHealthcare.setChecked(benefit.isActive());
                updateCardState(cardHealthcare, benefit.isActive());
            } else if (benefitName.contains("transportation")) {
                switchTransportation.setChecked(benefit.isActive());
                updateCardState(cardTransportation, benefit.isActive());
            } else if (benefitName.contains("housing")) {
                switchHousing.setChecked(benefit.isActive());
                updateCardState(cardHousing, benefit.isActive());
            } else if (benefitName.contains("food")) { // "Food Assistance" instead of "meal"
                switchMealPrograms.setChecked(benefit.isActive());
                updateCardState(cardMealPrograms, benefit.isActive());
            } else if (benefitName.contains("financial")) { // "Financial Aid" instead of "prescription"
                switchPrescription.setChecked(benefit.isActive());
                updateCardState(cardPrescription, benefit.isActive());
            } else if (benefitName.contains("social")) { // "Social Programs"
                switchSocialServices.setChecked(benefit.isActive());
                updateCardState(cardSocialServices, benefit.isActive());
            } else if (benefitName.contains("legal")) { // "Legal Services" instead of "home care"
                switchHomeCare.setChecked(benefit.isActive());
                updateCardState(cardHomeCare, benefit.isActive());
            } else if (benefitName.contains("education")) { // "Education & Training" instead of "financial"
                switchFinancialAssistance.setChecked(benefit.isActive());
                updateCardState(cardFinancialAssistance, benefit.isActive());
            }
        }
    }

    private void setupSwitchListeners() {
        switchHealthcare.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleBenefit("Healthcare Assistance", isChecked);
        });

        switchTransportation.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleBenefit("Transportation Services", isChecked);
        });

        switchHousing.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleBenefit("Housing Support", isChecked);
        });

        switchMealPrograms.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleBenefit("Food Assistance", isChecked);  // Use actual API name
        });

        switchPrescription.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleBenefit("Financial Aid", isChecked);  // Use actual API name
        });

        switchSocialServices.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleBenefit("Social Programs", isChecked);  // Use actual API name
        });

        switchHomeCare.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleBenefit("Legal Services", isChecked);  // Use actual API name
        });

        switchFinancialAssistance.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleBenefit("Education & Training", isChecked);  // Use actual API name
        });
    }
    
    private void toggleBenefit(String benefitName, boolean isActive) {
        // Find the benefit in our list
        CoreBenefit targetBenefit = null;
        for (CoreBenefit benefit : benefitsList) {
            if (benefit.getName().equals(benefitName)) {
                targetBenefit = benefit;
                break;
            }
        }
        
        if (targetBenefit == null) {
            Log.e(TAG, "Benefit not found: " + benefitName);
            return;
        }
        
        final CoreBenefit finalBenefit = targetBenefit;
        final boolean previousState = finalBenefit.isActive();
        
        // Log benefit toggle action
        Log.i(TAG, "════════════════════════════════════════════════════════");
        Log.i(TAG, "🔄 BENEFIT TOGGLE INITIATED");
        Log.i(TAG, "🎯 Benefit: " + benefitName + " (ID: " + finalBenefit.getId() + ")");
        Log.i(TAG, "📊 Current Status: " + (previousState ? "🟢 ACTIVE" : "🔴 INACTIVE"));
        Log.i(TAG, "📊 New Status: " + (!previousState ? "🟢 ACTIVE" : "🔴 INACTIVE"));
        Log.i(TAG, "👤 Admin: " + AuthHelper.getCurrentUserName(this));
        Log.i(TAG, "════════════════════════════════════════════════════════");
        Log.d(TAG, "Starting toggle for " + benefitName + " from " + previousState);
        
        CompletableFuture.supplyAsync(() -> {
            try {
                Log.d(TAG, "Toggling benefit " + benefitName + " (ID: " + finalBenefit.getId() + ")");
                return apiClient.toggleCoreBenefit(finalBenefit.getId());
            } catch (Exception e) {
                Log.e(TAG, "Error toggling benefit " + benefitName, e);
                e.printStackTrace();
                return false;
            }
        }).thenAccept(success -> {
            runOnUiThread(() -> {
                if (success) {
                    Log.d(TAG, "Toggle API call succeeded, updating UI and reloading from server");
                    // Update local state to the OPPOSITE of previous (toggle actually happened)
                    finalBenefit.setActive(!previousState);
                    updateCardStateForBenefit(finalBenefit);
                    showStatusMessage(benefitName, !previousState);
                    
                    // Log success
                    Log.i(TAG, "════════════════════════════════════════════════════════");
                    Log.i(TAG, "✅ BENEFIT TOGGLE SUCCESSFUL");
                    Log.i(TAG, "🎯 Benefit: " + benefitName);
                    Log.i(TAG, "📊 New Status: " + (!previousState ? "🟢 ACTIVATED" : "🔴 DEACTIVATED"));
                    Log.i(TAG, "👤 Admin: " + AuthHelper.getCurrentUserName(this));
                    Log.i(TAG, "════════════════════════════════════════════════════════");
                    Log.d(TAG, "Successfully toggled " + benefitName + " to " + !previousState);
                    
                    // Reload benefits from API to sync with server - this is CRITICAL
                    Log.d(TAG, "Starting API reload to sync server state");
                    loadCoreBenefitsFromApiWithSync();
                } else {
                    // Revert switch state on failure
                    Log.e(TAG, "════════════════════════════════════════════════════════");
                    Log.e(TAG, "❌ BENEFIT TOGGLE FAILED");
                    Log.e(TAG, "🎯 Benefit: " + benefitName);
                    Log.e(TAG, "════════════════════════════════════════════════════════");
                    Log.e(TAG, "Toggle API call failed, reverting switch");
                    revertSwitchState(benefitName, previousState);
                    Toast.makeText(this, "Failed to update " + benefitName, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to toggle " + benefitName);
                }
            });
        });
    }
    
    private void loadCoreBenefitsFromApiWithSync() {
        // This reload is critical - wait for it to complete before allowing nav back
        Log.d(TAG, "Loading benefits from API for sync (with blocking)");
        
        CompletableFuture.supplyAsync(() -> {
            try {
                return apiClient.getCoreBenefits();
            } catch (Exception e) {
                Log.e(TAG, "Error loading benefits during sync", e);
                return null;
            }
        }).thenAccept(benefits -> {
            runOnUiThread(() -> {
                if (benefits != null && !benefits.isEmpty()) {
                    Log.d(TAG, "Sync reload complete: " + benefits.size() + " benefits loaded from server");
                    this.benefitsList = benefits;
                    populateBenefitSwitches();
                    setupSwitchListeners();
                } else {
                    Log.w(TAG, "Sync reload returned empty, keeping local state");
                }
            });
        });
    }
    
    private void revertSwitchState(String benefitName, boolean previousState) {
        // Temporarily disable listeners to prevent infinite loop
        switch (benefitName) {
            case "Healthcare Assistance":
                switchHealthcare.setOnCheckedChangeListener(null);
                switchHealthcare.setChecked(previousState);
                switchHealthcare.setOnCheckedChangeListener((buttonView, isChecked) -> toggleBenefit("Healthcare Assistance", isChecked));
                break;
            case "Transportation Services":
                switchTransportation.setOnCheckedChangeListener(null);
                switchTransportation.setChecked(previousState);
                switchTransportation.setOnCheckedChangeListener((buttonView, isChecked) -> toggleBenefit("Transportation Services", isChecked));
                break;
            case "Housing Support":
                switchHousing.setOnCheckedChangeListener(null);
                switchHousing.setChecked(previousState);
                switchHousing.setOnCheckedChangeListener((buttonView, isChecked) -> toggleBenefit("Housing Support", isChecked));
                break;
            case "Food Assistance":
                switchMealPrograms.setOnCheckedChangeListener(null);
                switchMealPrograms.setChecked(previousState);
                switchMealPrograms.setOnCheckedChangeListener((buttonView, isChecked) -> toggleBenefit("Food Assistance", isChecked));
                break;
            case "Financial Aid":
                switchPrescription.setOnCheckedChangeListener(null);
                switchPrescription.setChecked(previousState);
                switchPrescription.setOnCheckedChangeListener((buttonView, isChecked) -> toggleBenefit("Financial Aid", isChecked));
                break;
            case "Social Programs":
                switchSocialServices.setOnCheckedChangeListener(null);
                switchSocialServices.setChecked(previousState);
                switchSocialServices.setOnCheckedChangeListener((buttonView, isChecked) -> toggleBenefit("Social Programs", isChecked));
                break;
            case "Legal Services":
                switchHomeCare.setOnCheckedChangeListener(null);
                switchHomeCare.setChecked(previousState);
                switchHomeCare.setOnCheckedChangeListener((buttonView, isChecked) -> toggleBenefit("Legal Services", isChecked));
                break;
            case "Education & Training":
                switchFinancialAssistance.setOnCheckedChangeListener(null);
                switchFinancialAssistance.setChecked(previousState);
                switchFinancialAssistance.setOnCheckedChangeListener((buttonView, isChecked) -> toggleBenefit("Education & Training", isChecked));
                break;
        }
    }
    
    private void updateCardStateForBenefit(CoreBenefit benefit) {
        String benefitName = benefit.getName().toLowerCase();
        
        if (benefitName.contains("healthcare")) {
            updateCardState(cardHealthcare, benefit.isActive());
        } else if (benefitName.contains("transportation")) {
            updateCardState(cardTransportation, benefit.isActive());
        } else if (benefitName.contains("housing")) {
            updateCardState(cardHousing, benefit.isActive());
        } else if (benefitName.contains("food")) { // "Food Assistance"
            updateCardState(cardMealPrograms, benefit.isActive());
        } else if (benefitName.contains("financial") && benefitName.contains("aid")) { // "Financial Aid" 
            updateCardState(cardPrescription, benefit.isActive());
        } else if (benefitName.contains("social")) {
            updateCardState(cardSocialServices, benefit.isActive());
        } else if (benefitName.contains("legal")) { // "Legal Services"
            updateCardState(cardHomeCare, benefit.isActive());
        } else if (benefitName.contains("education")) { // "Education & Training"
            updateCardState(cardFinancialAssistance, benefit.isActive());
        }
    }


    private void updateCardState(CardView card, boolean isActive) {
        float alpha = isActive ? 1.0f : 0.5f;
        card.setAlpha(alpha);
    }

    private void showStatusMessage(String benefitName, boolean isActive) {
        String status = isActive ? "activated" : "deactivated";
        String message = benefitName + " has been " + status + " for all seniors";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        Log.d(TAG, message);
    }

    private boolean isUserAdmin() {
        // Use the same SharedPreferences as AuthHelper
        SharedPreferences prefs = getSharedPreferences("office_seniors_auth", MODE_PRIVATE);
        String token = prefs.getString("access_token", "");
        String role = prefs.getString("user_role", "");
        
        Log.d(TAG, "Checking admin role - stored role: '" + role + "'");
        Log.d(TAG, "Access token present: " + (!token.isEmpty()));
        
        boolean hasToken = !token.isEmpty();
        boolean isAdmin = "admin".equals(role);
        
        Log.d(TAG, "isUserAdmin result: " + isAdmin + " (hasToken: " + hasToken + ", role: '" + role + "')");
        return isAdmin;
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}