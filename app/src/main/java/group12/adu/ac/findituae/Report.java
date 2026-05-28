package group12.adu.ac.findituae;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

public class Report extends AppCompatActivity {

    private Button btnTypeLost, btnTypeFound, btnSubmitReport;
    private EditText etItemTitle, etLocation, etDate, etDescription;
    private TextInputLayout locationInputLayout;
    private AutoCompleteTextView autoCompleteCategory;
    private String selectedType = "FOUND"; // Default
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;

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

        // Map picker icon click
        locationInputLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Report.this, MapPickerActivity.class);
                startActivityForResult(intent, 100);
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
                Toast.makeText(Report.this, "Type set to LOST", Toast.LENGTH_SHORT).show();
            }
        });

        btnTypeFound.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedType = "FOUND";
                updateToggleUI(selectedType);
                Toast.makeText(Report.this, "Type set to FOUND", Toast.LENGTH_SHORT).show();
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

                if (title.isEmpty() || category.isEmpty() || location.isEmpty()) {
                    Toast.makeText(Report.this, "Please fill required fields", Toast.LENGTH_SHORT).show();
                } else {
                    String userEmail = sessionManager.getUserEmail();
                    boolean success = dbHelper.addReport(title, category, location, date, description, selectedType, userEmail, selectedLatitude, selectedLongitude);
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            selectedLatitude = data.getDoubleExtra("latitude", 0.0);
            selectedLongitude = data.getDoubleExtra("longitude", 0.0);
            etLocation.setText("Map Location Selected");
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
