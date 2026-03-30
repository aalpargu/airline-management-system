package com.airline.service;

import com.airline.model.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.airline.model.enums.StaffRole;

//Paylaşımlı veri servisi 
public class SharedDataService {

    private static SharedDataService instance;

    private FlightManager flightManager;
    private FlightSearchEngine searchEngine;
    private ReservationManager reservationManager;
    private SeatManager seatManager;
    private TicketManager ticketManager;
    private StaffManager staffManager;
    private UserManager userManager;
    private FileHandler fileHandler;
    private boolean initialized = false;

    private SharedDataService() {
        this.flightManager = new FlightManager();
        this.searchEngine = new FlightSearchEngine();
        this.reservationManager = new ReservationManager();
        this.seatManager = new SeatManager();
        this.ticketManager = new TicketManager();
        this.staffManager = new StaffManager();
        this.userManager = new UserManager();
        this.fileHandler = new FileHandler();
    }

    
    public static synchronized SharedDataService getInstance() {
        if (instance == null) {
            instance = new SharedDataService();
        }
        return instance;
    }

    // Verileri başlatma
    public void initializeSampleData() {
        if (initialized) {
            return;
        }

        if (loadDataFromFiles()) {
            System.out.println("Data loaded from files successfully.");
            initialized = true;
            return;
        }

        System.out.println("No data files found. Creating sample data...");
        createSampleData();
        saveDataToFiles();

        initialized = true;
    }

    // Verileri Dosyadan Yükleme
    public boolean loadDataFromFiles() {
        try {
            if (!fileHandler.hasFlightsData()) {
                return false;
            }

            flightManager.clearAll();
            reservationManager.clearAll();
            ticketManager.clearAll();
            staffManager.clearAll();
            userManager.clearAll();

            // Uçuşları yükleme
            List<Flight> flights = fileHandler.loadFlights();
            for (Flight flight : flights) {
                flightManager.addFlight(flight);
            }

            // Koltuk durumlarını yükleme ve uçaklara uygulama
            Map<String, Map<String, Boolean>> allSeatStatus = fileHandler.loadAllSeatStatus();
            for (Flight flight : flights) {
                Map<String, Boolean> seatStatus = allSeatStatus.get(flight.getFlightNum());
                if (seatStatus != null && flight.getPlane() != null) {
                    for (Map.Entry<String, Boolean> entry : seatStatus.entrySet()) {
                        Seat seat = flight.getPlane().getSeat(entry.getKey());
                        if (seat != null && entry.getValue()) {
                            seat.reserve();
                        }
                    }
                }
            }

            // Rezervasyonları yükleme ve uçuşlarla ilişkilendirme
            if (fileHandler.hasReservationsData()) {
                List<FileHandler.ReservationData> reservationDataList = fileHandler.loadReservations();
                for (FileHandler.ReservationData data : reservationDataList) {
                    Flight flight = flightManager.getFlightByNumber(data.flightNum).orElse(null);
                    if (flight != null) {
                        Passenger passenger = new Passenger(
                                data.passengerId,
                                data.passengerName,
                                data.passengerSurname,
                                data.passengerContact);

                        Seat seat = flight.getPlane() != null ? flight.getPlane().getSeat(data.seatNum) : null;

                        Reservation reservation = new Reservation(
                                data.reservationCode,
                                flight,
                                passenger,
                                seat,
                                data.dateOfReservation);
                        reservation.setActive(data.isActive);
                        reservation.setUserId(data.userId);

                        reservationManager.addReservation(reservation);
                    }
                }
            }

            // Biletleri yükleme
            List<FileHandler.TicketData> ticketDataList = fileHandler.loadTickets();
            for (FileHandler.TicketData data : ticketDataList) {
                Reservation reservation = reservationManager.getAllReservations().stream()
                        .filter(r -> r.getReservationCode().equals(data.reservationCode))
                        .findFirst().orElse(null);

                if (reservation != null) {
                    Ticket ticket = new Ticket(data.ticketId, reservation, data.price, data.baggageAllowance);
                    if (data.baggageId != null) {
                        Baggage baggage = new Baggage(data.baggageId, data.baggageWeight);
                        baggage.setExtraFee(data.baggageExtraFee);
                        ticket.setBaggage(baggage);
                    }
                    ticketManager.addTicket(ticket);
                }
            }

            // Personeli yükleme
            if (fileHandler.hasStaffData()) {
                List<Staff> staffList = fileHandler.loadStaff();
                for (Staff staff : staffList) {
                    staffManager.addStaff(staff);
                }
            } else {
                createSampleStaff();
            }

            // Kullanıcıları yükleme
            if (fileHandler.hasUsersData()) {
                List<User> usersList = fileHandler.loadUsers();
                for (User user : usersList) {
                    userManager.registerUser(user);
                }
            }

            refreshSearchEngine();
            return true;

        } catch (IOException e) {
            System.err.println("Error loading data from files: " + e.getMessage());
            return false;
        }
    }

