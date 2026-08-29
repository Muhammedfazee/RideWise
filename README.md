# RideWise

A simplified, console-based Ride-Sharing System built to demonstrate clean Low-Level Design (LLD) using SOLID principles, Strategy Pattern, and Composition over Inheritance.

## What It Does

- Register riders and drivers (BIKE / AUTO / CAR)
- Match riders to drivers using a pluggable strategy
- Calculate fares based on vehicle type and pricing strategy
- Track the full ride lifecycle: **REQUESTED → ASSIGNED → COMPLETED / CANCELLED**

## Build & Run

```bash
javac -d out -sourcepath src src/com/airtribe/ridewise/Main.java
java -cp out com.airtribe.ridewise.Main
```

## Run Tests

```bash
javac -d out -sourcepath src src/com/airtribe/ridewise/RideWiseTest.java
java -cp out com.airtribe.ridewise.RideWiseTest
```

81 tests covering all services, strategies, edge cases, and end-to-end flows.

## Project Structure

```
src/com/airtribe/ridewise/
├── Main.java                        # Console menu (7 options)
├── model/                           # Rider, Driver, Ride, FareReceipt, RideStatus, VehicleType
├── strategy/                        # RideMatchingStrategy, FareStrategy + implementations
├── service/                         # RiderService, DriverService, RideService
├── exception/                       # NoDriverAvailableException
└── util/                            # IdGenerator

docs/                                # Requirements, Class Model, SOLID Reflection, Object Relationships
```

## Strategies

| Concern | Interface | Implementations |
|---------|-----------|-----------------|
| Driver matching | `RideMatchingStrategy` | `NearestDriverStrategy`, `LeastActiveDriverStrategy` |
| Fare calculation | `FareStrategy` | `DefaultFareStrategy`, `PeakHourFareStrategy` |

Strategies are injected into `RideService` via constructor — swap them without changing any service code.

## Design Principles Applied

| Principle | How |
|-----------|-----|
| **SRP** | Each class has one job — services don't handle UI, strategies don't manage state |
| **OCP** | Add new strategies by implementing an interface, no existing code modified |
| **LSP** | All strategy implementations are interchangeable |
| **ISP** | One-method interfaces: `findDriver()`, `calculateFare()` |
| **DIP** | `RideService` depends on `RideMatchingStrategy` and `FareStrategy` interfaces |
| **DRY** | Shared fare logic via delegation; centralized ID generation |
| **Composition** | Behavior varies through injected strategies, not inheritance |
