package com.airline.service;

import com.airline.exception.SeatNotFoundException;
import com.airline.model.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

// Rezervasyon islemleri (thread-safe)
public class ReservationManager {

    private List<Reservation> reservations;
    private FileHandler fileHandler;
    private SeatManager seatManager;
    private CalculatePrice priceCalculator;
    private final ReentrantLock reservationLock;

    public ReservationManager() {
        this.reservations = new ArrayList<>();
        this.fileHandler = new FileHandler();
        this.seatManager = new SeatManager();
        this.priceCalculator = new CalculatePrice();
        this.reservationLock = new ReentrantLock();
    }

    public ReservationManager(FileHandler fileHandler, SeatManager seatManager, CalculatePrice priceCalculator) {
        this.reservations = new ArrayList<>();
        this.fileHandler = fileHandler;
        this.seatManager = seatManager;
        this.priceCalculator = priceCalculator;
        this.reservationLock = new ReentrantLock();
    }

    //Yeni rezervasyon
    public Reservation makeReservation(Flight flight, Passenger passenger, String seatNum, String userId)
            throws SeatNotFoundException {
        reservationLock.lock();
        try {
           
            Seat seat = seatManager.getSeat(flight.getPlane(), seatNum);
            if (!seat.isAvailable()) {
                return null; 
            }

            
            if (!seat.reserve()) {
                return null; 
            }

         
            Reservation reservation = new Reservation(flight, passenger, seat);
            reservation.setUserId(userId);
            reservations.add(reservation);

            return reservation;
        } finally {
            reservationLock.unlock();
        }
    }

    
    public void addReservation(Reservation reservation) {
        if (reservation != null) {
            reservations.add(reservation);
        }
    }

   
    //Synchronized olmayan senayro testi için rezervasyon oluşturma
    public Reservation makeReservationUnsynchronized(Flight flight, Passenger passenger, String seatNum, String userId)
            throws SeatNotFoundException {
        
        Seat seat = seatManager.getSeat(flight.getPlane(), seatNum);
        if (!seat.isAvailable()) {
            return null; 
        }

        if (!seat.reserve()) {
            return null; 
        }

        Reservation reservation = new Reservation(flight, passenger, seat);
        reservation.setUserId(userId);
        reservations.add(reservation);

        return reservation;
    }

   //Rezervasyon yapma 
    public Ticket makeReservationWithTicket(Flight flight, Passenger passenger, String seatNum, String userId)
            throws SeatNotFoundException {
        Reservation reservation = makeReservation(flight, passenger, seatNum, userId);
        if (reservation == null) {
            return null;
        }

        double price = priceCalculator.calculateTotalPrice(flight, reservation.getSeat());
        return new Ticket(reservation, price);
    }

    //rezervasyonu iptal etme
    public boolean cancelReservation(String reservationCode) {
        reservationLock.lock();
        try {
            Optional<Reservation> reservationOpt = getReservationByCode(reservationCode);
            if (reservationOpt.isEmpty()) {
                return false;
            }

            Reservation reservation = reservationOpt.get();
            reservation.cancel(); // This also releases the seat
            return true;
        } finally {
            reservationLock.unlock();
        }
    }

    //Rezervasyon arama
    public Optional<Reservation> getReservationByCode(String reservationCode) {
        if (reservationCode == null) {
            return Optional.empty();
        }
        return reservations.stream()
                .filter(r -> reservationCode.equalsIgnoreCase(r.getReservationCode()))
                .findFirst();
    }

    //Rezervasyonlarını listelenmesi,sayisi ve kaydedilmesi
    
