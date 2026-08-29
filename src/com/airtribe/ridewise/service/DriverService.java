package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DriverService {

    private final Map<String, Driver> drivers = new HashMap<>();

    public Driver register(String name, double locationX, double locationY, VehicleType vehicleType) {
        String id = IdGenerator.generate("DRIVER");
        Driver driver = new Driver(id, name, locationX, locationY, vehicleType);
        drivers.put(id, driver);
        return driver;
    }

    public void updateAvailability(String driverId, boolean available) {
        Driver driver = drivers.get(driverId);
        if (driver != null) {
            driver.setAvailable(available);
        }
    }

    public List<Driver> getAvailableDrivers() {
        return drivers.values().stream()
                .filter(Driver::isAvailable)
                .collect(Collectors.toList());
    }

    public Driver getById(String id) {
        return drivers.get(id);
    }
}
