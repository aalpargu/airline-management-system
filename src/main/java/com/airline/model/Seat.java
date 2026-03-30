package com.airline.model;

import com.airline.model.enums.SeatClass;
import java.io.Serializable;

// Ucaktaki koltuk bilgisini (numara, sinif, fiyat, durum) tutma
public class Seat implements Serializable {
    private static final long serialVersionUID = 1L;

    private String seatNum;
    private SeatClass seatClass;
    private double price;
    private boolean reserveStatus;

    public Seat() {
    }

    public Seat(String seatNum, SeatClass seatClass, double price) {
        this.seatNum = seatNum;
        this.seatClass = seatClass;
        this.price = price;
        this.reserveStatus = false;
    }

    // Koltugu rezerve etme (bossa)
    public boolean reserve() {
        if (!reserveStatus) {
            reserveStatus = true;
            return true;
        }
        return false;
    }

    
    public void release() {
        reserveStatus = false;
    }

    // Koltuk bos mu kontrol eder
    public boolean isAvailable() {
        return !reserveStatus;
    }

    // Getter ve Setter'lar
    public String getSeatNum() {
        return seatNum;
    }

    public void setSeatNum(String seatNum) {
        this.seatNum = seatNum;
    }

    public SeatClass getSeatClass() {
        return seatClass;
    }

    public void setSeatClass(SeatClass seatClass) {
        this.seatClass = seatClass;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isReserveStatus() {
        return reserveStatus;
    }

    public void setReserveStatus(boolean reserveStatus) {
        this.reserveStatus = reserveStatus;
    }

    @Override
    public String toString() {
        return "Seat{" +
                "seatNum='" + seatNum + '\'' +
                ", seatClass=" + seatClass +
                ", price=" + price +
                ", reserved=" + reserveStatus +
                '}';
    }
}
