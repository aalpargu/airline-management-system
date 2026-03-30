package com.airline.concurrency;

import com.airline.exception.SeatNotFoundException;
import com.airline.model.Plane;
import com.airline.model.Seat;
import com.airline.service.SeatManager;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

// Yolcu thread'i - koltuk rezervasyonu icin
public class PassengerThread extends Thread {

    private final int passengerId;
    private final Plane plane;
    private final SeatManager seatManager;
    private final boolean useSynchronization;
    private final CountDownLatch startLatch;
    private final CountDownLatch endLatch;
    private final AtomicInteger successCount;
    private final AtomicInteger failCount;
    private final Random random;

    private boolean reservationSuccess;
    private String reservedSeatNum;

    public PassengerThread(int passengerId, Plane plane, SeatManager seatManager,
            boolean useSynchronization, CountDownLatch startLatch,
            CountDownLatch endLatch, AtomicInteger successCount,
            AtomicInteger failCount) {
        this.passengerId = passengerId;
        this.plane = plane;
        this.seatManager = seatManager;
        this.useSynchronization = useSynchronization;
        this.startLatch = startLatch;
        this.endLatch = endLatch;
        this.successCount = successCount;
        this.failCount = failCount;
        this.random = new Random();
        this.reservationSuccess = false;
        this.reservedSeatNum = null;

        setName("Passenger-" + passengerId);
    }

    @Override
    public void run() {
        try {
            // Tum thread'ler hazir olana kadar bekleme
            startLatch.await();

            // Rastgele bos koltuk secme
            String seatNum = selectRandomSeat();

            if (seatNum != null) {
                boolean success = tryReserveSeat(seatNum);

                if (success) {
                    reservationSuccess = true;
                    reservedSeatNum = seatNum;
                    successCount.incrementAndGet();
                } else {
                    failCount.incrementAndGet();
                }
            } else {
                failCount.incrementAndGet();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            failCount.incrementAndGet();
        } finally {
            endLatch.countDown();
        }
    }

    // Bos koltuklardan rastgele birini secme
    private String selectRandomSeat() {
        List<Seat> availableSeats = plane.getAvailableSeats();

        if (availableSeats.isEmpty()) {
            return null;
        }

        // Race condition olusturmak icin kucuk gecikme
        if (!useSynchronization) {
            try {
                Thread.sleep(random.nextInt(5));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        int randomIndex = random.nextInt(availableSeats.size());
        return availableSeats.get(randomIndex).getSeatNum();
    }

    // Koltuğu rezerve etme
    private boolean tryReserveSeat(String seatNum) {
        try {
            if (useSynchronization) {
                return seatManager.reserveSeatSynchronized(plane, seatNum);
            } else {
                // Senkronize olmayan rezervasyon (race condition olabilir)
                Seat seat = plane.getSeat(seatNum);
                if (seat != null && seat.isAvailable()) {
                    // Race condition penceresi icin gecikme
                    try {
                        Thread.sleep(random.nextInt(3));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return seat.reserve();
                }
                return false;
            }
        } catch (SeatNotFoundException e) {
            return false;
        }
    }

    // Getters
    public int getPassengerId() {
        return passengerId;
    }

    public boolean isReservationSuccess() {
        return reservationSuccess;
    }

    public String getReservedSeatNum() {
        return reservedSeatNum;
    }
}
