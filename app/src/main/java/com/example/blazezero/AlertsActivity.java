package com.example.blazezero;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.blazezero.models.FireAlert;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AlertsActivity extends AppCompatActivity {

    private RecyclerView rvAlerts;
    private TextView tvNoAlerts;
    private AlertsAdapter adapter;
    private List<FireAlert> alertList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alerts);

        rvAlerts = findViewById(R.id.rvAlerts);
        tvNoAlerts = findViewById(R.id.tvNoAlerts);
        
        rvAlerts.setLayoutManager(new LinearLayoutManager(this));
        alertList = new ArrayList<>();
        adapter = new AlertsAdapter(alertList);
        rvAlerts.setAdapter(adapter);

        fetchAlerts();
    }

    private void fetchAlerts() {
        FirebaseDatabase.getInstance().getReference("FireAlerts")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        alertList.clear();
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            FireAlert alert = dataSnapshot.getValue(FireAlert.class);
                            if (alert != null) {
                                alertList.add(0, alert); // Latest alerts first
                            }
                        }
                        
                        if (alertList.isEmpty()) {
                            tvNoAlerts.setVisibility(View.VISIBLE);
                        } else {
                            tvNoAlerts.setVisibility(View.GONE);
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private static class AlertsAdapter extends RecyclerView.Adapter<AlertsAdapter.ViewHolder> {
        private final List<FireAlert> alerts;

        public AlertsAdapter(List<FireAlert> alerts) {
            this.alerts = alerts;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alert, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FireAlert alert = alerts.get(position);
            holder.tvStatus.setText(alert.getAlert_status());
            holder.tvSmoke.setText("Smoke Level: " + alert.getSmoke_level() + " ppm");
            holder.tvFlame.setText("Flame Status: " + alert.getFlame_status());
            holder.tvLocation.setText("Location: " + alert.getLatitude() + ", " + alert.getLongitude());
        }

        @Override
        public int getItemCount() {
            return alerts.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvStatus, tvSmoke, tvFlame, tvLocation;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvStatus = itemView.findViewById(R.id.tvAlertStatus);
                tvSmoke = itemView.findViewById(R.id.tvSmokeLevel);
                tvFlame = itemView.findViewById(R.id.tvFlameStatus);
                tvLocation = itemView.findViewById(R.id.tvLocation);
            }
        }
    }
}
