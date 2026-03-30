package com.airline.concurrency;

import com.airline.model.Flight;
import com.airline.service.ReservationManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

// Asenkron rapor olusturma
public class ReportGenerator {

    private final ReservationManager reservationManager;
    private volatile boolean isGenerating;
    private volatile String currentStatus;

    public ReportGenerator() {
        this.reservationManager = new ReservationManager();
        this.isGenerating = false;
        this.currentStatus = "Ready";
    }

    public ReportGenerator(ReservationManager reservationManager) {
        this.reservationManager = reservationManager;
        this.isGenerating = false;
        this.currentStatus = "Ready";
    }

    // Asenkron olarak doluluk raporu 
    public CompletableFuture<String> generateReportAsync(List<Flight> flights,
            Consumer<String> onProgress,
            Consumer<String> onComplete) {
        if (isGenerating) {
            return CompletableFuture.completedFuture("Report generation already in progress...");
        }

        isGenerating = true;
        currentStatus = "Rapor hazırlanıyor...";

        return CompletableFuture.supplyAsync(() -> {
            try {
                // Baslangic
                if (onProgress != null) {
                    onProgress.accept("Rapor hazırlanıyor...");
                }

                // Uzun sureli hesaplamayi simule etme islemi
                updateStatus("Uçuş verileri analiz ediliyor...");
                if (onProgress != null) {
                    onProgress.accept(currentStatus);
                }
                Thread.sleep(1000);

                updateStatus("Doluluk oranları hesaplanıyor...");
                if (onProgress != null) {
                    onProgress.accept(currentStatus);
                }
                Thread.sleep(1000);

                updateStatus("Rapor oluşturuluyor...");
                if (onProgress != null) {
                    onProgress.accept(currentStatus);
                }
                Thread.sleep(500);

                // Raporu olusturma 
                String report = generateOccupancyReport(flights);

                updateStatus("Tamamlandı");
                if (onComplete != null) {
                    onComplete.accept(report);
                }

                return report;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return "Report generation was interrupted.";
            } finally {
                isGenerating = false;
            }
        });
    }

    // Tum ucuslar icin doluluk raporu olusturma
    public String generateOccupancyReport(List<Flight> flights) {
        StringBuilder report = new StringBuilder();
        report.append("╔══════════════════════════════════════════════════════════╗\n");
        report.append("║           UÇUŞ DOLULUK RAPORU                            ║\n");
        report.append("╠══════════════════════════════════════════════════════════╣\n");
        report.append(
                String.format("║ Oluşturulma Zamanı: %-37s ║\n", LocalDateTime.now().toString().substring(0, 19)));
        report.append("╠══════════════════════════════════════════════════════════╣\n");

        if (flights == null || flights.isEmpty()) {
            report.append("║ Analiz edilecek uçuş bulunamadı.                         ║\n");
            report.append("╚══════════════════════════════════════════════════════════╝\n");
            return report.toString();
        }

        int totalSeats = 0;
        int totalOccupied = 0;

        for (Flight flight : flights) {
            if (flight.getPlane() != null) {
                int capacity = flight.getPlane().getCapacity();
                int available = flight.getPlane().getAvailableSeatCount();
                int occupied = capacity - available;

                totalSeats += capacity;
                totalOccupied += occupied;

                double occupancyRate = capacity > 0 ? (double) occupied / capacity * 100 : 0;

                String flightNum = flight.getFlightNum();
                String route = "";
                if (flight.getRoute() != null) {
                    route = flight.getRoute().getDepartureCity() + " → " + flight.getRoute().getArrivalCity();
                }

                report.append(String.format("║ %-10s %-25s              ║\n", flightNum, route));
                report.append(String.format("║   Koltuk: %3d/%3d  Doluluk: %5.1f%%                       ║\n",
                        occupied, capacity, occupancyRate));
                report.append("║──────────────────────────────────────────────────────────║\n");
            }
        }

        report.append("╠══════════════════════════════════════════════════════════╣\n");

        double overallRate = totalSeats > 0 ? (double) totalOccupied / totalSeats * 100 : 0;
        report.append(String.format("║ GENEL TOPLAM                                             ║\n"));
        report.append(String.format("║   Toplam Uçuş: %-3d                                       ║\n", flights.size()));
        report.append(String.format("║   Toplam Koltuk: %d/%d (%%%.1f dolu)                     ║\n",
                totalOccupied, totalSeats, overallRate));
        report.append("╚══════════════════════════════════════════════════════════╝\n");

        return report.toString();
    }

    // Durumu guncelleme (thread-safe)
    private void updateStatus(String status) {
        this.currentStatus = status;
    }

    // Getters
    public boolean isGenerating() {
        return isGenerating;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }
}
