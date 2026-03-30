package com.airline.ui;

import com.airline.model.*;
import com.airline.model.enums.SeatClass;
import com.airline.service.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

//Uçuş arama ve rezervasyon ekranı
public class FlightSearchScreen extends BorderPane {

    private SharedDataService dataService;
    private FlightManager flightManager;
    private FlightSearchEngine searchEngine;
    private ReservationManager reservationManager;
    private SeatManager seatManager;
    private String currentUserId;

    private ComboBox<String> departureCombo;
    private ComboBox<String> arrivalCombo;
    private DatePicker datePicker;
    private Button searchButton;
    private TableView<Flight> resultsTable;
    private VBox detailsPanel;

    private static final String ALL_CITIES = "Tüm Şehirler";

    public FlightSearchScreen(String userId) {
        this.currentUserId = userId;

        this.dataService = SharedDataService.getInstance();
        this.dataService.initializeSampleData();

        this.flightManager = dataService.getFlightManager();
        this.searchEngine = dataService.getSearchEngine();
        this.reservationManager = dataService.getReservationManager();
        this.seatManager = dataService.getSeatManager();

        dataService.refreshSearchEngine();
        initializeUI();
    }

    private void initializeUI() {
        setStyle("-fx-background-color: #f5f5f5;");

        setTop(createSearchPanel());
        setCenter(createResultsPanel());
        setRight(createDetailsPanel());

        loadAllAvailableFlights();
    }

    private void loadAllAvailableFlights() {
        List<Flight> allFlights = flightManager.getAllFlights();

        List<Flight> availableFlights = searchEngine.filterNotDeparted(allFlights);

        ObservableList<Flight> flightList = FXCollections.observableArrayList(availableFlights);
        resultsTable.setItems(flightList);
    }

    private VBox createSearchPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: white;");

        Label titleLabel = new Label("✈ Search Flights");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox searchForm = new HBox(15);
        searchForm.setAlignment(Pos.CENTER_LEFT);

        VBox depBox = new VBox(5);
        Label depLabel = new Label("From:");
        depLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        departureCombo = new ComboBox<>();
        departureCombo.setPrefWidth(150);
        depBox.getChildren().addAll(depLabel, departureCombo);

        VBox arrBox = new VBox(5);
        Label arrLabel = new Label("To:");
        arrLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        arrivalCombo = new ComboBox<>();
        arrivalCombo.setPrefWidth(150);
        arrBox.getChildren().addAll(arrLabel, arrivalCombo);

        refreshCityDropdowns();

        VBox dateBox = new VBox(5);
        Label dateLabel = new Label("Date:");
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        datePicker = new DatePicker();
        datePicker.setPromptText("Tüm Zamanlar");
        datePicker.setPrefWidth(150);
        dateBox.getChildren().addAll(dateLabel, datePicker);

        Button refreshButton = new Button("🔄");
        refreshButton.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10 15; -fx-background-radius: 5;");
        refreshButton.setOnAction(e -> {
            dataService.refreshSeatStatusFromFile(); 
            dataService.refreshSearchEngine();
            refreshCityDropdowns(true); 
            datePicker.setValue(null); 
            loadAllAvailableFlights(); 
        });

        searchButton = new Button("Search");
        searchButton.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10 25; -fx-background-radius: 5;");
        searchButton.setOnAction(e -> performSearch());

        VBox.setMargin(searchButton, new Insets(20, 0, 0, 0));

        searchForm.getChildren().addAll(depBox, arrBox, dateBox, refreshButton, searchButton);

