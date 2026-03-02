package com.gov.officeseniors.adapters;

import android.content.Context;
import android.util.Log;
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

public class FinancialDistributionAdapter extends RecyclerView.Adapter<FinancialDistributionAdapter.ViewHolder> {

    private static final String TAG = "FinDistributionAdapter";
    private Context context;
    private List<FinancialDistribution> distributions;
    private OnDistributionClickListener listener;

    public interface OnDistributionClickListener {
        void onMarkClaimed(FinancialDistribution distribution);

        void onDelete(FinancialDistribution distribution);
    }

    public FinancialDistributionAdapter(Context context, List<FinancialDistribution> distributions,
            OnDistributionClickListener listener) {
        this.context = context;
        this.distributions = distributions;
        this.listener = listener;
        Log.d(TAG, "Adapter created with " + distributions.size() + " items");
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d(TAG, "onCreateViewHolder called");
        View view = LayoutInflater.from(context).inflate(R.layout.item_financial_distribution, parent, false);
        Log.d(TAG, "View inflated successfully");
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Log.d(TAG, "onBindViewHolder called for position " + position);
        FinancialDistribution distribution = distributions.get(position);
        Log.d(TAG, "Binding distribution: " + distribution.getSeniorName() + " - $" + distribution.getAmount());
        holder.bind(distribution);
        Log.d(TAG, "Bind complete for position " + position);
    }

    @Override
    public int getItemCount() {
        int count = distributions.size();
        Log.d(TAG, "getItemCount called, returning " + count);
        return count;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvSeniorAvatar, tvSeniorName, tvAmount, tvCategory;
        TextView tvDistributionDate, tvStatus, tvClaimedDate;
        MaterialButton btnMarkClaimed, btnDelete;
        View statusIndicator;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvSeniorAvatar = itemView.findViewById(R.id.tv_senior_avatar);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDistributionDate = itemView.findViewById(R.id.tv_distribution_date);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvClaimedDate = itemView.findViewById(R.id.tv_claimed_date);
            btnMarkClaimed = itemView.findViewById(R.id.btn_mark_claimed);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
        }

        public void bind(FinancialDistribution distribution) {
            // Senior info
            tvSeniorAvatar.setText(distribution.getSeniorInitials());
            tvSeniorName.setText(distribution.getSeniorName());

            // Amount
            tvAmount.setText("₱" + distribution.getAmount());

            // Category
            tvCategory.setText(distribution.getCategory());

            // Distribution date
            tvDistributionDate.setText(formatDate(distribution.getDistributionDate()));

            // Status
            if (distribution.isUnclaimed()) {
                tvStatus.setText("● Unclaimed");
                tvStatus.setTextColor(context.getResources().getColor(R.color.warning));
                statusIndicator.setBackgroundResource(R.drawable.circle_background);
                statusIndicator.setBackgroundTintList(
                        context.getResources().getColorStateList(R.color.warning));
                btnMarkClaimed.setVisibility(View.VISIBLE);
                tvClaimedDate.setVisibility(View.GONE);
            } else {
                tvStatus.setText("✓ Claimed");
                tvStatus.setTextColor(context.getResources().getColor(R.color.success));
                statusIndicator.setBackgroundResource(R.drawable.circle_background_success);
                btnMarkClaimed.setVisibility(View.GONE);

                if (distribution.getClaimedDate() != null) {
                    tvClaimedDate.setText("Claimed on " + formatDate(distribution.getClaimedDate()));
                    tvClaimedDate.setVisibility(View.VISIBLE);
                }
            }

            // Button listeners
            btnMarkClaimed.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMarkClaimed(distribution);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(distribution);
                }
            });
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
