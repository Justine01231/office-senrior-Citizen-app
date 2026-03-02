package com.gov.officeseniors;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.gov.officeseniors.utils.AuthHelper;

public class SystemSettingsActivity extends AppCompatActivity {
    
    private static final String TAG = "SystemSettingsActivity";
    
    // UI Components
    private ImageView ivBack;
    private TextView tvTitle;
    private CardView cardNotificationSettings;
    private CardView cardSecuritySettings;
    private CardView cardDataManagement;
    private CardView cardBackupRestore;
    private CardView cardSystemMaintenance;
    private CardView cardUserPreferences;
    private Switch switchNotifications;
    private Switch switchAutoBackup;
    private Switch switchMaintenanceMode;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_system_settings);
        
        // Check if user is admin
        if (!AuthHelper.isLoggedIn(this) || !isUserAdmin()) {
            finish();
            return;
        }
        
        initViews();
        setupClickListeners();
    }
    
    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        cardNotificationSettings = findViewById(R.id.card_notification_settings);
        cardSecuritySettings = findViewById(R.id.card_security_settings);
        cardDataManagement = findViewById(R.id.card_data_management);
        cardBackupRestore = findViewById(R.id.card_backup_restore);
        cardSystemMaintenance = findViewById(R.id.card_system_maintenance);
        cardUserPreferences = findViewById(R.id.card_user_preferences);
        switchNotifications = findViewById(R.id.switch_notifications);
        switchAutoBackup = findViewById(R.id.switch_auto_backup);
        switchMaintenanceMode = findViewById(R.id.switch_maintenance_mode);
        
        tvTitle.setText("System Settings");
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        cardNotificationSettings.setOnClickListener(v -> {
            Toast.makeText(this, "Notification Settings", Toast.LENGTH_SHORT).show();
            // TODO: Open notification settings
        });
        
        cardSecuritySettings.setOnClickListener(v -> {
            Toast.makeText(this, "Security Settings", Toast.LENGTH_SHORT).show();
            // TODO: Open security settings (password policies, session timeout, etc.)
        });
        
        cardDataManagement.setOnClickListener(v -> {
            Toast.makeText(this, "Data Management", Toast.LENGTH_SHORT).show();
            // TODO: Open data management (export, import, cleanup)
        });
        
        cardBackupRestore.setOnClickListener(v -> {
            Toast.makeText(this, "Backup & Restore", Toast.LENGTH_SHORT).show();
            // TODO: Open backup/restore functionality
        });
        
        cardSystemMaintenance.setOnClickListener(v -> {
            Toast.makeText(this, "System Maintenance", Toast.LENGTH_SHORT).show();
            // TODO: Open maintenance tools (logs, performance, updates)
        });
        
        cardUserPreferences.setOnClickListener(v -> {
            Toast.makeText(this, "User Preferences", Toast.LENGTH_SHORT).show();
            // TODO: Open default user preferences
        });
        
        // Switch listeners
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "System notifications " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
            // TODO: Save notification preference
        });
        
        switchAutoBackup.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Auto backup " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
            // TODO: Save auto backup preference
        });
        
        switchMaintenanceMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Maintenance mode " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
            // TODO: Toggle maintenance mode
        });
    }
    
    private boolean isUserAdmin() {
        String userRole = AuthHelper.getCurrentUserRole(this);
        return "admin".equals(userRole);
    }
}
