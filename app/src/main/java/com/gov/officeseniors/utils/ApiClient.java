package com.gov.officeseniors.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;

import com.gov.officeseniors.models.CoreBenefit;
import java.util.List;

public class ApiClient {

    private static final boolean IS_PRODUCTION = true; // Production mode
    private static final String BASE_URL = IS_PRODUCTION
            ? "https://office-senrior-api.onrender.com/" // Match actual Render URL
            : "http://10.0.2.2:8000/";
    private static Retrofit retrofit = null;
    private static Context appContext;

    // API Interface for Core Benefits
    public interface CoreBenefitsApiService {
        @GET("api/core-benefits")
        Call<ApiResponse<List<CoreBenefit>>> getCoreBenefits();

        @PUT("api/core-benefits/{id}/toggle")
        Call<ApiResponse<CoreBenefit>> toggleCoreBenefit(@Path("id") int benefitId);
    }

    // Simple API response wrapper
    public static class ApiResponse<T> {
        private boolean success;
        private T data;
        private String message;

        public boolean isSuccess() {
            return success;
        }

        public T getData() {
            return data;
        }

        public String getMessage() {
            return message;
        }
    }

    public static void init(Context context) {
        appContext = context.getApplicationContext();
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            // Create HTTP logging interceptor
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Create auth interceptor
            Interceptor authInterceptor = new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request originalRequest = chain.request();

                    // Get auth token from SharedPreferences
                    String token = getAuthToken();

                    if (token != null && !token.isEmpty()) {
                        Request authenticatedRequest = originalRequest.newBuilder()
                                .header("Authorization", "Bearer " + token)
                                .build();
                        return chain.proceed(authenticatedRequest);
                    }

                    return chain.proceed(originalRequest);
                }
            };

            // Create OkHttpClient with interceptors and timeouts
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(authInterceptor)
                    .addInterceptor(loggingInterceptor)
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .build();

            // Create Gson with custom date format
            Gson gson = new GsonBuilder()
                    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                    .setLenient()
                    .create();

            // Build Retrofit instance
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();
        }

        return retrofit;
    }

    private static String getAuthToken() {
        if (appContext == null) {
            return null;
        }

        SharedPreferences prefs = appContext.getSharedPreferences("office_seniors_auth", Context.MODE_PRIVATE);
        return prefs.getString("access_token", null);
    }

    // Method to clear the retrofit instance (useful for logout)
    public static void clearClient() {
        retrofit = null;
    }

    // Method to update base URL if needed
    public static void updateBaseUrl(String newBaseUrl) {
        retrofit = null; // Force recreation with new URL
        // You would need to modify BASE_URL here if making it dynamic
    }

    // Convenience constructor for instance usage
    private Context context;

    public ApiClient(Context context) {
        this.context = context;
        init(context);
    }

    // Instance methods for easier usage
    public List<CoreBenefit> getCoreBenefits() throws Exception {
        CoreBenefitsApiService service = getClient().create(CoreBenefitsApiService.class);
        retrofit2.Response<ApiResponse<List<CoreBenefit>>> response = service.getCoreBenefits().execute();

        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
            return response.body().getData();
        } else {
            throw new Exception("Failed to fetch core benefits");
        }
    }

    public boolean toggleCoreBenefit(int benefitId) throws Exception {
        CoreBenefitsApiService service = getClient().create(CoreBenefitsApiService.class);
        retrofit2.Response<ApiResponse<CoreBenefit>> response = service.toggleCoreBenefit(benefitId).execute();

        return response.isSuccessful() && response.body() != null && response.body().isSuccess();
    }
}
