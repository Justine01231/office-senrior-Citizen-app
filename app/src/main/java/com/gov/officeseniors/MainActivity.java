package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.gov.officeseniors.utils.AuthHelper;
import com.gov.officeseniors.utils.DashboardRouter;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check user role and determine flow
        String userRole = AuthHelper.getCurrentUserRole(this);
        
        if (userRole != null) {
            // User is logged in - check role for persistence
            switch (userRole) {
                case "admin":
                    // Admin always starts from beginning (no persistence)
                    AuthHelper.logout(this);
                    startWelcomeFlow();
                    break;
                case "staff":
                    // Use DashboardRouter for role-based staff routing
                    DashboardRouter.navigateToAppropriateActivity(MainActivity.this);
                    finish();
                    break;
                case "senior":
                    // Senior goes directly to dashboard (with persistence)
                    Intent seniorIntent = new Intent(MainActivity.this, SeniorDashboardActivity.class);
                    startActivity(seniorIntent);
                    finish();
                    break;
                default:
                    // Unknown role - restart flow
                    AuthHelper.logout(this);
                    startWelcomeFlow();
                    break;
            }
        } else {
            // No user logged in - start welcome flow
            startWelcomeFlow();
        }
    }
    
    private void startWelcomeFlow() {
        Intent intent = new Intent(MainActivity.this, LoadingActivity.class);
        startActivity(intent);
        finish();
    }
}
