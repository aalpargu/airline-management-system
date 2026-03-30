package com.airline.model;

import com.airline.model.enums.SeatClass;
import java.io.Serializable;
import java.util.*;

// Ucak bilgilerini ve koltuk yapisini tutar(30 sira x 6 koltuk, ilk 5 sira business)
public class Plane implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final int DEFAULT_ROWS = 30;
    private static final String[] SEAT_LETTERS = { "A", "B", "C", "D", "E", "F" };
    private static final int BUSINESS_ROWS = 5;
    private static final double BASE_ECONOMY_PRICE = 100.0;

    private String planeId;
    private String planeModel;
    private int capacity;
    private Map<String, Seat> seatMatrix;

    public Plane() {
        this.seatMatrix = new HashMap<>();
    }

    public Plane(String planeId, String planeModel) {
        this.planeId = planeId;
        this.planeModel = planeModel;
        this.seatMatrix = new HashMap<>();
        initializeSeats();
    }

    public Plane(String planeId, String planeModel, int rows) {
        this.planeId = planeId;
        this.planeModel = planeModel;
        this.seatMatrix = new HashMap<>();
        initializeSeats(rows);
    }

    
    public void initializeSeats() {
        initializeSeats(DEFAULT_ROWS);
    }

    
    public void initializeSeats(int rows) {
        seatMatrix.clear();
        for (int row = 1; row <= rows; row++) {
            for (String letter : SEAT_LETTERS) {
                String seatNum = row + letter;
                SeatClass seatClass = (row <= BUSINESS_ROWS) ? SeatClass.BUSINESS : SeatClass.ECONOMY;
                double price = BASE_ECONOMY_PRICE * seatClass.getPriceMultiplier();
                Seat seat = new Seat(seatNum, seatClass, price);
                seatMatrix.put(seatNum, seat);
            }
        }
        this.capacity = rows * SEAT_LETTERS.length;
    }

    public Seat getSeat(String seatNum) {
        return seatMatrix.get(seatNum);
    }

    
    public List<Seat> getAvailableSeats() {
        List<Seat> availableSeats = new ArrayList<>();
        for (Seat seat : seatMatrix.values()) {
            if (seat.isAvailable()) {
                availableSeats.add(seat);
            }
        }
        return availableSeats;
    }

   
    public int getAvailableSeatCount() {
        int count = 0;
        for (Seat seat : seatMatrix.values()) {
            if (seat.isAvailable()) {
                count++;
            }
        }
        return count;
    }

   
    public List<Seat> getAllSeats() {
        List<Seat> seats = new ArrayList<>(seatMatrix.values());
        seats.sort(Comparator.comparing(Seat::getSeatNum, (s1, s2) -> {
            int row1 = Integer.parseInt(s1.replaceAll("[A-Z]", ""));
            int row2 = Integer.parseInt(s2.replaceAll("[A-Z]", ""));
            if (row1 != row2)
                return row1 - row2;
            return s1.compareTo(s2);
        }));
        return seats;
    }

    
    public void resetAllSeats() {
        for (Seat seat : seatMatrix.values()) {
            seat.release();
        }
    }

    // Getters and Setters
    public String getPlaneId() {
        return planeId;
    }

    public void setPlaneId(String planeId) {
        this.planeId = planeId;
    }

    public String getPlaneModel() {
        return planeModel;
    }

    public void setPlaneModel(String planeModel) {
        this.planeModel = planeModel;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public Map<String, Seat> getSeatMatrix() {
        return seatMatrix;
    }

    public void setSeatMatrix(Map<String, Seat> seatMatrix) {
        this.seatMatrix = seatMatrix;
    }

    public int getRowCount() {
        return capacity / SEAT_LETTERS.length;
    }

    public static String[] getSeatLetters() {
        return SEAT_LETTERS;
    }

    @Override
    public String toString() {
        return "Plane{" +
                "planeId='" + planeId + '\'' +
                ", planeModel='" + planeModel + '\'' +
                ", capacity=" + capacity +
                ", availableSeats=" + getAvailableSeatCount() +
                '}';
    }
}
