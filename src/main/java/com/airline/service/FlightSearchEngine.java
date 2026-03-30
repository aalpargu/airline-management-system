package com.airline.service;

import com.airline.model.Flight;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Ucus arama kısmı(Rota, tarih ve musaitlik)
public class FlightSearchEngine {

    private List<Flight> flights;

    public FlightSearchEngine() {
        this.flights = new ArrayList<>();
    }

    public FlightSearchEngine(List<Flight> flights) {
        this.flights = flights != null ? new ArrayList<>(flights) : new ArrayList<>();
    }

    // Ucus listesini ayarlar
    public void setFlights(List<Flight> flights) {
        this.flights = flights != null ? new ArrayList<>(flights) : new ArrayList<>();
    }

    // Rotaya gore arama yapar
    public List<Flight> searchByRoute(String departureCity, String arrivalCity) {
        if (departureCity == null || arrivalCity == null) {
            return new ArrayList<>();
        }
        return flights.stream()
                .filter(f -> f.getRoute() != null)
                .filter(f -> f.getRoute().getDepartureCity().equalsIgnoreCase(departureCity))
                .filter(f -> f.getRoute().getArrivalCity().equalsIgnoreCase(arrivalCity))
                .collect(Collectors.toList());
    }

    // Tarihe gore arama yapma
    public List<Flight> searchByDate(LocalDate date) {
        if (date == null) {
            return new ArrayList<>();
        }
        return flights.stream()
                .filter(f -> f.getDate() != null)
                .filter(f -> f.getDate().equals(date))
                .collect(Collectors.toList());
    }

    // Rota ve tarihe gore arama yapar
    public List<Flight> searchByRouteAndDate(String departureCity, String arrivalCity, LocalDate date) {
        return searchByRoute(departureCity, arrivalCity).stream()
                .filter(f -> f.getDate() != null && f.getDate().equals(date))
                .collect(Collectors.toList());
    }

    // Bos koltugu olan ucuslari filtreler
    public List<Flight> filterAvailableFlights(List<Flight> flightList) {
        if (flightList == null) {
            return new ArrayList<>();
        }
        return flightList.stream()
                .filter(f -> f.getAvailableSeatCount() > 0)
                .collect(Collectors.toList());
    }

    // Henuz kalkmamis ucuslari filtreler
    public List<Flight> filterNotDeparted(List<Flight> flightList) {
        if (flightList == null) {
            return new ArrayList<>();
        }
        LocalDateTime now = LocalDateTime.now();
        return flightList.stream()
                .filter(f -> f.getDepartureDateTime() != null)
                .filter(f -> f.getDepartureDateTime().isAfter(now))
                .collect(Collectors.toList());
    }

    // Uygun ve kalkmamis ucuslari arar
    public List<Flight> searchAvailableFlights(String departureCity, String arrivalCity, LocalDate date) {
        List<Flight> matchingFlights = searchByRouteAndDate(departureCity, arrivalCity, date);
        List<Flight> notDeparted = filterNotDeparted(matchingFlights);
        return filterAvailableFlights(notDeparted);
    }

    // Bir sehirden kalkan ucuslar
    public List<Flight> getFlightsFromCity(String departureCity) {
        if (departureCity == null) {
            return new ArrayList<>();
        }
        return flights.stream()
                .filter(f -> f.getRoute() != null)
                .filter(f -> f.getRoute().getDepartureCity().equalsIgnoreCase(departureCity))
                .collect(Collectors.toList());
    }

    // Bir sehire giden ucuslar
    public List<Flight> getFlightsToCity(String arrivalCity) {
        if (arrivalCity == null) {
            return new ArrayList<>();
        }
        return flights.stream()
                .filter(f -> f.getRoute() != null)
                .filter(f -> f.getRoute().getArrivalCity().equalsIgnoreCase(arrivalCity))
                .collect(Collectors.toList());
    }
}