        panel.getChildren().addAll(titleLabel, new Separator(), searchForm);
        return panel;
    }

    
    private void refreshCityDropdowns() {
        refreshCityDropdowns(false);
    }

    
    private void refreshCityDropdowns(boolean resetToAll) {
        // Mümkünse mevcut seçimleri koru
        String selectedDeparture = resetToAll ? ALL_CITIES : departureCombo.getValue();
        String selectedArrival = resetToAll ? ALL_CITIES : arrivalCombo.getValue();

        // Uçuşlardan tüm unique kalkış ve varış şehirlerini topla
        java.util.Set<String> departureCities = new java.util.TreeSet<>();
        java.util.Set<String> arrivalCities = new java.util.TreeSet<>();

        for (Flight flight : flightManager.getAllFlights()) {
            if (flight.getRoute() != null) {
                departureCities.add(flight.getRoute().getDepartureCity());
                arrivalCities.add(flight.getRoute().getArrivalCity());
            }
        }

        // Kalkış combobox'ını güncelleme
        departureCombo.getItems().clear();
        departureCombo.getItems().add(ALL_CITIES);
        departureCombo.getItems().addAll(departureCities);
        if (selectedDeparture != null
                && (selectedDeparture.equals(ALL_CITIES) || departureCities.contains(selectedDeparture))) {
            departureCombo.setValue(selectedDeparture);
        } else {
            departureCombo.setValue(ALL_CITIES);
        }

        // Varış combobox'ını güncelleme
        arrivalCombo.getItems().clear();
        arrivalCombo.getItems().add(ALL_CITIES);
        arrivalCombo.getItems().addAll(arrivalCities);
        if (selectedArrival != null
                && (selectedArrival.equals(ALL_CITIES) || arrivalCities.contains(selectedArrival))) {
            arrivalCombo.setValue(selectedArrival);
        } else {
            arrivalCombo.setValue(ALL_CITIES);
        }
    }

    private VBox createResultsPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));

        Label titleLabel = new Label("Search Results");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        resultsTable = new TableView<>();
        resultsTable.setStyle("-fx-background-color: white;");

        TableColumn<Flight, String> flightNumCol = new TableColumn<>("Flight");
        flightNumCol.setCellValueFactory(new PropertyValueFactory<>("flightNum"));
        flightNumCol.setPrefWidth(80);

        TableColumn<Flight, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(cellData -> {
            Flight flight = cellData.getValue();
            String route = flight.getRoute().getDepartureCity() + " → " +
                    flight.getRoute().getArrivalCity();
            return javafx.beans.binding.Bindings.createStringBinding(() -> route);
        });
        routeCol.setPrefWidth(180);

        TableColumn<Flight, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(100);

        TableColumn<Flight, LocalTime> timeCol = new TableColumn<>("Departure");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("departureTime"));
        timeCol.setPrefWidth(80);

        TableColumn<Flight, Integer> durationCol = new TableColumn<>("Duration");
        durationCol.setCellValueFactory(new PropertyValueFactory<>("duration"));
        durationCol.setPrefWidth(80);

        TableColumn<Flight, String> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(cellData -> {
            int available = cellData.getValue().getPlane().getAvailableSeatCount();
            return javafx.beans.binding.Bindings.createStringBinding(() -> available + " seats");
        });
        availCol.setPrefWidth(100);

        resultsTable.getColumns().addAll(flightNumCol, routeCol, dateCol, timeCol, durationCol, availCol);

        resultsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        showFlightDetails(newSelection);
                    }
                });

        VBox.setVgrow(resultsTable, Priority.ALWAYS);

        panel.getChildren().addAll(titleLabel, resultsTable);
        return panel;
    }

    private VBox createDetailsPanel() {
        detailsPanel = new VBox(15);
        detailsPanel.setPadding(new Insets(20));
        detailsPanel.setPrefWidth(300);
        detailsPanel.setStyle("-fx-background-color: white;");

        Label placeholderLabel = new Label("Select a flight to view details");
        placeholderLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #95a5a6;");
        placeholderLabel.setWrapText(true);

        detailsPanel.getChildren().add(placeholderLabel);
        return detailsPanel;
    }

    private void performSearch() {
        String departure = departureCombo.getValue();
        String arrival = arrivalCombo.getValue();
        LocalDate date = datePicker.getValue();

        // Tüm uçuşları alma ve adım adım filtreleme
        List<Flight> allFlights = flightManager.getAllFlights();
        List<Flight> results = searchEngine.filterNotDeparted(allFlights);

        // "Tüm Şehirler" değilse kalkış şehrine göre filtreleme
        if (departure != null && !departure.equals(ALL_CITIES)) {
            results = results.stream()
                    .filter(f -> f.getRoute() != null &&
                            f.getRoute().getDepartureCity().equalsIgnoreCase(departure))
                    .collect(java.util.stream.Collectors.toList());
        }

        // "Tüm Şehirler" değilse varış şehrine göre filtreleme
        if (arrival != null && !arrival.equals(ALL_CITIES)) {
            results = results.stream()
                    .filter(f -> f.getRoute() != null &&
                            f.getRoute().getArrivalCity().equalsIgnoreCase(arrival))
                    .collect(java.util.stream.Collectors.toList());
        }

        // Tarihe göre filtreleme(tarih boşsa atla)
        if (date != null) {
            results = results.stream()
                    .filter(f -> f.getDate() != null && f.getDate().equals(date))
                    .collect(java.util.stream.Collectors.toList());
        }

        // Müsait koltukları filtreleme
        results = searchEngine.filterAvailableFlights(results);

        ObservableList<Flight> flightList = FXCollections.observableArrayList(results);
        resultsTable.setItems(flightList);

        if (results.isEmpty()) {
            showAlert("Seçilen kriterlere uygun uçuş bulunamadı", Alert.AlertType.INFORMATION);
        }
    }

    private void showFlightDetails(Flight flight) {
        detailsPanel.getChildren().clear();

        Label titleLabel = new Label("Flight Details");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Sınıfa göre koltuk sayılarını hesaplama
        List<Seat> allSeats = flight.getPlane().getAllSeats();
        long businessTotal = allSeats.stream().filter(s -> s.getSeatClass() == SeatClass.BUSINESS).count();
        long businessAvailable = allSeats.stream()
                .filter(s -> s.getSeatClass() == SeatClass.BUSINESS && s.isAvailable()).count();
        long economyTotal = allSeats.stream().filter(s -> s.getSeatClass() == SeatClass.ECONOMY).count();
        long economyAvailable = allSeats.stream().filter(s -> s.getSeatClass() == SeatClass.ECONOMY && s.isAvailable())
                .count();

        double businessPrice = allSeats.stream()
                .filter(s -> s.getSeatClass() == SeatClass.BUSINESS)
                .findFirst().map(Seat::getPrice).orElse(200.0);
        double economyPrice = allSeats.stream()
                .filter(s -> s.getSeatClass() == SeatClass.ECONOMY)
                .findFirst().map(Seat::getPrice).orElse(100.0);

        VBox info = new VBox(8);
        info.getChildren().addAll(
                createInfoRow("Flight:", flight.getFlightNum()),
                createInfoRow("Route:", flight.getRoute().getDepartureCity() + " → " +
                        flight.getRoute().getArrivalCity()),
                createInfoRow("Date:", flight.getDate().toString()),
                createInfoRow("Departure:", flight.getDepartureTime().toString()),
                createInfoRow("Duration:", flight.getDuration() + " min"),
                createInfoRow("Distance:", flight.getRoute().getDistance() + " km"));

        // Koltuk sınıfı bilgi bölümü
        Label seatInfoLabel = new Label("Seat Availability");
        seatInfoLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 0 5 0;");

        VBox seatInfo = new VBox(5);
        seatInfo.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 10; -fx-background-radius: 5;");

        // Business 
        HBox businessRow = new HBox(5);
        Label businessLabel = new Label("💼 BUSINESS:");
        businessLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #8e44ad;");
        Label businessSeats = new Label(businessAvailable + "/" + businessTotal + " seats");
        Label businessPriceLabel = new Label("$" + String.format("%.2f", businessPrice));
        businessPriceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");
        businessRow.getChildren().addAll(businessLabel, businessSeats, businessPriceLabel);

        // Ekonomi
        HBox economyRow = new HBox(5);
        Label economyLabel = new Label("💺 ECONOMY:");
        economyLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3498db;");
        Label economySeats = new Label(economyAvailable + "/" + economyTotal + " seats");
        Label economyPriceLabel = new Label("$" + String.format("%.2f", economyPrice));
        economyPriceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");
        economyRow.getChildren().addAll(economyLabel, economySeats, economyPriceLabel);

        seatInfo.getChildren().addAll(businessRow, economyRow);

        Button bookButton = new Button("Book This Flight");
        bookButton.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-padding: 10; -fx-background-radius: 5;");
        bookButton.setMaxWidth(Double.MAX_VALUE);
        bookButton.setOnAction(e -> initiateBooking(flight));

        VBox.setMargin(bookButton, new Insets(15, 0, 0, 0));

        detailsPanel.getChildren().addAll(titleLabel, new Separator(), info, seatInfoLabel, seatInfo, bookButton);
    }

    private HBox createInfoRow(String label, String value) {
        HBox row = new HBox(10);
        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-min-width: 80;");
        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        row.getChildren().addAll(labelNode, valueNode);
        return row;
    }

    private void initiateBooking(Flight flight) {
        // Koltuk seçimi ve yolcu bilgisi
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Book Flight: " + flight.getFlightNum());
        dialog.setHeaderText("Select your seat and enter passenger information");
        dialog.getDialogPane().setPrefWidth(500);
        dialog.getDialogPane().setPrefHeight(550);

        VBox content = new VBox(10);
        content.setPadding(new Insets(15));

        List<Seat> allSeats = flight.getPlane().getAllSeats();
        List<Seat> availableSeats = flight.getPlane().getAvailableSeats();

        // Koltuk sınıfı seçimi ve fiyat gösterimi
        Label seatClassLabel = new Label("Select Seat Class:");
        seatClassLabel.setStyle("-fx-font-weight: bold;");

        ComboBox<String> seatClassCombo = new ComboBox<>();
        long businessAvail = availableSeats.stream().filter(s -> s.getSeatClass() == SeatClass.BUSINESS).count();
        long economyAvail = availableSeats.stream().filter(s -> s.getSeatClass() == SeatClass.ECONOMY).count();
        double businessPrice = allSeats.stream().filter(s -> s.getSeatClass() == SeatClass.BUSINESS).findFirst()
                .map(Seat::getPrice).orElse(200.0);
        double economyPrice = allSeats.stream().filter(s -> s.getSeatClass() == SeatClass.ECONOMY).findFirst()
                .map(Seat::getPrice).orElse(100.0);

        seatClassCombo.getItems().addAll(
                "ECONOMY - $" + String.format("%.2f", economyPrice) + " (" + economyAvail + " available)",
                "BUSINESS - $" + String.format("%.2f", businessPrice) + " (" + businessAvail + " available)");
        seatClassCombo.setValue(seatClassCombo.getItems().get(0));

        // Fiyat gösterim etiketi
        Label priceLabel = new Label("Price: $" + String.format("%.2f", economyPrice));
        priceLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        // Koltuk seçimi
        Label seatLabel = new Label("Select Seat:");
        seatLabel.setStyle("-fx-font-weight: bold;");

        ComboBox<String> seatCombo = new ComboBox<>();

        // Sınıf seçimine göre koltuk combo'sunu güncelleme fonksiyonu
        Runnable updateSeatCombo = () -> {
            seatCombo.getItems().clear();
            SeatClass selectedClass = seatClassCombo.getValue().startsWith("ECONOMY") ? SeatClass.ECONOMY
                    : SeatClass.BUSINESS;
            double price = selectedClass == SeatClass.BUSINESS ? businessPrice : economyPrice;
            priceLabel.setText("Price: $" + String.format("%.2f", price));

            availableSeats.stream()
                    .filter(s -> s.getSeatClass() == selectedClass)
                    .sorted((s1, s2) -> {
                        int row1 = Integer.parseInt(s1.getSeatNum().replaceAll("[A-Z]", ""));
                        int row2 = Integer.parseInt(s2.getSeatNum().replaceAll("[A-Z]", ""));
                        return row1 != row2 ? row1 - row2 : s1.getSeatNum().compareTo(s2.getSeatNum());
                    })
                    .forEach(s -> seatCombo.getItems().add(s.getSeatNum() + " - Row " +
                            s.getSeatNum().replaceAll("[A-Z]", "") + " - $" + String.format("%.2f", s.getPrice())));

            if (!seatCombo.getItems().isEmpty()) {
                seatCombo.setValue(seatCombo.getItems().get(0));
            }
        };


        updateSeatCombo.run();

        // Sınıf değiştiğinde koltukları güncelle
        seatClassCombo.setOnAction(e -> updateSeatCombo.run());

        // Görsel koltuk haritası
        Label seatMapLabel = new Label("Seat Map (Green = Available, Red = Reserved):");
        seatMapLabel.setStyle("-fx-font-weight: bold;");

        GridPane seatGrid = createSeatGrid(flight, seatCombo);
        ScrollPane seatScrollPane = new ScrollPane(seatGrid);
        seatScrollPane.setPrefHeight(180);
        seatScrollPane.setMaxHeight(200);
        seatScrollPane.setFitToWidth(true);

        // Yolcu bilgisi
        Label passengerLabel = new Label("Passenger Information:");
        passengerLabel.setStyle("-fx-font-weight: bold;");

        TextField idField = new TextField();
        idField.setPromptText("Passport / ID Number");

        TextField nameField = new TextField();
        nameField.setPromptText("First Name");

        TextField surnameField = new TextField();
        surnameField.setPromptText("Last Name");

        TextField contactField = new TextField();
        contactField.setPromptText("Email or Phone");

        // Bagaj bilgisi
        Label baggageLabel = new Label("Baggage Information:");
        baggageLabel.setStyle("-fx-font-weight: bold;");

        Label allowanceLabel = new Label("Allowance: 15kg (Economy) / 30kg (Business)");
        allowanceLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        Runnable updateAllowance = () -> {
            boolean isBusiness = seatClassCombo.getValue() != null && seatClassCombo.getValue().contains("BUSINESS");
            allowanceLabel.setText("Allowance: " + (isBusiness ? "30kg" : "15kg"));
        };
        seatClassCombo.setOnAction(e -> {
            updateSeatCombo.run();
            updateAllowance.run();
        });
        updateAllowance.run();

        TextField baggageField = new TextField();
        baggageField.setPromptText("Baggage Weight (kg) - Optional");

        content.getChildren().addAll(
                seatClassLabel, seatClassCombo, priceLabel,
                new Separator(),
                seatLabel, seatCombo,
                seatMapLabel, seatScrollPane,
                new Separator(),
                passengerLabel, idField, nameField, surnameField, contactField,
                new Separator(),
                baggageLabel, allowanceLabel, baggageField);

        ScrollPane dialogScroll = new ScrollPane(content);
        dialogScroll.setFitToWidth(true);
        dialogScroll.setStyle("-fx-background-color: transparent;");

        dialog.getDialogPane().setContent(dialogScroll);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String contact = contactField.getText().trim();
            String baggageStr = baggageField.getText().trim();
            String selectedSeatStr = seatCombo.getValue();

            if (id.isEmpty() || name.isEmpty() || surname.isEmpty() || contact.isEmpty()) {
                showAlert("Please fill all passenger information", Alert.AlertType.WARNING);
                event.consume();
                return;
            }

            if (selectedSeatStr == null || selectedSeatStr.isEmpty()) {
                showAlert("Please select a seat", Alert.AlertType.WARNING);
                event.consume();
                return;
            }

            double baggageWeight = 0.0;
            if (!baggageStr.isEmpty()) {
                try {
                    baggageWeight = Double.parseDouble(baggageStr);
                    if (baggageWeight < 0)
                        throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    showAlert("Invalid baggage weight", Alert.AlertType.ERROR);
                    event.consume();
                    return;
                }
            }

            // Ekstra ücret onayını kontrol etme
            boolean isBusiness = seatClassCombo.getValue() != null && seatClassCombo.getValue().contains("BUSINESS");
            int allowance = isBusiness ? 30 : 15;

            if (baggageWeight > allowance) {
                double extraWeight = baggageWeight - allowance;
                double extraFee = extraWeight * 5.0;

                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Baggage Limit Exceeded");
                confirm.setHeaderText("Baggage exceeds allowance of " + allowance + "kg");
                confirm.setContentText(String.format(
                        "Extra weight: %.1fkg\nExtra Fee: $%.2f\n\nDo you want to proceed?", extraWeight, extraFee));

                Optional<ButtonType> confirmResult = confirm.showAndWait();
                if (confirmResult.isEmpty() || confirmResult.get() != ButtonType.OK) {
                    event.consume(); // Kullanıcı iptal etti
                }
            }
        });

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String contact = contactField.getText().trim();
            String baggageStr = baggageField.getText().trim();
            String selectedSeatStr = seatCombo.getValue();
            String seatNum = selectedSeatStr.split(" - ")[0];

            double baggageWeight = 0.0;
            if (!baggageStr.isEmpty()) {
                baggageWeight = Double.parseDouble(baggageStr);
            }

            makeReservation(flight, id, name, surname, contact, seatNum, baggageWeight);
        }
    }

    private GridPane createSeatGrid(Flight flight, ComboBox<String> seatCombo) {
        GridPane grid = new GridPane();
        grid.setHgap(3);
        grid.setVgap(3);
        grid.setPadding(new Insets(10));
        grid.setStyle("-fx-background-color: #f8f9fa;");

        String[] columns = { "A", "B", "C", "", "D", "E", "F" };
        int rows = flight.getPlane().getRowCount();

        // Başlık satırı
        for (int col = 0; col < columns.length; col++) {
            if (!columns[col].isEmpty()) {
                Label header = new Label(columns[col]);
                header.setStyle("-fx-font-weight: bold; -fx-min-width: 30; -fx-alignment: center;");
                grid.add(header, col + 1, 0);
            }
        }

        // Koltuk satırları
        for (int row = 1; row <= rows; row++) {
            // Satır numarası
            Label rowLabel = new Label(String.valueOf(row));
            rowLabel.setStyle("-fx-font-weight: bold; -fx-min-width: 25;");
            grid.add(rowLabel, 0, row);

            for (int col = 0; col < columns.length; col++) {
                if (columns[col].isEmpty()) {
                    // Koridor
                    Label aisle = new Label(" ");
                    aisle.setMinWidth(15);
                    grid.add(aisle, col + 1, row);
                } else {
                    String seatNum = row + columns[col];
                    Seat seat = flight.getPlane().getSeat(seatNum);

                    Button seatBtn = new Button(seatNum);
                    seatBtn.setMinSize(35, 25);
                    seatBtn.setMaxSize(35, 25);

                    if (seat != null) {
                        boolean isBusiness = seat.getSeatClass() == SeatClass.BUSINESS;

                        if (seat.isAvailable()) {
                            // Müsait koltuk
                            String color = isBusiness ? "#9b59b6" : "#27ae60";
                            seatBtn.setStyle(
                                    "-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 9px;");

                            final String seatNumber = seatNum;
                            seatBtn.setOnAction(e -> {
                                // Bu koltuğu seçmek için combo box'ı güncelle
                                for (String item : seatCombo.getItems()) {
                                    if (item.startsWith(seatNumber + " ")) {
                                        seatCombo.setValue(item);
                                        break;
                                    }
                                }
                            });
                        } else {
                            // Rezerve edilmiş koltuk
                            seatBtn.setStyle(
                                    "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 9px;");
                            seatBtn.setDisable(true);
                        }
                    }

                    grid.add(seatBtn, col + 1, row);
                }
            }
        }

        // Açıklama
        HBox legend = new HBox(15);
        legend.setPadding(new Insets(10, 0, 0, 0));
        legend.getChildren().addAll(
                createLegendItem("Business (Available)", "#9b59b6"),
                createLegendItem("Economy (Available)", "#27ae60"),
                createLegendItem("Reserved", "#e74c3c"));
        grid.add(legend, 0, rows + 1, 8, 1);

        return grid;
    }

    private HBox createLegendItem(String text, String color) {
        HBox item = new HBox(5);
        Label colorBox = new Label("  ");
        colorBox.setStyle("-fx-background-color: " + color + "; -fx-min-width: 15; -fx-min-height: 15;");
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 10px;");
        item.getChildren().addAll(colorBox, label);
        return item;
    }

    private void makeReservation(Flight flight, String id, String name, String surname, String contact, String seatNum,
            double baggageWeight) {
        try {
            Seat seat = flight.getPlane().getSeat(seatNum);

            if (seat == null) {
                showAlert("Invalid seat selection", Alert.AlertType.ERROR);
                return;
            }

            if (!seat.isAvailable()) {
                showAlert("This seat is no longer available", Alert.AlertType.ERROR);
                return;
            }

            // Verilen ID ile yolcu oluştur
            Passenger passenger = new Passenger(id, name, surname, contact);

            // Rezervasyon yap
            Reservation reservation = reservationManager.makeReservation(
                    flight, passenger, seatNum, currentUserId);

            if (reservation != null) {
                Ticket ticket = new Ticket(reservation, seat.getPrice());

                // Varsa bagaj ekle
                if (baggageWeight > 0) {
                    Baggage baggage = new Baggage("BAG-" + ticket.getTicketId(), baggageWeight);
                    ticket.addBaggage(baggage);
                }

                dataService.getTicketManager().addTicket(ticket);

                // Başarılı rezervasyon sonrası verileri dosyaya kaydet
                dataService.saveDataToFiles();

                StringBuilder msg = new StringBuilder();
                msg.append("Reservation & Ticketing successful!\n\n");
                msg.append("Ticket ID: ").append(ticket.getTicketId()).append("\n");
                msg.append("PNR Code: ").append(reservation.getReservationCode()).append("\n");
                msg.append("Flight: ").append(flight.getFlightNum()).append("\n");
                msg.append("Seat: ").append(seatNum).append(" (").append(seat.getSeatClass()).append(")\n");
                msg.append("Baggage: ").append(baggageWeight > 0 ? baggageWeight + "kg" : "None").append("\n");

                if (ticket.getBaggage() != null && ticket.getBaggage().getExtraFee() > 0) {
                    msg.append("Extra Fee: $").append(String.format("%.2f", ticket.getBaggage().getExtraFee()))
                            .append(" (Overweight)\n");
                }

                msg.append("Total Price: $").append(String.format("%.2f", ticket.getTotalPrice())).append("\n");
                msg.append("Passenger: ").append(name).append(" ").append(surname);

                showAlert(msg.toString(), Alert.AlertType.INFORMATION);

                // Uçuş detayları panelini ve arama sonuçlarını yenile
                showFlightDetails(flight);
                loadAllAvailableFlights();
            } else {
                showAlert("Reservation failed. Please try again.", Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            showAlert("Error making reservation: " + e.getMessage(), Alert.AlertType.ERROR);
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
