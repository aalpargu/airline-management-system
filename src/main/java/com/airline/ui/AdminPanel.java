package com.airline.ui;

import com.airline.model.*;
import com.airline.model.enums.SeatClass;
import com.airline.model.enums.StaffRole;
import com.airline.service.FlightManager;
import com.airline.service.ReservationManager;
import com.airline.service.StaffManager;
import com.airline.service.SharedDataService;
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

//Admin paneli
public class AdminPanel extends BorderPane {

    private SharedDataService dataService;
    private FlightManager flightManager;
    private ReservationManager reservationManager;
    private StaffManager staffManager;
    private TableView<Flight> flightsTable;
    private TableView<Reservation> reservationsTable;
    private TableView<Staff> staffTable;
    private String currentUsername;

    public AdminPanel(String username) {
        this.currentUsername = username;

        this.dataService = SharedDataService.getInstance();
        this.dataService.initializeSampleData();

        this.flightManager = dataService.getFlightManager();
        this.reservationManager = dataService.getReservationManager();
        this.staffManager = dataService.getStaffManager();

        int removedReservations = reservationManager.removeReservationsForExpiredFlights();
        int removedFlights = flightManager.removeExpiredFlights();
        if (removedFlights > 0 || removedReservations > 0) {
            dataService.refreshSearchEngine();
            dataService.saveDataToFiles();
        }

        initializeUI();
    }

    private void initializeUI() {
        setStyle("-fx-background-color: #f5f5f5;");

        VBox topBar = createTopBar();
        setTop(topBar);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab flightTab = new Tab("Flight Management");
        flightTab.setContent(createFlightManagementTab());

        Tab reservationTab = new Tab("All Reservations");
        reservationTab.setContent(createReservationsTab());

        Tab statsTab = new Tab("Statistics");
        statsTab.setContent(createStatisticsTab());

        Tab staffTab = new Tab("Staff Management");
        staffTab.setContent(createStaffManagementTab());

        tabPane.getTabs().addAll(flightTab, reservationTab, statsTab, staffTab);

        setCenter(tabPane);
    }

    private VBox createTopBar() {
        VBox topBar = new VBox();
        topBar.setPadding(new Insets(20));
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #2c3e50, #34495e);");

        Label titleLabel = new Label("⚙ Admin Panel");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitleLabel = new Label("Staff access only");
        subtitleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ecf0f1;");

        topBar.getChildren().addAll(titleLabel, subtitleLabel);
        return topBar;
    }

    private VBox createFlightManagementTab() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Button addButton = new Button("+ Add Flight");
        addButton.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 10 20; -fx-background-radius: 5;");
        addButton.setOnAction(e -> showAddFlightDialog());

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 10 20; -fx-background-radius: 5;");
        refreshButton.setOnAction(e -> refreshFlightTable());

        toolbar.getChildren().addAll(addButton, refreshButton);

        flightsTable = new TableView<>();
        flightsTable.setStyle("-fx-background-color: white;");

        TableColumn<Flight, String> flightNumCol = new TableColumn<>("Flight No");
        flightNumCol.setCellValueFactory(new PropertyValueFactory<>("flightNum"));
        flightNumCol.setPrefWidth(100);

        TableColumn<Flight, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(cellData -> {
            String route = cellData.getValue().getRoute().getDepartureCity() + " → " +
                    cellData.getValue().getRoute().getArrivalCity();
            return javafx.beans.binding.Bindings.createStringBinding(() -> route);
        });
        routeCol.setPrefWidth(180);

        TableColumn<Flight, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(100);

