package com.gov.officeseniors.utils;

import android.content.Context;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;

/**
 * Utility class for creating consistent circular avatar with initials
 * across all screens in the application
 */
public class AvatarUtils {
    
    /**
     * User role constants for color coding
     */
    public static final String ROLE_SENIOR = "senior";
    public static final String ROLE_STAFF = "staff";
    public static final String ROLE_ADMIN = "admin";
    
    /**
     * Generate initials from first and last name
     * @param firstName The first name
     * @param lastName The last name
     * @return Two-character initials (e.g., "JE" for "Justine Embudo")
     */
    public static String generateInitials(String firstName, String lastName) {
        String initials = "";
        
        if (firstName != null && !firstName.isEmpty()) {
            initials += firstName.charAt(0);
        }
        
        if (lastName != null && !lastName.isEmpty()) {
            initials += lastName.charAt(0);
        }
        
        // Fallback if both names are empty
        if (initials.isEmpty()) {
            initials = "??";
        }
        
        return initials.toUpperCase();
    }
    
    /**
     * Get background color based on user role
     * @param context The context to get color from
     * @param role The user role (senior, staff, admin)
     * @return Color resource ID for the avatar background
     */
    public static int getAvatarColorForRole(Context context, String role) {
        if (role == null) {
            role = ROLE_SENIOR; // Default fallback
        }
        
        switch (role.toLowerCase()) {
            case ROLE_SENIOR:
                return ContextCompat.getColor(context, R.color.success);      // Green
            case ROLE_STAFF:
                return ContextCompat.getColor(context, R.color.primary);      // Blue
            case ROLE_ADMIN:
                return ContextCompat.getColor(context, R.color.warning);      // Orange
            default:
                return ContextCompat.getColor(context, R.color.text_secondary); // Gray fallback
        }
    }
    
    /**
     * Set up avatar with initials and role-based color
     * @param context The context
     * @param avatarCard The MaterialCardView for the avatar background
     * @param initialsTextView The TextView for displaying initials
     * @param firstName The first name
     * @param lastName The last name
     * @param role The user role for color coding
     */
    public static void setupAvatar(Context context, MaterialCardView avatarCard, 
                                 TextView initialsTextView, String firstName, 
                                 String lastName, String role) {
        
        // Generate and set initials
        String initials = generateInitials(firstName, lastName);
        initialsTextView.setText(initials);
        
        // Set background color based on role
        int backgroundColor = getAvatarColorForRole(context, role);
        avatarCard.setCardBackgroundColor(backgroundColor);
    }
    
    /**
     * Set up avatar with initials and custom color
     * @param avatarCard The MaterialCardView for the avatar background
     * @param initialsTextView The TextView for displaying initials
     * @param firstName The first name
     * @param lastName The last name
     * @param backgroundColor The custom background color
     */
    public static void setupAvatarWithColor(MaterialCardView avatarCard, 
                                          TextView initialsTextView, String firstName, 
                                          String lastName, int backgroundColor) {
        
        // Generate and set initials
        String initials = generateInitials(firstName, lastName);
        initialsTextView.setText(initials);
        
        // Set custom background color
        avatarCard.setCardBackgroundColor(backgroundColor);
    }
}