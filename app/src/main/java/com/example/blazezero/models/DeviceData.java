package com.example.blazezero.models;

public class DeviceData {
    private String status;
    private long last_updated;

    public DeviceData() {
        // Default constructor required for calls to DataSnapshot.getValue(DeviceData.class)
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getLast_updated() {
        return last_updated;
    }

    public void setLast_updated(long last_updated) {
        this.last_updated = last_updated;
    }
}
