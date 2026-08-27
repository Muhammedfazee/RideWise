Brief
Learning Objectives

OOP & SOLID

    SRP: Single-purpose classes (RideService, DriverService, FareCalculator)

    OCP: Adding new ride selection or pricing strategies without modifying core logic

    LSP: Any strategy implementation must remain interchangeable

    ISP: Small focused interfaces (RideMatchingStrategy, FareStrategy)

    DIP: Services depend on interfaces — not concrete classes

Design Principles

    DRY: eliminate duplication in ride allocation logic

    KISS: simple entity modeling

    YAGNI: MVP before features explosion

    Law of Demeter: Services communicate with collaborators directly — no deep method chains

LLD Skills

    Modeling entities & relationships

    Separating concerns into layers

    Designing scalable extension points


Project Requirements
A. Functional Requirements

    Register Riders

    Register Drivers

    Show available drivers

    Request a ride

    Match ride to driver using a strategy

    Calculate fare using a pricing strategy

    Track ride status:

        REQUESTED

        ASSIGNED

        COMPLETED

        CANCELLED

B. Non-Functional Requirements

    Easily extendable pricing algorithm

    Easily change driver matching logic

    Low coupling between services

    Maintainable and readable code

C. Domain Entities

Package → model/
Core Classes
Rider

    id

    name

    location

Driver

    id

    name

    currentLocation

    available (boolean)

Ride

    id

    rider

    driver

    distance

    status

FareReceipt

    rideId

    amount

    generatedAt

Enums

    RideStatus

    VehicleType (BIKE, AUTO, CAR)

D. Strategy & Composition Design
1. Ride Matching Strategy

public interface RideMatchingStrategy {

Driver findDriver(Rider rider, List<Driver> drivers);

}

Implementations:

    NearestDriverStrategy

    LeastActiveDriverStrategy

2. Fare Calculation Strategy

public interface FareStrategy {

double calculateFare(Ride ride);

}

Implementations:

    DefaultFareStrategy

    PeakHourFareStrategy

These strategies are injected into the RideService constructor.

This ensures:

DIP compliance

OCP compliance

Composition over inheritance
E. Service Layer

Package → service/
RiderService

    Register riders

    Get rider by ID

DriverService

    Register drivers

    Update availability

    List available drivers

RideService

    Request a ride

    Assign driver using RideMatchingStrategy

    Calculate fare using FareStrategy

    Complete ride

F. Console Application (Menu)

Main menu in Main.java:

    Add Rider

    Add Driver

    View Available Drivers

    Request Ride

    Complete Ride

    View Rides

    Exit

Each option must:

    Use service-layer only

    Catch invalid input

    Avoid tightly-coupled logic

Project Summary
RideWise is a simplified, console-based Ride-Sharing (Uber/Ola style) System, where
users can:
● Book rides
● Find drivers nearby
● Select different ride allocation strategies (nearest driver, least active driver, etc.)
● Apply different fare calculation strategies
● Track trip life-cycle
The goal is NOT to build a full app, but to demonstrate high-quality LLD and design
thinking, showing correct application of:
Composition over inheritance
Strategy Pattern using interfaces
SOLID Principles
Low coupling / High cohesion
Law of Demeter
Example Relationships
Relationship Type
Rider → Ride Association
Driver → Ride Association
Ride → FareReceipt Composition
RideService →
Strategies
Composition
H. File Structure
src/
└── com/
└── airtribe/CommentHighlight
└── ridewise/
├── Main.java
├── model/
│ ├── Rider.java
│ ├── Driver.java
│ ├── Ride.java
│ ├── FareReceipt.java
│ └── RideStatus.java
├── strategy/
│ ├── RideMatchingStrategy.java
│ ├── NearestDriverStrategy.java
│ ├── LeastActiveDriverStrategy.java
│ ├── FareStrategy.java
│ ├── DefaultFareStrategy.java
│ └── PeakHourFareStrategy.java
├── service/
│ ├── RiderService.java
│ ├── DriverService.java
│ └── RideService.java
├── exception/
│ └── NoDriverAvailableException.java
└── util/
└── IdGenerator.java
docs/
├── Requirements.md
├── Class_Model.md
├── SOLID_Reflection.md
└── Object_Relationships.md
