package group12.adu.ac.findituae;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Report extends AppCompatActivity {

    private Button btnTypeLost, btnTypeFound, btnSubmitReport;
    private EditText etItemTitle, etLocation, etDate, etDescription;
    private AutoCompleteTextView autoCompleteCategory;
    private String selectedType = "FOUND"; // Default
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        dbHelper = new DatabaseHelper(this);

        // Link components
        btnTypeLost = findViewById(R.id.lostReportBtn);
        btnTypeFound = findViewById(R.id.foundReportBtn);
        btnSubmitReport = findViewById(R.id.btnSubmitReport);
        etItemTitle = findViewById(R.id.etItemTitle);
        etLocation = findViewById(R.id.locationET);
        etDate = findViewById(R.id.reportDate);
        etDescription = findViewById(R.id.detailsDescriptionET);
        autoCompleteCategory = findViewById(R.id.autoCompleteCategory);

        // Setup Category Dropdown
        String[] categories = {"Electronics", "Pets", "Documents", "Personal Items", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories);
        autoCompleteCategory.setAdapter(adapter);

        // Handle Type Selection
        btnTypeLost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedType = "LOST";
                Toast.makeText(Report.this, "Type set to LOST", Toast.LENGTH_SHORT).show();
            }
        });

        btnTypeFound.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedType = "FOUND";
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
                    boolean success = dbHelper.addReport(title, category, location, date, description, selectedType, "user@test.com");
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
}
