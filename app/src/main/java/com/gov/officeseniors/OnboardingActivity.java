package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private MaterialButton btnNext;
    private TextView btnSkip;
    private LinearLayout indicatorsContainer;
    
    private int currentPage = 0;
    private final int totalPages = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        initViews();
        setupViewPager();
        setupClickListeners();
        setupIndicators();
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        btnNext = findViewById(R.id.btn_next);
        btnSkip = findViewById(R.id.btn_skip);
        indicatorsContainer = findViewById(R.id.indicators_container);
    }

    private void setupViewPager() {
        OnboardingAdapter adapter = new OnboardingAdapter();
        viewPager.setAdapter(adapter);
        
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentPage = position;
                updateIndicators();
                updateButton();
            }
        });
    }

    private void setupClickListeners() {
        btnNext.setOnClickListener(v -> {
            if (currentPage < totalPages - 1) {
                viewPager.setCurrentItem(currentPage + 1);
            } else {
                navigateToLogin();
            }
        });

        btnSkip.setOnClickListener(v -> navigateToLogin());
    }

    private void setupIndicators() {
        for (int i = 0; i < totalPages; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(24, 24);
            params.setMargins(8, 0, 8, 0);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(android.R.drawable.radiobutton_off_background);
            indicatorsContainer.addView(dot);
        }
        updateIndicators();
    }

    private void updateIndicators() {
        for (int i = 0; i < indicatorsContainer.getChildCount(); i++) {
            View dot = indicatorsContainer.getChildAt(i);
            if (i == currentPage) {
                dot.setBackgroundResource(android.R.drawable.radiobutton_on_background);
            } else {
                dot.setBackgroundResource(android.R.drawable.radiobutton_off_background);
            }
        }
    }

    private void updateButton() {
        if (currentPage == totalPages - 1) {
            btnNext.setText("Get Started");
        } else {
            btnNext.setText("Next");
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(OnboardingActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private class OnboardingAdapter extends RecyclerView.Adapter<OnboardingViewHolder> {
        
        private int[] layouts = {
            R.layout.onboarding_slide_1,
            R.layout.onboarding_slide_2,
            R.layout.onboarding_slide_3,
            R.layout.onboarding_slide_final
        };
        
        @NonNull
        @Override
        public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(layouts[viewType], parent, false);
            return new OnboardingViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
            // The layouts already have the content, no binding needed
        }

        @Override
        public int getItemViewType(int position) {
            return position;
        }

        @Override
        public int getItemCount() {
            return totalPages;
        }
    }

    private class OnboardingViewHolder extends RecyclerView.ViewHolder {
        public OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            // No additional setup needed since layouts are pre-designed
                                        }
    }
}
