package com.example.blazezero.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;

public class MainViewModel extends ViewModel {
    private final MutableLiveData<Integer> activeAlerts = new MutableLiveData<>();
    private final MutableLiveData<Integer> connectedNodes = new MutableLiveData<>();
    private final MutableLiveData<Integer> criticalAlerts = new MutableLiveData<>();
    private final MutableLiveData<String> systemStatus = new MutableLiveData<>();

    public LiveData<Integer> getActiveAlerts() {
        return activeAlerts;
    }

    public LiveData<Integer> getConnectedNodes() {
        return connectedNodes;
    }

    public LiveData<Integer> getCriticalAlerts() {
        return criticalAlerts;
    }

    public LiveData<String> getSystemStatus() {
        return systemStatus;
    }

    public MainViewModel() {
        // Initial dummy data for visual feedback
        activeAlerts.setValue(2);
        connectedNodes.setValue(5);
        criticalAlerts.setValue(1);
        systemStatus.setValue("Online");
        
        fetchDashboardData();
    }

    private void fetchDashboardData() {
        // Fetch connected nodes, system status and active alerts
        FirebaseDatabase.getInstance().getReference("DeviceData").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    long nodeCount = snapshot.getChildrenCount();
                    connectedNodes.setValue((int) nodeCount);
                    systemStatus.setValue("Online");

                    int activeCount = 0;
                    for (DataSnapshot nodeSnapshot : snapshot.getChildren()) {
                        String status = nodeSnapshot.child("status").getValue(String.class);
                        if ("Fire Detected".equalsIgnoreCase(status) || "Alert".equalsIgnoreCase(status)) {
                            activeCount++;
                        }
                    }
                    activeAlerts.setValue(activeCount);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // If firebase fails, keep the online/dummy status for UI feel
            }
        });

        // Fetch critical alerts
        FirebaseDatabase.getInstance().getReference("FireAlerts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int criticalCount = (int) snapshot.getChildrenCount();
                    criticalAlerts.setValue(criticalCount);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}
