package com.airline.model.enums;

// Personel rolleri (yonetici, rezervasyon memuru vs.)
public enum StaffRole {
    MANAGER("Manager", "System Administrator with full access"),
    BOOKING_AGENT("Booking Agent", "Handles flight bookings and reservations"),
    CUSTOMER_SERVICE("Customer Service", "Customer support representative"),
    GROUND_STAFF("Ground Staff", "Airport ground operations");

    private final String displayName;
    private final String description;

    StaffRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }

   //Rol adından StaffRole enum değerini dondurme
    public static StaffRole fromDisplayName(String displayName) {
        for (StaffRole role : values()) {
            if (role.displayName.equalsIgnoreCase(displayName)) {
                return role;
            }
        }
        return null;
    }
}