    public List<Reservation> getReservationsByPassenger(String passengerId) {
        if (passengerId == null) {
            return new ArrayList<>();
        }
        return reservations.stream()
                .filter(r -> r.getPassenger() != null)
                .filter(r -> passengerId.equals(r.getPassenger().getPassengerId()))
                .collect(Collectors.toList());
    }

   
    public List<Reservation> getReservationsByUser(String userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        return reservations.stream()
                .filter(r -> userId.equals(r.getUserId()))
                .collect(Collectors.toList());
    }

    
    public List<Reservation> getActiveReservations() {
        return reservations.stream()
                .filter(Reservation::isActive)
                .collect(Collectors.toList());
    }

    
    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations);
    }

   
    public int getReservationCount() {
        return reservations.size();
    }

    public List<Reservation> getReservationsByFlight(String flightNum) {
        if (flightNum == null) {
            return new ArrayList<>();
        }
        return reservations.stream()
                .filter(r -> r.getFlight() != null)
                .filter(r -> flightNum.equalsIgnoreCase(r.getFlight().getFlightNum()))
                .filter(Reservation::isActive)
                .collect(Collectors.toList());
    }

    
    public void saveToFile() throws IOException {
        fileHandler.saveReservations(reservations);
    }

    //Dosyadan yukleme
    public void loadFromFile() throws IOException {
        
    }

    //Rezervasyon guncelleme
    public boolean updateReservationSeat(String reservationCode, String newSeatNum) {
        reservationLock.lock();
        try {
            Optional<Reservation> reservationOpt = getReservationByCode(reservationCode);
            if (reservationOpt.isEmpty()) {
                return false;
            }

            Reservation reservation = reservationOpt.get();
            if (!reservation.isActive()) {
                return false; 
            }

            Flight flight = reservation.getFlight();
            if (flight == null || flight.getPlane() == null) {
                return false;
            }

            
            Seat newSeat = flight.getPlane().getSeat(newSeatNum);
            if (newSeat == null || !newSeat.isAvailable()) {
                return false; 
            }

            
            Seat oldSeat = reservation.getSeat();
            if (oldSeat != null) {
                oldSeat.release();
            }

          
            newSeat.reserve();
            reservation.setSeat(newSeat);

            return true;
        } finally {
            reservationLock.unlock();
        }
    }

    //Rezervasyon Silme
    public boolean deleteReservation(String reservationCode) {
        reservationLock.lock();
        try {
            Optional<Reservation> reservationOpt = getReservationByCode(reservationCode);
            if (reservationOpt.isEmpty()) {
                return false;
            }

            Reservation reservation = reservationOpt.get();

            
            if (reservation.isActive() && reservation.getSeat() != null) {
                reservation.getSeat().release();
            }

          
            reservations.remove(reservation);
            return true;
        } finally {
            reservationLock.unlock();
        }
    }

    
    public void clearAll() {
        reservations.clear();
    }

    
    public int removeReservationsForExpiredFlights() {
        int initialSize = reservations.size();
        reservations.removeIf(r -> r.getFlight() != null && r.getFlight().hasDeparted());
        return initialSize - reservations.size();
    }

    
    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations != null ? new ArrayList<>(reservations) : new ArrayList<>();
    }

   //Uçuşların doluluk oranları
    public String generateOccupancyReport(List<Flight> flights) {
        StringBuilder report = new StringBuilder();
        report.append("=== Flight Occupancy Report ===\n");
        report.append("Generated at: ").append(LocalDateTime.now()).append("\n\n");

        int totalSeats = 0;
        int occupiedSeats = 0;

        for (Flight flight : flights) {
            if (flight.getPlane() != null) {
                int capacity = flight.getPlane().getCapacity();
                int available = flight.getPlane().getAvailableSeatCount();
                int occupied = capacity - available;

                totalSeats += capacity;
                occupiedSeats += occupied;

                double occupancyRate = (double) occupied / capacity * 100;

                report.append(String.format("Flight %s: %d/%d seats occupied (%.1f%%)\n",
                        flight.getFlightNum(), occupied, capacity, occupancyRate));
            }
        }

        if (totalSeats > 0) {
            double overallRate = (double) occupiedSeats / totalSeats * 100;
            report.append(String.format("\nOverall: %d/%d seats occupied (%.1f%%)\n",
                    occupiedSeats, totalSeats, overallRate));
        }

        return report.toString();
    }
}
