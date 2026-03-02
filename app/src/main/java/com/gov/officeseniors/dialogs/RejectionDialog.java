package com.gov.officeseniors.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.R;
import com.gov.officeseniors.models.RescheduleRequest;

public class RejectionDialog extends Dialog {
    
    private RescheduleRequest request;
    private OnRejectionListener listener;
    
    // UI Components
    private TextView tvSeniorName;
    private TextView tvAppointmentTitle;
    private TextView tvRequestedDateTime;
    private EditText etRejectionReason;
    private MaterialButton btnCancel;
    private MaterialButton btnReject;
    
    public interface OnRejectionListener {
        void onReject(RescheduleRequest request, String reason);
    }
    
    public RejectionDialog(@NonNull Context context, RescheduleRequest request, OnRejectionListener listener) {
        super(context);
        this.request = request;
        this.listener = listener;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_rejection);
        
        initializeViews();
        populateData();
        setupClickListeners();
        
        // Set dialog properties
        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(R.drawable.bg_loading_dialog);
        }
    }
    
    private void initializeViews() {
        tvSeniorName = findViewById(R.id.tv_senior_name);
        tvAppointmentTitle = findViewById(R.id.tv_appointment_title);
        tvRequestedDateTime = findViewById(R.id.tv_requested_datetime);
        etRejectionReason = findViewById(R.id.et_rejection_reason);
        btnCancel = findViewById(R.id.btn_cancel);
        btnReject = findViewById(R.id.btn_reject);
    }
    
    private void populateData() {
        tvSeniorName.setText(request.getSeniorName());
        tvAppointmentTitle.setText(request.getAppointmentTitle());
        tvRequestedDateTime.setText(request.getFormattedRequestedDateTime());
    }
    
    private void setupClickListeners() {
        btnCancel.setOnClickListener(v -> dismiss());
        
        btnReject.setOnClickListener(v -> {
            String reason = etRejectionReason.getText().toString().trim();
            if (validateInput(reason)) {
                if (listener != null) {
                    listener.onReject(request, reason);
                }
                dismiss();
            }
        });
    }
    
    private boolean validateInput(String reason) {
        if (TextUtils.isEmpty(reason)) {
            Toast.makeText(getContext(), "Please provide a reason for rejection", Toast.LENGTH_SHORT).show();
            etRejectionReason.requestFocus();
            return false;
        }
        
        if (reason.length() < 10) {
            Toast.makeText(getContext(), "Please provide a more detailed reason", Toast.LENGTH_SHORT).show();
            etRejectionReason.requestFocus();
            return false;
        }
        
        return true;
    }
}