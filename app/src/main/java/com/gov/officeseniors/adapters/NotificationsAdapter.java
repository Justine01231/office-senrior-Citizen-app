package com.gov.officeseniors.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.R;
import com.gov.officeseniors.remote.Notification;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder> {

    private Context context;
    private List<Notification> notifications;
    private List<Notification> filteredNotifications;
    private OnNotificationClickListener listener;

    public interface OnNotificationClickListener {
        void onNotificationClick(Notification notification);
        void onMarkAsRead(Notification notification);
        void onDelete(Notification notification);
    }

    public enum FilterOption {
        ALL, UNREAD, APPOINTMENT, MEDICATION, HEALTH, SYSTEM
    }

    public NotificationsAdapter(Context context, OnNotificationClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.notifications = new ArrayList<>();
        this.filteredNotifications = new ArrayList<>();
    }

    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications;
        this.filteredNotifications = new ArrayList<>(notifications);
        notifyDataSetChanged();
    }

    public void filterNotifications(FilterOption filterOption) {
        filteredNotifications.clear();

        for (Notification notification : notifications) {
            boolean include = false;

            switch (filterOption) {
                case ALL:
                    include = true;
                    break;
                case UNREAD:
                    include = !notification.isRead();
                    break;
                case APPOINTMENT:
                    include = "appointment".equalsIgnoreCase(notification.getType());
                    break;
                case MEDICATION:
                    include = "medication".equalsIgnoreCase(notification.getType());
                    break;
                case HEALTH:
                    include = "health".equalsIgnoreCase(notification.getType());
                    break;
                case SYSTEM:
                    include = "system".equalsIgnoreCase(notification.getType()) || 
                             "info".equalsIgnoreCase(notification.getType());
                    break;
            }

            if (include) {
                filteredNotifications.add(notification);
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = filteredNotifications.get(position);
        holder.bind(notification);
    }

    @Override
    public int getItemCount() {
        return filteredNotifications.size();
    }

    public class NotificationViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle;
        private TextView tvMessage;
        private TextView tvTime;
        private TextView tvType;
        private ImageView ivIcon;
        private View unreadIndicator;
        private MaterialButton btnMarkAsRead;
        private MaterialButton btnDelete;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_notification_title);
            tvMessage = itemView.findViewById(R.id.tv_notification_message);
            tvTime = itemView.findViewById(R.id.tv_notification_time);
            tvType = itemView.findViewById(R.id.tv_notification_type);
            ivIcon = itemView.findViewById(R.id.iv_notification_icon);
            unreadIndicator = itemView.findViewById(R.id.view_unread_indicator);
            btnMarkAsRead = itemView.findViewById(R.id.btn_mark_as_read);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        public void bind(Notification notification) {
            // Set title and message
            tvTitle.setText(notification.getTitle() != null ? notification.getTitle() : "Notification");
            tvMessage.setText(notification.getMessage() != null ? notification.getMessage() : "");

            // Set type and icon
            tvType.setText(notification.getTypeDisplayName());
            setNotificationIcon(notification.getType());

            // Set time
            tvTime.setText(formatTime(notification.getCreatedAt()));

            // Show unread indicator
            unreadIndicator.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);

            // Mark as read button
            btnMarkAsRead.setText(notification.isRead() ? "Read" : "Mark as Read");
            btnMarkAsRead.setEnabled(!notification.isRead());
            btnMarkAsRead.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMarkAsRead(notification);
                }
            });

            // Delete button
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(notification);
                }
            });

            // Click to view details
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNotificationClick(notification);
                }
            });

            // Set background color based on read status
            if (notification.isRead()) {
                itemView.setBackgroundColor(ContextCompat.getColor(context, android.R.color.white));
            } else {
                itemView.setBackgroundColor(Color.parseColor("#F0F7FF")); // Light blue for unread
            }
        }

        private void setNotificationIcon(String type) {
            if (type == null) {
                ivIcon.setImageResource(R.drawable.ic_notifications);
                return;
            }

            switch (type.toLowerCase()) {
                case "appointment":
                    ivIcon.setImageResource(R.drawable.ic_appointment);
                    ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.teal_700));
                    break;
                case "medication":
                    ivIcon.setImageResource(R.drawable.ic_medication);
                    ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.purple_700));
                    break;
                case "health":
                    ivIcon.setImageResource(R.drawable.ic_health);
                    ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.red_500));
                    break;
                case "alert":
                case "emergency":
                    ivIcon.setImageResource(R.drawable.ic_alert);
                    ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.red_700));
                    break;
                case "info":
                case "system":
                default:
                    ivIcon.setImageResource(R.drawable.ic_notifications);
                    ivIcon.setColorFilter(ContextCompat.getColor(context, R.color.blue_500));
                    break;
            }
        }

        private String formatTime(String dateString) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                Date date = inputFormat.parse(dateString);
                
                long timeDiff = System.currentTimeMillis() - date.getTime();
                long minutesDiff = timeDiff / (1000 * 60);
                long hoursDiff = timeDiff / (1000 * 60 * 60);
                long daysDiff = timeDiff / (1000 * 60 * 60 * 24);

                if (minutesDiff < 1) return "Just now";
                if (minutesDiff < 60) return minutesDiff + "m ago";
                if (hoursDiff < 24) return hoursDiff + "h ago";
                if (daysDiff < 7) return daysDiff + "d ago";

                SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                return displayFormat.format(date);
            } catch (Exception e) {
                return "Recently";
            }
        }
    }
}
