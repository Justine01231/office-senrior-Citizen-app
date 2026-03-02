package com.gov.officeseniors.utils;

import android.util.Log;
import retrofit2.HttpException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

public class ApiErrorHandler {
    
    private static final String TAG = "ApiErrorHandler";
    
    public static String getErrorMessage(Throwable error) {
        if (error == null) {
            return "An unknown error occurred";
        }
        
        Log.e(TAG, "API Error: " + error.getMessage(), error);
        
        try {
            // Network connectivity issues
            if (error instanceof UnknownHostException) {
                return "No internet connection. Please check your network and try again.";
            }
            
            // Check for specific network errors
            if (error instanceof java.net.SocketTimeoutException) {
                return "Request timed out. The server may be slow to respond. Please try again.";
            }
            
            if (error instanceof java.net.ConnectException) {
                return "Cannot connect to server. Please check your internet connection.";
            }
            
            // Connection refused
            if (error instanceof ConnectException) {
                return "Unable to connect to server. Please try again later.";
            }
            
            // General IO exceptions
            if (error instanceof IOException) {
                return "Network error occurred. Please check your connection.";
            }
            
            // HTTP errors
            if (error instanceof HttpException) {
                HttpException httpException = (HttpException) error;
                int code = httpException.code();
                
                switch (code) {
                    case 400:
                        return "Invalid request. Please check your input and try again.";
                    case 401:
                        return "Authentication failed. Please log in again.";
                    case 403:
                        return "Access denied. You don't have permission to perform this action.";
                    case 404:
                        return "The requested resource was not found.";
                    case 409:
                        return "Conflict occurred. The resource may already exist.";
                    case 422:
                        return "Invalid data provided. Please check your input.";
                    case 429:
                        return "Too many requests. Please wait a moment and try again.";
                    case 500:
                        return "Server error occurred. Please try again later.";
                    case 502:
                        return "Server is temporarily unavailable. Please try again later.";
                    case 503:
                        return "Service unavailable. Please try again later.";
                    default:
                        if (code >= 400 && code < 500) {
                            return "Client error occurred (Code: " + code + "). Please check your request.";
                        } else if (code >= 500) {
                            return "Server error occurred (Code: " + code + "). Please try again later.";
                        } else {
                            return "HTTP error occurred (Code: " + code + ").";
                        }
                }
            }
            
            // Generic error with message
            String message = error.getMessage();
            if (message != null && !message.trim().isEmpty()) {
                // Clean up common error messages
                if (message.toLowerCase().contains("failed to connect")) {
                    return "Unable to connect to server. Please check your internet connection.";
                }
                if (message.toLowerCase().contains("timeout")) {
                    return "Request timed out. Please try again.";
                }
                if (message.toLowerCase().contains("host")) {
                    return "Server not reachable. Please check your internet connection.";
                }
                
                // Return cleaned message
                return capitalizeFirstLetter(message);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error while processing error message", e);
        }
        
        // Fallback message
        return "An unexpected error occurred. Please try again.";
    }
    
    public static String getErrorMessage(Throwable error, String defaultMessage) {
        String errorMessage = getErrorMessage(error);
        return errorMessage != null ? errorMessage : defaultMessage;
    }
    
    private static String capitalizeFirstLetter(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
    
    public static boolean isNetworkError(Throwable error) {
        return error instanceof IOException || 
               error instanceof UnknownHostException ||
               error instanceof SocketTimeoutException ||
               error instanceof ConnectException;
    }
    
    public static boolean isServerError(Throwable error) {
        if (error instanceof HttpException) {
            int code = ((HttpException) error).code();
            return code >= 500;
        }
        return false;
    }
    
    public static boolean isClientError(Throwable error) {
        if (error instanceof HttpException) {
            int code = ((HttpException) error).code();
            return code >= 400 && code < 500;
        }
        return false;
    }
}
