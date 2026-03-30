package com.airline.service;

import com.airline.exception.SeatNotFoundException;
import com.airline.model.Plane;
import com.airline.model.Seat;
import com.airline.model.enums.SeatClass;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

//Koltuk yönetimi testleri
@DisplayName("SeatManager Tests")
class SeatManagerTest {

    private SeatManager seatManager;
    private Plane plane;

    @BeforeEach
    void setUp() {
        seatManager = new SeatManager();
        plane = new Plane("P1", "Boeing 737", 30);
    }

    // Test 1: Başlangıç boş koltuk sayısı
    @Test
    @DisplayName("Test 1: New plane should have all seats empty")
    void testInitialEmptySeatsCount() {
        int emptyCount = seatManager.getEmptySeatsCount(plane);
        assertEquals(180, emptyCount, "New plane should have 180 empty seats");
    }

    // Test 2: Rezervasyondan sonra boş koltuk azalması
    @Test
    @DisplayName("Test 2: Empty seats count decreases after reservation")
    void testEmptySeatsCountDecreasesAfterReservation() throws SeatNotFoundException {
        int initialCount = seatManager.getEmptySeatsCount(plane);
        seatManager.reserveSeat(plane, "10A");
        int newCount = seatManager.getEmptySeatsCount(plane);
        assertEquals(initialCount - 1, newCount,
                "Empty seats should decrease by 1 after reservation");
    }

    // Test 3: Çoklu rezervasyon
    @Test
    @DisplayName("Test 3: Multiple reservations correctly decrease count")
    void testMultipleReservations() throws SeatNotFoundException {
        String[] seatsToReserve = { "1A", "1B", "1C", "10D", "20E" };
        for (String seatNum : seatsToReserve) {
            seatManager.reserveSeat(plane, seatNum);
        }
        assertEquals(175, seatManager.getEmptySeatsCount(plane),
                "5 reservations should leave 175 empty seats");
    }

    // Test 4: Olmayan koltuk hatası
    @Test
    @DisplayName("Test 4: Reserving non-existent seat throws SeatNotFoundException")
    void testNonExistentSeatThrowsException() {
        assertThrows(SeatNotFoundException.class, () -> {
            seatManager.reserveSeat(plane, "99Z");
        }, "Non-existent seat should throw SeatNotFoundException");
    }

    // Test 5: Geçersiz koltuk formatı hatası
    @Test
    @DisplayName("Test 5: Invalid seat format throws SeatNotFoundException")
    void testInvalidSeatFormatThrowsException() {
        assertThrows(SeatNotFoundException.class, () -> {
            seatManager.reserveSeat(plane, "XYZ");
        }, "Invalid seat format should throw SeatNotFoundException");

        assertThrows(SeatNotFoundException.class, () -> {
            seatManager.reserveSeat(plane, "");
        }, "Empty seat number should throw SeatNotFoundException");
    }

    // Test 6: Çift rezervasyon
    @Test
    @DisplayName("Test 6: Reserving already reserved seat returns false")
    void testDoubleReservationReturnsFalse() throws SeatNotFoundException {
        seatManager.reserveSeat(plane, "15A");
        boolean secondResult = seatManager.reserveSeat(plane, "15A");
        assertFalse(secondResult, "Second reservation on same seat should return false");
    }

    // Test 7: Koltuk serbest bırakma
    @Test
    @DisplayName("Test 7: Releasing seat increases empty count")
    void testReleaseSeat() throws SeatNotFoundException {
        seatManager.reserveSeat(plane, "20B");
        int afterReserve = seatManager.getEmptySeatsCount(plane);
        seatManager.releaseSeat(plane, "20B");
        int afterRelease = seatManager.getEmptySeatsCount(plane);
        assertEquals(afterReserve + 1, afterRelease,
                "Releasing seat should increase empty count by 1");
    }

    // Test 8: Koltuk detayları
    @Test
    @DisplayName("Test 8: Get seat returns correct seat details")
    void testGetSeatDetails() throws SeatNotFoundException {
        Seat businessSeat = seatManager.getSeat(plane, "1A");
        Seat economySeat = seatManager.getSeat(plane, "10A");
        assertEquals(SeatClass.BUSINESS, businessSeat.getSeatClass(),
                "Row 1 should be business class");
        assertEquals(SeatClass.ECONOMY, economySeat.getSeatClass(),
                "Row 10 should be economy class");
    }

    // Test 9: Koltuk müsaitlik kontrolü
    @Test
    @DisplayName("Test 9: isSeatAvailable correctly reports availability")
    void testIsSeatAvailable() throws SeatNotFoundException {
        assertTrue(seatManager.isSeatAvailable(plane, "25F"),
                "Seat should be available initially");
        seatManager.reserveSeat(plane, "25F");
        assertFalse(seatManager.isSeatAvailable(plane, "25F"),
                "Seat should not be available after reservation");
    }

    // Test 10: Null uçak işleme
    @Test
    @DisplayName("Test 10: Null plane returns 0 empty seats")
    void testNullPlaneHandling() {
        int count = seatManager.getEmptySeatsCount(null);
        assertEquals(0, count, "Null plane should return 0 empty seats");
    }

    // Test 11: Null uçakta rezervasyon hatası
    @Test
    @DisplayName("Test 11: Null plane throws exception on reserve")
    void testNullPlaneThrowsExceptionOnReserve() {
        assertThrows(SeatNotFoundException.class, () -> {
            seatManager.reserveSeat(null, "1A");
        }, "Null plane should throw SeatNotFoundException");
    }

    // Test 12: Rezerve ve toplam sayı kontrolü
    @Test
    @DisplayName("Test 12: Reserved + Empty = Total seats")
    void testReservedPlusEmptyEqualsTotal() throws SeatNotFoundException {
        seatManager.reserveSeat(plane, "1A");
        seatManager.reserveSeat(plane, "1B");
        seatManager.reserveSeat(plane, "1C");
        int total = seatManager.getTotalSeatsCount(plane);
        int empty = seatManager.getEmptySeatsCount(plane);
        int reserved = seatManager.getReservedSeatsCount(plane);
        assertEquals(180, total, "Total should be 180");
        assertEquals(177, empty, "Empty should be 177");
        assertEquals(3, reserved, "Reserved should be 3");
        assertEquals(total, empty + reserved, "Reserved + Empty should equal Total");
    }
}
