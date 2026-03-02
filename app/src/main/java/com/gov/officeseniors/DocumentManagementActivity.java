package com.gov.officeseniors;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.gov.officeseniors.adapters.DocumentsAdapter;
import com.gov.officeseniors.api.ApiResponse;
import com.gov.officeseniors.api.BenefitsApiService;
import com.gov.officeseniors.models.BenefitApplication;
import com.gov.officeseniors.models.Document;
import com.gov.officeseniors.utils.ApiClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DocumentManagementActivity extends AppCompatActivity {
    
    private static final String TAG = "DocumentManagement";
    
    // UI Components
    private ImageView ivBack, ivUpload;
    private TextView tvApplicationInfo, tvCompletionPercentage, tvSubmittedCount, tvRequiredCount;
    private ProgressBar progressCompletion;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvDocuments;
    private MaterialButton btnUploadDocument;
    
    // Data
    private DocumentsAdapter documentsAdapter;
    private List<Document> allDocuments;
    private BenefitApplication currentApplication;
    private String applicationId;
    private String applicationType;
    private String seniorName;
    
    // API Service
    private BenefitsApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_management);
        
        Log.d(TAG, "📄 Document Management Activity Created");
        
        // Get application data from intent
        getApplicationData();
        
        initViews();
        initApiService();
        setupClickListeners();
        setupRecyclerView();
        loadDocumentsData();
    }
    
    private void getApplicationData() {
        applicationId = getIntent().getStringExtra("application_id");
        applicationType = getIntent().getStringExtra("application_type");
        seniorName = getIntent().getStringExtra("senior_name");
        
        Log.d(TAG, "📋 Application Data:");
        Log.d(TAG, "  - ID: " + applicationId);
        Log.d(TAG, "  - Type: " + applicationType);
        Log.d(TAG, "  - Senior: " + seniorName);
    }
    
    private void initViews() {
        Log.d(TAG, "🔧 Initializing views");
        
        ivBack = findViewById(R.id.iv_back);
        ivUpload = findViewById(R.id.iv_upload);
        tvApplicationInfo = findViewById(R.id.tv_application_info);
        tvCompletionPercentage = findViewById(R.id.tv_completion_percentage);
        tvSubmittedCount = findViewById(R.id.tv_submitted_count);
        tvRequiredCount = findViewById(R.id.tv_required_count);
        progressCompletion = findViewById(R.id.progress_completion);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        rvDocuments = findViewById(R.id.rv_documents);
        btnUploadDocument = findViewById(R.id.btn_upload_document);
        
        // Set application info
        if (applicationType != null && seniorName != null) {
            tvApplicationInfo.setText(applicationType + " - " + seniorName);
        }
    }
    
    private void setupClickListeners() {
        Log.d(TAG, "🔧 Setting up click listeners");
        
        // Back button
        ivBack.setOnClickListener(v -> {
            Log.d(TAG, "⬅️ Back button clicked");
            finish();
        });
        
        // Upload button (header)
        ivUpload.setOnClickListener(v -> {
            Log.d(TAG, "📤 Upload button (header) clicked");
            showDocumentUploadDialog();
        });
        
        // Upload button (bottom)
        btnUploadDocument.setOnClickListener(v -> {
            Log.d(TAG, "📤 Upload button (bottom) clicked");
            showDocumentUploadDialog();
        });
        
        // Swipe refresh
        swipeRefresh.setOnRefreshListener(() -> {
            Log.d(TAG, "🔄 Swipe refresh triggered");
            loadDocumentsData();
        });
    }
    
    private void setupRecyclerView() {
        Log.d(TAG, "🔧 Setting up RecyclerView");
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvDocuments.setLayoutManager(layoutManager);
        
        documentsAdapter = new DocumentsAdapter(this, new DocumentsAdapter.OnDocumentClickListener() {
            @Override
            public void onViewDocument(Document document) {
                Log.d(TAG, "👁️ View document: " + document.getName());
                viewDocument(document);
            }
            
            @Override
            public void onUploadDocument(Document document) {
                Log.d(TAG, "📤 Upload document: " + document.getName());
                uploadDocument(document);
            }
            
            @Override
            public void onDeleteDocument(Document document) {
                Log.d(TAG, "🗑️ Delete document: " + document.getName());
                deleteDocument(document);
            }
        });
        
        rvDocuments.setAdapter(documentsAdapter);
        Log.d(TAG, "🔧 RecyclerView setup complete");
    }
    
    private void initApiService() {
        Log.d(TAG, "🔧 Initializing API service");
        apiService = ApiClient.getClient().create(BenefitsApiService.class);
    }
    
    private void loadDocumentsData() {
        Log.d(TAG, "📊 Loading documents data from API");
        
        // Show loading
        swipeRefresh.setRefreshing(true);
        
        if (applicationId != null && !applicationId.isEmpty()) {
            // Make API call to get documents for this application
            Call<ApiResponse<List<Document>>> call = apiService.getApplicationDocuments(Integer.parseInt(applicationId));
            call.enqueue(new Callback<ApiResponse<List<Document>>>() {
                @Override
                public void onResponse(Call<ApiResponse<List<Document>>> call, Response<ApiResponse<List<Document>>> response) {
                    swipeRefresh.setRefreshing(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        ApiResponse<List<Document>> apiResponse = response.body();
                        if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                            allDocuments = apiResponse.getData();
                            
                            // Update adapter
                            documentsAdapter.updateDocuments(allDocuments);
                            
                            // Update statistics
                            updateStatistics();
                            
                            Log.d(TAG, "✅ Documents data loaded: " + allDocuments.size() + " documents");
                        } else {
                            Log.e(TAG, "❌ API response not successful: " + apiResponse.getMessage());
                            showError("Failed to load documents data");
                            loadFallbackData();
                        }
                    } else {
                        Log.e(TAG, "❌ API call failed: " + response.code() + " - " + response.message());
                        showError("Failed to load documents data");
                        loadFallbackData();
                    }
                }
                
                @Override
                public void onFailure(Call<ApiResponse<List<Document>>> call, Throwable t) {
                    swipeRefresh.setRefreshing(false);
                    Log.e(TAG, "❌ API call failed", t);
                    showError("Network error: " + t.getMessage());
                    loadFallbackData();
                }
            });
        } else {
            Log.w(TAG, "⚠️ No application ID provided, loading fallback data");
            loadFallbackData();
        }
    }
    
    private void loadFallbackData() {
        Log.d(TAG, "📊 Loading fallback mock data");
        allDocuments = createMockDocuments();
        documentsAdapter.updateDocuments(allDocuments);
        updateStatistics();
        swipeRefresh.setRefreshing(false);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    private List<Document> createMockDocuments() {
        List<Document> documents = new ArrayList<>();
        
        // Create documents based on application type
        if ("SNAP Benefits".equals(applicationType)) {
            documents.addAll(Arrays.asList(
                new Document("1", "Social Security Card", "Copy of valid Social Security card", "SUBMITTED"),
                new Document("2", "Photo ID", "Government-issued photo identification", "SUBMITTED"),
                new Document("3", "Proof of Income", "Pay stubs or income verification", "REQUIRED"),
                new Document("4", "Bank Statements", "Last 3 months bank statements", "SUBMITTED"),
                new Document("5", "Utility Bills", "Proof of address (utility bills)", "REQUIRED")
            ));
        } else if ("Medicare Enrollment".equals(applicationType)) {
            documents.addAll(Arrays.asList(
                new Document("1", "Social Security Card", "Copy of valid Social Security card", "SUBMITTED"),
                new Document("2", "Birth Certificate", "Certified copy of birth certificate", "SUBMITTED"),
                new Document("3", "Medical Records", "Recent medical history", "REQUIRED"),
                new Document("4", "Insurance Information", "Current insurance details", "REQUIRED")
            ));
        } else {
            // Default documents for other application types
            documents.addAll(Arrays.asList(
                new Document("1", "Photo ID", "Government-issued photo identification", "SUBMITTED"),
                new Document("2", "Proof of Income", "Income verification documents", "REQUIRED"),
                new Document("3", "Proof of Address", "Address verification", "SUBMITTED"),
                new Document("4", "Application Form", "Completed application form", "REQUIRED")
            ));
        }
        
        // Set additional properties
        for (Document doc : documents) {
            doc.setApplicationId(applicationId);
            doc.setSeniorId("senior_" + seniorName);
            doc.setRequired(true);
            
            if ("SUBMITTED".equals(doc.getStatus())) {
                doc.setUploadDate("Nov 20, 2024");
                doc.setUploadedBy("Benefits Specialist");
            }
            
            // Set document types
            if (doc.getName().contains("Social Security")) {
                doc.setType("ID_PROOF");
            } else if (doc.getName().contains("Income") || doc.getName().contains("Bank")) {
                doc.setType("INCOME_PROOF");
            } else if (doc.getName().contains("Address") || doc.getName().contains("Utility")) {
                doc.setType("ADDRESS_PROOF");
            } else if (doc.getName().contains("Medical")) {
                doc.setType("MEDICAL");
            } else {
                doc.setType("OTHER");
            }
        }
        
        return documents;
    }
    
    private void updateStatistics() {
        Log.d(TAG, "📈 Updating statistics");
        
        int totalDocuments = allDocuments.size();
        int submittedDocuments = 0;
        
        for (Document doc : allDocuments) {
            if (doc.isUploaded()) {
                submittedDocuments++;
            }
        }
        
        // Calculate completion percentage
        int completionPercentage = totalDocuments > 0 ? (submittedDocuments * 100) / totalDocuments : 0;
        
        // Update UI
        tvCompletionPercentage.setText(completionPercentage + "%");
        tvSubmittedCount.setText(String.valueOf(submittedDocuments));
        tvRequiredCount.setText(String.valueOf(totalDocuments));
        progressCompletion.setProgress(completionPercentage);
        
        Log.d(TAG, "📈 Statistics updated:");
        Log.d(TAG, "  - Total: " + totalDocuments);
        Log.d(TAG, "  - Submitted: " + submittedDocuments);
        Log.d(TAG, "  - Completion: " + completionPercentage + "%");
    }
    
    private void viewDocument(Document document) {
        Log.d(TAG, "👁️ Viewing document: " + document.getName());
        
        if (document.isUploaded()) {
            // In a real app, this would open the document viewer
            Toast.makeText(this, "Opening " + document.getName() + "...", Toast.LENGTH_SHORT).show();
            
            // Mock document viewing
            Intent intent = new Intent(Intent.ACTION_VIEW);
            // intent.setDataAndType(Uri.parse(document.getFilePath()), "application/pdf");
            // startActivity(intent);
        } else {
            Toast.makeText(this, "Document not uploaded yet", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void uploadDocument(Document document) {
        Log.d(TAG, "📤 Uploading document: " + document.getName());
        
        // In a real app, this would open file picker or camera
        Toast.makeText(this, "Upload " + document.getName() + " - Coming Soon!", Toast.LENGTH_SHORT).show();
        
        // Mock upload success
        // document.setStatus("SUBMITTED");
        // document.setUploadDate("Nov 24, 2024");
        // document.setUploadedBy("Benefits Specialist");
        // documentsAdapter.updateDocuments(allDocuments);
        // updateStatistics();
    }
    
    private void deleteDocument(Document document) {
        Log.d(TAG, "🗑️ Deleting document: " + document.getName());
        
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Document")
            .setMessage("Are you sure you want to delete " + document.getName() + "?")
            .setPositiveButton("Delete", (dialog, which) -> {
                // Mock delete
                document.setStatus("REQUIRED");
                document.setUploadDate(null);
                document.setUploadedBy(null);
                documentsAdapter.updateDocuments(allDocuments);
                updateStatistics();
                
                Toast.makeText(this, document.getName() + " deleted", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "✅ Document deleted: " + document.getName());
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void showDocumentUploadDialog() {
        Log.d(TAG, "📤 Showing document upload dialog");
        
        // Create list of documents that need to be uploaded
        List<String> requiredDocs = new ArrayList<>();
        for (Document doc : allDocuments) {
            if (!doc.isUploaded()) {
                requiredDocs.add(doc.getName());
            }
        }
        
        if (requiredDocs.isEmpty()) {
            Toast.makeText(this, "All documents have been uploaded!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Show selection dialog
        String[] docArray = requiredDocs.toArray(new String[0]);
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Select Document to Upload")
            .setItems(docArray, (dialog, which) -> {
                String selectedDoc = docArray[which];
                
                // Find the document and upload it
                for (Document doc : allDocuments) {
                    if (doc.getName().equals(selectedDoc)) {
                        uploadDocument(doc);
                        break;
                    }
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "🔄 Activity resumed - refreshing data");
        loadDocumentsData();
    }
}
