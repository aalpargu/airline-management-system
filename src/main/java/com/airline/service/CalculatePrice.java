package com.airline.service;

import com.airline.model.Baggage;
import com.airline.model.Flight;
import com.airline.model.Route;
import com.airline.model.Seat;
import com.airline.model.enums.SeatClass;

// Fiyat hesaplama islemleri
// Ucus, koltuk ve bagaj ucretleri
public class CalculatePrice {

    
    private static final double PRICE_PER_KM = 0.10;

   
    private static final double BASE_ECONOMY_PRICE = 100.0;
    private static final double BUSINESS_MULTIPLIER = 2.5;

    
    private static final double BAGGAGE_FEE_PER_KG = 5.0;

    
    public double calculateBasePrice(Route route) {
        if (route == null) {
            return BASE_ECONOMY_PRICE;
        }
        double distancePrice = route.getDistance() * PRICE_PER_KM;
        return Math.max(BASE_ECONOMY_PRICE, distancePrice);
    }

   
    public double calculateSeatPrice(Seat seat) {
        if (seat == null) {
            return BASE_ECONOMY_PRICE;
        }
        SeatClass seatClass = seat.getSeatClass();
        if (seatClass == SeatClass.BUSINESS) {
            return BASE_ECONOMY_PRICE * BUSINESS_MULTIPLIER;
        }
        return BASE_ECONOMY_PRICE;
    }


    public double calculatePriceByClass(SeatClass seatClass) {
        if (seatClass == SeatClass.BUSINESS) {
            return BASE_ECONOMY_PRICE * BUSINESS_MULTIPLIER;
        }
        return BASE_ECONOMY_PRICE;
    }

  
    public double calculateTotalPrice(Flight flight, Seat seat) {
        double basePrice = 0;

        if (flight != null && flight.getRoute() != null) {
            basePrice = calculateBasePrice(flight.getRoute());
        } else {
            basePrice = BASE_ECONOMY_PRICE;
        }

        double seatMultiplier = 1.0;
        if (seat != null && seat.getSeatClass() == SeatClass.BUSINESS) {
            seatMultiplier = BUSINESS_MULTIPLIER;
        }

        return basePrice * seatMultiplier;
    }

 
    public double applyDiscount(double originalPrice, double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        return originalPrice * (1 - discountPercentage / 100);
    }

    // Fazla bagaj ucreti hesaplar
    public double calculateBaggageFee(Baggage baggage, int allowance) {
        if (baggage == null || baggage.getWeight() <= allowance) {
            return 0.0;
        }
        double excessWeight = baggage.getWeight() - allowance;
        return excessWeight * BAGGAGE_FEE_PER_KG;
    }

   
    public double calculateTotalWithBaggage(Flight flight, Seat seat, Baggage baggage, int baggageAllowance) {
        double ticketPrice = calculateTotalPrice(flight, seat);
        double baggageFee = calculateBaggageFee(baggage, baggageAllowance);
        return ticketPrice + baggageFee;
    }

    // Test icin sabit degerler
    public double getPricePerKm() {
        return PRICE_PER_KM;
    }

    public double getBaseEconomyPrice() {
        return BASE_ECONOMY_PRICE;
    }

    public double getBusinessMultiplier() {
        return BUSINESS_MULTIPLIER;
    }

    public double getBaggageFeePerKg() {
        return BAGGAGE_FEE_PER_KG;
    }
}
