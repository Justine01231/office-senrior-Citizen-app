package com.gov.officeseniors.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gov.officeseniors.R;
import com.gov.officeseniors.models.Document;

import java.util.ArrayList;
import java.util.List;

public class DocumentsAdapter extends RecyclerView.Adapter<DocumentsAdapter.DocumentViewHolder> {
    
    private static final String TAG = "DocumentsAdapter";
    
    private Context context;
    private List<Document> documents;
    private OnDocumentClickListener listener;
    
    public interface OnDocumentClickListener {
        void onViewDocument(Document document);
        void onUploadDocument(Document document);
        void onDeleteDocument(Document document);
    }
    
    public DocumentsAdapter(Context context, OnDocumentClickListener listener) {
        this.context = context;
        this.documents = new ArrayList<>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public DocumentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_document, parent, false);
        return new DocumentViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull DocumentViewHolder holder, int position) {
        Document document = documents.get(position);
        Log.d(TAG, "🎯 onBindViewHolder() called for position " + position + " - " + document.getName());
        
        // Set document info
        holder.tvDocumentName.setText(document.getName());
        holder.tvDocumentDescription.setText(document.getDescription());
        
        // Set document icon based on type
        if (document.getType() != null) {
            holder.tvDocumentIcon.setText(document.getTypeIcon());
        } else {
            holder.tvDocumentIcon.setText("📄");
        }
        
        // Set status badge
        setupStatusBadge(holder, document);
        
        // Set upload date if available
        if (document.isUploaded() && document.getUploadDate() != null) {
            holder.tvUploadDate.setText("Uploaded: " + document.getUploadDate());
            holder.tvUploadDate.setVisibility(View.VISIBLE);
        } else {
            holder.tvUploadDate.setVisibility(View.GONE);
        }
        
        // Setup action buttons
        setupActionButtons(holder, document);
        
        // Set click listeners
        holder.ivViewDocument.setOnClickListener(v -> {
            Log.d(TAG, "👁️ View document clicked: " + document.getName());
            if (listener != null) {
                listener.onViewDocument(document);
            }
        });
        
        holder.ivUploadDocument.setOnClickListener(v -> {
            Log.d(TAG, "📤 Upload document clicked: " + document.getName());
            if (listener != null) {
                listener.onUploadDocument(document);
            }
        });
        
        holder.ivDeleteDocument.setOnClickListener(v -> {
            Log.d(TAG, "🗑️ Delete document clicked: " + document.getName());
            if (listener != null) {
                listener.onDeleteDocument(document);
            }
        });
    }
    
    private void setupStatusBadge(DocumentViewHolder holder, Document document) {
        String status = document.getStatus().toUpperCase();
        holder.tvStatusBadge.setText(status);
        
        // Set background color based on status
        int backgroundRes;
        switch (status.toLowerCase()) {
            case "submitted":
            case "uploaded":
                backgroundRes = R.drawable.bg_status_submitted;
                break;
            case "approved":
                backgroundRes = R.drawable.bg_status_approved;
                break;
            case "rejected":
                backgroundRes = R.drawable.bg_status_rejected;
                break;
            case "required":
            case "pending":
            default:
                backgroundRes = R.drawable.bg_status_required;
                break;
        }
        
        holder.tvStatusBadge.setBackgroundResource(backgroundRes);
    }
    
    private void setupActionButtons(DocumentViewHolder holder, Document document) {
        // Show/hide buttons based on document status
        if (document.isUploaded()) {
            // Document is uploaded - show view and delete buttons
            holder.ivViewDocument.setVisibility(View.VISIBLE);
            holder.ivUploadDocument.setVisibility(View.GONE);
            holder.ivDeleteDocument.setVisibility(View.VISIBLE);
        } else {
            // Document not uploaded - show upload button only
            holder.ivViewDocument.setVisibility(View.GONE);
            holder.ivUploadDocument.setVisibility(View.VISIBLE);
            holder.ivDeleteDocument.setVisibility(View.GONE);
        }
    }
    
    @Override
    public int getItemCount() {
        int count = documents.size();
        Log.d(TAG, "🔍 getItemCount() called - returning: " + count + " documents");
        return count;
    }
    
    public void updateDocuments(List<Document> newDocuments) {
        Log.d(TAG, "📋 updateDocuments() called with " + newDocuments.size() + " new documents");
        this.documents.clear();
        this.documents.addAll(newDocuments);
        notifyDataSetChanged();
        Log.d(TAG, "📋 After update, adapter now has " + documents.size() + " documents");
        Log.d(TAG, "📋 notifyDataSetChanged() called - UI should refresh");
    }
    
    public static class DocumentViewHolder extends RecyclerView.ViewHolder {
        TextView tvDocumentIcon, tvDocumentName, tvDocumentDescription, tvStatusBadge, tvUploadDate;
        ImageView ivViewDocument, ivUploadDocument, ivDeleteDocument;
        
        public DocumentViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvDocumentIcon = itemView.findViewById(R.id.tv_document_icon);
            tvDocumentName = itemView.findViewById(R.id.tv_document_name);
            tvDocumentDescription = itemView.findViewById(R.id.tv_document_description);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
            tvUploadDate = itemView.findViewById(R.id.tv_upload_date);
            
            ivViewDocument = itemView.findViewById(R.id.iv_view_document);
            ivUploadDocument = itemView.findViewById(R.id.iv_upload_document);
            ivDeleteDocument = itemView.findViewById(R.id.iv_delete_document);
        }
    }
}
