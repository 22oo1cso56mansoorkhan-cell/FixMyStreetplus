package com.example.fixms;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

public class AboutUsActivity extends AppCompatActivity {

    private Button btnBack, btnEmail, btnGitHub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_us);

        // Initialize views
        initializeViews();

        // Setup click listeners
        setupClickListeners();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        btnEmail = findViewById(R.id.btnEmail);
        btnGitHub = findViewById(R.id.btnGitHub);

        // If btnBack is not in layout, we'll handle back with system back button
        if (btnBack == null) {
            // Optional: Add back button programmatically if needed
        }
    }

    private void setupClickListeners() {
        // Back button (if exists in layout)
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });
        }

        // Email button
        btnEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendEmail();
            }
        });

        // GitHub button
        btnGitHub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGitHub();
            }
        });
    }

    private void sendEmail() {
        String email = "lognloop.cbit@gmail.com";
        String subject = "FixMS App Feedback";
        String body = "Hello Team logNloop,\n\nI wanted to share some feedback about the FixMS app:\n\n";

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:" + email));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);

        try {
            startActivity(Intent.createChooser(emailIntent, "Send email using..."));
        } catch (Exception e) {
            //Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGitHub() {
        String githubUrl = "https://github.com/logNloop";

        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl));

        try {
            startActivity(browserIntent);
        } catch (Exception e) {
            //Toast.makeText(this, "Cannot open browser", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}