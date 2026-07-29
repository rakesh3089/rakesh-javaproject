package com.airline.model;

/**
 * Represents the travel class of a seat on a flight.
 * Each class carries a price multiplier applied to the flight's base fare.
 */
public enum SeatClass {
    ECONOMY("Economy", 1.0),
    PREMIUM_ECONOMY("Premium Economy", 1.4),
    BUSINESS("Business", 2.2),
    FIRST("First Class", 3.5);

    private final String displayName;
    private final double priceMultiplier;

    SeatClass(String displayName, double priceMultiplier) {
        this.displayName = displayName;
        this.priceMultiplier = priceMultiplier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
