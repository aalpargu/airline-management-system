package com.airline.concurrency;

import com.airline.model.Plane;
import com.airline.model.Seat;
import com.airline.service.SeatManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

//Rezervasyon Simülasyonu
public class SeatReservationSimulator {

    private static final int DEFAULT_PASSENGER_COUNT = 90;
    private static final int DEFAULT_ROWS = 30;

    private Plane plane;
    private SeatManager seatManager;
    private int passengerCount;
    private boolean useSynchronization;

    private AtomicInteger successCount;
    private AtomicInteger failCount;
    private List<PassengerThread> passengerThreads;
    private SimulationResult lastResult;

    public SeatReservationSimulator() {
        this.seatManager = new SeatManager();
        this.passengerCount = DEFAULT_PASSENGER_COUNT;
        this.useSynchronization = true;
        initializePlane();
    }

    public SeatReservationSimulator(int passengerCount) {
        this.seatManager = new SeatManager();
        this.passengerCount = passengerCount;
        this.useSynchronization = true;
        initializePlane();
    }

    
    private void initializePlane() {
        this.plane = new Plane("PLANE-001", "Boeing 737", DEFAULT_ROWS);
    }

   
    public void reset() {
        initializePlane();
        successCount = new AtomicInteger(0);
        failCount = new AtomicInteger(0);
        passengerThreads = new ArrayList<>();
        lastResult = null;
    }

   
    public SimulationResult runSimulation(boolean useSynchronization) {
        this.useSynchronization = useSynchronization;
        reset();

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(passengerCount);

        for (int i = 1; i <= passengerCount; i++) {
            PassengerThread passenger = new PassengerThread(
                    i, plane, seatManager, useSynchronization,
                    startLatch, endLatch, successCount, failCount);
            passengerThreads.add(passenger);
            passenger.start();
        }

        startLatch.countDown();

        try {
            endLatch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        int actualOccupied = countOccupiedSeats();
        int expectedOccupied = Math.min(passengerCount, plane.getCapacity());

        lastResult = new SimulationResult(
                useSynchronization,
                passengerCount,
                successCount.get(),
                failCount.get(),
                actualOccupied,
                plane.getCapacity() - actualOccupied,
                expectedOccupied,
                actualOccupied == successCount.get());

        return lastResult;
    }

   
    private int countOccupiedSeats() {
        int count = 0;
        for (Seat seat : plane.getAllSeats()) {
            if (!seat.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public boolean[][] getSeatMatrix() {
        int rows = plane.getRowCount();
        String[] letters = Plane.getSeatLetters();
        boolean[][] matrix = new boolean[rows][letters.length];

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < letters.length; col++) {
                String seatNum = (row + 1) + letters[col];
                Seat seat = plane.getSeat(seatNum);
                matrix[row][col] = (seat != null && !seat.isAvailable());
            }
        }

        return matrix;
    }

    public List<Seat> getAllSeats() {
        return plane.getAllSeats();
    }

    // Getters and Setters
    public Plane getPlane() {
        return plane;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public void setPassengerCount(int passengerCount) {
        this.passengerCount = passengerCount;
    }

    public boolean isUseSynchronization() {
        return useSynchronization;
    }

    public SimulationResult getLastResult() {
        return lastResult;
    }

    public int getEmptySeatsCount() {
        return plane.getAvailableSeatCount();
    }

    public int getOccupiedSeatsCount() {
        return plane.getCapacity() - plane.getAvailableSeatCount();
    }

    /**
     * Result of a simulation run.
     */
    public static class SimulationResult {
        private final boolean usedSynchronization;
        private final int totalPassengers;
        private final int successfulReservations;
        private final int failedReservations;
        private final int occupiedSeats;
        private final int emptySeats;
        private final int expectedOccupied;
        private final boolean isConsistent;

        public SimulationResult(boolean usedSynchronization, int totalPassengers,
                int successfulReservations, int failedReservations,
                int occupiedSeats, int emptySeats, int expectedOccupied,
                boolean isConsistent) {
            this.usedSynchronization = usedSynchronization;
            this.totalPassengers = totalPassengers;
            this.successfulReservations = successfulReservations;
            this.failedReservations = failedReservations;
            this.occupiedSeats = occupiedSeats;
            this.emptySeats = emptySeats;
            this.expectedOccupied = expectedOccupied;
            this.isConsistent = isConsistent;
        }

        public boolean isUsedSynchronization() {
            return usedSynchronization;
        }

        public int getTotalPassengers() {
            return totalPassengers;
        }

        public int getSuccessfulReservations() {
            return successfulReservations;
        }

        public int getFailedReservations() {
            return failedReservations;
        }

        public int getOccupiedSeats() {
            return occupiedSeats;
        }

        public int getEmptySeats() {
            return emptySeats;
        }

        public int getExpectedOccupied() {
            return expectedOccupied;
        }

        public boolean isConsistent() {
            return isConsistent;
        }

        @Override
        public String toString() {
            return String.format(
                    "SimulationResult{sync=%s, passengers=%d, success=%d, fail=%d, occupied=%d, empty=%d, consistent=%s}",
                    usedSynchronization, totalPassengers, successfulReservations,
                    failedReservations, occupiedSeats, emptySeats, isConsistent);
        }
    }
}
