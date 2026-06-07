package group12.adu.ac.findituae;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class Report extends AppCompatActivity {

    private Button btnTypeLost, btnTypeFound, btnSubmitReport;
    private EditText etItemTitle, etLocation, etDate, etDescription;
    private TextInputLayout locationInputLayout;
    private AutoCompleteTextView autoCompleteCategory;
    private ImageView ivSelectedPhoto;
    private View photoPlaceholder;
    private String selectedType = "FOUND"; // Default
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String selectedImageUri = null;
    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;

    private static final int PICK_IMAGE_REQUEST = 200;
    private static final int CAPTURE_IMAGE_REQUEST = 300;
    private static final int CAMERA_PERMISSION_CODE = 101;
    private Uri cameraImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Link components
        btnTypeLost = findViewById(R.id.lostReportBtn);
        btnTypeFound = findViewById(R.id.foundReportBtn);
        btnSubmitReport = findViewById(R.id.btnSubmitReport);
        etItemTitle = findViewById(R.id.etItemTitle);
        etLocation = findViewById(R.id.locationET);
        etDate = findViewById(R.id.reportDate);
        etDescription = findViewById(R.id.detailsDescriptionET);
        autoCompleteCategory = findViewById(R.id.autoCompleteCategory);
        locationInputLayout = findViewById(R.id.locationInputLayout);
        View cardAddPhoto = findViewById(R.id.cardAddPhoto);
        ivSelectedPhoto = findViewById(R.id.ivSelectedPhoto);
        photoPlaceholder = findViewById(R.id.photoPlaceholder);

        // Photo upload click
        cardAddPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPhotoOptionsDialog();
            }
        });

        // Map picker icon click
        locationInputLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Report.this, MapPickerActivity.class);
                startActivityForResult(intent, 100);
            }
        });

        // Date picker logic
        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        // Setup Category Dropdown
        String[] categories = {"Electronics", "Pets", "Documents", "Personal Items", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories);
        autoCompleteCategory.setAdapter(adapter);

        // Set default UI state
        updateToggleUI("FOUND");

        // Handle Type Selection
        btnTypeLost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedType = "LOST";
                updateToggleUI(selectedType);
            }
        });

        btnTypeFound.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedType = "FOUND";
                updateToggleUI(selectedType);
            }
        });


        // Handle Submit
        btnSubmitReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etItemTitle.getText().toString().trim();
                String category = autoCompleteCategory.getText().toString().trim();
                String location = etLocation.getText().toString().trim();
                String date = etDate.getText().toString().trim();
                String description = etDescription.getText().toString().trim();

                if (title.isEmpty() || category.isEmpty() || location.isEmpty() || date.isEmpty()) {
                    Toast.makeText(Report.this, "Please fill required fields", Toast.LENGTH_SHORT).show();
                } else {
                    String userEmail = sessionManager.getUserEmail();
                    String userName = sessionManager.getUserName();
                    boolean success = dbHelper.addReport(title, category, location, date, description, selectedType, userEmail, userName, selectedImageUri, selectedLatitude, selectedLongitude);
                    if (success) {
                        Toast.makeText(Report.this, "Report Submitted Successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(Report.this, "Failed to submit report", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void showPhotoOptionsDialog() {
        String[] options = {"Take Photo", "Choose from Gallery"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Photo");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                checkCameraPermissionAndOpen();
            } else {
                openGallery();
            }
        });
        builder.show();
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            openCamera();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openCamera() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "New Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From Camera");
        cameraImageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
        startActivityForResult(intent, CAPTURE_IMAGE_REQUEST);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1;
                    etDate.setText(selectedDate);
                }, year, month, day);

        // Restrict to not in the future
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            selectedLatitude = data.getDoubleExtra("latitude", 0.0);
            selectedLongitude = data.getDoubleExtra("longitude", 0.0);

            // Try to get address name
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocation(selectedLatitude, selectedLongitude, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    String address = addresses.get(0).getAddressLine(0);
                    etLocation.setText(address);
                } else {
                    etLocation.setText(selectedLatitude + ", " + selectedLongitude);
                }
            } catch (IOException e) {
                etLocation.setText(selectedLatitude + ", " + selectedLongitude);
            }
        } else if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                String localPath = saveImageLocally(imageUri);
                if (localPath != null) {
                    selectedImageUri = localPath;
                    ivSelectedPhoto.setImageURI(Uri.fromFile(new File(localPath)));
                    ivSelectedPhoto.setVisibility(View.VISIBLE);
                    photoPlaceholder.setVisibility(View.GONE);
                }
            }
        } else if (requestCode == CAPTURE_IMAGE_REQUEST && resultCode == RESULT_OK) {
            if (cameraImageUri != null) {
                String localPath = saveImageLocally(cameraImageUri);
                if (localPath != null) {
                    selectedImageUri = localPath;
                    ivSelectedPhoto.setImageURI(Uri.fromFile(new File(localPath)));
                    ivSelectedPhoto.setVisibility(View.VISIBLE);
                    photoPlaceholder.setVisibility(View.GONE);
                }
            }
        }
    }

    private String saveImageLocally(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) return null;

            File file = new File(getFilesDir(), UUID.randomUUID().toString() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            outputStream.close();
            inputStream.close();

            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void updateToggleUI(String type) {
        if ("LOST".equals(type)) {
            btnTypeLost.setAlpha(1.0f);
            btnTypeFound.setAlpha(0.4f);
        } else {
            btnTypeFound.setAlpha(1.0f);
            btnTypeLost.setAlpha(0.4f);
        }
    }
}
