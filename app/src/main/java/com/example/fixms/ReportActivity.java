package com.example.fixms;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportActivity extends AppCompatActivity {

    // UI Components
    private ImageView ivCapturedImage;
    private TextView tvCameraPlaceholder, tvAutoDetected;
    private Button btnOpenCamera, btnCapture, btnRetake, btnGenerateReport, btnGetLocation;
    private Spinner spinnerCategory;
    private EditText etTitle, etDescription, etLocation;
    private RadioGroup rgPriority;

    // Camera and File
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final int REQUEST_CAMERA_CAPTURE = 101;
    private static final int REQUEST_LOCATION_PERMISSION = 102;
    private String currentPhotoPath;
    private Bitmap capturedBitmap;

    // Location
    private LocationManager locationManager;
    private LocationListener locationListener;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;

    // Report Data
    private String selectedCategory = "";
    private String selectedPriority = "Medium";

    // Categories array
    private String[] categories = {
            "Select Category",
            "Pothole",
            "Broken Street Light",
            "Garbage Dump",
            "Water Leakage",
            "Illegal Parking",
            "Road Damage",
            "Drainage Issue",
            "Tree Fall",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        // Initialize views
        initializeViews();

        // Setup category spinner
        setupCategorySpinner();

        // Setup click listeners
        setupClickListeners();

        // Setup location
        setupLocation();

        // Setup text watcher for auto-detection
        setupTextWatchers();
    }

    private void initializeViews() {
        ivCapturedImage = findViewById(R.id.ivCapturedImage);
        tvCameraPlaceholder = findViewById(R.id.tvCameraPlaceholder);
        tvAutoDetected = findViewById(R.id.tvAutoDetected); // Add this TextView in XML
        btnOpenCamera = findViewById(R.id.btnOpenCamera);
        btnCapture = findViewById(R.id.btnCapture);
        btnRetake = findViewById(R.id.btnRetake);
        btnGenerateReport = findViewById(R.id.btnGenerateReport);
        btnGetLocation = findViewById(R.id.btnGetLocation);

        spinnerCategory = findViewById(R.id.spinnerCategory);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        rgPriority = findViewById(R.id.rgPriority);
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupTextWatchers() {
        // Listen to title changes for auto-detection
        etTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                autoDetectCategoryFromText(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Listen to description changes for auto-detection
        etDescription.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                autoDetectCategoryFromText(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void autoDetectCategoryFromText(String text) {
        String lowerText = text.toLowerCase();
        String detectedCategory = "";

        // Keywords for each category
        if (containsAny(lowerText,
                new String[]{"pothole", "hole in road", "road hole", "crack", "road damage"})) {
            detectedCategory = "Pothole";

        } else if (containsAny(lowerText,
                new String[]{"light", "lamp", "street light", "bulb", "dark", "no light", "broken light"})) {
            detectedCategory = "Broken Street Light";

        } else if (containsAny(lowerText,
                new String[]{"garbage", "trash", "waste", "dump", "rubbish", "litter", "dirty", "smell"})) {
            detectedCategory = "Garbage Dump";

        } else if (containsAny(lowerText,
                new String[]{"water", "leak", "leakage", "pipe", "flood", "overflow", "drain"})) {
            detectedCategory = "Water Leakage";

        } else if (containsAny(lowerText,
                new String[]{"parking", "car parked", "vehicle", "block", "obstruct", "illegal"})) {
            detectedCategory = "Illegal Parking";

        } else if (containsAny(lowerText,
                new String[]{"road", "damage", "broken road", "cracked", "surface", "asphalt"})) {
            detectedCategory = "Road Damage";

        } else if (containsAny(lowerText,
                new String[]{"drain", "drainage", "clog", "blocked", "waterlog", "stagnant"})) {
            detectedCategory = "Drainage Issue";

        } else if (containsAny(lowerText,
                new String[]{"tree", "branch", "fallen", "broken tree", "uprooted"})) {
            detectedCategory = "Tree Fall";
        }

        // Update spinner if category detected
        if (!detectedCategory.isEmpty()) {
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(detectedCategory)) {
                    spinnerCategory.setSelection(i);

                    // Show auto-detected message
                    tvAutoDetected.setText("✓ Auto-detected: " + detectedCategory);
                    tvAutoDetected.setVisibility(View.VISIBLE);

                    // Auto-set priority based on category
                    autoSetPriority(detectedCategory);
                    return;
                }
            }
        }

        // Hide message if no detection
        tvAutoDetected.setVisibility(View.GONE);
    }

    private boolean containsAny(String text, String[] keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private void autoSetPriority(String category) {
        switch(category) {
            case "Pothole":
            case "Broken Street Light":
            case "Garbage Dump":
            case "Water Leakage":
            case "Tree Fall":
                selectedPriority = "High";
                setRadioButton(R.id.rbHigh);
                break;

            case "Illegal Parking":
            case "Road Damage":
            case "Drainage Issue":
                selectedPriority = "Medium";
                setRadioButton(R.id.rbMedium);
                break;

            default:
                selectedPriority = "Medium";
                setRadioButton(R.id.rbMedium);
        }
    }

    private void setRadioButton(int radioButtonId) {
        RadioButton radioButton = findViewById(radioButtonId);
        if (radioButton != null) {
            radioButton.setChecked(true);
        }
    }

    private void setupClickListeners() {
        // Open Camera Button
        btnOpenCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkCameraPermission();
            }
        });

        // Capture Button
        btnCapture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkCameraPermission()) {
                    dispatchTakePictureIntent();
                    getCurrentLocation();

                }
            }
        });

        // Retake Button
        btnRetake.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetCameraView();
            }
        });

        // Get Location Button
        btnGetLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        // Generate Report Button
        btnGenerateReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateForm()) {
                    goToGenerateActivity();
                }
            }
        });

        // Priority Radio Group
        rgPriority.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbLow) {
                    selectedPriority = "Low";
                } else if (checkedId == R.id.rbMedium) {
                    selectedPriority = "Medium";
                } else if (checkedId == R.id.rbHigh) {
                    selectedPriority = "High";
                }
            }
        });

        // Smart Detect Button (Optional - you can add this)
        Button btnSmartDetect = findViewById(R.id.btnSmartDetect);
        if (btnSmartDetect != null) {
            btnSmartDetect.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    analyzePhotoForCategory();
                }
            });
        }
    }

    // This is a simple photo analysis (in real app, you'd use ML)
    private void analyzePhotoForCategory() {
        if (capturedBitmap == null) {
           // Toast.makeText(this, "Please capture a photo first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get text from title and description
        String titleText = etTitle.getText().toString().toLowerCase();
        String descText = etDescription.getText().toString().toLowerCase();
        String combinedText = titleText + " " + descText;

        // Try to detect from text first
        autoDetectCategoryFromText(combinedText);

        // If still no detection, show suggestion based on photo presence
        if (tvAutoDetected.getVisibility() != View.VISIBLE) {
            // In a real app, you would use ML to analyze the image
            // For now, we'll just show a message

            // Suggest user to describe what they see
            etDescription.setHint("Describe what you see in the photo:\n• Is it garbage/piles of waste?\n• Is it a broken street light?\n• Is it a pothole or road damage?\n• Is there water leakage?");
            etDescription.requestFocus();
        }
    }

    private void setupLocation() {
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                currentLatitude = location.getLatitude();
                currentLongitude = location.getLongitude();
                getAddressFromLocation(currentLatitude, currentLongitude);
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}

            @Override
            public void onProviderEnabled(@NonNull String provider) {}

            @Override
            public void onProviderDisabled(@NonNull String provider) {}
        };
    }

    private boolean checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
            return false;
        }
        return true;
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = createImageFile();

            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        getPackageName() + ".provider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_CAMERA_CAPTURE);
            }
        }
    }

    private File createImageFile() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "FIXMS_" + timeStamp + "_";

        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        try {
            File image = File.createTempFile(
                    imageFileName,
                    ".jpg",
                    storageDir
            );

            currentPhotoPath = image.getAbsolutePath();
            return image;
        } catch (IOException e) {
            e.printStackTrace();
            //Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CAMERA_CAPTURE && resultCode == RESULT_OK) {
            // Display captured image
            displayCapturedImage();

            // After photo is captured, try to analyze
            analyzePhotoForCategory();
        }
    }

    private void displayCapturedImage() {
        // Hide placeholder, show image
        tvCameraPlaceholder.setVisibility(View.GONE);
        ivCapturedImage.setVisibility(View.VISIBLE);

        // Load and display image
        File imgFile = new File(currentPhotoPath);
        if (imgFile.exists()) {
            capturedBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
            ivCapturedImage.setImageBitmap(capturedBitmap);

            // Show retake button, hide open camera button
            btnOpenCamera.setVisibility(View.GONE);
            btnRetake.setVisibility(View.VISIBLE);

            // Enable generate report button
            btnGenerateReport.setEnabled(true);
        }
    }

    private void resetCameraView() {
        // Reset to camera placeholder
        tvCameraPlaceholder.setVisibility(View.VISIBLE);
        ivCapturedImage.setVisibility(View.GONE);

        // Show open camera button, hide retake button
        btnOpenCamera.setVisibility(View.VISIBLE);
        btnRetake.setVisibility(View.GONE);

        // Disable generate report button
        btnGenerateReport.setEnabled(false);

        // Delete previous photo
        if (currentPhotoPath != null) {
            File file = new File(currentPhotoPath);
            if (file.exists()) {
                file.delete();
            }
            currentPhotoPath = null;
            capturedBitmap = null;
        }

        // Hide auto-detected message
        tvAutoDetected.setVisibility(View.GONE);
    }

    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
            return;
        }

        try {
            // Request location updates
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    0,
                    0,
                    locationListener
            );

            // Get last known location
            Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (lastLocation != null) {
                currentLatitude = lastLocation.getLatitude();
                currentLongitude = lastLocation.getLongitude();
                getAddressFromLocation(currentLatitude, currentLongitude);
            }


        } catch (SecurityException e) {
        }
    }

    private void getAddressFromLocation(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

            if (addresses != null && addresses.size() > 0) {
                Address address = addresses.get(0);
                String locationText = address.getAddressLine(0);
                etLocation.setText(locationText);

            } else {
                etLocation.setText("Lat: " + latitude + ", Long: " + longitude);
            }

        } catch (IOException e) {
            e.printStackTrace();
            etLocation.setText("Lat: " + latitude + ", Long: " + longitude);
        }
    }

    private boolean validateForm() {
        // Check category
        selectedCategory = spinnerCategory.getSelectedItem().toString();
        if (selectedCategory.equals("Select Category")) {
            return false;
        }

        // Check title
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError("Please enter a title");
            etTitle.requestFocus();
            return false;
        }

        // Check description
        String description = etDescription.getText().toString().trim();
        if (description.isEmpty()) {
            etDescription.setError("Please enter a description");
            etDescription.requestFocus();
            return false;
        }

        // Check if image is captured
        if (capturedBitmap == null) {
            Toast.makeText(this, "Please capture a photo first", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void goToGenerateActivity() {
        Intent intent = new Intent(ReportActivity.this, GenerateActivity.class);

        // Pass data to GenerateActivity
        intent.putExtra("photoPath", currentPhotoPath);
        intent.putExtra("category", selectedCategory);
        intent.putExtra("title", etTitle.getText().toString().trim());
        intent.putExtra("description", etDescription.getText().toString().trim());
        intent.putExtra("location", etLocation.getText().toString().trim());
        intent.putExtra("priority", selectedPriority);
        intent.putExtra("latitude", currentLatitude);
        intent.putExtra("longitude", currentLongitude);

        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dispatchTakePictureIntent();
            } else {
                Toast.makeText(this, "Camera permission required to take photos", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop location updates to save battery
        if (locationManager != null && locationListener != null) {
            try {
                locationManager.removeUpdates(locationListener);
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}