        TableColumn<Flight, LocalTime> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("departureTime"));
        timeCol.setPrefWidth(80);

        TableColumn<Flight, String> planeCol = new TableColumn<>("Aircraft");
        planeCol.setCellValueFactory(cellData -> {
            String model = cellData.getValue().getPlane().getPlaneModel();
            return javafx.beans.binding.Bindings.createStringBinding(() -> model);
        });
        planeCol.setPrefWidth(120);

        TableColumn<Flight, String> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(cellData -> {
            int total = cellData.getValue().getPlane().getCapacity();
            int available = cellData.getValue().getPlane().getAvailableSeatCount();
            String info = available + "/" + total;
            return javafx.beans.binding.Bindings.createStringBinding(() -> info);
        });
        capacityCol.setPrefWidth(100);

        TableColumn<Flight, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(200);
        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox buttonsBox = new HBox(5);

            {
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px;");
                editBtn.setOnAction(event -> {
                    Flight flight = getTableView().getItems().get(getIndex());
                    showEditFlightDialog(flight);
                });

                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px;");
                deleteBtn.setOnAction(event -> {
                    Flight flight = getTableView().getItems().get(getIndex());
                    deleteFlight(flight, flightsTable);
                });

                buttonsBox.getChildren().addAll(editBtn, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttonsBox);
                }
            }
        });

        flightsTable.getColumns().addAll(flightNumCol, routeCol, dateCol, timeCol,
                planeCol, capacityCol, actionsCol);

        refreshFlightTable();
        ObservableList<Flight> flights = FXCollections.observableArrayList(flightManager.getAllFlights());
        flightsTable.setItems(flights);

        VBox.setVgrow(flightsTable, Priority.ALWAYS);

        container.getChildren().addAll(toolbar, flightsTable);
        return container;
    }

    private VBox createReservationsTab() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("All System Reservations");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 10 20; -fx-background-radius: 5;");
        refreshButton.setOnAction(e -> refreshReservationsTable());

        toolbar.getChildren().addAll(titleLabel, refreshButton);

        reservationsTable = new TableView<>();
        reservationsTable.setStyle("-fx-background-color: white;");

        TableColumn<Reservation, String> pnrCol = new TableColumn<>("PNR");
        pnrCol.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        pnrCol.setPrefWidth(100);

        TableColumn<Reservation, String> passengerCol = new TableColumn<>("Passenger");
        passengerCol.setCellValueFactory(cellData -> {
            String name = cellData.getValue().getPassenger().getName() + " " +
                    cellData.getValue().getPassenger().getSurname();
            return javafx.beans.binding.Bindings.createStringBinding(() -> name);
        });
        passengerCol.setPrefWidth(150);

        TableColumn<Reservation, String> flightCol = new TableColumn<>("Flight");
        flightCol.setCellValueFactory(cellData -> {
            String flightNum = cellData.getValue().getFlight().getFlightNum();
            return javafx.beans.binding.Bindings.createStringBinding(() -> flightNum);
        });
        flightCol.setPrefWidth(80);

        TableColumn<Reservation, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(cellData -> {
            String route = cellData.getValue().getFlight().getRoute().getDepartureCity() + " → " +
                    cellData.getValue().getFlight().getRoute().getArrivalCity();
            return javafx.beans.binding.Bindings.createStringBinding(() -> route);
        });
        routeCol.setPrefWidth(130);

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
        statusCol.setPrefWidth(70);

        TableColumn<Reservation, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(150);
        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox buttonsBox = new HBox(5);

            {
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px;");
                editBtn.setOnAction(event -> {
                    Reservation reservation = getTableView().getItems().get(getIndex());
                    showEditReservationDialog(reservation);
                });

                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px;");
                deleteBtn.setOnAction(event -> {
                    Reservation reservation = getTableView().getItems().get(getIndex());
                    deleteReservation(reservation);
                });

                buttonsBox.getChildren().addAll(editBtn, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttonsBox);
                }
            }
        });

        reservationsTable.getColumns().addAll(pnrCol, passengerCol, flightCol, routeCol, seatCol, statusCol,
                actionsCol);

        refreshReservationsTable();

        VBox.setVgrow(reservationsTable, Priority.ALWAYS);

        container.getChildren().addAll(toolbar, reservationsTable);
        return container;
    }

    private VBox createStatisticsTab() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(30));
        container.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("System Statistics");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(30);
        statsGrid.setVgap(20);
        statsGrid.setAlignment(Pos.CENTER);

        int totalFlights = flightManager.getAllFlights().size();
        VBox flightsCard = createStatCard("✈", "Total Flights", String.valueOf(totalFlights), "#3498db");


        int totalReservations = reservationManager.getAllReservations().size();
        VBox reservationsCard = createStatCard("📋", "Total Reservations", String.valueOf(totalReservations),
                "#27ae60");

        long activeReservations = reservationManager.getAllReservations().stream()
                .filter(Reservation::isActive)
                .count();
        VBox activeCard = createStatCard("✓", "Active Reservations", String.valueOf(activeReservations), "#f39c12");

        long cancelledReservations = totalReservations - activeReservations;
        VBox cancelledCard = createStatCard("✗", "Cancelled", String.valueOf(cancelledReservations), "#e74c3c");

        statsGrid.add(flightsCard, 0, 0);
        statsGrid.add(reservationsCard, 1, 0);
        statsGrid.add(activeCard, 0, 1);
        statsGrid.add(cancelledCard, 1, 1);

        container.getChildren().addAll(titleLabel, statsGrid);
        return container;
    }

    private VBox createStaffManagementTab() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));

        Label titleLabel = new Label("Staff Management");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Button addButton = new Button("+ Add Staff");
        addButton.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 10 20; -fx-background-radius: 5;");
        addButton.setOnAction(e -> showAddStaffDialog());

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 10 20; -fx-background-radius: 5;");
        refreshButton.setOnAction(e -> refreshStaffTable());

        Label statsLabel = new Label();
        statsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        updateStaffStats(statsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        toolbar.getChildren().addAll(addButton, refreshButton, spacer, statsLabel);

        staffTable = new TableView<>();
        staffTable.setStyle("-fx-background-color: white;");

        TableColumn<Staff, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("staffId"));
        idCol.setPrefWidth(70);

        TableColumn<Staff, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(
                cellData -> javafx.beans.binding.Bindings.createStringBinding(() -> cellData.getValue().getFullName()));
        nameCol.setPrefWidth(150);

        TableColumn<Staff, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(180);

        TableColumn<Staff, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setPrefWidth(130);

        TableColumn<Staff, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(cellData -> javafx.beans.binding.Bindings
                .createStringBinding(() -> cellData.getValue().getRole().getDisplayName()));
        roleCol.setPrefWidth(120);

        TableColumn<Staff, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> javafx.beans.binding.Bindings
                .createStringBinding(() -> cellData.getValue().getStatusDisplay()));
        statusCol.setPrefWidth(80);
        statusCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("Active".equals(item)) {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });

        TableColumn<Staff, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setPrefWidth(150);
        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox buttonsBox = new HBox(5);

            {
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px;");
                editBtn.setOnAction(event -> {
                    Staff staff = getTableView().getItems().get(getIndex());
                    showEditStaffDialog(staff);
                });

                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px;");
                deleteBtn.setOnAction(event -> {
                    Staff staff = getTableView().getItems().get(getIndex());
                    deleteStaff(staff);
                });

                buttonsBox.getChildren().addAll(editBtn, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttonsBox);
                }
            }
        });

        staffTable.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, roleCol, statusCol, actionsCol);
        refreshStaffTable();

        VBox.setVgrow(staffTable, Priority.ALWAYS);
        container.getChildren().addAll(titleLabel, toolbar, staffTable);
        return container;
    }

    private void updateStaffStats(Label statsLabel) {
        int total = staffManager.getStaffCount();
        int active = staffManager.getActiveStaffCount();
        statsLabel.setText("Total: " + total + " | Active: " + active + " | Inactive: " + (total - active));
    }

    private void refreshStaffTable() {
        if (staffTable != null) {
            staffTable.getItems().clear();
            ObservableList<Staff> staff = FXCollections.observableArrayList(staffManager.getAllStaff());
            staffTable.setItems(staff);
            staffTable.refresh();
        }
    }

    private void showAddStaffDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Staff");
        dialog.setHeaderText("Enter staff details");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("First Name");

        TextField surnameField = new TextField();
        surnameField.setPromptText("Last Name");

        TextField emailField = new TextField();
        emailField.setPromptText("email@airline.com");

        TextField phoneField = new TextField();
        phoneField.setPromptText("+90 555 123 4567");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password for login");

        ComboBox<StaffRole> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(StaffRole.values());
        roleCombo.setValue(StaffRole.BOOKING_AGENT);

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(surnameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Phone:"), 0, 3);
        grid.add(phoneField, 1, 3);
        grid.add(new Label("Password:"), 0, 4);
        grid.add(passwordField, 1, 4);
        grid.add(new Label("Role:"), 0, 5);
        grid.add(roleCombo, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = passwordField.getText();
            StaffRole role = roleCombo.getValue();

            if (name.isEmpty() || surname.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showAlert("Please fill in all required fields (Name, Surname, Email, Password)",
                        Alert.AlertType.WARNING);
                return;
            }

            String staffId = staffManager.generateStaffId();
            Staff newStaff = new Staff(staffId, name, surname, email, phone, password, role);

            if (staffManager.addStaff(newStaff)) {
                dataService.saveDataToFiles();
                refreshStaffTable();
                showAlert("Staff member added successfully!\nID: " + staffId, Alert.AlertType.INFORMATION);
            } else {
                showAlert("Failed to add staff member.", Alert.AlertType.ERROR);
            }
        }
    }

    private void showEditStaffDialog(Staff staff) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Staff");
        dialog.setHeaderText("Edit staff: " + staff.getFullName() + " (" + staff.getStaffId() + ")");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(staff.getName());
        TextField surnameField = new TextField(staff.getSurname());
        TextField emailField = new TextField(staff.getEmail());
        TextField phoneField = new TextField(staff.getPhone());

        ComboBox<StaffRole> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(StaffRole.values());
        roleCombo.setValue(staff.getRole());

        CheckBox activeCheckBox = new CheckBox("Active");
        activeCheckBox.setSelected(staff.isActive());

        grid.add(new Label("First Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(surnameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Phone:"), 0, 3);
        grid.add(phoneField, 1, 3);
        grid.add(new Label("Role:"), 0, 4);
        grid.add(roleCombo, 1, 4);
        grid.add(new Label("Status:"), 0, 5);
        grid.add(activeCheckBox, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            staff.setName(nameField.getText().trim());
            staff.setSurname(surnameField.getText().trim());
            staff.setEmail(emailField.getText().trim());
            staff.setPhone(phoneField.getText().trim());
            staff.setRole(roleCombo.getValue());
            staff.setActive(activeCheckBox.isSelected());

            if (staffManager.updateStaff(staff)) {
                dataService.saveDataToFiles();
                refreshStaffTable();
                showAlert("Staff member updated successfully!", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Failed to update staff member.", Alert.AlertType.ERROR);
            }
        }
    }

    private void deleteStaff(Staff staff) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Staff");
        confirm.setHeaderText("Delete staff member " + staff.getFullName() + "?");
        confirm.setContentText("ID: " + staff.getStaffId() + "\n" +
                "Role: " + staff.getRole().getDisplayName() + "\n" +
                "Email: " + staff.getEmail() + "\n\n" +
                "This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (staffManager.deleteStaff(staff.getStaffId())) {
                dataService.saveDataToFiles();
                refreshStaffTable();
                showAlert("Staff member deleted successfully", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Failed to delete staff member", Alert.AlertType.ERROR);
            }
        }
    }

    private VBox createStatCard(String icon, String label, String value, String color) {
        VBox card = new VBox(10);
        card.setPrefSize(200, 120);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 2);");

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 36px;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        Label labelLabel = new Label(label);
        labelLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        card.getChildren().addAll(iconLabel, valueLabel, labelLabel);
        return card;
    }

    private void showAddFlightDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Flight");
        dialog.setHeaderText("Enter flight details");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField flightNumField = new TextField();
        flightNumField.setPromptText("TK1234");

        TextField depCityField = new TextField();
        depCityField.setPromptText("Istanbul");

        TextField arrCityField = new TextField();
        arrCityField.setPromptText("London");

        TextField distanceField = new TextField();
        distanceField.setPromptText("2000");

        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(1));

        TextField timeField = new TextField();
        timeField.setPromptText("10:00");

        TextField durationField = new TextField();
        durationField.setPromptText("180");

        TextField planeIdField = new TextField();
        planeIdField.setPromptText("TC-JVA");

        TextField planeModelField = new TextField();
        planeModelField.setPromptText("Boeing 737");

        grid.add(new Label("Flight Number:"), 0, 0);
        grid.add(flightNumField, 1, 0);
        grid.add(new Label("From:"), 0, 1);
        grid.add(depCityField, 1, 1);
        grid.add(new Label("To:"), 0, 2);
        grid.add(arrCityField, 1, 2);
        grid.add(new Label("Distance (km):"), 0, 3);
        grid.add(distanceField, 1, 3);
        grid.add(new Label("Date:"), 0, 4);
        grid.add(datePicker, 1, 4);
        grid.add(new Label("Time (HH:mm):"), 0, 5);
        grid.add(timeField, 1, 5);
        grid.add(new Label("Duration (min):"), 0, 6);
        grid.add(durationField, 1, 6);
        grid.add(new Label("Plane ID:"), 0, 7);
        grid.add(planeIdField, 1, 7);
        grid.add(new Label("Plane Model:"), 0, 8);
        grid.add(planeModelField, 1, 8);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Route route = new Route(depCityField.getText(), arrCityField.getText(),
                        Integer.parseInt(distanceField.getText()));
                Plane plane = new Plane(planeIdField.getText(), planeModelField.getText());

                String[] timeParts = timeField.getText().split(":");
                LocalTime time = LocalTime.of(Integer.parseInt(timeParts[0]), Integer.parseInt(timeParts[1]));

                Flight flight = new Flight(
                        flightNumField.getText(),
                        route,
                        datePicker.getValue(),
                        time,
                        Integer.parseInt(durationField.getText()),
                        plane);

                flightManager.addFlight(flight);
                // Refresh search engine so FlightSearchScreen can find new flights
                dataService.refreshSearchEngine();
                // Save data to files
                dataService.saveDataToFiles();
                showAlert("Flight added successfully!", Alert.AlertType.INFORMATION);
                refreshFlightTable();

            } catch (Exception e) {
                showAlert("Error adding flight: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void showEditFlightDialog(Flight flight) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Flight");
        dialog.setHeaderText("Edit flight: " + flight.getFlightNum());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        Label infoLabel = new Label("Route: " + flight.getRoute().getDepartureCity() +
                " → " + flight.getRoute().getArrivalCity());
        infoLabel.setStyle("-fx-font-weight: bold;");


        DatePicker datePicker = new DatePicker(flight.getDate());

        TextField timeField = new TextField(flight.getDepartureTime().toString());
        timeField.setPromptText("HH:mm");

        TextField durationField = new TextField(String.valueOf(flight.getDuration()));
        durationField.setPromptText("Duration in minutes");

        grid.add(infoLabel, 0, 0, 2, 1);
        grid.add(new Label("Date:"), 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(new Label("Departure Time (HH:mm):"), 0, 2);
        grid.add(timeField, 1, 2);
        grid.add(new Label("Duration (min):"), 0, 3);
        grid.add(durationField, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
         
                flight.setDate(datePicker.getValue());

                String[] timeParts = timeField.getText().split(":");
                LocalTime newTime = LocalTime.of(Integer.parseInt(timeParts[0]), Integer.parseInt(timeParts[1]));
                flight.setDepartureTime(newTime);

                flight.setDuration(Integer.parseInt(durationField.getText()));

                dataService.refreshSearchEngine();
                dataService.saveDataToFiles();
                refreshFlightTable();
                showAlert("Flight updated successfully!", Alert.AlertType.INFORMATION);

            } catch (Exception e) {
                showAlert("Error updating flight: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void refreshFlightTable() {
        if (flightsTable != null) {
            ObservableList<Flight> flights = FXCollections.observableArrayList(flightManager.getAllFlights());
            flightsTable.setItems(flights);
        }
    }

    private void deleteFlight(Flight flight, TableView<Flight> table) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Flight");
        confirm.setHeaderText("Delete flight " + flight.getFlightNum() + "?");
        confirm.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            flightManager.deleteFlight(flight.getFlightNum());
  
            dataService.refreshSearchEngine();
   
            dataService.saveDataToFiles();
            table.getItems().remove(flight);
            showAlert("Flight deleted successfully", Alert.AlertType.INFORMATION);
        }
    }

    private void refreshReservationsTable() {
        if (reservationsTable != null) {
            reservationsTable.getItems().clear();
            List<Reservation> allReservations = reservationManager.getAllReservations();
            ObservableList<Reservation> reservationList = FXCollections.observableArrayList(allReservations);
            reservationsTable.setItems(reservationList);
            reservationsTable.refresh();
        }
    }

    private void showEditReservationDialog(Reservation reservation) {
        if (!reservation.isActive()) {
            showAlert("Cannot edit cancelled reservations.", Alert.AlertType.WARNING);
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Reservation");
        dialog.setHeaderText("Edit reservation: " + reservation.getReservationCode());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        Label passengerLabel = new Label("Passenger: " + reservation.getPassenger().getName() +
                " " + reservation.getPassenger().getSurname());
        passengerLabel.setStyle("-fx-font-weight: bold;");

        Label flightLabel = new Label("Flight: " + reservation.getFlight().getFlightNum() +
                " (" + reservation.getFlight().getRoute().getDepartureCity() +
                " → " + reservation.getFlight().getRoute().getArrivalCity() + ")");

        Label currentSeatLabel = new Label("Current Seat: " + reservation.getSeat().getSeatNum() +
                " (" + reservation.getSeat().getSeatClass() + ")");

        List<Seat> availableSeats = reservation.getFlight().getPlane().getAvailableSeats();
        availableSeats.sort((s1, s2) -> {
            String num1 = s1.getSeatNum();
            String num2 = s2.getSeatNum();
            int row1 = Integer.parseInt(num1.replaceAll("[A-Z]", ""));
            int row2 = Integer.parseInt(num2.replaceAll("[A-Z]", ""));
            if (row1 != row2)
                return row1 - row2;
            return num1.compareTo(num2);
        });

        ObservableList<String> seatOptions = FXCollections.observableArrayList();
        seatOptions.add(reservation.getSeat().getSeatNum() + " (Current)");
        for (Seat seat : availableSeats) {
            seatOptions.add(seat.getSeatNum() + " - " + seat.getSeatClass());
        }

        ComboBox<String> seatComboBox = new ComboBox<>(seatOptions);
        seatComboBox.getSelectionModel().selectFirst();
        seatComboBox.setPrefWidth(200);

        grid.add(passengerLabel, 0, 0, 2, 1);
        grid.add(flightLabel, 0, 1, 2, 1);
        grid.add(currentSeatLabel, 0, 2, 2, 1);
        grid.add(new Label("New Seat:"), 0, 3);
        grid.add(seatComboBox, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            String selectedSeat = seatComboBox.getValue();

            if (selectedSeat != null && !selectedSeat.contains("(Current)")) {
   
                String newSeatNum = selectedSeat.split(" - ")[0].trim();

                boolean success = reservationManager.updateReservationSeat(
                        reservation.getReservationCode(), newSeatNum);

                if (success) {
                    dataService.saveDataToFiles();
                    refreshReservationsTable();
                    showAlert("Reservation updated successfully!\nNew seat: " + newSeatNum,
                            Alert.AlertType.INFORMATION);
                } else {
                    showAlert("Failed to update reservation. Seat may no longer be available.",
                            Alert.AlertType.ERROR);
                }
            }
        }
    }

    private void deleteReservation(Reservation reservation) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Reservation");
        confirm.setHeaderText("Delete reservation " + reservation.getReservationCode() + "?");
        confirm.setContentText("Passenger: " + reservation.getPassenger().getName() + " " +
                reservation.getPassenger().getSurname() + "\n" +
                "Flight: " + reservation.getFlight().getFlightNum() + "\n" +
                "Seat: " + reservation.getSeat().getSeatNum() + "\n\n" +
                "This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = reservationManager.deleteReservation(reservation.getReservationCode());

            if (success) {
                dataService.saveDataToFiles();
                refreshReservationsTable();
                showAlert("Reservation deleted successfully", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Failed to delete reservation", Alert.AlertType.ERROR);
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
