package com.example.blazezero.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.blazezero.models.DeviceData;
import com.example.blazezero.models.FireAlert;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DashboardRepository {
    private static DashboardRepository instance;
    private final MutableLiveData<DeviceData> deviceData = new MutableLiveData<>();
    private final MutableLiveData<FireAlert> fireAlert = new MutableLiveData<>();
    
    // Updated paths to match project-wide usage
    private final DatabaseReference deviceRef;
    private final DatabaseReference fireAlertRef;

    private DashboardRepository() {
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        deviceRef = db.getReference("DeviceData"); // Generic path
        fireAlertRef = db.getReference("FireAlerts"); // Generic path

        deviceRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    deviceData.setValue(dataSnapshot.getValue(DeviceData.class));
                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });

        // Listen for the latest alert
        fireAlertRef.orderByKey().limitToLast(1).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        fireAlert.setValue(snapshot.getValue(FireAlert.class));
                    }
                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });
    }

    public static synchronized DashboardRepository getInstance() {
        if (instance == null) {
            instance = new DashboardRepository();
        }
        return instance;
    }

    public LiveData<DeviceData> getDeviceData() {
        return deviceData;
    }

    public LiveData<FireAlert> getFireAlert() {
        return fireAlert;
    }
}
