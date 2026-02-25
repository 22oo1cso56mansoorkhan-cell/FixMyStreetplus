package com.example.fixms;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MyReportsActivity extends AppCompatActivity {

    // UI Components
    private LinearLayout reportsContainer;
    private LinearLayout emptyStateView;
    private ScrollView scrollView; // Changed from SwipeRefreshLayout
    private ImageButton btnBack, btnFilter;
    private Button btnReportNew;
    private TextView tvTotalCount, tvPendingCount, tvResolvedCount;

    // Data
    private List<Report> reportList = new ArrayList<>();
    private List<Report> filteredList = new ArrayList<>();
    private String currentFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reports);

        // Initialize views
        initializeViews();

        // Setup click listeners
        setupClickListeners();

        // Load sample data
        loadSampleData();

        // Display reports
        displayReports();
    }

    private void initializeViews() {
        // Header buttons
        btnBack = findViewById(R.id.btnBack);
        btnFilter = findViewById(R.id.btnFilter);

        // Stats counters
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvResolvedCount = findViewById(R.id.tvResolvedCount);

        // Main containers
        reportsContainer = findViewById(R.id.reportsContainer);
        emptyStateView = findViewById(R.id.emptyStateView);
        scrollView = findViewById(R.id.scrollView); // Changed

        // Empty state button
        btnReportNew = findViewById(R.id.btnReportNew);
    }

    private void setupClickListeners() {
        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MyReportsActivity.this, MainActivity.class);
                startActivity(intent);
                // Add slide animation (optional)
                overridePendingTransition(R.anim.slide_out_right, R.anim.slide_in_left);
            }
        });

        // Filter button
        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFilterOptions();
            }
        });

        // Report new issue from empty state
        btnReportNew.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        // Add refresh button to header if needed
        ImageButton btnRefresh = new ImageButton(this);
        // You can add a refresh button to manually refresh
    }

    private void loadSampleData() {
        // Clear existing data
        reportList.clear();

        // Sample reports data
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        try {
            // Report 1 - Pending
            reportList.add(new Report(
                    "1",
                    "Pothole on Main Street",
                    "Large pothole near the intersection causing traffic issues and vehicle damage. Needs immediate attention.",
                    "Main Street, Near Central Park",
                    "Road Damage",
                    "Pending",
                    sdf.parse("2024-01-15 10:30:00")
            ));

            // Report 2 - In Progress
            Report report2 = new Report(
                    "2",
                    "Broken Street Light",
                    "Street light not working for past 3 days. Making the area unsafe at night.",
                    "Oak Avenue, Block 5",
                    "Street Lights",
                    "In Progress",
                    sdf.parse("2024-01-14 14:45:00")
            );
            report2.setLastUpdated(sdf.parse("2024-01-15 09:15:00"));
            reportList.add(report2);

            // Report 3 - Resolved
            Report report3 = new Report(
                    "3",
                    "Garbage Not Collected",
                    "Garbage has been piling up for a week. Bad smell and health hazard.",
                    "Pine Road, Sector 12",
                    "Sanitation",
                    "Resolved",
                    sdf.parse("2024-01-10 09:00:00")
            );
            report3.setLastUpdated(sdf.parse("2024-01-12 16:30:00"));
            reportList.add(report3);

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Apply current filter
        applyFilter(currentFilter);
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        filteredList.clear();

        if (filter.equals("All")) {
            filteredList.addAll(reportList);
        } else {
            for (Report report : reportList) {
                if (report.getStatus().equals(filter)) {
                    filteredList.add(report);
                }
            }
        }

        // Update UI
        updateStats();
        displayReports();
    }

    private void showFilterOptions() {
        String[] filters = {"All", "Pending", "In Progress", "Resolved", "Rejected"};

        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Filter Reports");
        builder.setItems(filters, (dialog, which) -> {
            applyFilter(filters[which]);
           // Toast.makeText(this, "Filter: " + filters[which], Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    private void updateStats() {
        int total = reportList.size();
        int pending = 0;
        int resolved = 0;

        for (Report report : reportList) {
            if (report.getStatus().equals("Pending")) {
                pending++;
            } else if (report.getStatus().equals("Resolved")) {
                resolved++;
            }
        }

        tvTotalCount.setText(String.valueOf(total));
        tvPendingCount.setText(String.valueOf(pending));
        tvResolvedCount.setText(String.valueOf(resolved));
    }

    private void displayReports() {
        // Clear existing views
        reportsContainer.removeAllViews();

        if (filteredList.isEmpty()) {
            // Show empty state
            emptyStateView.setVisibility(View.VISIBLE);
            scrollView.setVisibility(View.GONE);
            return;
        }

        // Hide empty state
        emptyStateView.setVisibility(View.GONE);
        scrollView.setVisibility(View.VISIBLE);

        // Add report items
        LayoutInflater inflater = LayoutInflater.from(this);

        for (final Report report : filteredList) {
            View reportItem = inflater.inflate(R.layout.layout_report_item, reportsContainer, false);

            // Bind data to views
            TextView tvStatus = reportItem.findViewById(R.id.tvStatus);
            TextView tvReportId = reportItem.findViewById(R.id.tvReportId);
            TextView tvTitle = reportItem.findViewById(R.id.tvTitle);
            TextView tvDate = reportItem.findViewById(R.id.tvDate);
            TextView tvDescription = reportItem.findViewById(R.id.tvDescription);
            TextView tvLocation = reportItem.findViewById(R.id.tvLocation);
            TextView tvCategory = reportItem.findViewById(R.id.tvCategory);
            TextView tvLastUpdate = reportItem.findViewById(R.id.tvLastUpdate);
            Button btnViewDetails = reportItem.findViewById(R.id.btnViewDetails);
            Button btnShare = reportItem.findViewById(R.id.btnShare);

            // Set data
            tvStatus.setText(report.getStatus());
            tvStatus.setBackgroundResource(report.getStatusColor());
            tvReportId.setText(report.getReportId());
            tvTitle.setText(report.getTitle());
            tvDate.setText(report.getTimeAgo());
            tvDescription.setText(report.getDescription());
            tvLocation.setText(report.getLocation());
            tvCategory.setText(report.getCategory());

            // Show last update if not pending
            if (!report.getStatus().equals("Pending") && report.getLastUpdated() != null) {
                tvLastUpdate.setText("Updated: " + report.getTimeAgo());
                tvLastUpdate.setVisibility(View.VISIBLE);
            }

            // View Details button
            btnViewDetails.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showReportDetails(report);
                }
            });

            // Share button
            btnShare.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    shareReport(report);
                }
            });

            // Add to container
            reportsContainer.addView(reportItem);
        }
    }

    private void showReportDetails(Report report) {
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(this);

        // Create a simple dialog without custom layout
        String message = "Report ID: " + report.getReportId() + "\n\n" +
                "Title: " + report.getTitle() + "\n\n" +
                "Status: " + report.getStatus() + "\n\n" +
                "Date: " + report.getFormattedDate() + "\n\n" +
                "Location: " + report.getLocation() + "\n\n" +
                "Category: " + report.getCategory() + "\n\n" +
                "Description: " + report.getDescription();

        builder.setTitle("Report Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .setNeutralButton("Share", (dialog, which) -> shareReport(report))
                .show();
    }

    private void shareReport(Report report) {
        String shareText = "FixMS Report - " + report.getTitle() + "\n" +
                "Status: " + report.getStatus() + "\n" +
                "Location: " + report.getLocation() + "\n" +
                "Description: " + report.getDescription() + "\n\n" +
                "Reported via FixMS App";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "FixMS Report: " + report.getTitle());

        startActivity(Intent.createChooser(shareIntent, "Share Report"));
    }



}