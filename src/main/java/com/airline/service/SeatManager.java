package com.airline.service;

import com.airline.exception.SeatNotFoundException;
import com.airline.model.Plane;
import com.airline.model.Seat;

import java.util.List;

// Koltuk islemleri (rezerve etme, bosaltma, kontrol)
public class SeatManager {

    // Koltuğu rezerve eder
    public boolean reserveSeat(Plane plane, String seatNum) throws SeatNotFoundException {
        Seat seat = getSeat(plane, seatNum);
        return seat.reserve();
    }

    
    public synchronized boolean reserveSeatSynchronized(Plane plane, String seatNum) throws SeatNotFoundException {
        return reserveSeat(plane, seatNum);
    }


    public void releaseSeat(Plane plane, String seatNum) throws SeatNotFoundException {
        Seat seat = getSeat(plane, seatNum);
        seat.release();
    }

   
    public int getEmptySeatsCount(Plane plane) {
        if (plane == null) {
            return 0;
        }
        return plane.getAvailableSeatCount();
    }

    // Bos koltuk listesi
    public List<Seat> getAvailableSeats(Plane plane) {
        if (plane == null) {
            return List.of();
        }
        return plane.getAvailableSeats();
    }

    // Koltuk bilgisini getirme
    public Seat getSeat(Plane plane, String seatNum) throws SeatNotFoundException {
        if (plane == null) {
            throw new SeatNotFoundException(seatNum, "null");
        }
        Seat seat = plane.getSeat(seatNum);
        if (seat == null) {
            throw new SeatNotFoundException(seatNum, plane.getPlaneId());
        }
        return seat;
    }

    // Koltuk bos mu kontrol etme
    public boolean isSeatAvailable(Plane plane, String seatNum) throws SeatNotFoundException {
        Seat seat = getSeat(plane, seatNum);
        return seat.isAvailable();
    }

    // Toplam koltuk sayisi
    public int getTotalSeatsCount(Plane plane) {
        if (plane == null) {
            return 0;
        }
        return plane.getCapacity();
    }

    // Rezerve edilmis koltuk sayisi
    public int getReservedSeatsCount(Plane plane) {
        return getTotalSeatsCount(plane) - getEmptySeatsCount(plane);
    }
}
