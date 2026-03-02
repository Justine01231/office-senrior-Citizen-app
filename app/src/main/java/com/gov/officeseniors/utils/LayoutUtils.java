package com.gov.officeseniors.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * Utility class for responsive layout adjustments
 */
public class LayoutUtils {
    
    /**
     * Get screen width in dp
     */
    public static int getScreenWidthDp(Context context) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        return (int) (displayMetrics.widthPixels / displayMetrics.density);
    }
    
    /**
     * Get screen height in dp
     */
    public static int getScreenHeightDp(Context context) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        return (int) (displayMetrics.heightPixels / displayMetrics.density);
    }
    
    /**
     * Check if device is a tablet
     */
    public static boolean isTablet(Context context) {
        return (context.getResources().getConfiguration().screenLayout
                & Configuration.SCREENLAYOUT_SIZE_MASK)
                >= Configuration.SCREENLAYOUT_SIZE_LARGE;
    }
    
    /**
     * Get responsive text size based on screen size
     */
    public static float getResponsiveTextSize(Context context, float baseSize) {
        int screenWidth = getScreenWidthDp(context);
        
        if (screenWidth < 360) {
            // Small screens - reduce text size
            return baseSize * 0.9f;
        } else if (screenWidth > 480) {
            // Large screens/tablets - increase text size
            return baseSize * 1.1f;
        } else {
            // Normal screens - use base size
            return baseSize;
        }
    }
    
    /**
     * Apply responsive text sizing to all TextViews in a ViewGroup
     */
    public static void applyResponsiveTextSizing(Context context, ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);
            
            if (child instanceof TextView) {
                TextView textView = (TextView) child;
                float currentSize = textView.getTextSize() / context.getResources().getDisplayMetrics().scaledDensity;
                float responsiveSize = getResponsiveTextSize(context, currentSize);
                textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, responsiveSize);
            } else if (child instanceof ViewGroup) {
                // Recursively apply to nested ViewGroups
                applyResponsiveTextSizing(context, (ViewGroup) child);
            }
        }
    }
    
    /**
     * Get responsive padding based on screen size
     */
    public static int getResponsivePadding(Context context, int basePadding) {
        int screenWidth = getScreenWidthDp(context);
        
        if (screenWidth < 360) {
            // Small screens - reduce padding
            return (int) (basePadding * 0.8f);
        } else if (screenWidth > 480) {
            // Large screens - increase padding
            return (int) (basePadding * 1.2f);
        } else {
            return basePadding;
        }
    }
    
    /**
     * Apply responsive padding to a view
     */
    public static void applyResponsivePadding(Context context, View view, int basePadding) {
        int responsivePadding = getResponsivePadding(context, basePadding);
        view.setPadding(responsivePadding, responsivePadding, responsivePadding, responsivePadding);
    }
    
    /**
     * Convert dp to pixels
     */
    public static int dpToPx(Context context, int dp) {
        return (int) TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, dp, 
            context.getResources().getDisplayMetrics()
        );
    }
    
    /**
     * Convert sp to pixels
     */
    public static int spToPx(Context context, int sp) {
        return (int) TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, sp, 
            context.getResources().getDisplayMetrics()
        );
    }
}