    // Tüm verileri dosyalara kaydetme
    public void saveDataToFiles() {
        try {
            fileHandler.saveFlights(flightManager.getAllFlights());

            for (Flight flight : flightManager.getAllFlights()) {
                if (flight.getPlane() != null) {
                    Map<String, Boolean> seatStatus = new HashMap<>();
                    for (Seat seat : flight.getPlane().getAllSeats()) {
                        seatStatus.put(seat.getSeatNum(), seat.isReserveStatus());
                    }
                    fileHandler.saveSeatStatus(flight.getFlightNum(), seatStatus);
                }
            }

            fileHandler.saveReservations(reservationManager.getAllReservations());
            fileHandler.saveTickets(ticketManager.getAllTickets());
            fileHandler.saveStaff(staffManager.getAllStaff());
            fileHandler.saveUsers(userManager.getAllUsers());

            System.out.println("Data saved to files successfully.");

        } catch (IOException e) {
            System.err.println("Error saving data to files: " + e.getMessage());
        }
    }

    // Örnek veri oluşturma
    private void createSampleData() {
        Route route1 = new Route("Istanbul", "London", 2000);
        Plane plane1 = new Plane("TC-JVA", "Boeing 737");
        Flight flight1 = new Flight("TK1001", route1, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), 180, plane1);

        Route route2 = new Route("Istanbul", "Paris", 1800);
        Plane plane2 = new Plane("TC-JVB", "Airbus A320");
        Flight flight2 = new Flight("TK1002", route2, LocalDate.now().plusDays(1),
                LocalTime.of(14, 30), 150, plane2);

        Route route3 = new Route("Ankara", "Berlin", 2200);
        Plane plane3 = new Plane("TC-JVC", "Boeing 777");
        Flight flight3 = new Flight("TK1003", route3, LocalDate.now().plusDays(2),
                LocalTime.of(8, 0), 200, plane3);

        Route route4 = new Route("Istanbul", "Dubai", 3000);
        Plane plane4 = new Plane("TC-JVD", "Airbus A350");
        Flight flight4 = new Flight("TK1004", route4, LocalDate.now().plusDays(3),
                LocalTime.of(16, 0), 240, plane4);

        Route route5 = new Route("Izmir", "Amsterdam", 2500);
        Plane plane5 = new Plane("TC-JVE", "Boeing 787");
        Flight flight5 = new Flight("TK1005", route5, LocalDate.now().plusDays(2),
                LocalTime.of(11, 30), 210, plane5);

        flightManager.addFlight(flight1);
        flightManager.addFlight(flight2);
        flightManager.addFlight(flight3);
        flightManager.addFlight(flight4);
        flightManager.addFlight(flight5);

        createSampleStaff();
        refreshSearchEngine();
    }

    // Örnek personel oluşturma
    private void createSampleStaff() {
        staffManager.addStaff(new Staff("S000", "Admin", "User", "admin@airline.com",
                "+90 555 000 0000", "admin", StaffRole.MANAGER, LocalDate.of(2019, 1, 1), true));

        staffManager.addStaff(new Staff("S001", "Ahmet", "Yılmaz", "ahmet@airline.com",
                "+90 555 111 2233", "admin123", StaffRole.MANAGER, LocalDate.of(2020, 1, 15), true));
        staffManager.addStaff(new Staff("S002", "Ayşe", "Demir", "ayse@airline.com",
                "+90 555 222 3344", "staff123", StaffRole.BOOKING_AGENT, LocalDate.of(2021, 3, 10), true));
        staffManager.addStaff(new Staff("S003", "Mehmet", "Kaya", "mehmet@airline.com",
                "+90 555 333 4455", "staff123", StaffRole.CUSTOMER_SERVICE, LocalDate.of(2022, 6, 1), true));
        staffManager.addStaff(new Staff("S004", "Zeynep", "Öztürk", "zeynep@airline.com",
                "+90 555 444 5566", "staff123", StaffRole.GROUND_STAFF, LocalDate.of(2023, 9, 20), true));
    }

    // Arama motorunu güncel uçuş verileriyle yenileme
    public void refreshSearchEngine() {
        searchEngine.setFlights(flightManager.getAllFlights());
    }

    // Koltuk durumlarını dosyadan yenileme
    public void refreshSeatStatusFromFile() {
        try {
            Map<String, Map<String, Boolean>> allSeatStatus = fileHandler.loadAllSeatStatus();
            for (Flight flight : flightManager.getAllFlights()) {
                Map<String, Boolean> seatStatus = allSeatStatus.get(flight.getFlightNum());
                if (seatStatus != null && flight.getPlane() != null) {
                    for (Seat seat : flight.getPlane().getAllSeats()) {
                        seat.release();
                    }
                    for (Map.Entry<String, Boolean> entry : seatStatus.entrySet()) {
                        Seat seat = flight.getPlane().getSeat(entry.getKey());
                        if (seat != null && entry.getValue()) {
                            seat.reserve();
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error refreshing seat status from file: " + e.getMessage());
        }
    }

    public FlightManager getFlightManager() {
        return flightManager;
    }

    public FlightSearchEngine getSearchEngine() {
        return searchEngine;
    }

    public ReservationManager getReservationManager() {
        return reservationManager;
    }

    public SeatManager getSeatManager() {
        return seatManager;
    }

    public TicketManager getTicketManager() {
        return ticketManager;
    }

    public FileHandler getFileHandler() {
        return fileHandler;
    }

    public StaffManager getStaffManager() {
        return staffManager;
    }

    public UserManager getUserManager() {
        return userManager;
    }

    // Servisi sıfırlama
    public static void reset() {
        instance = null;
    }
}
