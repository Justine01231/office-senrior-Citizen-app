package com.gov.officeseniors.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gov.officeseniors.R;
import com.gov.officeseniors.models.Senior;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AssignableSeniorsAdapter extends RecyclerView.Adapter<AssignableSeniorsAdapter.SeniorViewHolder> {
    
    private List<Senior> seniors;
    private Set<Integer> selectedSeniorIds;
    private OnSeniorSelectionListener listener;
    
    public interface OnSeniorSelectionListener {
        void onSelectionChanged(int selectedCount);
    }
    
    public AssignableSeniorsAdapter(List<Senior> seniors, OnSeniorSelectionListener listener) {
        this.seniors = seniors;
        this.selectedSeniorIds = new HashSet<>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public SeniorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_assignable_senior, parent, false);
        return new SeniorViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SeniorViewHolder holder, int position) {
        Senior senior = seniors.get(position);
        holder.bind(senior, selectedSeniorIds.contains(senior.getId()));
    }
    
    @Override
    public int getItemCount() {
        return seniors.size();
    }
    
    public List<Senior> getSelectedSeniors() {
        List<Senior> selectedSeniors = new ArrayList<>();
        for (Senior senior : seniors) {
            if (selectedSeniorIds.contains(senior.getId())) {
                selectedSeniors.add(senior);
            }
        }
        return selectedSeniors;
    }
    
    public int getSelectedCount() {
        return selectedSeniorIds.size();
    }
    
    public void clearSelections() {
        selectedSeniorIds.clear();
        notifyDataSetChanged();
        if (listener != null) {
            listener.onSelectionChanged(0);
        }
    }
    
    class SeniorViewHolder extends RecyclerView.ViewHolder {
        private CheckBox cbSelect;
        private TextView tvSeniorName;
        private TextView tvSeniorPhone;
        private TextView tvSeniorAddress;
        private TextView tvSeniorAge;
        
        public SeniorViewHolder(@NonNull View itemView) {
            super(itemView);
            cbSelect = itemView.findViewById(R.id.cb_select);
            tvSeniorName = itemView.findViewById(R.id.tv_senior_name);
            tvSeniorPhone = itemView.findViewById(R.id.tv_senior_phone);
            tvSeniorAddress = itemView.findViewById(R.id.tv_senior_address);
            tvSeniorAge = itemView.findViewById(R.id.tv_senior_age);
        }
        
        public void bind(Senior senior, boolean isSelected) {
            tvSeniorName.setText(senior.getFirstName() + " " + senior.getLastName());
            tvSeniorPhone.setText(senior.getPhone() != null ? senior.getPhone() : "No phone");
            tvSeniorAddress.setText(senior.getAddress() != null ? senior.getAddress() : "No address");
            
            // Calculate and display age
            if (senior.getDateOfBirth() != null) {
                int age = calculateAge(senior.getDateOfBirth());
                tvSeniorAge.setText("Age: " + age);
            } else {
                tvSeniorAge.setText("Age: Unknown");
            }
            
            cbSelect.setChecked(isSelected);
            
            // Set click listeners
            View.OnClickListener clickListener = v -> toggleSelection(senior);
            itemView.setOnClickListener(clickListener);
            cbSelect.setOnClickListener(clickListener);
        }
        
        private void toggleSelection(Senior senior) {
            if (selectedSeniorIds.contains(senior.getId())) {
                selectedSeniorIds.remove(senior.getId());
            } else {
                selectedSeniorIds.add(senior.getId());
            }
            
            cbSelect.setChecked(selectedSeniorIds.contains(senior.getId()));
            
            if (listener != null) {
                listener.onSelectionChanged(selectedSeniorIds.size());
            }
        }
        
        private int calculateAge(String dateOfBirth) {
            try {
                // Simple age calculation - you can improve this
                String[] parts = dateOfBirth.split("-");
                if (parts.length >= 1) {
                    int birthYear = Integer.parseInt(parts[0]);
                    int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                    return currentYear - birthYear;
                }
            } catch (Exception e) {
                // Handle parsing errors
            }
            return 0;
        }
    }
}
