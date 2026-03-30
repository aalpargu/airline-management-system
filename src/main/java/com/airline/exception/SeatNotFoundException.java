package com.airline.exception;

// Koltuk bulunamadiginda firlatilan exception
public class SeatNotFoundException extends Exception {

    public SeatNotFoundException(String seatNum) {
        super("Seat not found: " + seatNum);
    }

    public SeatNotFoundException(String seatNum, String planeId) {
        super("Seat '" + seatNum + "' not found on plane: " + planeId);
    }
}
