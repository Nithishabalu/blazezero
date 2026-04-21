package com.example.blazezero;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.blazezero.viewmodels.MainViewModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Random;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private MainViewModel mainViewModel;
    private TextView tvActiveAlerts, tvConnectedNodes, tvCriticalAlerts, tvSystemStatus;
    private GoogleMap googleMap;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);

        tvActiveAlerts = findViewById(R.id.tvActiveAlerts);
        tvConnectedNodes = findViewById(R.id.tvConnectedNodes);
        tvCriticalAlerts = findViewById(R.id.tvCriticalAlerts);
        tvSystemStatus = findViewById(R.id.tvSystemStatus);

        // Initialize Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        setupObservers();
        setupBottomNavigation();
        listenForRealTimeAlerts();
        
        // Trigger a dummy notification after a short delay for demonstration
        new android.os.Handler().postDelayed(() -> {
            sendLocalNotification("System Welcome", "Monitoring is active. All nodes are reporting correctly.");
        }, 3000);
    }

    private void setupObservers() {
        mainViewModel.getActiveAlerts().observe(this, count -> tvActiveAlerts.setText(String.valueOf(count)));
        mainViewModel.getConnectedNodes().observe(this, count -> tvConnectedNodes.setText(String.valueOf(count)));
        mainViewModel.getCriticalAlerts().observe(this, count -> tvCriticalAlerts.setText(String.valueOf(count)));
        mainViewModel.getSystemStatus().observe(this, status -> {
            tvSystemStatus.setText(status);
            if ("Online".equals(status)) {
                tvSystemStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_light));
            } else {
                tvSystemStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light));
            }
        });
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_dashboard) {
                return true;
            } else if (itemId == R.id.navigation_map) {
                startActivity(new Intent(MainActivity.this, LiveMapActivity.class));
                return true;
            } else if (itemId == R.id.navigation_alerts) {
                startActivity(new Intent(MainActivity.this, AlertsActivity.class));
                return true;
            } else if (itemId == R.id.navigation_analytics) {
                startActivity(new Intent(MainActivity.this, AnalyticsActivity.class));
                return true;
            }
            return false;
        });
    }

    private void listenForRealTimeAlerts() {
        FirebaseDatabase.getInstance().getReference("FireAlerts").limitToLast(1)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot data : snapshot.getChildren()) {
                            String status = data.child("alert_status").getValue(String.class);
                            if ("FIRE DETECTED".equalsIgnoreCase(status)) {
                                sendLocalNotification("EMERGENCY ALERT", "Fire detected! Check the dashboard immediately.");
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void sendLocalNotification(String title, String message) {
        String channelId = "WildfireAlerts";
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Wildfire Alerts", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent);

        notificationManager.notify(new Random().nextInt(), builder.build());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        this.googleMap = googleMap;
        googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        enableMyLocation();
        addDummyNodes();

        googleMap.setOnMarkerClickListener(marker -> {
            marker.showInfoWindow();
            return true;
        });

        LatLng center = new LatLng(12.9716, 77.5946); 
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 12f));
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            if (googleMap != null) googleMap.setMyLocationEnabled(true);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void addDummyNodes() {
        // Detailed dummy nodes
        googleMap.addMarker(new MarkerOptions()
                .position(new LatLng(12.9716, 77.5946))
                .title("Node Alpha (Central)")
                .snippet("Status: Normal | Smoke: 120ppm | Temp: 28°C | Battery: 94%")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

        googleMap.addMarker(new MarkerOptions()
                .position(new LatLng(12.9850, 77.6100))
                .title("Node Beta (North)")
                .snippet("Status: CRITICAL | Smoke: 850ppm | Temp: 52°C | Battery: 82%")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

        googleMap.addMarker(new MarkerOptions()
                .position(new LatLng(12.9600, 77.5800))
                .title("Node Gamma (South)")
                .snippet("Status: Warning | Smoke: 320ppm | Temp: 34°C | Battery: 89%")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));

        googleMap.addMarker(new MarkerOptions()
                .position(new LatLng(12.9900, 77.5700))
                .title("Node Delta (West)")
                .snippet("Status: Offline | Maintenance Required")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)));

        googleMap.addMarker(new MarkerOptions()
                .position(new LatLng(12.9500, 77.6200))
                .title("Node Epsilon (East)")
                .snippet("Status: Normal | Smoke: 95ppm | Temp: 27°C | Battery: 91%")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            }
        }
    }
}
