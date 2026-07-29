package com.airline.service;

import com.airline.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Central in-memory data store and business-logic layer for the Airline
 * Reservation System. A real system would back this with a database;
 * here everything is kept in memory for a self-contained demo/project.
 *
 * Implemented as a singleton so every GUI panel shares the same data.
 */
public class AirlineService {

    private static AirlineService instance;

    private final Map<String, Flight> flights = new LinkedHashMap<>();
    private final Map<String, Passenger> passengers = new LinkedHashMap<>();
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();

    private int flightSeq = 100;
    private int passengerSeq = 1000;
    private int reservationSeq = 5000;

    private AirlineService() {
        seedFlights();
    }

    public static synchronized AirlineService getInstance() {
        if (instance == null) {
            instance = new AirlineService();
        }
        return instance;
    }

    // ---------------------------------------------------------------
    // Seed data so the app is populated with realistic content on launch
    // ---------------------------------------------------------------
    private void seedFlights() {
        LocalDate today = LocalDate.now();
        addFlight("SkyLine Air", "New York", "London", today.plusDays(1),
                LocalTime.of(20, 30), LocalTime.of(8, 15), 180, 480.00, "Boeing 777", "A12");
        addFlight("SkyLine Air", "New York", "Los Angeles", today.plusDays(1),
                LocalTime.of(7, 45), LocalTime.of(10, 55), 150, 210.00, "Airbus A320", "B4");
        addFlight("Pacific Wings", "Los Angeles", "Tokyo", today.plusDays(2),
                LocalTime.of(1, 10), LocalTime.of(5, 30), 220, 690.00, "Boeing 787", "C21");
        addFlight("Pacific Wings", "Tokyo", "Singapore", today.plusDays(3),
                LocalTime.of(11, 0), LocalTime.of(16, 40), 200, 320.00, "Airbus A350", "D3");
        addFlight("EuroJet", "London", "Paris", today.plusDays(1),
                LocalTime.of(9, 15), LocalTime.of(11, 25), 90, 95.00, "Embraer E190", "A2");
        addFlight("EuroJet", "Paris", "Dubai", today.plusDays(4),
                LocalTime.of(22, 0), LocalTime.of(6, 30), 240, 540.00, "Airbus A380", "E9");
        addFlight("Desert Falcon", "Dubai", "Singapore", today.plusDays(5),
                LocalTime.of(3, 45), LocalTime.of(15, 5), 210, 410.00, "Boeing 777", "F1");
        addFlight("SkyLine Air", "Chicago", "Miami", today.plusDays(2),
                LocalTime.of(14, 20), LocalTime.of(18, 0), 160, 150.00, "Boeing 737", "G6");
        addFlight("Northern Star", "Toronto", "Vancouver", today.plusDays(1),
                LocalTime.of(6, 30), LocalTime.of(9, 10), 140, 175.00, "Airbus A220", "H8");
        addFlight("Northern Star", "Vancouver", "Sydney", today.plusDays(6),
                LocalTime.of(23, 55), LocalTime.of(10, 20), 230, 760.00, "Boeing 787", "J14");
    }

    // ---------------------------------------------------------------
    // Flight management
    // ---------------------------------------------------------------
    public Flight addFlight(String airline, String origin, String destination, LocalDate date,
                             LocalTime departure, LocalTime arrival, int seats, double price,
                             String aircraft, String gate) {
        flightSeq++;
        String flightNumber = "FL-" + flightSeq;
        Flight f = new Flight(flightNumber, airline, origin, destination, date, departure, arrival,
                seats, price, aircraft, gate);
        flights.put(flightNumber, f);
        return f;
    }

    public boolean removeFlight(String flightNumber) {
        return flights.remove(flightNumber) != null;
    }

    public List<Flight> getAllFlights() {
        return new ArrayList<>(flights.values());
    }

    public Flight getFlight(String flightNumber) {
        return flights.get(flightNumber);
    }

