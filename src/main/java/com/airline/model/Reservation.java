package com.airline.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

// Rezervasyon bilgilerini tutma
// Yolcu, ucus ve koltuk baglantisi saglama
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reservationCode;
    private Flight flight;
    private Passenger passenger;
    private Seat seat;
    private LocalDateTime dateOfReservation;
    private boolean isActive;
    private String userId;

    public Reservation() {
    }

    public Reservation(Flight flight, Passenger passenger, Seat seat) {
        this.reservationCode = generateReservationCode();
        this.flight = flight;
        this.passenger = passenger;
        this.seat = seat;
        this.dateOfReservation = LocalDateTime.now();
        this.isActive = true;
    }

    public Reservation(String reservationCode, Flight flight, Passenger passenger, Seat seat,
            LocalDateTime dateOfReservation) {
        this.reservationCode = reservationCode;
        this.flight = flight;
        this.passenger = passenger;
        this.seat = seat;
        this.dateOfReservation = dateOfReservation;
        this.isActive = true;
    }

    // 6 karakterlik benzersiz rezervasyon kodu (PNR) olusturma
    private String generateReservationCode() {
        String uuid = UUID.randomUUID().toString().toUpperCase().replaceAll("-", "");
        return uuid.substring(0, 6);
    }

    // Rezervasyonu iptal etme
    public void cancel() {
        this.isActive = false;
        if (seat != null) {
            seat.release();
        }
    }

    // Getter ve Setter'lar
    public String getReservationCode() {
        return reservationCode;
    }

    public void setReservationCode(String reservationCode) {
        this.reservationCode = reservationCode;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public LocalDateTime getDateOfReservation() {
        return dateOfReservation;
    }

    public void setDateOfReservation(LocalDateTime dateOfReservation) {
        this.dateOfReservation = dateOfReservation;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "reservationCode='" + reservationCode + '\'' +
                ", flight=" + (flight != null ? flight.getFlightNum() : "N/A") +
                ", passenger=" + (passenger != null ? passenger.getFullName() : "N/A") +
                ", seat=" + (seat != null ? seat.getSeatNum() : "N/A") +
                ", dateOfReservation=" + dateOfReservation +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Reservation that = (Reservation) o;
        return reservationCode != null && reservationCode.equals(that.reservationCode);
    }

    @Override
    public int hashCode() {
        return reservationCode != null ? reservationCode.hashCode() : 0;
    }
}
