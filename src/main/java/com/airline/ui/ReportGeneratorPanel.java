package com.airline.ui;

import com.airline.concurrency.ReportGenerator;
import com.airline.model.*;
import com.airline.service.FlightManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

//Asenkron rapor üretim paneli
public class ReportGeneratorPanel extends VBox {

    private ReportGenerator reportGenerator;
    private FlightManager flightManager;

    private Button generateButton;
    private ProgressIndicator progressIndicator;
    private Label statusLabel;
    private TextArea reportArea;

    public ReportGeneratorPanel() {
        reportGenerator = new ReportGenerator();
        flightManager = new FlightManager();
        initializeSampleFlights();
        initializeUI();
    }

    private void initializeSampleFlights() {
        // Demo için örnek uçuşlar oluştur
        Route route1 = new Route("Istanbul", "London", 2000);
        Plane plane1 = new Plane("P001", "Boeing 737");
        // Bazı koltukları rezerve et
        for (int i = 0; i < 45; i++) {
            plane1.getAllSeats().get(i).reserve();
        }
        Flight flight1 = new Flight("TK1001", route1, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), 180, plane1);

        Route route2 = new Route("Istanbul", "Paris", 1800);
        Plane plane2 = new Plane("P002", "Airbus A320");
        for (int i = 0; i < 120; i++) {
            plane2.getAllSeats().get(i).reserve();
        }
        Flight flight2 = new Flight("TK1002", route2, LocalDate.now().plusDays(1),
                LocalTime.of(14, 0), 150, plane2);

        Route route3 = new Route("Ankara", "Berlin", 2200);
        Plane plane3 = new Plane("P003", "Boeing 777");
        for (int i = 0; i < 90; i++) {
            plane3.getAllSeats().get(i).reserve();
        }
        Flight flight3 = new Flight("TK1003", route3, LocalDate.now().plusDays(2),
                LocalTime.of(8, 0), 200, plane3);

        flightManager.addFlight(flight1);
        flightManager.addFlight(flight2);
        flightManager.addFlight(flight3);
    }

    private void initializeUI() {
        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #f5f5f5;");

        
        Label titleLabel = new Label("📊 Asynchronous Report Generator");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

       
        Label descLabel = new Label(
                "Demonstrates async report generation without blocking the GUI.\n" +
                        "The report calculation runs in a background thread using CompletableFuture.");
        descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        descLabel.setWrapText(true);

       
        VBox controlPanel = createControlPanel();

        // Rapor görüntüleme alanı
        VBox reportPanel = createReportPanel();

        getChildren().addAll(titleLabel, descLabel, controlPanel, reportPanel);
    }

    private VBox createControlPanel() {
        VBox controlPanel = new VBox(15);
        controlPanel.setAlignment(Pos.CENTER);
        controlPanel.setPadding(new Insets(20));
        controlPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        generateButton = new Button("📈 Generate Occupancy Report");
        generateButton.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-font-size: 16px; -fx-padding: 15 30; -fx-background-radius: 5;");
        generateButton.setOnAction(e -> generateReport());

        HBox progressBox = new HBox(10);
        progressBox.setAlignment(Pos.CENTER);

        progressIndicator = new ProgressIndicator();
        progressIndicator.setMaxSize(30, 30);
        progressIndicator.setVisible(false);

        statusLabel = new Label("Click the button to generate report");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        progressBox.getChildren().addAll(progressIndicator, statusLabel);

        controlPanel.getChildren().addAll(generateButton, progressBox);
        return controlPanel;
    }

    private VBox createReportPanel() {
        VBox reportPanel = new VBox(10);
        reportPanel.setPadding(new Insets(15));
        reportPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label reportTitle = new Label("Generated Report:");
        reportTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setWrapText(false);
        reportArea.setPrefRowCount(20);
        reportArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11px;");
        reportArea.setText("No report generated yet.\n\nClick 'Generate Report' to create an occupancy report.");

        VBox.setVgrow(reportArea, Priority.ALWAYS);

        reportPanel.getChildren().addAll(reportTitle, reportArea);
        return reportPanel;
    }

    private void generateReport() {
        generateButton.setDisable(true);
        progressIndicator.setVisible(true);
        reportArea.clear();

        List<Flight> flights = flightManager.getAllFlights();

        // Raporu asenkron üret
        reportGenerator.generateReportAsync(
                flights,
                
                progressMessage -> Platform.runLater(() -> updateProgress(progressMessage)),
               
                report -> Platform.runLater(() -> displayReport(report)));
    }

    private void updateProgress(String message) {
        statusLabel.setText(message);
    }

    private void displayReport(String report) {
        reportArea.setText(report);
        statusLabel.setText("✅ Report generated successfully!");
        progressIndicator.setVisible(false);
        generateButton.setDisable(false);
    }
}
