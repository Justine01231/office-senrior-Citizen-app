package com.gov.officeseniors.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;

/**
 * Utility class for applying role-based themes throughout the app
 * Ensures consistent color schemes for each staff position
 */
public class RoleThemeHelper {
    
    public static final String SENIOR_CARE_COORDINATOR = "senior_care_coordinator";
    public static final String PROGRAM_COORDINATOR = "program_coordinator";
    public static final String BENEFITS_SPECIALIST = "benefits_specialist";
    public static final String SOCIAL_WORKER = "social_worker";
    
    /**
     * Theme data class to hold color information
     */
    public static class ThemeColors {
        public final int primaryColor;
        public final int lightColor;
        public final int lightestColor;
        public final int darkColor;
        
        public ThemeColors(int primaryColor, int lightColor, int lightestColor, int darkColor) {
            this.primaryColor = primaryColor;
            this.lightColor = lightColor;
            this.lightestColor = lightestColor;
            this.darkColor = darkColor;
        }
    }
    
    /**
     * Get theme colors for a specific role - ALL STAFF ROLES USE BLUE THEME
     */
    public static ThemeColors getThemeColors(Context context, String roleTheme) {
        // ALL staff roles now use consistent blue theme for unified UI experience
        return new ThemeColors(
            ContextCompat.getColor(context, R.color.primary),
            ContextCompat.getColor(context, R.color.primary_light),
            ContextCompat.getColor(context, R.color.primary_lightest),
            ContextCompat.getColor(context, R.color.primary_dark)
        );
    }
    
    /**
     * Get role theme from user position
     */
    public static String getRoleThemeFromPosition(String position) {
        if (position == null) return null;
        
        switch (position.trim()) {
            case "Senior Care Coordinator":
                return SENIOR_CARE_COORDINATOR;
            case "Program Coordinator":
                return PROGRAM_COORDINATOR;
            case "Benefits Specialist":
                return BENEFITS_SPECIALIST;
            case "Social Worker":
                return SOCIAL_WORKER;
            default:
                return null;
        }
    }
    
    /**
     * Apply role theme to toolbar
     */
    public static void applyToolbarTheme(Context context, MaterialToolbar toolbar, String roleTheme) {
        ThemeColors colors = getThemeColors(context, roleTheme);
        toolbar.setBackgroundColor(colors.primaryColor);
        toolbar.setTitleTextColor(ContextCompat.getColor(context, R.color.white));
    }
    
    /**
     * Apply role theme to a card view
     */
    public static void applyCardTheme(Context context, MaterialCardView card, String roleTheme, boolean isPrimary) {
        ThemeColors colors = getThemeColors(context, roleTheme);
        
        if (isPrimary) {
            // Primary card with role color
            card.setCardBackgroundColor(colors.primaryColor);
        } else {
            // Light card with role tint
            card.setCardBackgroundColor(colors.lightestColor);
            card.setStrokeColor(colors.lightColor);
            card.setStrokeWidth(2);
        }
    }
    
    /**
     * Apply role theme to a view background with gradient
     */
    public static void applyGradientBackground(Context context, View view, String roleTheme) {
        ThemeColors colors = getThemeColors(context, roleTheme);
        
        GradientDrawable gradient = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{colors.primaryColor, colors.darkColor}
        );
        gradient.setCornerRadius(12f);
        view.setBackground(gradient);
    }
    
    /**
     * Apply role theme to text color
     */
    public static void applyTextTheme(Context context, TextView textView, String roleTheme, boolean isPrimary) {
        ThemeColors colors = getThemeColors(context, roleTheme);
        
        if (isPrimary) {
            textView.setTextColor(colors.primaryColor);
        } else {
            textView.setTextColor(colors.darkColor);
        }
    }
    
    /**
     * Create a themed drawable for backgrounds
     */
    public static GradientDrawable createThemedDrawable(Context context, String roleTheme, float cornerRadius) {
        ThemeColors colors = getThemeColors(context, roleTheme);
        
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(colors.lightestColor);
        drawable.setStroke(3, colors.lightColor);
        drawable.setCornerRadius(cornerRadius);
        
        return drawable;
    }
    
    /**
     * Get role display name
     */
    public static String getRoleDisplayName(String roleTheme) {
        if (roleTheme == null) return "Staff";
        
        switch (roleTheme) {
            case SENIOR_CARE_COORDINATOR:
                return "Senior Care Coordinator";
            case PROGRAM_COORDINATOR:
                return "Program Coordinator";
            case BENEFITS_SPECIALIST:
                return "Benefits Specialist";
            case SOCIAL_WORKER:
                return "Social Worker";
            default:
                return "Staff";
        }
    }
}
