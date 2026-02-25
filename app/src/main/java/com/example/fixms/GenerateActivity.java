package com.example.fixms;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GenerateActivity extends AppCompatActivity {

    // UI Components
    private ImageView ivReviewImage;
    private Button btnSendEmail, btnBackToEdit;
    private TextView tvReportCategory, tvReportPriority;
    private EditText etRecipientEmail;

    // Report data
    private String photoPath;
    private String category, title, description, location, priority;
    private double latitude, longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate);

        // Get data from ReportActivity
        getIntentData();

        // Initialize views
        initializeViews();

        // Load captured image
        loadCapturedImage();

        // Auto-detect priority based on category
        autoDetectPriority();

        // Setup click listeners
        setupClickListeners();
    }

    private void getIntentData() {
        Intent intent = getIntent();
        photoPath = intent.getStringExtra("photoPath");
        category = intent.getStringExtra("category");
        title = intent.getStringExtra("title");
        description = intent.getStringExtra("description");
        location = intent.getStringExtra("location");
        priority = intent.getStringExtra("priority");
        latitude = intent.getDoubleExtra("latitude", 0.0);
        longitude = intent.getDoubleExtra("longitude", 0.0);
    }

    private void initializeViews() {
        ivReviewImage = findViewById(R.id.ivReviewImage);
        btnSendEmail = findViewById(R.id.btnSendEmail);
        btnBackToEdit = findViewById(R.id.btnBackToEdit);
        tvReportCategory = findViewById(R.id.tvReportCategory);
        tvReportPriority = findViewById(R.id.tvReportPriority);
        etRecipientEmail = findViewById(R.id.etRecipientEmail);

        // Set report details
        tvReportCategory.setText("Category: " + category);
        tvReportPriority.setText("Priority: " + priority);

        // Set default municipal email based on category
        setMunicipalEmail();
    }

    private void setMunicipalEmail() {
        // Set different municipal emails based on category
        String municipalEmail = "municipal@city.gov.in";

        switch(category) {
            case "Pothole":
            case "Road Damage":
                municipalEmail = "roads@city.gov.in";
                break;
            case "Broken Street Light":
                municipalEmail = "electricity@city.gov.in";
                break;
            case "Garbage Dump":
                municipalEmail = "sanitation@city.gov.in";
                break;
            case "Water Leakage":
                municipalEmail = "water@city.gov.in";
                break;
            case "Illegal Parking":
                municipalEmail = "traffic@city.gov.in";
                break;
            case "Drainage Issue":
                municipalEmail = "drainage@city.gov.in";
                break;
            case "Tree Fall":
                municipalEmail = "parks@city.gov.in";
                break;
        }

        etRecipientEmail.setText(municipalEmail);
    }

    private void autoDetectPriority() {
        // Auto-set priority based on category if not already set
        if (priority.equals("Medium")) {
            switch(category) {
                case "Pothole":
                case "Broken Street Light":
                case "Garbage Dump":
                    priority = "High";
                    break;
                case "Water Leakage":
                case "Tree Fall":
                    priority = "High";
                    break;
                case "Illegal Parking":
                case "Drainage Issue":
                    priority = "Medium";
                    break;
                case "Road Damage":
                    priority = "Medium";
                    break;
            }
        }

        // Update priority display
        tvReportPriority.setText("Priority: " + priority + " (Auto-detected)");
    }

    private void loadCapturedImage() {
        if (photoPath != null) {
            File imgFile = new File(photoPath);
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                ivReviewImage.setImageBitmap(bitmap);
            }
        }
    }

    private String generateEmailSubject() {
        // Generate subject based on category and priority
        String urgency = "";

        switch(priority) {
            case "High":
                urgency = "URGENT";
                break;
            case "Medium":
                urgency = "ATTENTION NEEDED";
                break;
            case "Low":
                urgency = "REPORT";
                break;
        }

        return "[" + urgency + "] FixMS " + category + " Report: " + title;
    }

    private String generateEmailBody() {
        String currentDate = new SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.getDefault()).format(new Date());
        String reportId = "FMS-" + System.currentTimeMillis() % 10000;

        StringBuilder emailBody = new StringBuilder();

        // Add report header
        emailBody.append("FIXMYSTREET - CITIZEN REPORT\n");
        emailBody.append("================================\n\n");

        // Report ID and Date
        emailBody.append("📋 REPORT DETAILS:\n");
        emailBody.append("• Report ID: ").append(reportId).append("\n");
        emailBody.append("• Date & Time: ").append(currentDate).append("\n");
        emailBody.append("• Category: ").append(category).append("\n");
        emailBody.append("• Priority: ").append(priority).append("\n\n");

        // Location information
        emailBody.append("📍 LOCATION:\n");
        emailBody.append(location).append("\n");

        if (latitude != 0.0 && longitude != 0.0) {
            emailBody.append("• Coordinates: ").append(String.format("%.6f", latitude))
                    .append(", ").append(String.format("%.6f", longitude)).append("\n");
            emailBody.append("• Google Maps: https://maps.google.com/?q=")
                    .append(latitude).append(",").append(longitude).append("\n");
        }
        emailBody.append("\n");

        // Issue description
        emailBody.append("📝 ISSUE DESCRIPTION:\n");
        emailBody.append(description).append("\n\n");

        // Auto-generated severity assessment
        emailBody.append("⚠️ SEVERITY ASSESSMENT:\n");
        emailBody.append(generateSeverityAssessment()).append("\n\n");

        // Suggested actions
        emailBody.append("✅ SUGGESTED ACTIONS:\n");
        emailBody.append(generateSuggestedActions()).append("\n\n");

        // Footer
        emailBody.append("---\n");
        emailBody.append("Reported via FixMS App (FixMyStreet)\n");
        emailBody.append("Automated Citizen Reporting System\n");
        emailBody.append("For updates, please reply to this email\n");

        return emailBody.toString();
    }

    private String generateSeverityAssessment() {
        switch(category) {
            case "Pothole":
                return "• High risk of vehicle damage\n• Potential traffic hazard\n• Can cause accidents, especially at night";

            case "Broken Street Light":
                return "• Safety concern for pedestrians\n• Increased crime risk in dark areas\n• Traffic visibility issues";

            case "Garbage Dump":
                return "• Health hazard (diseases, insects)\n• Bad odor affecting residents\n• Environmental pollution";

            case "Water Leakage":
                return "• Water wastage\n• Road damage potential\n• Possible contamination risk";

            case "Illegal Parking":
                return "• Traffic congestion\n• Pedestrian safety issue\n• Emergency vehicle access blocked";

            case "Road Damage":
                return "• Vehicle damage risk\n• Traffic disruption\n• Accident hazard";

            case "Drainage Issue":
                return "• Flooding risk during rain\n• Waterlogging\n• Mosquito breeding";

            case "Tree Fall":
                return "• Immediate danger to public\n• Road blockage\n• Power line damage risk";

            default:
                return "• Issue requires municipal attention\n• Citizen-reported concern\n• Needs resolution";
        }
    }

    private String generateSuggestedActions() {
        String actions = "";

        switch(priority) {
            case "High":
                actions = "• Immediate inspection required (within 24 hours)\n" +
                        "• Temporary safety measures if needed\n" +
                        "• Priority resolution team dispatch";
                break;

            case "Medium":
                actions = "• Inspection within 48 hours\n" +
                        "• Schedule repair work\n" +
                        "• Inform local residents if needed";
                break;

            case "Low":
                actions = "• Routine inspection\n" +
                        "• Add to maintenance schedule\n" +
                        "• Monitor situation";
                break;
        }

        return actions;
    }

    private void setupClickListeners() {
        // Send Email Button - Opens Gmail/Email app
        btnSendEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendEmailViaIntent();
            }
        });

        // Back to Edit Button
        btnBackToEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void sendEmailViaIntent() {
        String recipient = etRecipientEmail.getText().toString().trim();
        String subject = generateEmailSubject();
        String body = generateEmailBody();

        if (recipient.isEmpty()) {
            etRecipientEmail.setError("Email address required");
            etRecipientEmail.requestFocus();
            return;
        }

        // Create email intent
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:")); // Only email apps should handle this

        // Add email details
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipient});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);

        // Attach photo if exists
        if (photoPath != null) {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                Uri photoUri = Uri.fromFile(photoFile);
                emailIntent.putExtra(Intent.EXTRA_STREAM, photoUri);
            }
        }

        try {
            startActivity(Intent.createChooser(emailIntent, "Send report via:"));
            //Toast.makeText(this, "Opening email app...", Toast.LENGTH_SHORT).show();

            // Show success message
            //Toast.makeText(this,
                  //  "Report ready to send!\nCategory: " + category + "\nPriority: " + priority,
                   // Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            //Toast.makeText(this, "No email app found. Please install Gmail or email client.",
                   // Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}