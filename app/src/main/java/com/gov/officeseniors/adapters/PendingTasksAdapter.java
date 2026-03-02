package com.gov.officeseniors.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.PendingTasksResponse;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PendingTasksAdapter extends RecyclerView.Adapter<PendingTasksAdapter.TaskViewHolder> {
    
    private Context context;
    private List<PendingTasksResponse.PendingTask> tasks;
    private OnTaskClickListener listener;
    private SimpleDateFormat dateFormat;
    
    public interface OnTaskClickListener {
        void onTaskClick(PendingTasksResponse.PendingTask task);
        void onMarkCompleteClick(PendingTasksResponse.PendingTask task);
    }
    
    public PendingTasksAdapter(Context context, List<PendingTasksResponse.PendingTask> tasks, OnTaskClickListener listener) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    }
    
    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pending_task, parent, false);
        return new TaskViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        PendingTasksResponse.PendingTask task = tasks.get(position);
        
        // Set task icon based on type
        int iconRes = getTaskIcon(task.getType());
        holder.ivTaskIcon.setImageResource(iconRes);
        
        // Set task priority color
        int priorityColor = getPriorityColor(task.getPriority());
        holder.cardTask.setStrokeColor(priorityColor);
        
        // Set task details
        holder.tvTaskTitle.setText(task.getTitle());
        holder.tvTaskDescription.setText(task.getDescription());
        holder.tvSeniorName.setText(task.getSeniorName());
        holder.tvTaskPriority.setText(task.getPriority().toUpperCase());
        holder.tvTaskPriority.setTextColor(priorityColor);
        
        // Set due date if available
        if (task.getDueDate() != null) {
            holder.tvDueDate.setVisibility(View.VISIBLE);
            holder.tvDueDate.setText("Due: " + dateFormat.format(task.getDueDate()));
        } else {
            holder.tvDueDate.setVisibility(View.GONE);
        }
        
        // Set click listeners
        holder.cardTask.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });
        
        holder.btnMarkComplete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMarkCompleteClick(task);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return tasks.size();
    }
    
    private int getTaskIcon(String taskType) {
        switch (taskType) {
            case "incomplete_profile":
                return R.drawable.ic_person;
            case "overdue_health_record":
                return R.drawable.ic_health;
            case "missing_emergency_contact":
                return R.drawable.ic_contacts;
            case "medication_review":
                return R.drawable.ic_medication;
            case "appointment_followup":
                return R.drawable.ic_calendar;
            default:
                return R.drawable.ic_notes;
        }
    }
    
    private int getPriorityColor(String priority) {
        switch (priority.toLowerCase()) {
            case "high":
                return context.getResources().getColor(R.color.error, null);
            case "medium":
                return context.getResources().getColor(R.color.warning, null);
            case "low":
                return context.getResources().getColor(R.color.success, null);
            default:
                return context.getResources().getColor(R.color.text_secondary, null);
        }
    }
    
    static class TaskViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardTask;
        ImageView ivTaskIcon;
        TextView tvTaskTitle;
        TextView tvTaskDescription;
        TextView tvSeniorName;
        TextView tvTaskPriority;
        TextView tvDueDate;
        MaterialButton btnMarkComplete;
        
        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTask = itemView.findViewById(R.id.card_task);
            ivTaskIcon = itemView.findViewById(R.id.iv_task_icon);
            tvTaskTitle = itemView.findViewById(R.id.tv_task_title);
            tvTaskDescription = itemView.findViewById(R.id.tv_task_description);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvTaskPriority = itemView.findViewById(R.id.tv_task_priority);
            tvDueDate = itemView.findViewById(R.id.tv_due_date);
            btnMarkComplete = itemView.findViewById(R.id.btn_mark_complete);
        }
    }
}
