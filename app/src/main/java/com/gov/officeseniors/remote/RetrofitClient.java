package com.gov.officeseniors.remote;

import android.content.Context;
import android.util.Log;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import com.gov.officeseniors.utils.AuthInterceptor;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    // Production server URL (Neon PostgreSQL)
    private static final String BASE_URL_PRODUCTION = "https://office-senrior-api.onrender.com/";

    // Local development URLs
    private static final String BASE_URL_EMULATOR = "http://10.0.2.2:8000/"; // Android emulator to localhost
    private static final String BASE_URL_DEVICE = "http://192.168.1.100:8000/"; // Physical device (update IP as needed)

    // Use this to switch between environments
    private static final boolean IS_PRODUCTION = true; // Production mode
    private static final String BASE_URL = IS_PRODUCTION ? BASE_URL_PRODUCTION : BASE_URL_EMULATOR;

    private static RetrofitClient instance;
    private static Retrofit retrofit;

    private RetrofitClient(Context context) {
        Log.d("RetrofitClient", "🌐 Using base URL: " + BASE_URL);

        // Create logging interceptor for debugging
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Create auth interceptor
        AuthInterceptor authInterceptor = new AuthInterceptor(context.getApplicationContext());

        // Create OkHttpClient with extended timeouts, logging, and authentication
        // Render.com free tier can be slow to wake up from sleep
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(authInterceptor) // Add auth interceptor FIRST
                .addInterceptor(loggingInterceptor) // Add logging interceptor AFTER auth
                .connectTimeout(60, TimeUnit.SECONDS) // Increased for slow server startup
                .readTimeout(60, TimeUnit.SECONDS) // Increased for slow responses
                .writeTimeout(60, TimeUnit.SECONDS) // Increased for slow uploads
                .build();

        // Create Gson instance that excludes null values (default behavior)
        Gson gson = new GsonBuilder()
                .create();

        // Create Retrofit instance
        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    /**
     * Get singleton instance of RetrofitClient
     * 
     * @param context Application context for authentication
     * @return RetrofitClient instance
     */
    public static synchronized RetrofitClient getInstance(Context context) {
        if (instance == null) {
            instance = new RetrofitClient(context);
        }
        return instance;
    }

    /**
     * Get singleton instance of RetrofitClient (deprecated - use
     * getInstance(Context))
     * 
     * @return RetrofitClient instance
     */
    @Deprecated
    public static synchronized RetrofitClient getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "RetrofitClient must be initialized with context first. Use getInstance(Context).");
        }
        return instance;
    }

    /**
     * Get ApiService instance
     * 
     * @return ApiService for making API calls
     */
    public ApiService getApiService() {
        return retrofit.create(ApiService.class);
    }

    /**
     * Get Retrofit instance (if needed for other services)
     * 
     * @return Retrofit instance
     */
    public Retrofit getRetrofit() {
        return retrofit;
    }

    /**
     * Create service instance for any interface
     * 
     * @param serviceClass The service interface class
     * @return Service instance
     */
    public <T> T create(Class<T> serviceClass) {
        return retrofit.create(serviceClass);
    }

    /**
     * Get Retrofit client instance (static method for backward compatibility)
     * 
     * @return Retrofit instance
     */
    public static Retrofit getClient() {
        if (retrofit == null) {
            throw new IllegalStateException("RetrofitClient must be initialized first. Use getInstance(Context).");
        }
        return retrofit;
    }
}
