package com.airline.service;

import com.airline.model.*;
import com.airline.model.enums.StaffRole;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

//Dosya işlemleri - veri kaydetme ve yükleme
public class FileHandler {

    private static final String DATA_DIR = "data/";
    private static final String FLIGHTS_FILE = "flights.txt";
    private static final String RESERVATIONS_FILE = "reservations.txt";
    private static final String PASSENGERS_FILE = "passengers.txt";
    private static final String SEATS_FILE = "seats.txt";
    private static final String TICKETS_FILE = "tickets.txt";
    private static final String STAFF_FILE = "staff.txt";

    private static final String DELIMITER = "|";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ISO_LOCAL_TIME;
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public FileHandler() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

  

    // Uçuşları dosyaya kaydetme
    public void saveFlights(List<Flight> flights) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# Flight Data File - Do Not Edit Manually");
        lines.add(
                "# Format: flightNum|departureCity|arrivalCity|distance|date|departureTime|duration|planeId|planeModel");

        for (Flight flight : flights) {
            StringBuilder sb = new StringBuilder();
            sb.append(flight.getFlightNum()).append(DELIMITER);
            sb.append(flight.getRoute().getDepartureCity()).append(DELIMITER);
            sb.append(flight.getRoute().getArrivalCity()).append(DELIMITER);
            sb.append(flight.getRoute().getDistance()).append(DELIMITER);
            sb.append(flight.getDate().format(DATE_FORMAT)).append(DELIMITER);
            sb.append(flight.getDepartureTime().format(TIME_FORMAT)).append(DELIMITER);
            sb.append(flight.getDuration()).append(DELIMITER);
            sb.append(flight.getPlane().getPlaneId()).append(DELIMITER);
            sb.append(flight.getPlane().getPlaneModel());
            lines.add(sb.toString());
        }

