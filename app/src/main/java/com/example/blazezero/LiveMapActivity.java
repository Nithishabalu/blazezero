package com.example.blazezero;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.blazezero.models.Node;
import com.example.blazezero.viewmodels.LiveMapViewModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LiveMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private MapView mapView;
    private GoogleMap googleMap;
    private LiveMapViewModel viewModel;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    
    private TextView tvNodeId, tvSmokeLevel, tvFlameStatus, tvBatteryTemp, tvAlertTime, tvLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_map);

        mapView = findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        tvNodeId = findViewById(R.id.tvNodeId);
        tvSmokeLevel = findViewById(R.id.tvSmokeLevel);
        tvFlameStatus = findViewById(R.id.tvFlameStatus);
        tvBatteryTemp = findViewById(R.id.tvBatteryTemp);
        tvAlertTime = findViewById(R.id.tvAlertTime);
        tvLocation = findViewById(R.id.tvLocation);

        View bottomSheet = findViewById(R.id.bottomSheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        viewModel = new ViewModelProvider(this).get(LiveMapViewModel.class);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.googleMap = googleMap;
        enableMyLocation();
        
        viewModel.getNodes().observe(this, nodes -> {
            googleMap.clear();
            if (nodes != null && !nodes.isEmpty()) {
                for (Node node : nodes) {
                    LatLng position = new LatLng(node.latitude, node.longitude);
                    float hue = "Fire Detected".equals(node.status) ? 
                            BitmapDescriptorFactory.HUE_RED : BitmapDescriptorFactory.HUE_GREEN;
                    
                    Marker marker = googleMap.addMarker(new MarkerOptions()
                            .position(position)
                            .title("Node: " + node.id)
                            .icon(BitmapDescriptorFactory.defaultMarker(hue)));
                    
                    if (marker != null) {
                        marker.setTag(node);
                    }
                }
                
                Node firstNode = nodes.get(0);
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                        new LatLng(firstNode.latitude, firstNode.longitude), 10f));
            }
        });

        googleMap.setOnMarkerClickListener(marker -> {
            Node node = (Node) marker.getTag();
            if (node != null) {
                showNodeDetails(node);
            }
            return false;
        });
    }

    private void enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED 
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }
        if (googleMap != null) {
            googleMap.setMyLocationEnabled(true);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showNodeDetails(Node node) {
        tvNodeId.setText("Node ID: " + node.id);
        tvSmokeLevel.setText("Smoke Level: " + node.smokeLevel + " ppm");
        tvFlameStatus.setText("Flame Status: " + node.flameStatus);
        tvBatteryTemp.setText("Battery/Temp: " + node.batteryTemp + "°C");
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        tvAlertTime.setText("Last Alert: " + sdf.format(new Date(node.alertTime)));
        tvLocation.setText("Location: " + node.latitude + ", " + node.longitude);

        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
}
