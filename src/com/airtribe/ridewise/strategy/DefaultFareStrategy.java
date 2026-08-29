package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.VehicleType;

public class DefaultFareStrategy implements FareStrategy {

    private static final double BASE_FARE = 50.0;

    @Override
    public double calculateFare(Ride ride) {
        double perKmRate = getPerKmRate(ride.getDriver().getVehicleType());
        return BASE_FARE + ride.getDistance() * perKmRate;
    }

    protected double getPerKmRate(VehicleType vehicleType) {
        switch (vehicleType) {
            case BIKE: return 7.0;
            case AUTO: return 10.0;
            case CAR:  return 15.0;
            default:   return 10.0;
        }
    }
}
