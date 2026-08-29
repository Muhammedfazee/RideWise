# SOLID Reflection

## Single Responsibility Principle (SRP)

Each class has one clear purpose:
- **RiderService** — only manages rider registration and lookup
- **DriverService** — only manages driver registration, availability, and listing
- **RideService** — orchestrates ride lifecycle (request, assign, complete, cancel)
- **FareReceipt** — only holds fare data
- **IdGenerator** — only generates unique IDs

No class mixes concerns. Services don't handle UI; the console logic lives in `Main`.

## Open/Closed Principle (OCP)

The system is open for extension but closed for modification:
- New ride matching algorithms → implement `RideMatchingStrategy` (no changes to `RideService`)
- New pricing models → implement `FareStrategy` (no changes to `RideService`)
- Adding a `SurgePricingStrategy` or `RandomDriverStrategy` requires zero modifications to existing code

## Liskov Substitution Principle (LSP)

All strategy implementations are fully interchangeable:
- `NearestDriverStrategy` and `LeastActiveDriverStrategy` both satisfy the `RideMatchingStrategy` contract
- `DefaultFareStrategy` and `PeakHourFareStrategy` both satisfy the `FareStrategy` contract
- Swapping one for another produces correct behavior without side effects

## Interface Segregation Principle (ISP)

Interfaces are small and focused:
- `RideMatchingStrategy` — single method: `findDriver()`
- `FareStrategy` — single method: `calculateFare()`

No class is forced to implement methods it doesn't use.

## Dependency Inversion Principle (DIP)

High-level modules depend on abstractions:
- `RideService` depends on `RideMatchingStrategy` and `FareStrategy` interfaces, not concrete classes
- Strategies are injected via constructor — making the system testable and flexible
- `Main` wires concrete implementations, keeping services decoupled

## Other Principles Applied

### DRY
- ID generation is centralized in `IdGenerator`
- Fare calculation logic is encapsulated in strategy classes, not duplicated

### KISS
- Simple entity modeling with plain fields and getters/setters
- No unnecessary abstractions or framework dependencies

### YAGNI
- MVP features only: register, request, complete, view
- No premature features like payment processing, ratings, or ride history analytics

### Law of Demeter
- Services communicate with direct collaborators only
- `RideService` calls `driverService.getAvailableDrivers()` — no deep chains like `ride.getDriver().getService().getConfig()`

### Composition over Inheritance
- Strategies are composed into `RideService` via constructor injection
- No inheritance hierarchies — behavior varies through composition
