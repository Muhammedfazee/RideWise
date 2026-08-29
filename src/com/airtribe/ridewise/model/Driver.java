package com.airtribe.ridewise.model;

public class Driver {
    private final String id;
    private final String name;
    private double currentLocationX;
    private double currentLocationY;
    private boolean available;
    private final VehicleType vehicleType;
    private int completedRides;

    public Driver(String id, String name, double currentLocationX, double currentLocationY,
                  VehicleType vehicleType) {
        this.id = id;
        this.name = name;
        this.currentLocationX = currentLocationX;
        this.currentLocationY = currentLocationY;
        this.vehicleType = vehicleType;
        this.available = true;
        this.completedRides = 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getCurrentLocationX() {
        return currentLocationX;
    }

    public double getCurrentLocationY() {
        return currentLocationY;
    }

    public boolean isAvailable() {
        return available;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public int getCompletedRides() {
        return completedRides;
    }

    public void setCurrentLocationX(double currentLocationX) {
        this.currentLocationX = currentLocationX;
    }

    public void setCurrentLocationY(double currentLocationY) {
        this.currentLocationY = currentLocationY;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void incrementCompletedRides() {
        this.completedRides++;
    }

    @Override
    public String toString() {
        return "Driver{id='" + id + "', name='" + name +
                "', location=(" + currentLocationX + ", " + currentLocationY +
                "), available=" + available +
                ", vehicleType=" + vehicleType +
                ", completedRides=" + completedRides + "}";
    }
}
