# SkyBook — Airline Reservation System (Java Swing)

A complete, self-contained **desktop GUI application** for managing airline
flights, passengers, and reservations — built with plain Java (Swing), no
external libraries or database required.

## Features

- **Dashboard** — live stats: total flights, active/cancelled reservations, total revenue, and an upcoming-departures table.
- **Search Flights** — filter by origin, destination, and date; see duration, seats left, and fares.
- **Book a Flight** — full booking form: passenger details, seat class (Economy / Premium Economy / Business / First), meal preference, baggage add-on, live price calculation, and an on-screen **boarding pass** on confirmation.
- **My Reservations** — look up bookings by Passenger ID or email, view all reservations (staff view), and cancel a booking (seat is released back to inventory).
- **Admin Panel** — add new flights to the schedule, remove flights, and review all registered passengers.
- Pre-loaded with 10 sample flights across multiple airlines/routes so the app is ready to explore immediately.

## Project Structure

```
AirlineReservationSystem/
├── src/
│   └── com/airline/
│       ├── Main.java                  # Entry point
│       ├── model/
│       │   ├── Flight.java
│       │   ├── Passenger.java
│       │   ├── Reservation.java
│       │   ├── SeatClass.java
│       │   └── ReservationStatus.java
│       ├── service/
│       │   └── AirlineService.java    # In-memory data store + business logic
│       └── gui/
│           ├── MainFrame.java         # Window shell + navigation
│           ├── UITheme.java           # Shared colors/fonts/styled widgets
│           ├── DashboardPanel.java
│           ├── SearchFlightPanel.java
│           ├── BookFlightPanel.java
│           ├── MyReservationsPanel.java
│           ├── AdminPanel.java
│           └── AboutPanel.java
├── .vscode/
│   ├── launch.json
│   └── settings.json
├── bin/                                # Compiled .class output (auto-created)
└── README.md
```

## Requirements

- **JDK 17 or later** (uses modern `switch` expressions and text blocks).
- **VS Code** with the **Extension Pack for Java** (Microsoft) — provides Java IntelliSense, build, and debugging.

## How to Run in VS Code

1. Open the `AirlineReservationSystem` folder in VS Code (`File → Open Folder…`).
2. Make sure the Java Extension Pack is installed (VS Code will usually prompt you if it isn't).
3. Open `src/com/airline/Main.java`.
4. Click the **Run** ▷ button above the `main` method (or press `F5`).
   - VS Code auto-detects the source layout via `.vscode/settings.json`, so no manual classpath setup is needed.
5. The SkyBook window opens — navigate the app using the left-hand menu.

## How to Run from the Command Line (alternative)

```bash
cd AirlineReservationSystem
javac -d bin -encoding UTF-8 $(find src -name "*.java")
java -cp bin com.airline.Main
```

## Notes

- All data (flights, passengers, reservations) is stored **in memory** via the `AirlineService` singleton — it resets each time you restart the program. This keeps the project dependency-free; swapping in a real database (e.g. JDBC + SQLite/MySQL) would only require changing the `service` package.
- Sample flights are seeded automatically on first launch — see `AirlineService.seedFlights()` if you want to change or add to the starting dataset.
- Reservation IDs (`RES-####`), Flight numbers (`FL-###`), and Passenger IDs (`PSG-####`) are auto-generated sequentially.
