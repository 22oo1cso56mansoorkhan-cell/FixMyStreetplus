package com.example.fixms;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.regex.Pattern;

public class FeedbackActivity extends AppCompatActivity {

    // UI Components
    private ImageView star1, star2, star3, star4, star5;
    private EditText etEmail, etFeedback;
    private TextView tvRatingText;
    private AppCompatButton btnSubmitFeedback;
    private LinearLayout infoSection;

    // Variables
    private int selectedRating = 0;
    private boolean isInfoVisible = false;

    // Email pattern for validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$",
            Pattern.CASE_INSENSITIVE
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        // Initialize views
        initializeViews();

        // Setup star rating system
        setupStarRating();

        // Setup submit button
        setupSubmitButton();

        // Setup info toggle
        setupInfoToggle();
    }

    private void initializeViews() {
        // Star rating views
        star1 = findViewById(R.id.star1);
        star2 = findViewById(R.id.star2);
        star3 = findViewById(R.id.star3);
        star4 = findViewById(R.id.star4);
        star5 = findViewById(R.id.star5);

        // Input fields
        etEmail = findViewById(R.id.etEmail);
        etFeedback = findViewById(R.id.etFeedback);

        // Text views
        tvRatingText = findViewById(R.id.tvRatingText);

        // Buttons
        btnSubmitFeedback = findViewById(R.id.btnSubmitFeedback);

        // Info section
        infoSection = findViewById(R.id.infoSection);
    }

    private void setupStarRating() {
        // Create click listener for all stars
        View.OnClickListener starClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int starNumber = Integer.parseInt(v.getTag().toString());
                updateStars(starNumber);
            }
        };

        // Attach click listener to all stars
        star1.setOnClickListener(starClickListener);
        star2.setOnClickListener(starClickListener);
        star3.setOnClickListener(starClickListener);
        star4.setOnClickListener(starClickListener);
        star5.setOnClickListener(starClickListener);
    }

    private void updateStars(int upTo) {
        selectedRating = upTo;

        // Reset all stars to empty
        star1.setImageResource(R.drawable.ic_star_empty);
        star2.setImageResource(R.drawable.ic_star_empty);
        star3.setImageResource(R.drawable.ic_star_empty);
        star4.setImageResource(R.drawable.ic_star_empty);
        star5.setImageResource(R.drawable.ic_star_empty);

        // Fill stars up to selected rating
        switch (upTo) {
            case 5:
                star5.setImageResource(R.drawable.ic_star_filled);
            case 4:
                star4.setImageResource(R.drawable.ic_star_filled);
            case 3:
                star3.setImageResource(R.drawable.ic_star_filled);
            case 2:
                star2.setImageResource(R.drawable.ic_star_filled);
            case 1:
                star1.setImageResource(R.drawable.ic_star_filled);
        }

        // Update rating text
        updateRatingText();
    }

    private void updateRatingText() {
        String[] ratingTexts = {
                "Tap stars to rate",
                "Poor",
                "Fair",
                "Good",
                "Very Good",
                "Excellent"
        };

        if (selectedRating >= 0 && selectedRating < ratingTexts.length) {
            tvRatingText.setText(ratingTexts[selectedRating]);

            // Change text color based on rating
            int color;
            switch (selectedRating) {
                case 1: color = getResources().getColor(android.R.color.holo_red_dark); break;
                case 2: color = getResources().getColor(android.R.color.holo_orange_dark); break;
                case 3: color = getResources().getColor(android.R.color.holo_green_light); break;
                case 4: color = getResources().getColor(android.R.color.holo_green_dark); break;
                case 5: color = getResources().getColor(android.R.color.holo_purple); break;
                default: color = getResources().getColor(android.R.color.darker_gray);
            }
            tvRatingText.setTextColor(color);
        }
    }

    private void setupSubmitButton() {
        btnSubmitFeedback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitFeedback();
            }
        });
    }

    private void submitFeedback() {
        // Get input values
        String email = etEmail.getText().toString().trim();
        String feedback = etFeedback.getText().toString().trim();

        // Validate inputs
        if (!isValidEmail(email)) {
            showToast("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (selectedRating == 0) {
            showToast("Please rate your experience");
            return;
        }

        if (feedback.isEmpty()) {
            showToast("Please enter your feedback");
            etFeedback.requestFocus();
            return;
        }

        if (feedback.length() < 10) {
            showToast("Please provide more detailed feedback (at least 10 characters)");
            etFeedback.requestFocus();
            return;
        }

        // Here you would typically send feedback to your server
        // For now, we'll just show a success message
        String message = String.format(
                "Thank you for your feedback!\n" +
                        "Rating: %d/5 stars\n" +
                        "We'll review your comments and get back to you if needed.",
                selectedRating
        );

        showToast(message);

        // Reset form
        resetForm();
    }

    private boolean isValidEmail(String email) {
        if (email.isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private void resetForm() {
        // Reset stars
        updateStars(0);

        // Clear inputs
        etEmail.setText("");
        etFeedback.setText("");

        // Reset focus
        etEmail.requestFocus();

        // Hide info section if visible
        if (isInfoVisible) {
            toggleInfoSection();
        }
    }

    private void setupInfoToggle() {
        // Add a click listener to the rating text to toggle info
        tvRatingText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleInfoSection();
            }
        });

        // Also make email label clickable for info
        findViewById(R.id.etEmail).setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus && !isInfoVisible) {
                    toggleInfoSection();
                }
            }
        });
    }

    private void toggleInfoSection() {
        isInfoVisible = !isInfoVisible;
        infoSection.setVisibility(isInfoVisible ? View.VISIBLE : View.GONE);

        // Scroll to info section when showing
        if (isInfoVisible) {
            infoSection.post(new Runnable() {
                @Override
                public void run() {
                    infoSection.requestFocus();
                }
            });
        }
    }

    private void showToast(String message) {
        //Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}