package com.example.fixms;

import java.util.Date;

public class Report {
    private String id;
    private String title;
    private String description;
    private String location;
    private String category;
    private String status; // "Pending", "In Progress", "Resolved", "Rejected"
    private Date date;
    private Date lastUpdated;
    private String reportId; // User-friendly ID like #000001

    // Constructor
    public Report(String id, String title, String description, String location,
                  String category, String status, Date date) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.category = category;
        this.status = status;
        this.date = date;
        this.lastUpdated = date;
        this.reportId = "#" + String.format("%06d", Integer.parseInt(id));
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
        this.lastUpdated = new Date();
    }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public Date getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Date lastUpdated) { this.lastUpdated = lastUpdated; }

    public String getReportId() { return reportId; }

    // Helper methods
    public int getStatusColor() {
        switch (status) {
            case "Pending": return R.drawable.bg_status_pending;
            case "In Progress": return R.drawable.bg_status_inprogress;
            case "Resolved": return R.drawable.bg_status_resolved;
            case "Rejected": return R.drawable.bg_status_rejected;
            default: return R.drawable.bg_status_pending;
        }
    }

    public String getFormattedDate() {
        // Simple date formatting
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy hh:mm a");
        return sdf.format(date);
    }

    public String getTimeAgo() {
        long now = System.currentTimeMillis();
        long diff = now - date.getTime();

        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else if (hours > 0) {
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (minutes > 0) {
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        } else {
            return "Just now";
        }
    }
}