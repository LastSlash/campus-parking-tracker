# Campus Parking & Violation Tracker
Java Swing desktop application for managing university parking spots, vehicle types, and parking violations for OOP 2 Class.

## Class Structure
- `Vehicle`
  - `StudentCar` — `0.50 JD/hr` (capped at `3.00 JD`)
  - `FacultyCar` — free for the first 3 hours, `0.50 JD/hr` after
  - `VisitorVehicle` — `1.00 JD/hr`
- `ParkingLot` — manages capacity, checkout fees, violations (`5.00 JD` fine), and CSV persistence (`parking.csv`)
- `LotFullException` — custom exception thrown when capacity is reached
- `Main` — Swing GUI (`JFrame`) for parking, checkout, and violation tracking
## How to Compile & Run
```bash
javac *.java
java Main