        writeLines(DATA_DIR + FLIGHTS_FILE, lines);
    }

    // Uçuşları dosyadan yükleme
    public List<Flight> loadFlights() throws IOException {
        List<Flight> flights = new ArrayList<>();
        List<String> lines = readLines(DATA_DIR + FLIGHTS_FILE);

        for (String line : lines) {
            if (line.startsWith("#") || line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\|");
            if (parts.length >= 9) {
                String flightNum = parts[0];
                String departureCity = parts[1];
                String arrivalCity = parts[2];
                int distance = Integer.parseInt(parts[3]);
                LocalDate date = LocalDate.parse(parts[4], DATE_FORMAT);
                LocalTime departureTime = LocalTime.parse(parts[5], TIME_FORMAT);
                int duration = Integer.parseInt(parts[6]);
                String planeId = parts[7];
                String planeModel = parts[8];

                Route route = new Route(departureCity, arrivalCity, distance);
                Plane plane = new Plane(planeId, planeModel);
                Flight flight = new Flight(flightNum, route, date, departureTime, duration, plane);
                flights.add(flight);
            }
        }

        return flights;
    }

   

    // Rezervasyonları dosyaya kaydetme
    public void saveReservations(List<Reservation> reservations) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# Reservation Data File - Do Not Edit Manually");
        lines.add(
                "# Format: reservationCode|flightNum|passengerId|passengerName|passengerSurname|passengerContact|seatNum|dateOfReservation|isActive");

        for (Reservation res : reservations) {
            StringBuilder sb = new StringBuilder();
            sb.append(res.getReservationCode()).append(DELIMITER);
            sb.append(res.getFlight() != null ? res.getFlight().getFlightNum() : "").append(DELIMITER);
            sb.append(res.getPassenger() != null ? res.getPassenger().getPassengerId() : "").append(DELIMITER);
            sb.append(res.getPassenger() != null ? res.getPassenger().getName() : "").append(DELIMITER);
            sb.append(res.getPassenger() != null ? res.getPassenger().getSurname() : "").append(DELIMITER);
            sb.append(res.getPassenger() != null ? res.getPassenger().getContactInfo() : "").append(DELIMITER);
            sb.append(res.getSeat() != null ? res.getSeat().getSeatNum() : "").append(DELIMITER);
            sb.append(res.getDateOfReservation() != null ? res.getDateOfReservation().format(DATETIME_FORMAT) : "")
                    .append(DELIMITER);
            sb.append(res.isActive());
            sb.append(DELIMITER).append(res.getUserId() != null ? res.getUserId() : "");
            lines.add(sb.toString());
        }

        writeLines(DATA_DIR + RESERVATIONS_FILE, lines);
    }

    // Rezervasyonları dosyadan yükleme
    public List<ReservationData> loadReservations() throws IOException {
        List<ReservationData> reservations = new ArrayList<>();
        List<String> lines = readLines(DATA_DIR + RESERVATIONS_FILE);

        for (String line : lines) {
            if (line.startsWith("#") || line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\|");
            if (parts.length >= 9) {
                ReservationData data = new ReservationData();
                data.reservationCode = parts[0];
                data.flightNum = parts[1];
                data.passengerId = parts[2];
                data.passengerName = parts[3];
                data.passengerSurname = parts[4];
                data.passengerContact = parts[5];
                data.seatNum = parts[6];
                data.dateOfReservation = parts[7].isEmpty() ? null : LocalDateTime.parse(parts[7], DATETIME_FORMAT);
                data.isActive = Boolean.parseBoolean(parts[8]);
                if (parts.length >= 10) {
                    data.userId = parts[9];
                }
                reservations.add(data);
            }
        }

        return reservations;
    }


    public static class ReservationData {
        public String reservationCode;
        public String flightNum;
        public String passengerId;
        public String passengerName;
        public String passengerSurname;
        public String passengerContact;
        public String seatNum;
        public LocalDateTime dateOfReservation;
        public boolean isActive;
        public String userId;
    }

    public static class TicketData {
        public String ticketId;
        public String reservationCode;
        public double price;
        public int baggageAllowance;
        public String baggageId;
        public double baggageWeight;
        public double baggageExtraFee;
    }

    // Biletleri dosyaya kaydetme
    public void saveTickets(List<Ticket> tickets) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# Ticket Data File - Do Not Edit Manually");
        lines.add("# Format: ticketId|reservationCode|price|baggageAllowance|baggageId|baggageWeight|baggageExtraFee");

        for (Ticket ticket : tickets) {
            StringBuilder sb = new StringBuilder();
            sb.append(ticket.getTicketId()).append(DELIMITER);
            if (ticket.getReservation() != null) {
                sb.append(ticket.getReservation().getReservationCode()).append(DELIMITER);
            } else {
                sb.append("null").append(DELIMITER);
            }
            sb.append(ticket.getPrice()).append(DELIMITER);
            sb.append(ticket.getBaggageAllowance()).append(DELIMITER);

            if (ticket.getBaggage() != null) {
                sb.append(ticket.getBaggage().getBaggageId()).append(DELIMITER);
                sb.append(ticket.getBaggage().getWeight()).append(DELIMITER);
                sb.append(ticket.getBaggage().getExtraFee());
            } else {
                sb.append("").append(DELIMITER);
                sb.append("0.0").append(DELIMITER);
                sb.append("0.0");
            }
            lines.add(sb.toString());
        }

        writeLines(DATA_DIR + TICKETS_FILE, lines);
    }

    // Biletleri dosyadan yükleme
    public List<TicketData> loadTickets() throws IOException {
        List<TicketData> dataList = new ArrayList<>();
        if (!fileExists(DATA_DIR + TICKETS_FILE)) {
            return dataList;
        }

        List<String> lines = readLines(DATA_DIR + TICKETS_FILE);

        for (String line : lines) {
            if (line.startsWith("#") || line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\|");
            if (parts.length >= 7) {
                TicketData data = new TicketData();
                data.ticketId = parts[0];
                data.reservationCode = parts[1];
                data.price = Double.parseDouble(parts[2]);
                data.baggageAllowance = Integer.parseInt(parts[3]);

                if (parts[4].length() > 0) {
                    data.baggageId = parts[4];
                    data.baggageWeight = Double.parseDouble(parts[5]);
                    data.baggageExtraFee = Double.parseDouble(parts[6]);
                }

                dataList.add(data);
            }
        }
        return dataList;
    }


    // Yolcuları dosyaya kaydetme
    public void savePassengers(List<Passenger> passengers) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# Passenger Data File - Do Not Edit Manually");
        lines.add("# Format: passengerId|name|surname|contactInfo");

        for (Passenger passenger : passengers) {
            StringBuilder sb = new StringBuilder();
            sb.append(passenger.getPassengerId()).append(DELIMITER);
            sb.append(passenger.getName()).append(DELIMITER);
            sb.append(passenger.getSurname()).append(DELIMITER);
            sb.append(passenger.getContactInfo());
            lines.add(sb.toString());
        }

        writeLines(DATA_DIR + PASSENGERS_FILE, lines);
    }

    // Yolcuları dosyadan yükleme
    public List<Passenger> loadPassengers() throws IOException {
        List<Passenger> passengers = new ArrayList<>();
        List<String> lines = readLines(DATA_DIR + PASSENGERS_FILE);

        for (String line : lines) {
            if (line.startsWith("#") || line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\|");
            if (parts.length >= 4) {
                Passenger passenger = new Passenger(parts[0], parts[1], parts[2], parts[3]);
                passengers.add(passenger);
            }
        }

        return passengers;
    }


    // Koltuk durumlarını dosyaya kaydetme
    public void saveSeatStatus(String flightNum, Map<String, Boolean> seats) throws IOException {
        Map<String, Map<String, Boolean>> allSeatData = loadAllSeatStatus();
        allSeatData.put(flightNum, seats);

        List<String> lines = new ArrayList<>();
        lines.add("# Seat Status Data File - Do Not Edit Manually");
        lines.add("# Format: flightNum|seatNum|isReserved");

        List<String> sortedFlights = new ArrayList<>(allSeatData.keySet());
        Collections.sort(sortedFlights);

        for (String flight : sortedFlights) {
            Map<String, Boolean> seatData = allSeatData.get(flight);

            List<String> sortedSeats = new ArrayList<>(seatData.keySet());
            sortedSeats.sort((s1, s2) -> {
                int row1 = Integer.parseInt(s1.replaceAll("[A-Z]", ""));
                int row2 = Integer.parseInt(s2.replaceAll("[A-Z]", ""));
                String letter1 = s1.replaceAll("[0-9]", "");
                String letter2 = s2.replaceAll("[0-9]", "");

                if (row1 != row2) {
                    return Integer.compare(row1, row2);
                }
                return letter1.compareTo(letter2);
            });

            for (String seatNum : sortedSeats) {
                StringBuilder sb = new StringBuilder();
                sb.append(flight).append(DELIMITER);
                sb.append(seatNum).append(DELIMITER);
                sb.append(seatData.get(seatNum));
                lines.add(sb.toString());
            }
        }

        writeLines(DATA_DIR + SEATS_FILE, lines);
    }

    // Tüm koltuk durumlarını dosyadan yükleme
    public Map<String, Map<String, Boolean>> loadAllSeatStatus() throws IOException {
        Map<String, Map<String, Boolean>> allSeatData = new HashMap<>();
        List<String> lines = readLines(DATA_DIR + SEATS_FILE);

        for (String line : lines) {
            if (line.startsWith("#") || line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\|");
            if (parts.length >= 3) {
                String flightNum = parts[0];
                String seatNum = parts[1];
                boolean isReserved = Boolean.parseBoolean(parts[2]);

                allSeatData.computeIfAbsent(flightNum, k -> new HashMap<>())
                        .put(seatNum, isReserved);
            }
        }

        return allSeatData;
    }

    // Belirli uçuşun koltuk durumlarını yükleme
    public Map<String, Boolean> loadSeatStatus(String flightNum) throws IOException {
        Map<String, Map<String, Boolean>> allData = loadAllSeatStatus();
        return allData.getOrDefault(flightNum, new HashMap<>());
    }

    private void writeLines(String filepath, List<String> lines) throws IOException {
        Path path = Paths.get(filepath);
        Files.write(path, lines);
    }

    private List<String> readLines(String filepath) throws IOException {
        Path path = Paths.get(filepath);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        return Files.readAllLines(path);
    }

    public boolean fileExists(String filename) {
        return Files.exists(Paths.get(DATA_DIR + filename));
    }

    public boolean hasFlightsData() {
        return fileExists(FLIGHTS_FILE);
    }

    public boolean hasReservationsData() {
        return fileExists(RESERVATIONS_FILE);
    }

    public boolean deleteFile(String filename) {
        try {
            return Files.deleteIfExists(Paths.get(DATA_DIR + filename));
        } catch (IOException e) {
            return false;
        }
    }

    public String getDataDirectory() {
        return DATA_DIR;
    }

    // Personeli dosyaya kaydetme
    public void saveStaff(List<Staff> staffList) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# Staff Data File - Do Not Edit Manually");
        lines.add("# Format: staffId|name|surname|email|phone|password|role|hireDate|isActive");

        for (Staff staff : staffList) {
            StringBuilder sb = new StringBuilder();
            sb.append(staff.getStaffId()).append(DELIMITER);
            sb.append(staff.getName()).append(DELIMITER);
            sb.append(staff.getSurname()).append(DELIMITER);
            sb.append(staff.getEmail()).append(DELIMITER);
            sb.append(staff.getPhone()).append(DELIMITER);
            sb.append(staff.getPassword() != null ? staff.getPassword() : "").append(DELIMITER);
            sb.append(staff.getRole().name()).append(DELIMITER);
            sb.append(staff.getHireDate().format(DATE_FORMAT)).append(DELIMITER);
            sb.append(staff.isActive());
            lines.add(sb.toString());
        }

        writeLines(DATA_DIR + STAFF_FILE, lines);
    }

    // Personeli dosyadan yükleme
    public List<Staff> loadStaff() throws IOException {
        List<Staff> staffList = new ArrayList<>();
        if (!fileExists(STAFF_FILE)) {
            return staffList;
        }

        List<String> lines = readLines(DATA_DIR + STAFF_FILE);

        for (String line : lines) {
            if (line.startsWith("#") || line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\|");
            if (parts.length >= 9) {
                String staffId = parts[0];
                String name = parts[1];
                String surname = parts[2];
                String email = parts[3];
                String phone = parts[4];
                String password = parts[5];
                StaffRole role = StaffRole.valueOf(parts[6]);
                LocalDate hireDate = LocalDate.parse(parts[7], DATE_FORMAT);
                boolean isActive = Boolean.parseBoolean(parts[8]);

                Staff staff = new Staff(staffId, name, surname, email, phone, password, role, hireDate, isActive);
                staffList.add(staff);
            } else if (parts.length >= 8) {
                String staffId = parts[0];
                String name = parts[1];
                String surname = parts[2];
                String email = parts[3];
                String phone = parts[4];
                StaffRole role = StaffRole.valueOf(parts[5]);
                LocalDate hireDate = LocalDate.parse(parts[6], DATE_FORMAT);
                boolean isActive = Boolean.parseBoolean(parts[7]);

                Staff staff = new Staff(staffId, name, surname, email, phone, "staff123", role, hireDate, isActive);
                staffList.add(staff);
            }
        }

        return staffList;
    }

    public boolean hasStaffData() {
        return fileExists(STAFF_FILE);
    }

    private static final String USERS_FILE = "users.txt";

    // Kullanıcıları dosyaya kaydetme
    public void saveUsers(List<User> userList) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# User Data File - Do Not Edit Manually");
        lines.add("# Format: userId|username|password|fullName|email|registrationDate");

        for (User user : userList) {
            StringBuilder sb = new StringBuilder();
            sb.append(user.getUserId()).append(DELIMITER);
            sb.append(user.getUsername()).append(DELIMITER);
            sb.append(user.getPassword()).append(DELIMITER);
            sb.append(user.getFullName()).append(DELIMITER);
            sb.append(user.getEmail()).append(DELIMITER);
            sb.append(user.getRegistrationDate().format(DATE_FORMAT));
            lines.add(sb.toString());
        }

        writeLines(DATA_DIR + USERS_FILE, lines);
    }

    // Kullanıcıları dosyadan yükleme
    public List<User> loadUsers() throws IOException {
        List<User> userList = new ArrayList<>();
        if (!fileExists(USERS_FILE)) {
            return userList;
        }

        List<String> lines = readLines(DATA_DIR + USERS_FILE);

        for (String line : lines) {
            if (line.startsWith("#") || line.trim().isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\|");
            if (parts.length >= 6) {
                String userId = parts[0];
                String username = parts[1];
                String password = parts[2];
                String fullName = parts[3];
                String email = parts[4];
                LocalDate registrationDate = LocalDate.parse(parts[5], DATE_FORMAT);

                User user = new User(userId, username, password, fullName, email, registrationDate);
                userList.add(user);
            }
        }

        return userList;
    }

    public boolean hasUsersData() {
        return fileExists(USERS_FILE);
    }
}
