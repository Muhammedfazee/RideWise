# Class Model

## Enums

| Enum | Values |
|------|--------|
| `RideStatus` | REQUESTED, ASSIGNED, COMPLETED, CANCELLED |
| `VehicleType` | BIKE, AUTO, CAR |

## Model Classes

### Rider
| Field | Type | Description |
|-------|------|-------------|
| id | String | Unique identifier (auto-generated) |
| name | String | Rider's name |
| locationX | double | X coordinate of rider's location |
| locationY | double | Y coordinate of rider's location |

### Driver
| Field | Type | Description |
|-------|------|-------------|
| id | String | Unique identifier (auto-generated) |
| name | String | Driver's name |
| currentLocationX | double | X coordinate of driver's current location |
| currentLocationY | double | Y coordinate of driver's current location |
| available | boolean | Whether the driver is available for rides |
| vehicleType | VehicleType | Type of vehicle |
| completedRides | int | Count of completed rides (used by LeastActiveDriverStrategy) |

### Ride
| Field | Type | Description |
|-------|------|-------------|
| id | String | Unique identifier (auto-generated) |
| rider | Rider | The rider who requested the ride |
| driver | Driver | The assigned driver (null until assigned) |
| distance | double | Trip distance in km |
| status | RideStatus | Current status of the ride |
| fareReceipt | FareReceipt | Generated on ride completion |

### FareReceipt
| Field | Type | Description |
|-------|------|-------------|
| rideId | String | Associated ride ID |
| amount | double | Calculated fare amount |
| generatedAt | LocalDateTime | Timestamp of receipt generation |

## Strategy Interfaces

### RideMatchingStrategy
```java
Driver findDriver(Rider rider, List<Driver> drivers)
```
Implementations: `NearestDriverStrategy`, `LeastActiveDriverStrategy`

### FareStrategy
```java
double calculateFare(Ride ride)
```
Implementations: `DefaultFareStrategy`, `PeakHourFareStrategy`

## Service Classes

| Service | Responsibilities |
|---------|-----------------|
| `RiderService` | Register riders, get rider by ID |
| `DriverService` | Register drivers, update availability, list available drivers |
| `RideService` | Request ride, assign driver (via strategy), calculate fare (via strategy), complete/cancel ride |
