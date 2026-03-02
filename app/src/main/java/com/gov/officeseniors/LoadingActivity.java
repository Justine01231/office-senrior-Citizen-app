package com.gov.officeseniors;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.gov.officeseniors.utils.AuthHelper;

public class LoadingActivity extends AppCompatActivity {

    private static final int LOADING_DELAY = 3000; // 3 seconds
    
    private TextView tvLoadingMessage;
    private ImageView ivLoadingIcon;
    private ProgressBar progressBar;
    private View dot1, dot2, dot3;
    private Handler handler;
    private Runnable dotAnimationRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);

        // Initialize handler first
        handler = new Handler(Looper.getMainLooper());
        
        initViews();
        startDotAnimation();
        
        // Get loading message from intent or use default
        String message = getIntent().getStringExtra("loading_message");
        if (message != null) {
            tvLoadingMessage.setText(message);
        }

        // Navigate to target activity after delay
        handler.postDelayed(() -> {
            stopDotAnimation();
            navigateToTarget();
        }, LOADING_DELAY);
    }

    private void initViews() {
        tvLoadingMessage = findViewById(R.id.tv_loading_message);
        ivLoadingIcon = findViewById(R.id.iv_loading_icon);
        progressBar = findViewById(R.id.progress_bar);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        
        // Start icon rotation animation
        ObjectAnimator rotationAnimator = ObjectAnimator.ofFloat(ivLoadingIcon, "rotation", 0f, 360f);
        rotationAnimator.setDuration(2000);
        rotationAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        rotationAnimator.start();
        
        // Start progress bar animation
        ObjectAnimator progressAnimator = ObjectAnimator.ofInt(progressBar, "progress", 0, 100);
        progressAnimator.setDuration(LOADING_DELAY);
        progressAnimator.start();
    }

    private void startDotAnimation() {
        dotAnimationRunnable = new Runnable() {
            int currentDot = 0;
            
            @Override
            public void run() {
                // Reset all dots
                dot1.setAlpha(0.3f);
                dot2.setAlpha(0.3f);
                dot3.setAlpha(0.3f);
                
                // Animate current dot
                View[] dots = {dot1, dot2, dot3};
                ObjectAnimator.ofFloat(dots[currentDot], "alpha", 0.3f, 1.0f)
                    .setDuration(500)
                    .start();
                
                currentDot = (currentDot + 1) % 3;
                
                // Schedule next animation
                if (handler != null) {
                    handler.postDelayed(this, 500);
                }
            }
        };
        
        handler.post(dotAnimationRunnable);
    }

    private void stopDotAnimation() {
        if (handler != null && dotAnimationRunnable != null) {
            handler.removeCallbacks(dotAnimationRunnable);
        }
    }

    private void navigateToTarget() {
        // Get target activity from intent
        String targetActivity = getIntent().getStringExtra("target_activity");
        Intent intent;
        
        // After loading, always go to onboarding for new flow
        intent = new Intent(LoadingActivity.this, OnboardingActivity.class);
        
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopDotAnimation();
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }

    // Static helper method to start loading activity
    public static void startLoading(AppCompatActivity fromActivity, String targetActivity, String message) {
        Intent intent = new Intent(fromActivity, LoadingActivity.class);
        intent.putExtra("target_activity", targetActivity);
        intent.putExtra("loading_message", message);
        fromActivity.startActivity(intent);
    }
}
