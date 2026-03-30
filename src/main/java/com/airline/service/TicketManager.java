package com.airline.service;

import com.airline.model.Ticket;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//Bilet yönetimi
public class TicketManager {
    private List<Ticket> tickets;

    public TicketManager() {
        this.tickets = new ArrayList<>();
    }

    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
    }

    public List<Ticket> getAllTickets() {
        return tickets;
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    public Optional<Ticket> getTicketByReservationCode(String reservationCode) {
        return tickets.stream()
                .filter(t -> t.getReservation().getReservationCode().equals(reservationCode))
                .findFirst();
    }

    public void clearAll() {
        tickets.clear();
    }
}
