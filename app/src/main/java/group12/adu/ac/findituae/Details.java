package group12.adu.ac.findituae;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class Details extends AppCompatActivity implements OnMapReadyCallback {

    private TextView detailTitle, detailCategory, detailLocation, detailDate, detailDescription, detailStatusBadge, reporterName;
    private MaterialButton btnBack, btnCall, btnActionMenu;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int currentReportId = -1;
    private MaterialCardView cardMap;
    private double latitude = 0.0;
    private double longitude = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        dbHelper = new DatabaseHelper(this);

        // Initialize UI components
        detailTitle = findViewById(R.id.detailTitle);
        detailCategory = findViewById(R.id.detailCategory);
        detailLocation = findViewById(R.id.detailLocation);
        detailDate = findViewById(R.id.detailDate);
        detailDescription = findViewById(R.id.detailDescription);
        detailStatusBadge = findViewById(R.id.detailStatusBadge);
        reporterName = findViewById(R.id.reporterName);
        cardMap = findViewById(R.id.cardMap);
        ImageView detailImage = findViewById(R.id.detailImage);

        btnBack = findViewById(R.id.btnBack);
        btnCall = findViewById(R.id.btnCall);
        btnActionMenu = findViewById(R.id.btnActionMenu);
        sessionManager = new SessionManager(this);

        // Get data from Intent
        final Intent intent = getIntent();
        if (intent != null) {
            currentReportId = intent.getIntExtra("reportId", -1);
            detailTitle.setText(intent.getStringExtra("title"));
            detailCategory.setText(intent.getStringExtra("category"));
            detailLocation.setText(intent.getStringExtra("location"));
            detailDate.setText(intent.getStringExtra("date"));
            detailDescription.setText(intent.getStringExtra("description"));
            detailStatusBadge.setText(intent.getStringExtra("type"));
            reporterName.setText(intent.getStringExtra("reporterName"));
            latitude = intent.getDoubleExtra("latitude", 0.0);
            longitude = intent.getDoubleExtra("longitude", 0.0);
            String reporterEmail = intent.getStringExtra("reporter");

            // Hide Call button if it's the current user's report
            if (sessionManager.getUserEmail().equals(reporterEmail)) {
                btnCall.setVisibility(View.GONE);
            }

            // Show image if available
            String imagePath = intent.getStringExtra("imagePath");
            if (imagePath != null && !imagePath.isEmpty()) {
                if (imagePath.startsWith("/")) {
                    detailImage.setImageURI(android.net.Uri.fromFile(new java.io.File(imagePath)));
                } else {
                    detailImage.setImageURI(android.net.Uri.parse(imagePath));
                }
            }

            // Show map if coordinates are valid
            if (latitude != 0.0 && longitude != 0.0) {
                cardMap.setVisibility(View.VISIBLE);
                SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.detailMap);
                if (mapFragment != null) {
                    mapFragment.getMapAsync(this);
                }
            }

            // Set badge color based on type
            updateStatusUI(intent.getStringExtra("type"));
        }



        // Back button click
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Call button click
        btnCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (intent != null) {
                    String email = intent.getStringExtra("reporter");
                    String phone = dbHelper.getUserPhone(email);
                    if (!phone.isEmpty()) {
                        Intent callIntent = new Intent(Intent.ACTION_DIAL);
                        callIntent.setData(android.net.Uri.parse("tel:" + phone));
                        startActivity(callIntent);
                    } else {
                        Toast.makeText(Details.this, "Reporter phone not found", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });


        // Action menu click
        btnActionMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showActionMenu(v);
            }
        });
    }

    private void showActionMenu(View v) {
        PopupMenu popupMenu = new PopupMenu(this, v);
        popupMenu.getMenuInflater().inflate(R.menu.item_details_menu, popupMenu.getMenu());

        // Logic to hide claim/returned options if reporter is the current user
        String reporterEmail = getIntent().getStringExtra("reporter");
        boolean isCurrentUserReporter = sessionManager.getUserEmail().equals(reporterEmail);
        
        if (isCurrentUserReporter) {
            popupMenu.getMenu().findItem(R.id.action_claim).setVisible(false);
        } else {
            // Only the reporter should be able to mark as "Passed to Owner/Returned"
            popupMenu.getMenu().findItem(R.id.action_passed_to_owner).setVisible(false);
        }

        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.action_claim) {
                    if (currentReportId != -1) {
                        dbHelper.updateReportType(currentReportId, "CLAIMED");
                        detailStatusBadge.setText("CLAIMED");
                        detailStatusBadge.setBackgroundColor(ContextCompat.getColor(Details.this, R.color.uae_black));
                        Toast.makeText(Details.this, "Item claimed!", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                } else if (id == R.id.action_share) {
                    shareItem();
                    return true;
                } else if (id == R.id.action_passed_to_owner) {
                    if (currentReportId != -1) {
                        dbHelper.updateReportType(currentReportId, "RETURNED");
                        detailStatusBadge.setText("RETURNED");
                        detailStatusBadge.setBackgroundColor(ContextCompat.getColor(Details.this, R.color.uae_green));
                        Toast.makeText(Details.this, "Marked as returned", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            }
        });
        popupMenu.show();
    }

    private void shareItem() {
        String shareBody = "Check out this item on FindIt UAE: " + detailTitle.getText().toString() +
                "\nCategory: " + detailCategory.getText().toString() +
                "\nLocation: " + detailLocation.getText().toString() +
                "\nDate: " + detailDate.getText().toString();
        Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
        sharingIntent.setType("text/plain");
        sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, "Item Found/Lost in UAE");
        sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(sharingIntent, "Share via"));
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        LatLng location = new LatLng(latitude, longitude);
        googleMap.addMarker(new MarkerOptions().position(location).title("Item Location"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15));
    }

    private void updateStatusUI(String type) {

        detailStatusBadge.setText(type);
        if ("FOUND".equals(type)) {
            detailStatusBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.uae_green));
        } else if ("LOST".equals(type)) {
            detailStatusBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.uae_red));
        } else {
            detailStatusBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.uae_black));
        }
    }
}
