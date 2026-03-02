package com.gov.officeseniors.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.FinancialDistribution;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SeniorFinancialAssistanceAdapter
        extends RecyclerView.Adapter<SeniorFinancialAssistanceAdapter.ViewHolder> {

    private Context context;
    private List<FinancialDistribution> distributions;
    private boolean showClaimButton;
    private OnClaimClickListener listener;

    public interface OnClaimClickListener {
        void onClaimClick(FinancialDistribution distribution);
    }

    public SeniorFinancialAssistanceAdapter(Context context, List<FinancialDistribution> distributions,
            boolean showClaimButton, OnClaimClickListener listener) {
        this.context = context;
        this.distributions = distributions;
        this.showClaimButton = showClaimButton;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(
                R.layout.item_senior_financial_assistance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FinancialDistribution distribution = distributions.get(position);
        holder.bind(distribution);
    }

    @Override
    public int getItemCount() {
        return distributions.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvAmount, tvCategory, tvDescription, tvDate, tvClaimedDate;
        MaterialButton btnClaim;
        View statusIndicator;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvClaimedDate = itemView.findViewById(R.id.tv_claimed_date);
            btnClaim = itemView.findViewById(R.id.btn_claim);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
        }

        public void bind(FinancialDistribution distribution) {
            // Amount
            tvAmount.setText("₱" + distribution.getAmount());

            // Category with emoji
            String categoryEmoji = getCategoryEmoji(distribution.getCategory());
            tvCategory.setText(categoryEmoji + " " + distribution.getCategory());

            // Description
            if (distribution.getDescription() != null && !distribution.getDescription().isEmpty()) {
                tvDescription.setText(distribution.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            // Distribution date
            tvDate.setText("Distribution Date: " + formatDate(distribution.getDistributionDate()));

            // Status and claim button
            if (distribution.isUnclaimed() && showClaimButton) {
                btnClaim.setVisibility(View.VISIBLE);
                tvClaimedDate.setVisibility(View.GONE);
                statusIndicator.setBackgroundResource(R.drawable.circle_background);
                statusIndicator.setBackgroundTintList(
                        context.getResources().getColorStateList(R.color.warning));

                btnClaim.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onClaimClick(distribution);
                    }
                });
            } else {
                btnClaim.setVisibility(View.GONE);
                statusIndicator.setBackgroundResource(R.drawable.circle_background_success);

                if (distribution.getClaimedDate() != null) {
                    tvClaimedDate.setText("✓ Claimed on " + formatDate(distribution.getClaimedDate()));
                    tvClaimedDate.setVisibility(View.VISIBLE);
                }
            }
        }

        private String getCategoryEmoji(String category) {
            switch (category.toLowerCase()) {
                case "emergency aid":
                    return "🚨";
                case "monthly allowance":
                    return "💵";
                case "medical subsidy":
                    return "💊";
                case "housing support":
                    return "🏠";
                default:
                    return "💰";
            }
        }

        private String formatDate(String dateString) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                Date date = inputFormat.parse(dateString);
                return outputFormat.format(date);
            } catch (ParseException e) {
                return dateString;
            }
        }
    }
}
