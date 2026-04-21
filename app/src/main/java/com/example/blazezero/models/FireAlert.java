package com.example.blazezero.models;

public class FireAlert {
    private long smoke_level;
    private String flame_status;
    private double latitude;
    private double longitude;
    private String alert_status;

    public FireAlert() {
        // Default constructor required for calls to DataSnapshot.getValue(FireAlert.class)
    }

    public long getSmoke_level() {
        return smoke_level;
    }

    public void setSmoke_level(long smoke_level) {
        this.smoke_level = smoke_level;
    }

    public String getFlame_status() {
        return flame_status;
    }

    public void setFlame_status(String flame_status) {
        this.flame_status = flame_status;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getAlert_status() {
        return alert_status;
    }

    public void setAlert_status(String alert_status) {
        this.alert_status = alert_status;
    }
}
