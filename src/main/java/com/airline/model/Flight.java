package com.airline.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Ucus bilgilerini(tarih,saat,rota ve ucak bilgisi) tutan sinif
public class Flight implements Serializable {
    private static final long serialVersionUID = 1L;

    private String flightNum;
    private Route route;
    private LocalDate date;
    private LocalTime departureTime;
    private int duration; // dakika cinsinden
    private Plane plane;

    public Flight() {
    }

    public Flight(String flightNum, Route route, LocalDate date, LocalTime departureTime, int duration, Plane plane) {
        this.flightNum = flightNum;
        this.route = route;
        this.date = date;
        this.departureTime = departureTime;
        this.duration = duration;
        this.plane = plane;
    }

    // Varis saatini hesaplama
    public LocalTime getArrivalTime() {
        return departureTime.plusMinutes(duration);
    }

    // Kalkis tarih ve saati
    public LocalDateTime getDepartureDateTime() {
        return LocalDateTime.of(date, departureTime);
    }

    //Varis tarih ve saati
    public LocalDateTime getArrivalDateTime() {
        return getDepartureDateTime().plusMinutes(duration);
    }

    // Bos koltuk sayisi
    public int getAvailableSeatCount() {
        if (plane == null)
            return 0;
        return plane.getAvailableSeatCount();
    }

    // Ucus kalkti mi kontrol
    public boolean hasDeparted() {
        return LocalDateTime.now().isAfter(getDepartureDateTime());
    }

    // Formatli sure ("2s 30dk" gibi)
    public String getFormattedDuration() {
        int hours = duration / 60;
        int minutes = duration % 60;
        if (hours > 0 && minutes > 0) {
            return hours + "h " + minutes + "m";
        } else if (hours > 0) {
            return hours + "h";
        } else {
            return minutes + "m";
        }
    }

    // Getter ve Setter'lar
    public String getFlightNum() {
        return flightNum;
    }

    public void setFlightNum(String flightNum) {
        this.flightNum = flightNum;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public Plane getPlane() {
        return plane;
    }

    public void setPlane(Plane plane) {
        this.plane = plane;
    }

    // Rota bilgisi getter'lari
    public String getDeparturePlace() {
        return route != null ? route.getDepartureCity() : null;
    }

    public String getArrivalPlace() {
        return route != null ? route.getArrivalCity() : null;
    }

    @Override
    public String toString() {
        return "Flight{" +
                "flightNum='" + flightNum + '\'' +
                ", route=" + route +
                ", date=" + date +
                ", departureTime=" + departureTime +
                ", duration=" + getFormattedDuration() +
                ", availableSeats=" + getAvailableSeatCount() +
                '}';
    }
}
