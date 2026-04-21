package com.example.blazezero;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.blazezero.viewmodels.RescueDashboardViewModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class RescueDashboardActivity extends AppCompatActivity implements OnMapReadyCallback {

    private RescueDashboardViewModel viewModel;
    private TextView tvActiveAlerts, tvConnectedNodes;
    private GoogleMap googleMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rescue_dashboard);

        tvActiveAlerts = findViewById(R.id.tvActiveAlerts);
        tvConnectedNodes = findViewById(R.id.tvConnectedNodes);

        viewModel = new ViewModelProvider(this).get(RescueDashboardViewModel.class);

        // Initialize Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.rescueMap);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        viewModel.getActiveAlerts().observe(this, count -> {
            if (tvActiveAlerts != null) {
                // If firebase is empty, show dummy '3' for visualization
                tvActiveAlerts.setText(count > 0 ? String.valueOf(count) : "3");
            }
        });
        viewModel.getConnectedNodes().observe(this, count -> {
            if (tvConnectedNodes != null) {
                // If firebase is empty, show dummy '5' for visualization
                tvConnectedNodes.setText(count > 0 ? String.valueOf(count) : "5");
            }
        });
        
        Button btnLiveMap = findViewById(R.id.btnLiveMap);
        btnLiveMap.setOnClickListener(v -> startActivity(new Intent(RescueDashboardActivity.this, LiveMapActivity.class)));

        Button btnAnalytics = findViewById(R.id.btnAnalytics);
        btnAnalytics.setOnClickListener(v -> {
            startActivity(new Intent(RescueDashboardActivity.this, AnalyticsActivity.class));
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.googleMap = googleMap;
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        
        // Add dummy rescue-side markers for visualization
        LatLng fireCenter = new LatLng(12.9850, 77.6100);
        googleMap.addMarker(new MarkerOptions()
                .position(fireCenter)
                .title("Active Fire: Zone Beta")
                .snippet("Risk: High | Smoke: 850ppm | Team A En Route")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

        LatLng nodeAlpha = new LatLng(12.9716, 77.5946);
        googleMap.addMarker(new MarkerOptions()
                .position(nodeAlpha)
                .title("Node Alpha (Central)")
                .snippet("Status: Online | Temp: 28°C | Battery: 94%")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

        LatLng nodeGamma = new LatLng(12.9600, 77.5800);
        googleMap.addMarker(new MarkerOptions()
                .position(nodeGamma)
                .title("Node Gamma (Warning)")
                .snippet("Status: Warning | Temp: 35°C | Smoke: 320ppm")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));

        LatLng baseCamp = new LatLng(12.9400, 77.6000);
        googleMap.addMarker(new MarkerOptions()
                .position(baseCamp)
                .title("Rescue Base Camp")
                .snippet("Status: Ready | Resources: High | Team B Standby")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(fireCenter, 11f));
        
        googleMap.setOnMarkerClickListener(marker -> {
            marker.showInfoWindow();
            Toast.makeText(this, marker.getTitle() + "\n" + marker.getSnippet(), Toast.LENGTH_LONG).show();
            return true;
        });
    }
}
