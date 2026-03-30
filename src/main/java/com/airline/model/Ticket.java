package com.airline.model;

import com.airline.model.enums.SeatClass;
import java.io.Serializable;
import java.util.UUID;

// Bilet bilgilerini tutma(Fiyat, bagaj hakki ve rezervasyon bilgisi icerir)
public class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final int ECONOMY_BAGGAGE_ALLOWANCE = 15; // kg
    private static final int BUSINESS_BAGGAGE_ALLOWANCE = 30; // kg

    private String ticketId;
    private Reservation reservation;
    private double price;
    private int baggageAllowance;
    private Baggage baggage;

    public Ticket() {
    }

    public Ticket(Reservation reservation, double price) {
        this.ticketId = generateTicketId();
        this.reservation = reservation;
        this.price = price;
        this.baggageAllowance = calculateBaggageAllowance();
    }

    public Ticket(String ticketId, Reservation reservation, double price, int baggageAllowance) {
        this.ticketId = ticketId;
        this.reservation = reservation;
        this.price = price;
        this.baggageAllowance = baggageAllowance;
    }

   
    private String generateTicketId() {
        return "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

  
    private int calculateBaggageAllowance() {
        if (reservation != null && reservation.getSeat() != null) {
            SeatClass seatClass = reservation.getSeat().getSeatClass();
            return seatClass == SeatClass.BUSINESS ? BUSINESS_BAGGAGE_ALLOWANCE : ECONOMY_BAGGAGE_ALLOWANCE;
        }
        return ECONOMY_BAGGAGE_ALLOWANCE;
    }

    
    public double getTotalPrice() {
        double total = price;
        if (baggage != null) {
            total += baggage.getExtraFee();
        }
        return total;
    }

   
    public void addBaggage(Baggage baggage) {
        this.baggage = baggage;
        if (baggage != null) {
            baggage.calculateExtraFee(this.baggageAllowance);
        }
    }

    // Getters and Setters
    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
        this.baggageAllowance = calculateBaggageAllowance();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getBaggageAllowance() {
        return baggageAllowance;
    }

    public void setBaggageAllowance(int baggageAllowance) {
        this.baggageAllowance = baggageAllowance;
    }

    public Baggage getBaggage() {
        return baggage;
    }

    public void setBaggage(Baggage baggage) {
        this.baggage = baggage;
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId='" + ticketId + '\'' +
                ", reservation=" + (reservation != null ? reservation.getReservationCode() : "N/A") +
                ", price=" + price +
                ", baggageAllowance=" + baggageAllowance + " kg" +
                ", totalPrice=" + getTotalPrice() +
                '}';
    }
}
