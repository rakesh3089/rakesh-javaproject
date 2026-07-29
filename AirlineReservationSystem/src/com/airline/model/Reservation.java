package com.airline.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a booking that links a Passenger to a Flight, including
 * seat assignment, class of travel, price paid and current status.
 */
public class Reservation {
    private final String reservationId;
    private final Passenger passenger;
    private final Flight flight;
    private final String seatNumber;
    private final SeatClass seatClass;
    private final double totalPrice;
    private final LocalDateTime bookingTime;
    private ReservationStatus status;
    private String mealPreference;
    private boolean baggageAdded;

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    public Reservation(String reservationId, Passenger passenger, Flight flight, String seatNumber,
                        SeatClass seatClass, double totalPrice, String mealPreference, boolean baggageAdded) {
        this.reservationId = reservationId;
        this.passenger = passenger;
        this.flight = flight;
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.totalPrice = totalPrice;
        this.bookingTime = LocalDateTime.now();
        this.status = ReservationStatus.CONFIRMED;
        this.mealPreference = mealPreference;
        this.baggageAdded = baggageAdded;
    }

    public String getReservationId() { return reservationId; }
    public Passenger getPassenger() { return passenger; }
    public Flight getFlight() { return flight; }
    public String getSeatNumber() { return seatNumber; }
    public SeatClass getSeatClass() { return seatClass; }
    public double getTotalPrice() { return totalPrice; }
    public LocalDateTime getBookingTime() { return bookingTime; }
    public String getFormattedBookingTime() { return bookingTime.format(TS_FMT); }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public String getMealPreference() { return mealPreference; }
    public void setMealPreference(String mealPreference) { this.mealPreference = mealPreference; }

    public boolean isBaggageAdded() { return baggageAdded; }
    public void setBaggageAdded(boolean baggageAdded) { this.baggageAdded = baggageAdded; }

    @Override
    public String toString() {
        return reservationId + " - " + passenger.getFullName() + " - " + flight.getFlightNumber();
    }
}
