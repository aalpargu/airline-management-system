package com.airline.service;

import com.airline.model.*;
import com.airline.model.enums.SeatClass;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

//Fiyat hesaplama testleri
@DisplayName("CalculatePrice Tests")
class CalculatePriceTest {

    private CalculatePrice calculator;

    @BeforeEach
    void setUp() {
        calculator = new CalculatePrice();
    }

    // Test 1: Ekonomi sınıfı fiyatı
    @Test
    @DisplayName("Test 1: Economy class should have base price of 100.0")
    void testEconomyClassPrice() {
        Seat economySeat = new Seat("15A", SeatClass.ECONOMY, 100.0);
        double price = calculator.calculateSeatPrice(economySeat);
        assertEquals(100.0, price, "Economy class price should be 100.0");
    }

    // Test 2: Business sınıfı fiyatı
    @Test
    @DisplayName("Test 2: Business class should have 2.5x multiplier (250.0)")
    void testBusinessClassPrice() {
        Seat businessSeat = new Seat("1A", SeatClass.BUSINESS, 250.0);
        double price = calculator.calculateSeatPrice(businessSeat);
        assertEquals(250.0, price, "Business class price should be 250.0 (100 * 2.5)");
    }

    // Test 3: Sınıf enum'una göre fiyat
    @ParameterizedTest
    @DisplayName("Test 3: Price calculation by SeatClass enum")
    @CsvSource({
            "ECONOMY, 100.0",
            "BUSINESS, 250.0"
    })
    void testPriceByClassEnum(SeatClass seatClass, double expectedPrice) {
        double price = calculator.calculatePriceByClass(seatClass);
        assertEquals(expectedPrice, price,
                String.format("%s class should have price %.2f", seatClass, expectedPrice));
    }

    // Test 4: Rota mesafesine göre taban fiyat
    @Test
    @DisplayName("Test 4: Base price calculated from route distance")
    void testBasePriceFromRouteDistance() {
        Route route = new Route("Istanbul", "London", 1500);
        double price = calculator.calculateBasePrice(route);
        assertEquals(150.0, price, "1500 km route should give base price of 150.0");
    }

    // Test 5: Minimum taban fiyat
    @Test
    @DisplayName("Test 5: Short route should use minimum base price of 100.0")
    void testMinimumBasePrice() {
        Route shortRoute = new Route("Istanbul", "Ankara", 500);
        double price = calculator.calculateBasePrice(shortRoute);
        assertEquals(100.0, price, "Short routes should use minimum base price of 100.0");
    }

    // Test 6: Toplam fiyat hesaplama
    @Test
    @DisplayName("Test 6: Total price combines route distance and seat class")
    void testTotalPriceCalculation() {
        Route route = new Route("Istanbul", "London", 2000);
        Plane plane = new Plane("P1", "Boeing 737");
        Seat businessSeat = new Seat("1A", SeatClass.BUSINESS, 250.0);
        Flight flight = new Flight("TK1", route, LocalDate.now(), LocalTime.of(10, 0), 180, plane);
        double price = calculator.calculateTotalPrice(flight, businessSeat);
        assertEquals(500.0, price, "Total price should be base * class multiplier");
    }

    // Test 7: İndirim uygulaması
    @Test
    @DisplayName("Test 7: Discount percentage correctly applied")
    void testDiscountApplication() {
        double originalPrice = 200.0;
        double discountPercentage = 20.0;
        double discountedPrice = calculator.applyDiscount(originalPrice, discountPercentage);
        assertEquals(160.0, discountedPrice, "20% discount on 200.0 should give 160.0");
    }

    // Test 8: Geçersiz indirim hatası
    @Test
    @DisplayName("Test 8: Invalid discount percentage throws exception")
    void testInvalidDiscountThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.applyDiscount(100.0, 150.0);
        }, "Discount over 100% should throw IllegalArgumentException");

        assertThrows(IllegalArgumentException.class, () -> {
            calculator.applyDiscount(100.0, -10.0);
        }, "Negative discount should throw IllegalArgumentException");
    }

    // Test 9: Bagaj ücreti hesaplama
    @Test
    @DisplayName("Test 9: Baggage fee calculated for excess weight")
    void testBaggageFeeCalculation() {
        Baggage baggage = new Baggage("B1", 25.0);
        int allowance = 20;
        double fee = calculator.calculateBaggageFee(baggage, allowance);
        assertEquals(25.0, fee, "5 kg excess should cost 25.0");
    }

    // Test 10: Limit dahilinde bagaj ücreti yok
    @Test
    @DisplayName("Test 10: No baggage fee when within allowance")
    void testNoBaggageFeeWithinAllowance() {
        Baggage baggage = new Baggage("B1", 18.0);
        int allowance = 20;
        double fee = calculator.calculateBaggageFee(baggage, allowance);
        assertEquals(0.0, fee, "No excess weight should have no fee");
    }

    // Test 11: Null rota işleme
    @Test
    @DisplayName("Test 11: Null route returns default base price")
    void testNullRouteHandling() {
        double price = calculator.calculateBasePrice(null);
        assertEquals(100.0, price, "Null route should return default base price");
    }

    // Test 12: Null koltuk işleme
    @Test
    @DisplayName("Test 12: Null seat returns economy base price")
    void testNullSeatHandling() {
        double price = calculator.calculateSeatPrice(null);
        assertEquals(100.0, price, "Null seat should return economy base price");
    }
}
