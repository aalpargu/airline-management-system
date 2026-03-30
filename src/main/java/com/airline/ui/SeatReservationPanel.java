package com.airline.ui;

import com.airline.concurrency.SeatReservationSimulator;
import com.airline.model.Seat;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

//koltuk rezervasyonu simülasyon paneli 
public class SeatReservationPanel extends VBox {

    private static final int ROWS = 30;
    private static final int COLS = 6;
    private static final double SEAT_SIZE = 20;
    private static final String[] SEAT_LETTERS = { "A", "B", "C", "D", "E", "F" };

    private SeatReservationSimulator simulator;
    private GridPane seatGrid;
    private Rectangle[][] seatRectangles;

    private CheckBox syncCheckBox;
    private Button simulateButton;
    private Button resetButton;
    private Label statusLabel;
    private Label resultLabel;

    public SeatReservationPanel() {
        simulator = new SeatReservationSimulator();
        initializeUI();
    }

    private void initializeUI() {
        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #f5f5f5;");

        Label titleLabel = new Label("🎫 Concurrent Seat Reservation Simulator");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Açıklama
        Label descLabel = new Label(
                "Simulates 90 passengers trying to reserve seats simultaneously.\n" +
                        "Toggle synchronization to see the difference in race condition handling.");
        descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        descLabel.setWrapText(true);

        HBox controlPanel = createControlPanel();

        VBox gridContainer = createSeatGridContainer();

        VBox statusPanel = createStatusPanel();

        getChildren().addAll(titleLabel, descLabel, controlPanel, gridContainer, statusPanel);
    }

    private HBox createControlPanel() {
        HBox controlPanel = new HBox(15);
        controlPanel.setAlignment(Pos.CENTER);
        controlPanel.setPadding(new Insets(10));
        controlPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        syncCheckBox = new CheckBox("Use Synchronization");
        syncCheckBox.setSelected(true);
        syncCheckBox.setStyle("-fx-font-size: 14px;");

        simulateButton = new Button("▶ Run Simulation");
        simulateButton.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 5;");
        simulateButton.setOnAction(e -> runSimulation());

        resetButton = new Button("🔄 Reset");
        resetButton.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 5;");
        resetButton.setOnAction(e -> reset());

        controlPanel.getChildren().addAll(syncCheckBox, simulateButton, resetButton);
        return controlPanel;
    }

    private VBox createSeatGridContainer() {
        VBox container = new VBox(10);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(10));
        container.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label gridTitle = new Label("Seat Map (30 rows x 6 seats = 180 total)");
        gridTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        seatGrid = buildSeatGrid();

        ScrollPane scrollPane = new ScrollPane(seatGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(400);
        scrollPane.setMaxHeight(450);
        scrollPane.setStyle("-fx-background-color: transparent;");

        // Açıklama
        HBox legend = new HBox(20);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(10, 0, 0, 0));

        HBox availableLegend = new HBox(5);
        availableLegend.setAlignment(Pos.CENTER);
        Rectangle availableRect = new Rectangle(15, 15, Color.LIGHTGREEN);
        availableRect.setStroke(Color.DARKGRAY);
        availableLegend.getChildren().addAll(availableRect, new Label("Available"));

        HBox occupiedLegend = new HBox(5);
        occupiedLegend.setAlignment(Pos.CENTER);
        Rectangle occupiedRect = new Rectangle(15, 15, Color.LIGHTCORAL);
        occupiedRect.setStroke(Color.DARKGRAY);
        occupiedLegend.getChildren().addAll(occupiedRect, new Label("Occupied"));

        legend.getChildren().addAll(availableLegend, occupiedLegend);

        container.getChildren().addAll(gridTitle, scrollPane, legend);
        return container;
    }

    private GridPane buildSeatGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(2);
        grid.setVgap(2);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(10));

        seatRectangles = new Rectangle[ROWS][COLS];

        for (int col = 0; col < COLS; col++) {
            Label header = new Label(SEAT_LETTERS[col]);
            header.setStyle("-fx-font-weight: bold; -fx-font-size: 10px;");
            header.setPrefWidth(SEAT_SIZE);
            header.setAlignment(Pos.CENTER);
            grid.add(header, col + 1, 0);
        }

        for (int row = 0; row < ROWS; row++) {
            // Satır numarası
            Label rowLabel = new Label(String.valueOf(row + 1));
            rowLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 10px;");
            rowLabel.setPrefWidth(25);
            rowLabel.setAlignment(Pos.CENTER_RIGHT);
            grid.add(rowLabel, 0, row + 1);

            for (int col = 0; col < COLS; col++) {
                Rectangle seat = new Rectangle(SEAT_SIZE, SEAT_SIZE);
                seat.setFill(Color.LIGHTGREEN);
                seat.setStroke(Color.DARKGRAY);
                seat.setStrokeWidth(0.5);

                String seatNum = (row + 1) + SEAT_LETTERS[col];
                Tooltip tooltip = new Tooltip(seatNum);
                Tooltip.install(seat, tooltip);

                seatRectangles[row][col] = seat;
                grid.add(seat, col + 1, row + 1);
            }
        }

        return grid;
    }

    private VBox createStatusPanel() {
        VBox statusPanel = new VBox(10);
        statusPanel.setAlignment(Pos.CENTER);
        statusPanel.setPadding(new Insets(15));
        statusPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        statusLabel = new Label("Ready to simulate");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        resultLabel = new Label("");
        resultLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        statusPanel.getChildren().addAll(statusLabel, resultLabel);
        return statusPanel;
    }

    private void runSimulation() {
        simulateButton.setDisable(true);
        resetButton.setDisable(true);
        syncCheckBox.setDisable(true);

        statusLabel.setText("⏳ Running simulation...");
        resultLabel.setText("");

        boolean useSynchronization = syncCheckBox.isSelected();

        //	Çalıştırma
        new Thread(() -> {
            SeatReservationSimulator.SimulationResult result = simulator.runSimulation(useSynchronization);

            Platform.runLater(() -> {
                updateSeatVisuals();
                displayResults(result);

                simulateButton.setDisable(false);
                resetButton.setDisable(false);
                syncCheckBox.setDisable(false);
            });
        }).start();
    }

    private void updateSeatVisuals() {
        boolean[][] seatMatrix = simulator.getSeatMatrix();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (seatMatrix[row][col]) {
                    seatRectangles[row][col].setFill(Color.LIGHTCORAL);
                } else {
                    seatRectangles[row][col].setFill(Color.LIGHTGREEN);
                }
            }
        }
    }

    private void displayResults(SeatReservationSimulator.SimulationResult result) {
        String syncMode = result.isUsedSynchronization() ? "SYNCHRONIZED" : "NON-SYNCHRONIZED";
        String consistency = result.isConsistent() ? "✅ CONSISTENT" : "⚠️ INCONSISTENT (Race Condition)";

        statusLabel.setText("Simulation completed in " + syncMode + " mode");

        String resultText = String.format(
                "Occupied: %d/%d seats | Success: %d | Failed: %d | %s",
                result.getOccupiedSeats(),
                result.getOccupiedSeats() + result.getEmptySeats(),
                result.getSuccessfulReservations(),
                result.getFailedReservations(),
                consistency);

        resultLabel.setText(resultText);

        if (result.isConsistent()) {
            resultLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        } else {
            resultLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        }
    }

    private void reset() {
        simulator.reset();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                seatRectangles[row][col].setFill(Color.LIGHTGREEN);
            }
        }

        statusLabel.setText("Ready to simulate");
        resultLabel.setText("");
    }
}
