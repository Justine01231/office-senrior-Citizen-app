package com.gov.officeseniors.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.gov.officeseniors.R;
import com.gov.officeseniors.models.Activity;

import java.util.ArrayList;
import java.util.List;

public class RecentActivityAdapter extends RecyclerView.Adapter<RecentActivityAdapter.ActivityViewHolder> {

    private Context context;
    private List<Activity> activities;
    private OnActivityClickListener listener;

    public interface OnActivityClickListener {
        void onActivityClick(Activity activity);
    }

    public RecentActivityAdapter(Context context, OnActivityClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.activities = new ArrayList<>();
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_activity, parent, false);
        return new ActivityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
        Activity activity = activities.get(position);
        android.util.Log.d("RecentActivityAdapter", "🎯 onBindViewHolder() called for position " + position + " - " + activity.getTitle());
        holder.bind(activity, position == activities.size() - 1);
    }

    @Override
    public int getItemCount() {
        android.util.Log.d("RecentActivityAdapter", "🔍 getItemCount() called - returning: " + activities.size() + " activities");
        return activities.size();
    }

    public void updateActivities(List<Activity> newActivities) {
        android.util.Log.d("RecentActivityAdapter", "📋 updateActivities() called with " + newActivities.size() + " new activities");
        this.activities.clear();
        this.activities.addAll(newActivities);
        android.util.Log.d("RecentActivityAdapter", "📋 After update, adapter now has " + this.activities.size() + " activities");
        notifyDataSetChanged();
        android.util.Log.d("RecentActivityAdapter", "📋 notifyDataSetChanged() called - UI should refresh");
    }

    class ActivityViewHolder extends RecyclerView.ViewHolder {
        private LinearLayout layoutActivityIcon;
        private TextView tvActivityIcon;
        private View viewTimelineConnector;
        private TextView tvActivityTitle;
        private TextView tvTimeAgo;
        private TextView tvActivityDescription;
        private LinearLayout layoutSeniorInfo;
        private TextView tvSeniorAvatar;
        private TextView tvSeniorName;
        private TextView tvStaffName;
        private LinearLayout layoutImportantBadge;
        private ImageView ivActionButton;

        public ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutActivityIcon = itemView.findViewById(R.id.layout_activity_icon);
            tvActivityIcon = itemView.findViewById(R.id.tv_activity_icon);
            viewTimelineConnector = itemView.findViewById(R.id.view_timeline_connector);
            tvActivityTitle = itemView.findViewById(R.id.tv_activity_title);
            tvTimeAgo = itemView.findViewById(R.id.tv_time_ago);
            tvActivityDescription = itemView.findViewById(R.id.tv_activity_description);
            layoutSeniorInfo = itemView.findViewById(R.id.layout_senior_info);
            tvSeniorAvatar = itemView.findViewById(R.id.tv_senior_avatar);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvStaffName = itemView.findViewById(R.id.tv_staff_name);
            layoutImportantBadge = itemView.findViewById(R.id.layout_important_badge);
            ivActionButton = itemView.findViewById(R.id.iv_action_button);
        }

        public void bind(Activity activity, boolean isLastItem) {
            // Set activity icon and color
            tvActivityIcon.setText(activity.getIcon());
            setIconBackground(activity.getColor());

            // Set title and description
            tvActivityTitle.setText(activity.getTitle());
            tvActivityDescription.setText(activity.getDescription());
            tvTimeAgo.setText(activity.getTimeAgo());

            // Set senior info
            if (activity.getSeniorName() != null && !activity.getSeniorName().isEmpty()) {
                layoutSeniorInfo.setVisibility(View.VISIBLE);
                tvSeniorAvatar.setText(activity.getSeniorInitials());
                tvSeniorName.setText(activity.getSeniorName());
                
                if (activity.getStaffName() != null && !activity.getStaffName().isEmpty()) {
                    tvStaffName.setText("by " + activity.getStaffName());
                    tvStaffName.setVisibility(View.VISIBLE);
                } else {
                    tvStaffName.setVisibility(View.GONE);
                }
            } else {
                layoutSeniorInfo.setVisibility(View.GONE);
            }

            // Show important badge if needed
            if (activity.isImportant()) {
                layoutImportantBadge.setVisibility(View.VISIBLE);
            } else {
                layoutImportantBadge.setVisibility(View.GONE);
            }

            // Show/hide timeline connector (hide for last item)
            if (isLastItem) {
                viewTimelineConnector.setVisibility(View.GONE);
            } else {
                viewTimelineConnector.setVisibility(View.VISIBLE);
            }

            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onActivityClick(activity);
                }
            });

            ivActionButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onActivityClick(activity);
                }
            });
        }

        private void setIconBackground(String colorName) {
            int backgroundColor;
            
            switch (colorName.toLowerCase()) {
                case "primary":
                    backgroundColor = ContextCompat.getColor(context, R.color.primary);
                    break;
                case "success":
                    backgroundColor = ContextCompat.getColor(context, R.color.success);
                    break;
                case "warning":
                    backgroundColor = ContextCompat.getColor(context, R.color.warning);
                    break;
                case "error":
                    backgroundColor = ContextCompat.getColor(context, R.color.error);
                    break;
                case "info":
                    backgroundColor = ContextCompat.getColor(context, R.color.info);
                    break;
                default:
                    backgroundColor = ContextCompat.getColor(context, R.color.primary);
                    break;
            }
            
            layoutActivityIcon.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(backgroundColor)
            );
        }
    }
}
