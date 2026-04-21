package com.example.blazezero;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SensorDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_detail);

        ImageView backButton = findViewById(R.id.back_button);
        TextView sensorName = findViewById(R.id.sensor_detail_name);
        ImageView sensorIcon = findViewById(R.id.sensor_detail_icon);
        TextView sensorValue = findViewById(R.id.sensor_detail_value);

        String name = getIntent().getStringExtra("SENSOR_NAME");
        int icon = getIntent().getIntExtra("SENSOR_ICON", 0);
        String value = getIntent().getStringExtra("SENSOR_VALUE");

        sensorName.setText(name);
        sensorIcon.setImageResource(icon);
        sensorValue.setText(value);

        backButton.setOnClickListener(v -> {
            finish();
        });
    }
}
