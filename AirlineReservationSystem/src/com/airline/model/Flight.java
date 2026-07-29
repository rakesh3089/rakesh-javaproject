package com.airline.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a scheduled flight offered by the airline.
 */
public class Flight {
    private final String flightNumber;
    private String airlineName;
    private String origin;
    private String destination;
    private LocalDate departureDate;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private int totalSeats;
    private int availableSeats;
    private double basePrice;
    private String aircraftType;
    private String gate;
    private String status; // Scheduled, Delayed, Boarding, Departed, Cancelled

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public Flight(String flightNumber, String airlineName, String origin, String destination,
                  LocalDate departureDate, LocalTime departureTime, LocalTime arrivalTime,
                  int totalSeats, double basePrice, String aircraftType, String gate) {
        this.flightNumber = flightNumber;
        this.airlineName = airlineName;
        this.origin = origin;
        this.destination = destination;
        this.departureDate = departureDate;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.basePrice = basePrice;
        this.aircraftType = aircraftType;
        this.gate = gate;
        this.status = "Scheduled";
    }

    // ---- Getters / Setters ----
    public String getFlightNumber() { return flightNumber; }

    public String getAirlineName() { return airlineName; }
    public void setAirlineName(String airlineName) { this.airlineName = airlineName; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalDate getDepartureDate() { return departureDate; }
    public void setDepartureDate(LocalDate departureDate) { this.departureDate = departureDate; }

    public LocalTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }

    public LocalTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }

    public String getAircraftType() { return aircraftType; }
    public void setAircraftType(String aircraftType) { this.aircraftType = aircraftType; }

    public String getGate() { return gate; }
    public void setGate(String gate) { this.gate = gate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFormattedDate() { return departureDate.format(DATE_FMT); }
    public String getFormattedDeparture() { return departureTime.format(TIME_FMT); }
    public String getFormattedArrival() { return arrivalTime.format(TIME_FMT); }

    /** Duration of the flight in a human readable "Xh Ym" form (handles overnight flights). */
    public String getDuration() {
        int startMinutes = departureTime.toSecondOfDay() / 60;
        int endMinutes = arrivalTime.toSecondOfDay() / 60;
        int diff = endMinutes - startMinutes;
        if (diff < 0) diff += 24 * 60;
        return String.format("%dh %02dm", diff / 60, diff % 60);
    }

    public boolean hasAvailability() {
        return availableSeats > 0;
    }

    public boolean decrementSeat() {
        if (availableSeats > 0) {
            availableSeats--;
            return true;
        }
        return false;
    }

    public void incrementSeat() {
        if (availableSeats < totalSeats) {
            availableSeats++;
        }
    }

    public double priceFor(SeatClass seatClass) {
        return Math.round(basePrice * seatClass.getPriceMultiplier() * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return flightNumber + " | " + origin + " -> " + destination + " | " + getFormattedDate();
    }
}