    public List<Flight> searchFlights(String origin, String destination, LocalDate date) {
        return flights.values().stream()
                .filter(f -> origin == null || origin.isBlank()
                        || f.getOrigin().toLowerCase().contains(origin.toLowerCase()))
                .filter(f -> destination == null || destination.isBlank()
                        || f.getDestination().toLowerCase().contains(destination.toLowerCase()))
                .filter(f -> date == null || f.getDepartureDate().isEqual(date))
                .sorted(Comparator.comparing(Flight::getDepartureDate).thenComparing(Flight::getDepartureTime))
                .collect(Collectors.toList());
    }

    public List<String> getAllOrigins() {
        return flights.values().stream().map(Flight::getOrigin).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> getAllDestinations() {
        return flights.values().stream().map(Flight::getDestination).distinct().sorted().collect(Collectors.toList());
    }

    // ---------------------------------------------------------------
    // Passenger management
    // ---------------------------------------------------------------
    public Passenger registerPassenger(String fullName, String email, String phone,
                                        String passportNumber, int age, String gender) {
        passengerSeq++;
        String id = "PSG-" + passengerSeq;
        Passenger p = new Passenger(id, fullName, email, phone, passportNumber, age, gender);
        passengers.put(id, p);
        return p;
    }

    public Collection<Passenger> getAllPassengers() {
        return passengers.values();
    }

    // ---------------------------------------------------------------
    // Reservation management
    // ---------------------------------------------------------------
    public Reservation bookReservation(Passenger passenger, Flight flight, SeatClass seatClass,
                                        String mealPreference, boolean baggageAdded) {
        if (!flight.decrementSeat()) {
            throw new IllegalStateException("No seats available on flight " + flight.getFlightNumber());
        }
        reservationSeq++;
        String reservationId = "RES-" + reservationSeq;
        String seatNumber = generateSeatNumber(flight, seatClass);
        double price = flight.priceFor(seatClass) + (baggageAdded ? 40.0 : 0.0);
        Reservation r = new Reservation(reservationId, passenger, flight, seatNumber, seatClass,
                price, mealPreference, baggageAdded);
        reservations.put(reservationId, r);
        return r;
    }

    private String generateSeatNumber(Flight flight, SeatClass seatClass) {
        int seatIndex = flight.getTotalSeats() - flight.getAvailableSeats();
        char rowLetter = (char) ('A' + (seatIndex % 6));
        int rowNumber = (seatIndex / 6) + 1;
        String prefix = switch (seatClass) {
            case FIRST -> "F";
            case BUSINESS -> "B";
            case PREMIUM_ECONOMY -> "P";
            case ECONOMY -> "E";
        };
        return prefix + rowNumber + rowLetter;
    }

    public boolean cancelReservation(String reservationId) {
        Reservation r = reservations.get(reservationId);
        if (r == null || r.getStatus() == ReservationStatus.CANCELLED) {
            return false;
        }
        r.setStatus(ReservationStatus.CANCELLED);
        r.getFlight().incrementSeat();
        return true;
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations.values());
    }

    public List<Reservation> getReservationsForPassenger(String passengerIdOrEmail) {
        return reservations.values().stream()
                .filter(r -> r.getPassenger().getPassengerId().equalsIgnoreCase(passengerIdOrEmail)
                        || r.getPassenger().getEmail().equalsIgnoreCase(passengerIdOrEmail))
                .collect(Collectors.toList());
    }

    public Reservation getReservation(String reservationId) {
        return reservations.get(reservationId);
    }

    // ---------------------------------------------------------------
    // Statistics for the admin dashboard
    // ---------------------------------------------------------------
    public double getTotalRevenue() {
        return reservations.values().stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                .mapToDouble(Reservation::getTotalPrice)
                .sum();
    }

    public long getActiveReservationCount() {
        return reservations.values().stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                .count();
    }

    public long getCancelledReservationCount() {
        return reservations.values().stream()
                .filter(r -> r.getStatus() == ReservationStatus.CANCELLED)
                .count();
    }

    public int getTotalFlightCount() {
        return flights.size();
    }

    public int getTotalSeatsAvailable() {
        return flights.values().stream().mapToInt(Flight::getAvailableSeats).sum();
    }
}
