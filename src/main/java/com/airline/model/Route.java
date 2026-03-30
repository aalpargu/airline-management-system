package com.airline.model;

import java.io.Serializable;

// Ucus rotasi (kalkis, varis, mesafe) bilgilerini tutar
public class Route implements Serializable {
    private static final long serialVersionUID = 1L;

    private String departureCity;
    private String arrivalCity;
    private int distance; // kilometre cinsinden

    public Route() {
    }

    public Route(String departureCity, String arrivalCity, int distance) {
        this.departureCity = departureCity;
        this.arrivalCity = arrivalCity;
        this.distance = distance;
    }

    // Getters and Setters
    public String getDepartureCity() {
        return departureCity;
    }

    public void setDepartureCity(String departureCity) {
        this.departureCity = departureCity;
    }

    public String getArrivalCity() {
        return arrivalCity;
    }

    public void setArrivalCity(String arrivalCity) {
        this.arrivalCity = arrivalCity;
    }

    public int getDistance() {
        return distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    @Override
    public String toString() {
        return departureCity + " → " + arrivalCity + " (" + distance + " km)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Route route = (Route) o;
        return departureCity.equalsIgnoreCase(route.departureCity) &&
                arrivalCity.equalsIgnoreCase(route.arrivalCity);
    }

    @Override
    public int hashCode() {
        return departureCity.toLowerCase().hashCode() + arrivalCity.toLowerCase().hashCode();
    }
}
