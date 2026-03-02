package com.gov.officeseniors.utils;

import android.content.Context;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.gov.officeseniors.R;

public class InitialsHelper {
    
    // Color backgrounds for different initials (Facebook/Gmail style)
    private static final int[] BACKGROUND_COLORS = {
        R.drawable.circle_initials_blue,
        R.drawable.circle_initials_green,
        R.drawable.circle_initials_orange,
        R.drawable.circle_initials_purple,
        R.color.primary // fallback to primary color
    };
    
    /**
     * Generate initials from a full name
     * @param fullName The person's full name
     * @return Initials (e.g., "John Doe" -> "JD")
     */
    public static String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "??";
        }
        
        String[] nameParts = fullName.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        
        // Get first letter of first name
        if (nameParts.length > 0 && !nameParts[0].isEmpty()) {
            initials.append(nameParts[0].charAt(0));
        }
        
        // Get first letter of last name (if exists)
        if (nameParts.length > 1 && !nameParts[nameParts.length - 1].isEmpty()) {
            initials.append(nameParts[nameParts.length - 1].charAt(0));
        }
        
        return initials.toString().toUpperCase();
    }
    
    /**
     * Set initials and background color for a TextView avatar
     * @param context Application context
     * @param textView The TextView to set as avatar
     * @param fullName The person's full name
     */
    public static void setInitialsAvatar(Context context, TextView textView, String fullName) {
        String initials = getInitials(fullName);
        textView.setText(initials);
        
        // Choose background color based on name hash (consistent for same name)
        int colorIndex = Math.abs(fullName.hashCode()) % BACKGROUND_COLORS.length;
        
        if (colorIndex < BACKGROUND_COLORS.length - 1) {
            // Use drawable backgrounds
            textView.setBackgroundResource(BACKGROUND_COLORS[colorIndex]);
        } else {
            // Use primary color as fallback
            textView.setBackgroundResource(R.drawable.circle_initials_bg);
        }
    }
    
    /**
     * Get initials with first name and last name
     * @param firstName First name
     * @param lastName Last name
     * @return Initials
     */
    public static String getInitials(String firstName, String lastName) {
        StringBuilder initials = new StringBuilder();
        
        if (firstName != null && !firstName.trim().isEmpty()) {
            initials.append(firstName.trim().charAt(0));
        }
        
        if (lastName != null && !lastName.trim().isEmpty()) {
            initials.append(lastName.trim().charAt(0));
        }
        
        if (initials.length() == 0) {
            return "??";
        }
        
        return initials.toString().toUpperCase();
    }
    
    /**
     * Set initials avatar with separate first and last name
     * @param context Application context
     * @param textView The TextView to set as avatar
     * @param firstName First name
     * @param lastName Last name
     */
    public static void setInitialsAvatar(Context context, TextView textView, String firstName, String lastName) {
        String fullName = (firstName + " " + lastName).trim();
        setInitialsAvatar(context, textView, fullName);
    }
}
