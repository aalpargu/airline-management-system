package com.airline.service;

import com.airline.model.Flight;
import com.airline.model.Plane;
import com.airline.model.Route;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Ucus islemlerini yoneten sinif (ekleme, silme, guncelleme)
public class FlightManager {

    private List<Flight> flights;
    private FileHandler fileHandler;

    public FlightManager() {
        this.flights = new ArrayList<>();
        this.fileHandler = new FileHandler();
    }

    public FlightManager(FileHandler fileHandler) {
        this.flights = new ArrayList<>();
        this.fileHandler = fileHandler;
    }

   
    public boolean addFlight(Flight flight) {
        if (flight == null || flight.getFlightNum() == null) {
            return false;
        }
        // Check for duplicate flight number
        if (getFlightByNumber(flight.getFlightNum()).isPresent()) {
            return false;
        }
        flights.add(flight);
        return true;
    }

    //Gerekli detaylari alarak ucus olusturma
    public Flight createFlight(String flightNum, Route route, LocalDate date,
            LocalTime departureTime, int duration, Plane plane) {
        Flight flight = new Flight(flightNum, route, date, departureTime, duration, plane);
        if (addFlight(flight)) {
            return flight;
        }
        return null;
    }

    //Guncelleme
    public boolean updateFlight(String flightNum, Flight updatedFlight) {
        Optional<Flight> existingFlight = getFlightByNumber(flightNum);
        if (existingFlight.isEmpty()) {
            return false;
        }

        Flight flight = existingFlight.get();
        if (updatedFlight.getRoute() != null) {
            flight.setRoute(updatedFlight.getRoute());
        }
        if (updatedFlight.getDate() != null) {
            flight.setDate(updatedFlight.getDate());
        }
        if (updatedFlight.getDepartureTime() != null) {
            flight.setDepartureTime(updatedFlight.getDepartureTime());
        }
        if (updatedFlight.getDuration() > 0) {
            flight.setDuration(updatedFlight.getDuration());
        }
        if (updatedFlight.getPlane() != null) {
            flight.setPlane(updatedFlight.getPlane());
        }
        return true;
    }

    //Silme
    public boolean deleteFlight(String flightNum) {
        Optional<Flight> flight = getFlightByNumber(flightNum);
        if (flight.isPresent()) {
            flights.remove(flight.get());
            return true;
        }
        return false;
    }

    
    public Optional<Flight> getFlightByNumber(String flightNum) {
        if (flightNum == null) {
            return Optional.empty();
        }
        return flights.stream()
                .filter(f -> flightNum.equalsIgnoreCase(f.getFlightNum()))
                .findFirst();
    }

   //Tum ucuslari listeleme
    public List<Flight> getAllFlights() {
        return new ArrayList<>(flights);
    }

    
    public int getFlightCount() {
        return flights.size();
    }

    //Dosyaya kaydetme
    public void saveToFile() throws IOException {
        fileHandler.saveFlights(flights);
    }

    //Dosyadan Yukleme
    public void loadFromFile() throws IOException {
        this.flights = fileHandler.loadFlights();
    }

    
    public void clearAll() {
        flights.clear();
    }

   
    public int removeExpiredFlights() {
        int initialSize = flights.size();
        flights.removeIf(Flight::hasDeparted);
        return initialSize - flights.size();
    }

   //Ucus listesini ayarlama
    public void setFlights(List<Flight> flights) {
        this.flights = flights != null ? new ArrayList<>(flights) : new ArrayList<>();
    }
}
