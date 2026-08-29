package com.airtribe.ridewise.model;

public class Rider {
    private final String id;
    private final String name;
    private double locationX;
    private double locationY;

    public Rider(String id, String name, double locationX, double locationY) {
        this.id = id;
        this.name = name;
        this.locationX = locationX;
        this.locationY = locationY;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getLocationX() {
        return locationX;
    }

    public double getLocationY() {
        return locationY;
    }

    public void setLocationX(double locationX) {
        this.locationX = locationX;
    }

    public void setLocationY(double locationY) {
        this.locationY = locationY;
    }

    @Override
    public String toString() {
        return "Rider{id='" + id + "', name='" + name +
                "', location=(" + locationX + ", " + locationY + ")}";
    }
}
