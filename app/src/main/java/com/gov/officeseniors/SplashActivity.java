package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.DashboardRouter;
import com.gov.officeseniors.utils.OnboardingHelper;

public class SplashActivity extends AppCompatActivity {
    
    private static final int SPLASH_DELAY = 2000; // 2 seconds
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        // Hide action bar for full screen splash
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        // Check authentication status and navigate accordingly
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            
            if (AuthHelper.isLoggedIn(this)) {
                // User is logged in, route to appropriate dashboard
                String userRole = AuthHelper.getCurrentUserRole(this);
                Intent intent;
                
                switch (userRole != null ? userRole : "senior") {
                    case "admin":
                        intent = new Intent(SplashActivity.this, AdminDashboardActivity.class);
                        break;
                    case "staff":
                        // Use DashboardRouter for role-based staff routing
                        intent = DashboardRouter.getAppropriateIntent(SplashActivity.this);
                        break;
                    case "senior":
                        intent = new Intent(SplashActivity.this, SeniorDashboardActivity.class);
                        break;
                    default:
                        // Unknown role - go to login
                        intent = new Intent(SplashActivity.this, LoginActivity.class);
                        break;
                }
                
                startActivity(intent);
                finish();
            } else if (OnboardingHelper.shouldShowWelcome(this)) {
                // Show onboarding flow (first time, development, or onboarding not completed)
                LoadingActivity.startLoading(this, "OnboardingActivity", "Preparing your experience...");
                finish();
            } else {
                // User has seen welcome before, go directly to login
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
            
            // Mark that app has been launched (for production APK)
            OnboardingHelper.setFirstTimeLaunched(this);
            
        }, SPLASH_DELAY);
    }
}
