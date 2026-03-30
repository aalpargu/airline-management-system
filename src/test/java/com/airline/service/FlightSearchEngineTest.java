package com.airline.service;

import com.airline.model.*;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

//Uçuş arama motoru testleri
@DisplayName("FlightSearchEngine Tests")
class FlightSearchEngineTest {

    private FlightSearchEngine searchEngine;
    private List<Flight> testFlights;

    @BeforeEach
    void setUp() {
        searchEngine = new FlightSearchEngine();
        testFlights = createTestFlights();
        searchEngine.setFlights(testFlights);
    }

    // Test uçuşlarını oluşturma
    private List<Flight> createTestFlights() {
        List<Flight> flights = new ArrayList<>();

        Route route1 = new Route("Istanbul", "London", 2000);
        Plane plane1 = new Plane("P1", "Boeing 737");
        Flight flight1 = new Flight("TK1001", route1,
                LocalDate.now().plusDays(1), LocalTime.of(10, 0), 180, plane1);
        flights.add(flight1);

        Route route2 = new Route("Istanbul", "London", 2000);
        Plane plane2 = new Plane("P2", "Airbus A320");
        Flight flight2 = new Flight("TK1002", route2,
                LocalDate.now(), LocalTime.of(6, 0), 180, plane2);
        flights.add(flight2);

        Route route3 = new Route("Istanbul", "Paris", 1800);
        Plane plane3 = new Plane("P3", "Boeing 737");
        Flight flight3 = new Flight("TK1003", route3,
                LocalDate.now().plusDays(1), LocalTime.of(14, 0), 150, plane3);
        flights.add(flight3);

        Route route4 = new Route("Ankara", "Berlin", 2200);
        Plane plane4 = new Plane("P4", "Airbus A321");
        Flight flight4 = new Flight("TK1004", route4,
                LocalDate.now().plusDays(2), LocalTime.of(8, 0), 200, plane4);
        flights.add(flight4);

        Route route5 = new Route("Istanbul", "London", 2000);
        Plane plane5 = new Plane("P5", "Boeing 737");
        for (Seat seat : plane5.getAllSeats()) {
            seat.reserve();
        }
        Flight flight5 = new Flight("TK1005", route5,
                LocalDate.now().plusDays(1), LocalTime.of(16, 0), 180, plane5);
        flights.add(flight5);

        return flights;
    }

    // Test 1: Rotaya göre arama
    @Test
    @DisplayName("Test 1: Search flights by departure and arrival cities")
    void testSearchByRoute() {
        List<Flight> results = searchEngine.searchByRoute("Istanbul", "London");
        assertEquals(3, results.size(), "Should find 3 Istanbul -> London flights");
        assertTrue(results.stream().allMatch(f -> f.getRoute().getDepartureCity().equalsIgnoreCase("Istanbul") &&
                f.getRoute().getArrivalCity().equalsIgnoreCase("London")),
                "All results should match the route");
    }

    // Test 2: Büyük/küçük harf duyarsız arama
    @Test
    @DisplayName("Test 2: Search should be case-insensitive")
    void testSearchByRouteCaseInsensitive() {
        List<Flight> results = searchEngine.searchByRoute("ISTANBUL", "LONDON");
        assertEquals(3, results.size(), "Case-insensitive search should work");
    }

    // Test 3: Tarihe göre arama
    @Test
    @DisplayName("Test 3: Search flights by date")
    void testSearchByDate() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Flight> results = searchEngine.searchByDate(tomorrow);
        assertEquals(3, results.size(), "Should find 3 flights for tomorrow");
    }

    // Test 4: Rota ve tarihe göre arama
    @Test
    @DisplayName("Test 4: Search flights by route and date")
    void testSearchByRouteAndDate() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Flight> results = searchEngine.searchByRouteAndDate("Istanbul", "London", tomorrow);
        assertEquals(2, results.size(), "Should find 2 Istanbul -> London flights for tomorrow");
    }

    // Test 5: Kalkmış uçuşları filtreleme
    @Test
    @DisplayName("Test 5: Filter out departed flights")
    void testFilterNotDeparted() {
        List<Flight> notDeparted = searchEngine.filterNotDeparted(testFlights);
        assertTrue(notDeparted.stream().noneMatch(f -> f.getDepartureDateTime().isBefore(LocalDateTime.now())),
                "All results should be future flights");
    }

    // Test 6: Müsait uçuşları filtreleme
    @Test
    @DisplayName("Test 6: Filter flights with available seats")
    void testFilterAvailableFlights() {
        List<Flight> available = searchEngine.filterAvailableFlights(testFlights);
        assertEquals(4, available.size(), "Should find 4 flights with available seats");
        assertTrue(available.stream().noneMatch(f -> f.getFlightNum().equals("TK1005")),
                "Fully booked flight should not be included");
    }

    // Test 7: Geçersiz rota için boş sonuç
    @Test
    @DisplayName("Test 7: Return empty list for non-existent route")
    void testNoResultsForInvalidRoute() {
        List<Flight> results = searchEngine.searchByRoute("Tokyo", "Sydney");
        assertTrue(results.isEmpty(), "Should return empty list for non-existent route");
    }

    // Test 8: Şehirden kalkan uçuşlar
    @Test
    @DisplayName("Test 8: Get all flights from a departure city")
    void testGetFlightsFromCity() {
        List<Flight> results = searchEngine.getFlightsFromCity("Istanbul");
        assertEquals(4, results.size(), "Should find 4 flights from Istanbul");
    }

    // Test 9: Şehire giden uçuşlar
    @Test
    @DisplayName("Test 9: Get all flights to an arrival city")
    void testGetFlightsToCity() {
        List<Flight> results = searchEngine.getFlightsToCity("London");
        assertEquals(3, results.size(), "Should find 3 flights to London");
    }

    // Test 10: Kombine arama
    @Test
    @DisplayName("Test 10: Search available, non-departed flights by route and date")
    void testSearchAvailableFlights() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Flight> results = searchEngine.searchAvailableFlights("Istanbul", "London", tomorrow);
        assertEquals(1, results.size(), "Should find 1 available Istanbul -> London flight for tomorrow");
        assertEquals("TK1001", results.get(0).getFlightNum());
    }

    // Test 11: Null parametre işleme
    @Test
    @DisplayName("Test 11: Null parameters return empty list")
    void testNullParametersHandling() {
        assertTrue(searchEngine.searchByRoute(null, "London").isEmpty());
        assertTrue(searchEngine.searchByRoute("Istanbul", null).isEmpty());
        assertTrue(searchEngine.searchByDate(null).isEmpty());
        assertTrue(searchEngine.filterNotDeparted(null).isEmpty());
        assertTrue(searchEngine.filterAvailableFlights(null).isEmpty());
    }
}
