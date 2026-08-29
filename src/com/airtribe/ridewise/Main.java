package com.airtribe.ridewise;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        RiderService riderService = new RiderService();
        DriverService driverService = new DriverService();

        RideMatchingStrategy matchingStrategy = new NearestDriverStrategy();
        FareStrategy fareStrategy = new DefaultFareStrategy();
        RideService rideService = new RideService(matchingStrategy, fareStrategy, driverService);

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt(scanner);

            switch (choice) {
                case 1:
                    addRider(scanner, riderService);
                    break;
                case 2:
                    addDriver(scanner, driverService);
                    break;
                case 3:
                    viewAvailableDrivers(driverService);
                    break;
                case 4:
                    requestRide(scanner, riderService, rideService);
                    break;
                case 5:
                    completeRide(scanner, rideService);
                    break;
                case 6:
                    viewRides(rideService);
                    break;
                case 7:
                    System.out.println("Exiting. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("===== RideWise Menu =====");
        System.out.println("1. Add Rider");
        System.out.println("2. Add Driver");
        System.out.println("3. View Available Drivers");
        System.out.println("4. Request Ride");
        System.out.println("5. Complete Ride");
        System.out.println("6. View Rides");
        System.out.println("7. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addRider(Scanner scanner, RiderService riderService) {
        System.out.print("Enter rider name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter location X: ");
        double x = readDouble(scanner);

        System.out.print("Enter location Y: ");
        double y = readDouble(scanner);

        Rider rider = riderService.register(name, x, y);
        System.out.println("Rider registered: " + rider);
    }

    private static void addDriver(Scanner scanner, DriverService driverService) {
        System.out.print("Enter driver name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter location X: ");
        double x = readDouble(scanner);

        System.out.print("Enter location Y: ");
        double y = readDouble(scanner);

        System.out.print("Enter vehicle type (BIKE/AUTO/CAR): ");
        String vehicleTypeStr = scanner.nextLine().trim().toUpperCase();

        try {
            VehicleType vehicleType = VehicleType.valueOf(vehicleTypeStr);
            Driver driver = driverService.register(name, x, y, vehicleType);
            System.out.println("Driver registered: " + driver);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid vehicle type. Please use BIKE, AUTO, or CAR.");
        }
    }

    private static void viewAvailableDrivers(DriverService driverService) {
        List<Driver> drivers = driverService.getAvailableDrivers();
        if (drivers.isEmpty()) {
            System.out.println("No drivers available.");
            return;
        }
        System.out.println("Available Drivers:");
        for (Driver driver : drivers) {
            System.out.println("  " + driver);
        }
    }

    private static void requestRide(Scanner scanner, RiderService riderService, RideService rideService) {
        System.out.print("Enter rider ID: ");
        String riderId = scanner.nextLine().trim();

        Rider rider = riderService.getById(riderId);
        if (rider == null) {
            System.out.println("Rider not found.");
            return;
        }

        System.out.print("Enter ride distance (km): ");
        double distance = readDouble(scanner);
        if (distance <= 0) {
            System.out.println("Distance must be positive.");
            return;
        }

        try {
            Ride ride = rideService.requestRide(rider, distance);
            System.out.println("Ride assigned: " + ride);
        } catch (NoDriverAvailableException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void completeRide(Scanner scanner, RideService rideService) {
        System.out.print("Enter ride ID: ");
        String rideId = scanner.nextLine().trim();

        try {
            Ride ride = rideService.completeRide(rideId);
            System.out.println("Ride completed: " + ride);
            System.out.println("Fare Receipt: " + ride.getFareReceipt());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void viewRides(RideService rideService) {
        List<Ride> rides = rideService.getAllRides();
        if (rides.isEmpty()) {
            System.out.println("No rides found.");
            return;
        }
        System.out.println("All Rides:");
        for (Ride ride : rides) {
            System.out.println("  " + ride);
        }
    }

    private static int readInt(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static double readDouble(Scanner scanner) {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Defaulting to 0.");
            return 0;
        }
    }
}
