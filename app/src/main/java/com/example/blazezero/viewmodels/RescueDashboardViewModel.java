package com.example.blazezero.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;

public class RescueDashboardViewModel extends ViewModel {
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

    public RescueDashboardViewModel() {
        fetchDashboardData();
    }

    private void fetchDashboardData() {
        // Fetch connected nodes, system status and active alerts
        FirebaseDatabase.getInstance().getReference("DeviceData").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                long nodeCount = snapshot.getChildrenCount();
                connectedNodes.setValue((int) nodeCount);
                if (nodeCount > 0) {
                    systemStatus.setValue("Online");
                } else {
                    systemStatus.setValue("Offline");
                }

                int activeCount = 0;
                for (DataSnapshot nodeSnapshot : snapshot.getChildren()) {
                    if ("Fire Detected".equals(nodeSnapshot.child("status").getValue(String.class))) {
                        activeCount++;
                    }
                }
                activeAlerts.setValue(activeCount);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                connectedNodes.setValue(0);
                systemStatus.setValue("Offline");
                activeAlerts.setValue(0);
            }
        });

        // Fetch critical alerts
        FirebaseDatabase.getInstance().getReference("FireAlerts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int criticalCount = 0;
                for (DataSnapshot alertSnapshot : snapshot.getChildren()) {
                    // Assuming critical alerts are those with flame detected
                    if ("Fire Detected".equals(alertSnapshot.child("flame_status").getValue(String.class))) {
                        criticalCount++;
                    }
                }
                criticalAlerts.setValue(criticalCount);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                criticalAlerts.setValue(0);
            }
        });
    }
}
