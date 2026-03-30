package com.airline.ui;

import com.airline.model.*;
import com.airline.service.ReservationManager;
import com.airline.service.SharedDataService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

//Rezervasyon yönetim ekranı(görüntüleme, arama,iptal vs. işlemleri)
public class ReservationManagementScreen extends BorderPane {

    private SharedDataService dataService;
    private ReservationManager reservationManager;
    private String currentUserId;

    private TextField pnrSearchField;
    private Button searchButton;
    private TableView<Reservation> reservationsTable;
    private VBox detailsPanel;

    public ReservationManagementScreen(String userId) {
        this.currentUserId = userId;

        //Verilerine erişme işlemi
        this.dataService = SharedDataService.getInstance();
        this.dataService.initializeSampleData();
        this.reservationManager = dataService.getReservationManager();
        initializeUI();
        loadUserReservations();
    }

    private void initializeUI() {
        setStyle("-fx-background-color: #f5f5f5;");

        setTop(createSearchPanel());
        setCenter(createReservationsPanel());
        setRight(createDetailsPanel());
    }

    private VBox createSearchPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: white;");

        Label titleLabel = new Label("📋 My Reservations");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search by PNR:");
        searchLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        pnrSearchField = new TextField();
        pnrSearchField.setPromptText("Enter PNR code");
        pnrSearchField.setPrefWidth(200);

        searchButton = new Button("Search");
        searchButton.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 12px; -fx-padding: 8 20; -fx-background-radius: 5;");
        searchButton.setOnAction(e -> searchByPNR());

        Button showAllButton = new Button("Show All");
        showAllButton.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-font-size: 12px; -fx-padding: 8 20; -fx-background-radius: 5;");
        showAllButton.setOnAction(e -> loadUserReservations());

        searchBox.getChildren().addAll(searchLabel, pnrSearchField, searchButton, showAllButton);

