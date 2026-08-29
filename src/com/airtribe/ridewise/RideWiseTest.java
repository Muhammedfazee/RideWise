package com.airtribe.ridewise;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.model.*;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.strategy.*;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.Arrays;
import java.util.List;

public class RideWiseTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("       RideWise Test Suite");
        System.out.println("========================================\n");

        testIdGenerator();
        testRiderService();
        testDriverService();
        testNearestDriverStrategy();
        testLeastActiveDriverStrategy();
        testDefaultFareStrategy();
        testPeakHourFareStrategy();
        testRideServiceRequestRide();
        testRideServiceCompleteRide();
        testRideServiceCancelRide();
        testNoDriverAvailable();
        testCompleteAlreadyCompletedRide();
        testCancelCompletedRide();
        testRideNotFound();
        testDriverAvailabilityAfterRide();
        testDriverCompletedRidesCounter();
        testFareReceiptGeneration();
        testMultipleRidesEndToEnd();
        testLeastActiveStrategyEndToEnd();
        testViewAllRides();

        System.out.println("\n========================================");
        System.out.println("  Results: " + passed + " passed, " + failed + " failed, " + (passed + failed) + " total");
        System.out.println("========================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    // ===== IdGenerator Tests =====

    private static void testIdGenerator() {
        System.out.println("--- IdGenerator ---");

        String id1 = IdGenerator.generate("TEST");
        String id2 = IdGenerator.generate("TEST");
        assertTrue("generates prefixed IDs", id1.startsWith("TEST-"));
        assertTrue("generates unique IDs", !id1.equals(id2));
    }

    // ===== RiderService Tests =====

    private static void testRiderService() {
        System.out.println("\n--- RiderService ---");

        RiderService riderService = new RiderService();

        Rider rider = riderService.register("Alice", 10.0, 20.0);
        assertNotNull("register returns rider", rider);
        assertEquals("rider name matches", "Alice", rider.getName());
        assertEquals("rider locationX", 10.0, rider.getLocationX());
        assertEquals("rider locationY", 20.0, rider.getLocationY());

        Rider fetched = riderService.getById(rider.getId());
        assertNotNull("getById finds registered rider", fetched);
        assertEquals("getById returns correct rider", rider.getId(), fetched.getId());

        Rider notFound = riderService.getById("NONEXISTENT");
        assertNull("getById returns null for unknown ID", notFound);
    }

    // ===== DriverService Tests =====

    private static void testDriverService() {
        System.out.println("\n--- DriverService ---");

        DriverService driverService = new DriverService();

        Driver driver = driverService.register("Bob", 5.0, 5.0, VehicleType.CAR);
        assertNotNull("register returns driver", driver);
        assertEquals("driver name matches", "Bob", driver.getName());
        assertTrue("driver is available by default", driver.isAvailable());
        assertEquals("vehicle type matches", VehicleType.CAR, driver.getVehicleType());

        List<Driver> available = driverService.getAvailableDrivers();
        assertEquals("one available driver", 1, available.size());

        driverService.updateAvailability(driver.getId(), false);
        assertTrue("driver marked unavailable", !driver.isAvailable());
        assertEquals("no available drivers after marking unavailable", 0, driverService.getAvailableDrivers().size());

        driverService.updateAvailability(driver.getId(), true);
        assertTrue("driver marked available again", driver.isAvailable());

        Driver fetched = driverService.getById(driver.getId());
        assertNotNull("getById finds registered driver", fetched);

        Driver notFound = driverService.getById("NONEXISTENT");
        assertNull("getById returns null for unknown ID", notFound);
    }

    // ===== NearestDriverStrategy Tests =====

    private static void testNearestDriverStrategy() {
        System.out.println("\n--- NearestDriverStrategy ---");

        RideMatchingStrategy strategy = new NearestDriverStrategy();
        Rider rider = new Rider("R1", "Alice", 0.0, 0.0);

        Driver far = new Driver("D1", "FarDriver", 100.0, 100.0, VehicleType.CAR);
        Driver near = new Driver("D2", "NearDriver", 1.0, 1.0, VehicleType.BIKE);
        Driver mid = new Driver("D3", "MidDriver", 10.0, 10.0, VehicleType.AUTO);

        Driver matched = strategy.findDriver(rider, Arrays.asList(far, near, mid));
        assertEquals("selects nearest driver", "D2", matched.getId());

        // Rider at different location
        Rider rider2 = new Rider("R2", "Bob", 99.0, 99.0);
        Driver matched2 = strategy.findDriver(rider2, Arrays.asList(far, near, mid));
        assertEquals("selects nearest to Bob", "D1", matched2.getId());
    }

    // ===== LeastActiveDriverStrategy Tests =====

    private static void testLeastActiveDriverStrategy() {
        System.out.println("\n--- LeastActiveDriverStrategy ---");

        RideMatchingStrategy strategy = new LeastActiveDriverStrategy();
        Rider rider = new Rider("R1", "Alice", 0.0, 0.0);

        Driver busy = new Driver("D1", "BusyDriver", 1.0, 1.0, VehicleType.CAR);
        busy.incrementCompletedRides();
        busy.incrementCompletedRides();
        busy.incrementCompletedRides();

        Driver moderate = new Driver("D2", "ModerateDriver", 2.0, 2.0, VehicleType.AUTO);
        moderate.incrementCompletedRides();

        Driver fresh = new Driver("D3", "FreshDriver", 3.0, 3.0, VehicleType.BIKE);

        Driver matched = strategy.findDriver(rider, Arrays.asList(busy, moderate, fresh));
        assertEquals("selects least active driver", "D3", matched.getId());
        assertEquals("fresh driver has 0 completed rides", 0, matched.getCompletedRides());
    }

    // ===== DefaultFareStrategy Tests =====

    private static void testDefaultFareStrategy() {
        System.out.println("\n--- DefaultFareStrategy ---");

        FareStrategy strategy = new DefaultFareStrategy();
        Rider rider = new Rider("R1", "Alice", 0.0, 0.0);

        // CAR: BASE(50) + 10 * 15 = 200
        Driver carDriver = new Driver("D1", "CarDriver", 1.0, 1.0, VehicleType.CAR);
        Ride carRide = new Ride("RIDE-T1", rider, 10.0);
        carRide.setDriver(carDriver);
        assertEquals("fare for 10km CAR ride", 200.0, strategy.calculateFare(carRide));

        // AUTO: BASE(50) + 10 * 10 = 150
        Driver autoDriver = new Driver("D2", "AutoDriver", 1.0, 1.0, VehicleType.AUTO);
        Ride autoRide = new Ride("RIDE-T2", rider, 10.0);
        autoRide.setDriver(autoDriver);
        assertEquals("fare for 10km AUTO ride", 150.0, strategy.calculateFare(autoRide));

        // BIKE: BASE(50) + 10 * 7 = 120
        Driver bikeDriver = new Driver("D3", "BikeDriver", 1.0, 1.0, VehicleType.BIKE);
        Ride bikeRide = new Ride("RIDE-T3", rider, 10.0);
        bikeRide.setDriver(bikeDriver);
        assertEquals("fare for 10km BIKE ride", 120.0, strategy.calculateFare(bikeRide));

        // 0km ride: just base fare
        Ride shortRide = new Ride("RIDE-T4", rider, 0.0);
        shortRide.setDriver(carDriver);
        assertEquals("base fare for 0km ride", 50.0, strategy.calculateFare(shortRide));
    }

    // ===== PeakHourFareStrategy Tests =====

    private static void testPeakHourFareStrategy() {
        System.out.println("\n--- PeakHourFareStrategy ---");

        FareStrategy strategy = new PeakHourFareStrategy();
        Rider rider = new Rider("R1", "Alice", 0.0, 0.0);

        // AUTO: (50 + 10*10) * 1.5 = 225
        Driver autoDriver = new Driver("D1", "AutoDriver", 1.0, 1.0, VehicleType.AUTO);
        Ride ride = new Ride("RIDE-T1", rider, 10.0);
        ride.setDriver(autoDriver);
        assertEquals("peak fare for 10km AUTO ride", 225.0, strategy.calculateFare(ride));

        // CAR: (50 + 10*15) * 1.5 = 300
        Driver carDriver = new Driver("D2", "CarDriver", 1.0, 1.0, VehicleType.CAR);
        Ride carRide = new Ride("RIDE-T2", rider, 10.0);
        carRide.setDriver(carDriver);
        assertEquals("peak fare for 10km CAR ride", 300.0, strategy.calculateFare(carRide));

        Ride shortRide = new Ride("RIDE-T3", rider, 0.0);
        shortRide.setDriver(autoDriver);
        assertEquals("peak base fare for 0km ride", 75.0, strategy.calculateFare(shortRide));
    }

    // ===== RideService: Request Ride =====

    private static void testRideServiceRequestRide() {
        System.out.println("\n--- RideService: Request Ride ---");

        DriverService driverService = new DriverService();
        driverService.register("Driver1", 1.0, 1.0, VehicleType.CAR);

        RiderService riderService = new RiderService();
        Rider rider = riderService.register("Alice", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        Ride ride = rideService.requestRide(rider, 15.0);
        assertNotNull("ride is created", ride);
        assertEquals("ride status is ASSIGNED", RideStatus.ASSIGNED, ride.getStatus());
        assertNotNull("driver is assigned", ride.getDriver());
        assertEquals("ride distance matches", 15.0, ride.getDistance());
        assertEquals("rider matches", rider.getId(), ride.getRider().getId());
    }

    // ===== RideService: Complete Ride =====

    private static void testRideServiceCompleteRide() {
        System.out.println("\n--- RideService: Complete Ride ---");

        DriverService driverService = new DriverService();
        driverService.register("Driver1", 1.0, 1.0, VehicleType.AUTO);

        RiderService riderService = new RiderService();
        Rider rider = riderService.register("Alice", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        Ride ride = rideService.requestRide(rider, 20.0);
        Ride completed = rideService.completeRide(ride.getId());

        assertEquals("status is COMPLETED", RideStatus.COMPLETED, completed.getStatus());
        assertNotNull("fare receipt generated", completed.getFareReceipt());
        // AUTO: BASE(50) + 20 * 10 = 250
        assertEquals("fare amount is correct", 250.0, completed.getFareReceipt().getAmount());
        assertTrue("driver is available again", completed.getDriver().isAvailable());
        assertEquals("driver completed rides incremented", 1, completed.getDriver().getCompletedRides());
    }

    // ===== RideService: Cancel Ride =====

    private static void testRideServiceCancelRide() {
        System.out.println("\n--- RideService: Cancel Ride ---");

        DriverService driverService = new DriverService();
        driverService.register("Driver1", 1.0, 1.0, VehicleType.BIKE);

        RiderService riderService = new RiderService();
        Rider rider = riderService.register("Alice", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        Ride ride = rideService.requestRide(rider, 5.0);
        Driver assignedDriver = ride.getDriver();
        assertTrue("driver is unavailable during ride", !assignedDriver.isAvailable());

        Ride cancelled = rideService.cancelRide(ride.getId());
        assertEquals("status is CANCELLED", RideStatus.CANCELLED, cancelled.getStatus());
        assertTrue("driver is available after cancellation", assignedDriver.isAvailable());
    }

    // ===== No Driver Available =====

    private static void testNoDriverAvailable() {
        System.out.println("\n--- NoDriverAvailableException ---");

        DriverService driverService = new DriverService();
        RiderService riderService = new RiderService();
        Rider rider = riderService.register("Alice", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        try {
            rideService.requestRide(rider, 10.0);
            fail("should throw NoDriverAvailableException");
        } catch (NoDriverAvailableException e) {
            pass("throws NoDriverAvailableException when no drivers");
        }

        // All drivers busy
        Driver driver = driverService.register("Driver1", 1.0, 1.0, VehicleType.CAR);
        driver.setAvailable(false);

        try {
            rideService.requestRide(rider, 10.0);
            fail("should throw when all drivers busy");
        } catch (NoDriverAvailableException e) {
            pass("throws NoDriverAvailableException when all drivers busy");
        }
    }

    // ===== Complete Already Completed Ride =====

    private static void testCompleteAlreadyCompletedRide() {
        System.out.println("\n--- Complete Already Completed Ride ---");

        DriverService driverService = new DriverService();
        driverService.register("Driver1", 1.0, 1.0, VehicleType.CAR);

        RiderService riderService = new RiderService();
        Rider rider = riderService.register("Alice", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);
        Ride ride = rideService.requestRide(rider, 10.0);
        rideService.completeRide(ride.getId());

        try {
            rideService.completeRide(ride.getId());
            fail("should throw on double complete");
        } catch (IllegalStateException e) {
            pass("throws IllegalStateException on double complete");
        }
    }

    // ===== Cancel Completed Ride =====

    private static void testCancelCompletedRide() {
        System.out.println("\n--- Cancel Completed Ride ---");

        DriverService driverService = new DriverService();
        driverService.register("Driver1", 1.0, 1.0, VehicleType.CAR);

        RiderService riderService = new RiderService();
        Rider rider = riderService.register("Alice", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);
        Ride ride = rideService.requestRide(rider, 10.0);
        rideService.completeRide(ride.getId());

        try {
            rideService.cancelRide(ride.getId());
            fail("should throw on cancelling completed ride");
        } catch (IllegalStateException e) {
            pass("throws IllegalStateException on cancelling completed ride");
        }
    }

    // ===== Ride Not Found =====

    private static void testRideNotFound() {
        System.out.println("\n--- Ride Not Found ---");

        DriverService driverService = new DriverService();
        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        try {
            rideService.completeRide("NONEXISTENT");
            fail("should throw on completing nonexistent ride");
        } catch (IllegalArgumentException e) {
            pass("throws IllegalArgumentException for nonexistent ride complete");
        }

        try {
            rideService.cancelRide("NONEXISTENT");
            fail("should throw on cancelling nonexistent ride");
        } catch (IllegalArgumentException e) {
            pass("throws IllegalArgumentException for nonexistent ride cancel");
        }
    }

    // ===== Driver Availability After Ride =====

    private static void testDriverAvailabilityAfterRide() {
        System.out.println("\n--- Driver Availability Lifecycle ---");

        DriverService driverService = new DriverService();
        Driver driver = driverService.register("Driver1", 1.0, 1.0, VehicleType.CAR);

        RiderService riderService = new RiderService();
        Rider rider = riderService.register("Alice", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        assertTrue("driver available before ride", driver.isAvailable());
        assertEquals("1 available driver", 1, driverService.getAvailableDrivers().size());

        Ride ride = rideService.requestRide(rider, 10.0);
        assertTrue("driver unavailable during ride", !driver.isAvailable());
        assertEquals("0 available drivers during ride", 0, driverService.getAvailableDrivers().size());

        rideService.completeRide(ride.getId());
        assertTrue("driver available after completion", driver.isAvailable());
        assertEquals("1 available driver after completion", 1, driverService.getAvailableDrivers().size());
    }

    // ===== Driver Completed Rides Counter =====

    private static void testDriverCompletedRidesCounter() {
        System.out.println("\n--- Driver Completed Rides Counter ---");

        DriverService driverService = new DriverService();
        Driver driver = driverService.register("Driver1", 1.0, 1.0, VehicleType.CAR);

        RiderService riderService = new RiderService();
        Rider rider1 = riderService.register("Alice", 0.0, 0.0);
        Rider rider2 = riderService.register("Bob", 2.0, 2.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        assertEquals("0 completed rides initially", 0, driver.getCompletedRides());

        Ride ride1 = rideService.requestRide(rider1, 10.0);
        rideService.completeRide(ride1.getId());
        assertEquals("1 completed ride after first trip", 1, driver.getCompletedRides());

        Ride ride2 = rideService.requestRide(rider2, 5.0);
        rideService.completeRide(ride2.getId());
        assertEquals("2 completed rides after second trip", 2, driver.getCompletedRides());
    }

    // ===== FareReceipt Generation =====

    private static void testFareReceiptGeneration() {
        System.out.println("\n--- FareReceipt Generation ---");

        DriverService driverService = new DriverService();
        driverService.register("Driver1", 1.0, 1.0, VehicleType.CAR);

        RiderService riderService = new RiderService();
        Rider rider = riderService.register("Alice", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        Ride ride = rideService.requestRide(rider, 12.0);
        assertNull("no receipt before completion", ride.getFareReceipt());

        rideService.completeRide(ride.getId());
        FareReceipt receipt = ride.getFareReceipt();
        assertNotNull("receipt generated after completion", receipt);
        assertEquals("receipt rideId matches", ride.getId(), receipt.getRideId());
        // CAR: BASE(50) + 12 * 15 = 230
        assertEquals("receipt amount correct", 230.0, receipt.getAmount());
        assertNotNull("receipt has timestamp", receipt.getGeneratedAt());
    }

    // ===== Multiple Rides End-to-End =====

    private static void testMultipleRidesEndToEnd() {
        System.out.println("\n--- Multiple Rides End-to-End ---");

        DriverService driverService = new DriverService();
        Driver d1 = driverService.register("NearDriver", 1.0, 1.0, VehicleType.CAR);
        Driver d2 = driverService.register("FarDriver", 50.0, 50.0, VehicleType.AUTO);

        RiderService riderService = new RiderService();
        Rider rider1 = riderService.register("Alice", 0.0, 0.0);
        Rider rider2 = riderService.register("Bob", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        // First ride: should pick NearDriver (closest to origin)
        Ride ride1 = rideService.requestRide(rider1, 10.0);
        assertEquals("ride1 assigned to nearest driver", d1.getId(), ride1.getDriver().getId());
        assertTrue("NearDriver unavailable", !d1.isAvailable());

        // Second ride: only FarDriver available
        Ride ride2 = rideService.requestRide(rider2, 8.0);
        assertEquals("ride2 assigned to remaining driver", d2.getId(), ride2.getDriver().getId());

        // No more drivers
        Rider rider3 = riderService.register("Charlie", 0.0, 0.0);
        try {
            rideService.requestRide(rider3, 5.0);
            fail("should throw when no drivers left");
        } catch (NoDriverAvailableException e) {
            pass("no drivers available after all assigned");
        }

        // Complete ride1 → NearDriver available again
        rideService.completeRide(ride1.getId());
        assertTrue("NearDriver available after ride1 completed", d1.isAvailable());

        // Now Charlie can ride
        Ride ride3 = rideService.requestRide(rider3, 5.0);
        assertEquals("ride3 assigned to freed driver", d1.getId(), ride3.getDriver().getId());

        assertEquals("total rides tracked", 3, rideService.getAllRides().size());
    }

    // ===== LeastActive Strategy End-to-End =====

    private static void testLeastActiveStrategyEndToEnd() {
        System.out.println("\n--- LeastActive Strategy End-to-End ---");

        DriverService driverService = new DriverService();
        Driver d1 = driverService.register("DriverA", 1.0, 1.0, VehicleType.CAR);
        Driver d2 = driverService.register("DriverB", 2.0, 2.0, VehicleType.AUTO);

        // Give DriverA one completed ride so DriverB is clearly least active
        d1.incrementCompletedRides();

        RiderService riderService = new RiderService();

        // Use LeastActiveDriverStrategy + PeakHourFareStrategy
        RideService rideService = new RideService(
                new LeastActiveDriverStrategy(), new PeakHourFareStrategy(), driverService);

        // DriverB has 0 rides, DriverA has 1 → should pick DriverB
        Rider r1 = riderService.register("Rider1", 0.0, 0.0);
        Ride ride1 = rideService.requestRide(r1, 10.0);
        assertEquals("ride1 assigned to least active driver (DriverB)", d2.getId(), ride1.getDriver().getId());

        rideService.completeRide(ride1.getId());
        // Now both have 1 completed ride
        assertEquals("DriverA has 1 completed ride", 1, d1.getCompletedRides());
        assertEquals("DriverB has 1 completed ride", 1, d2.getCompletedRides());

        // Next ride: both tied, either is valid
        Rider r2 = riderService.register("Rider2", 0.0, 0.0);
        Ride ride2 = rideService.requestRide(r2, 8.0);
        assertNotNull("ride2 assigned when tied", ride2.getDriver());

        // Verify peak fare: AUTO rate (50 + 8*10) * 1.5 = 195
        rideService.completeRide(ride2.getId());
        assertEquals("peak fare calculated correctly", 195.0, ride2.getFareReceipt().getAmount());
    }

    // ===== View All Rides =====

    private static void testViewAllRides() {
        System.out.println("\n--- View All Rides ---");

        DriverService driverService = new DriverService();
        driverService.register("Driver1", 1.0, 1.0, VehicleType.CAR);
        driverService.register("Driver2", 2.0, 2.0, VehicleType.BIKE);

        RiderService riderService = new RiderService();
        Rider r1 = riderService.register("Alice", 0.0, 0.0);
        Rider r2 = riderService.register("Bob", 0.0, 0.0);

        RideService rideService = new RideService(new NearestDriverStrategy(), new DefaultFareStrategy(), driverService);

        assertEquals("no rides initially", 0, rideService.getAllRides().size());

        Ride ride1 = rideService.requestRide(r1, 10.0);
        assertEquals("1 ride after first request", 1, rideService.getAllRides().size());

        Ride ride2 = rideService.requestRide(r2, 5.0);
        assertEquals("2 rides after second request", 2, rideService.getAllRides().size());

        rideService.completeRide(ride1.getId());
        rideService.cancelRide(ride2.getId());

        List<Ride> allRides = rideService.getAllRides();
        assertEquals("still 2 rides after status changes", 2, allRides.size());

        // Verify statuses
        boolean hasCompleted = false;
        boolean hasCancelled = false;
        for (Ride r : allRides) {
            if (r.getStatus() == RideStatus.COMPLETED) hasCompleted = true;
            if (r.getStatus() == RideStatus.CANCELLED) hasCancelled = true;
        }
        assertTrue("has a completed ride", hasCompleted);
        assertTrue("has a cancelled ride", hasCancelled);
    }

    // ===== Assertion Helpers =====

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            pass(testName);
        } else {
            fail(testName);
        }
    }

    private static void assertEquals(String testName, Object expected, Object actual) {
        if (expected == null && actual == null) {
            pass(testName);
        } else if (expected != null && expected.equals(actual)) {
            pass(testName);
        } else {
            System.out.println("  FAIL: " + testName + " (expected: " + expected + ", got: " + actual + ")");
            failed++;
        }
    }

    private static void assertEquals(String testName, double expected, double actual) {
        if (Math.abs(expected - actual) < 0.001) {
            pass(testName);
        } else {
            System.out.println("  FAIL: " + testName + " (expected: " + expected + ", got: " + actual + ")");
            failed++;
        }
    }

    private static void assertNotNull(String testName, Object obj) {
        assertTrue(testName, obj != null);
    }

    private static void assertNull(String testName, Object obj) {
        assertTrue(testName, obj == null);
    }

    private static void pass(String testName) {
        System.out.println("  PASS: " + testName);
        passed++;
    }

    private static void fail(String testName) {
        System.out.println("  FAIL: " + testName);
        failed++;
    }
}
