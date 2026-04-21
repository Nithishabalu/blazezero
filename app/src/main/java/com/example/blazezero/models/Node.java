package com.example.blazezero.models;

public class Node {
    public String id;
    public double latitude;
    public double longitude;
    public String status;
    public int smokeLevel;
    public String flameStatus;
    public double batteryTemp;
    public long alertTime;

    public Node() {
    }

    public Node(String id, double latitude, double longitude, String status, int smokeLevel, String flameStatus, double batteryTemp, long alertTime) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.smokeLevel = smokeLevel;
        this.flameStatus = flameStatus;
        this.batteryTemp = batteryTemp;
        this.alertTime = alertTime;
    }
}
