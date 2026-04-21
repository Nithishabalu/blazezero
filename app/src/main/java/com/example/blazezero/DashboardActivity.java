package com.example.blazezero;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.blazezero.viewmodels.DashboardViewModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity implements OnMapReadyCallback {

    private DashboardViewModel dashboardViewModel;
    private TextView deviceStatus, smokeLevel, flameStatus, lastAlertTime;
    private ProgressBar smokeProgress;
    private ImageView btnLogout;
    private GoogleMap googleMap;
    private View mapOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize Views
        deviceStatus = findViewById(R.id.device_status);
        smokeLevel = findViewById(R.id.smoke_level);
        flameStatus = findViewById(R.id.flame_status);
        lastAlertTime = findViewById(R.id.last_alert_time);
        smokeProgress = findViewById(R.id.smokeProgress);
        btnLogout = findViewById(R.id.btnLogout);
        mapOverlay = findViewById(R.id.mapOverlay);

        // Initialize Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.dashboardMap);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        // Map Click Listener -> Open Full Map
        mapOverlay.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, LiveMapActivity.class);
            startActivity(intent);
        });

        // Observe Device Status
        dashboardViewModel.getDeviceData().observe(this, deviceData -> {
            if (deviceData != null) {
                String status = deviceData.getStatus();
                deviceStatus.setText(status != null ? status.toUpperCase() : "UNKNOWN");
                
                if ("Fire Detected".equalsIgnoreCase(status) || "Emergency".equalsIgnoreCase(status)) {
                    deviceStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light));
                } else {
                    deviceStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_light));
                }
            }
        });

        // Observe Sensor Data
        dashboardViewModel.getFireAlert().observe(this, fireAlert -> {
            if (fireAlert != null) {
                int smokeVal = (int) fireAlert.getSmoke_level();
                smokeLevel.setText(smokeVal + " ppm");
                smokeProgress.setProgress(Math.min(smokeVal, 100));

                flameStatus.setText(fireAlert.getFlame_status());

                if (fireAlert.getAlert_status() != null && fireAlert.getAlert_status().contains("_")) {
                    try {
                        long timestamp = Long.parseLong(fireAlert.getAlert_status().split("_")[1]);
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault());
                        lastAlertTime.setText(sdf.format(new Date(timestamp)));
                        
                        // Update Map Marker for Alert
                        updateMapLocation(fireAlert.getLatitude(), fireAlert.getLongitude(), fireAlert.getFlame_status());
                        
                    } catch (Exception e) {
                        lastAlertTime.setText("Update Error");
                    }
                }
            }
        });

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.googleMap = googleMap;
        this.googleMap.getUiSettings().setAllGesturesEnabled(false); // Static preview
        
        // Initial center (Default or last known)
        LatLng defaultLoc = new LatLng(0, 0);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 2f));
    }

    private void updateMapLocation(double lat, double lon, String status) {
        if (googleMap != null) {
            googleMap.clear();
            LatLng alertLoc = new LatLng(lat, lon);
            float hue = "Detected".equalsIgnoreCase(status) ? 
                    BitmapDescriptorFactory.HUE_RED : BitmapDescriptorFactory.HUE_GREEN;
            
            googleMap.addMarker(new MarkerOptions()
                    .position(alertLoc)
                    .icon(BitmapDescriptorFactory.defaultMarker(hue)));
            
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(alertLoc, 15f));
        }
    }
}
