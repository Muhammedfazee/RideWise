# Requirements

## Functional Requirements

1. **Register Riders** — Add riders with name and location coordinates
2. **Register Drivers** — Add drivers with name, location, and vehicle type (BIKE/AUTO/CAR)
3. **Show Available Drivers** — List all drivers currently not on a ride
4. **Request a Ride** — Rider requests a ride with a given distance; system matches a driver using a configurable strategy
5. **Match Ride to Driver** — Pluggable strategies: NearestDriverStrategy, LeastActiveDriverStrategy
6. **Calculate Fare** — Pluggable strategies: DefaultFareStrategy, PeakHourFareStrategy
7. **Track Ride Status** — Life-cycle: REQUESTED → ASSIGNED → COMPLETED / CANCELLED

## Non-Functional Requirements

- Easily extendable pricing algorithm (new `FareStrategy` implementations without modifying existing code)
- Easily changeable driver matching logic (new `RideMatchingStrategy` implementations)
- Low coupling between services (services depend on interfaces, not concrete classes)
- Maintainable and readable code (clear naming, single-purpose classes, small interfaces)