        panel.getChildren().addAll(titleLabel, new Separator(), searchBox);
        return panel;
    }

    private VBox createReservationsPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));

        Label titleLabel = new Label("Reservation List");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        reservationsTable = new TableView<>();
        reservationsTable.setStyle("-fx-background-color: white;");

        TableColumn<Reservation, String> pnrCol = new TableColumn<>("PNR");
        pnrCol.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        pnrCol.setPrefWidth(100);

        TableColumn<Reservation, String> flightCol = new TableColumn<>("Flight");
        flightCol.setCellValueFactory(cellData -> {
            String flightNum = cellData.getValue().getFlight().getFlightNum();
            return javafx.beans.binding.Bindings.createStringBinding(() -> flightNum);
        });
        flightCol.setPrefWidth(80);

        TableColumn<Reservation, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(cellData -> {
            Reservation res = cellData.getValue();
            String route = res.getFlight().getRoute().getDepartureCity() + " → " +
                    res.getFlight().getRoute().getArrivalCity();
            return javafx.beans.binding.Bindings.createStringBinding(() -> route);
        });
        routeCol.setPrefWidth(150);

        TableColumn<Reservation, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getFlight().getDate();
            return javafx.beans.binding.Bindings.createObjectBinding(() -> date);
        });
        dateCol.setPrefWidth(100);

        TableColumn<Reservation, String> seatCol = new TableColumn<>("Seat");
        seatCol.setCellValueFactory(cellData -> {
            String seatNum = cellData.getValue().getSeat().getSeatNum();
            return javafx.beans.binding.Bindings.createStringBinding(() -> seatNum);
        });
        seatCol.setPrefWidth(60);

        TableColumn<Reservation, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            String status = cellData.getValue().isActive() ? "Active" : "Cancelled";
            return javafx.beans.binding.Bindings.createStringBinding(() -> status);
        });
        statusCol.setPrefWidth(80);
        statusCol.setCellFactory(column -> new TableCell<Reservation, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equals("Active")) {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });

        reservationsTable.getColumns().addAll(pnrCol, flightCol, routeCol, dateCol, seatCol, statusCol);

        reservationsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        showReservationDetails(newSelection);
                    }
                });

        VBox.setVgrow(reservationsTable, Priority.ALWAYS);

        panel.getChildren().addAll(titleLabel, reservationsTable);
        return panel;
    }

    private VBox createDetailsPanel() {
        detailsPanel = new VBox(15);
        detailsPanel.setPadding(new Insets(20));
        detailsPanel.setPrefWidth(300);
        detailsPanel.setStyle("-fx-background-color: white;");

        Label placeholderLabel = new Label("Select a reservation to view details");
        placeholderLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #95a5a6;");
        placeholderLabel.setWrapText(true);

        detailsPanel.getChildren().add(placeholderLabel);
        return detailsPanel;
    }

    private void loadUserReservations() {
        pnrSearchField.clear();
        List<Reservation> reservations = reservationManager.getReservationsByUser(currentUserId);
        ObservableList<Reservation> reservationList = FXCollections.observableArrayList(reservations);
        reservationsTable.setItems(reservationList);

        if (reservations.isEmpty()) {
            showAlert("No reservations found", Alert.AlertType.INFORMATION);
        }
    }

    private void searchByPNR() {
        String pnr = pnrSearchField.getText().trim();

        if (pnr.isEmpty()) {
            showAlert("Please enter a PNR code", Alert.AlertType.WARNING);
            return;
        }

        Optional<Reservation> reservationOpt = reservationManager.getReservationByCode(pnr);

        if (reservationOpt.isPresent()) {
            Reservation reservation = reservationOpt.get();
            ObservableList<Reservation> singleResult = FXCollections.observableArrayList(reservation);
            reservationsTable.setItems(singleResult);
            showReservationDetails(reservation);
        } else {
            showAlert("Reservation not found with PNR: " + pnr, Alert.AlertType.ERROR);
        }
    }

    private void showReservationDetails(Reservation reservation) {
        detailsPanel.getChildren().clear();

        Label titleLabel = new Label("Reservation Details");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox info = new VBox(8);

        // PNR
        HBox pnrRow = createInfoRow("PNR Code:", reservation.getReservationCode());

        // Durum
        String status = reservation.isActive() ? "Active ✓" : "Cancelled ✗";
        HBox statusRow = createInfoRow("Status:", status);
        if (reservation.isActive()) {
            statusRow.getChildren().get(1).setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");
        } else {
            statusRow.getChildren().get(1).setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        }

        info.getChildren().addAll(
                pnrRow,
                statusRow,
                createInfoRow("Flight:", reservation.getFlight().getFlightNum()),
                createInfoRow("Route:", reservation.getFlight().getRoute().getDepartureCity() + " → " +
                        reservation.getFlight().getRoute().getArrivalCity()),
                createInfoRow("Date:", reservation.getFlight().getDate().toString()),
                createInfoRow("Departure:", reservation.getFlight().getDepartureTime().toString()),
                createInfoRow("Seat:", reservation.getSeat().getSeatNum() +
                        " (" + reservation.getSeat().getSeatClass() + ")"),
                createInfoRow("Passenger:", reservation.getPassenger().getName() + " " +
                        reservation.getPassenger().getSurname()),
                createInfoRow("Booked on:", reservation.getDateOfReservation().toString()));

        detailsPanel.getChildren().addAll(titleLabel, new Separator(), info);

        // İptal butonu (sadece aktif rezervasyonlar için)
        if (reservation.isActive()) {
            Button cancelButton = new Button("Cancel Reservation");
            cancelButton.setStyle(
                    "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                            "-fx-font-size: 14px; -fx-padding: 10; -fx-background-radius: 5;");
            cancelButton.setMaxWidth(Double.MAX_VALUE);
            cancelButton.setOnAction(e -> cancelReservation(reservation));

            VBox.setMargin(cancelButton, new Insets(15, 0, 0, 0));
            detailsPanel.getChildren().add(cancelButton);
        }
    }

    private HBox createInfoRow(String label, String value) {
        HBox row = new HBox(10);
        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-min-width: 100;");
        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        row.getChildren().addAll(labelNode, valueNode);
        return row;
    }

    private void cancelReservation(Reservation reservation) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Cancel Reservation");
        confirm.setHeaderText("Are you sure you want to cancel this reservation?");
        confirm.setContentText("PNR: " + reservation.getReservationCode() + "\n" +
                "Flight: " + reservation.getFlight().getFlightNum() + "\n" +
                "This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = reservationManager.cancelReservation(reservation.getReservationCode());

            if (success) {
                // İptal sonrası verileri dosyaya kaydetme
                dataService.saveDataToFiles();
                showAlert("Reservation cancelled successfully", Alert.AlertType.INFORMATION);
                loadUserReservations();
            } else {
                showAlert("Failed to cancel reservation", Alert.AlertType.ERROR);
            }
        }
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Error" : "Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
