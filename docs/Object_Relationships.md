# Object Relationships

## Relationship Summary

| Relationship | Type | Description |
|-------------|------|-------------|
| Rider → Ride | Association | A rider requests rides; Ride holds a reference to its Rider |
| Driver → Ride | Association | A driver is assigned to rides; Ride holds a reference to its Driver |
| Ride → FareReceipt | Composition | FareReceipt is created as part of Ride completion and belongs to that Ride |
| RideService → RideMatchingStrategy | Composition | Strategy is injected into RideService and used for driver matching |
| RideService → FareStrategy | Composition | Strategy is injected into RideService and used for fare calculation |
| RideService → DriverService | Dependency | RideService uses DriverService to fetch available drivers |

## Diagram

```
┌─────────────┐       requests        ┌──────────┐
│   Rider     │───────────────────────▶│   Ride   │
└─────────────┘                        └──────────┘
                                           │  │
                                  assigned │  │ contains
                                           ▼  ▼
                                    ┌──────────┐  ┌──────────────┐
                                    │  Driver  │  │ FareReceipt  │
                                    └──────────┘  └──────────────┘

┌─────────────┐   uses    ┌─────────────────────┐
│ RideService │──────────▶│ RideMatchingStrategy │ (interface)
│             │           └─────────────────────┘
│             │   uses    ┌─────────────────────┐
│             │──────────▶│    FareStrategy      │ (interface)
│             │           └─────────────────────┘
│             │   uses    ┌─────────────────────┐
│             │──────────▶│   DriverService      │
└─────────────┘           └─────────────────────┘
```

## Key Design Decisions

1. **Association (not Composition) for Rider/Driver → Ride**: Riders and Drivers exist independently of any Ride. Deleting a Ride does not delete the Rider or Driver.

2. **Composition for Ride → FareReceipt**: A FareReceipt has no meaning outside its Ride. It is created during ride completion and belongs exclusively to that Ride.

3. **Composition for RideService → Strategies**: Strategies are injected at construction time and are integral to RideService's behavior. Different strategy combinations produce different service behaviors without changing the service code.
