package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

public class PeakHourFareStrategy implements FareStrategy {

    private static final double PEAK_MULTIPLIER = 1.5;
    private final DefaultFareStrategy baseFareStrategy = new DefaultFareStrategy();

    @Override
    public double calculateFare(Ride ride) {
        return baseFareStrategy.calculateFare(ride) * PEAK_MULTIPLIER;
    }
}
