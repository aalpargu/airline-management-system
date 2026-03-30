package com.airline.model.enums;

// Koltuk sinifi (ekonomi, business)
public enum SeatClass {
    ECONOMY("Economy", 1.0),
    BUSINESS("Business", 2.5);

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
