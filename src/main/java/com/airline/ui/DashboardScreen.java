package com.airline.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

//Ana panel ekranı(modüller arası geçişi sağlar)
public class DashboardScreen extends BorderPane {

    private Stage primaryStage;
    private String username;
    private String userType;

    public DashboardScreen(Stage primaryStage, String username, String userType) {
        this.primaryStage = primaryStage;
        this.username = username;
        this.userType = userType;
        initializeUI();
    }

    private void initializeUI() {
        setStyle("-fx-background-color: #ecf0f1;");

        setTop(createTopBar());
        setCenter(createMainContent());
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #2c3e50, #3498db);");

        Label titleLabel = new Label("✈ Airline Management System");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label(username + " (" + userType + ")");
        userLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white;");

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                        "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 5;");
        logoutButton.setOnAction(e -> logout());

        topBar.getChildren().addAll(titleLabel, spacer, userLabel, logoutButton);
        return topBar;
    }

    private VBox createMainContent() {
        VBox content = new VBox(30);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.TOP_CENTER);

        Label welcomeLabel = new Label("Welcome to Dashboard");
        welcomeLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subtitleLabel = new Label("Select a module to continue");
        subtitleLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");

        GridPane moduleGrid = createModuleGrid();

        content.getChildren().addAll(welcomeLabel, subtitleLabel, moduleGrid);
        return content;
    }

    private GridPane createModuleGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(30);
        grid.setAlignment(Pos.CENTER);

        VBox multithreadingCard = createModuleCard(
                "🔄 Multithreading Demo",
                "Concurrent seat reservation\n& Async report generation",
                "#3498db",
                () -> openMultithreadingDemo());
        multithreadingCard.setStyle(multithreadingCard.getStyle() +
                "-fx-border-color: #e74c3c; -fx-border-width: 3; -fx-border-radius: 10;");

        Label requiredLabel = new Label("⭐ PROJECT REQUIREMENT");
        requiredLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        multithreadingCard.getChildren().add(0, requiredLabel);

        VBox flightSearchCard = createModuleCard(
                "✈ Flight Search",
                "Search and book flights",
                "#27ae60",
                () -> openFlightSearch());

        VBox reservationsCard = createModuleCard(
                "📋 My Reservations",
                "View and manage bookings",
                "#f39c12",
                () -> openReservations());

        VBox adminCard = createModuleCard(
                "⚙ Admin Panel",
                "Manage flights and system",
                "#9b59b6",
                () -> openAdminPanel());

        if (!userType.equals("Staff")) {
            adminCard.setOpacity(0.5);
            adminCard.setDisable(true);
        }

        grid.add(multithreadingCard, 0, 0);
        grid.add(flightSearchCard, 1, 0);
        grid.add(reservationsCard, 0, 1);
        grid.add(adminCard, 1, 1);

        return grid;
    }

    private VBox createModuleCard(String title, String description, String color, Runnable action) {
        VBox card = new VBox(15);
        card.setPrefSize(300, 180);
        card.setPadding(new Insets(25));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3); " +
                        "-fx-cursor: hand;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d; -fx-text-alignment: center;");
        descLabel.setWrapText(true);
        descLabel.setAlignment(Pos.CENTER);

        card.getChildren().addAll(titleLabel, descLabel);

        card.setOnMouseEntered(e -> {
            card.setStyle(card.getStyle() + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;");
        });
        card.setOnMouseExited(e -> {
            card.setStyle(card.getStyle().replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", ""));
        });

        card.setOnMouseClicked(e -> action.run());

        return card;
    }

    private void openMultithreadingDemo() {
        MultithreadingDemoScreen demoScreen = new MultithreadingDemoScreen();
        showModuleInSameWindow(demoScreen, "🔄 Multithreading Demo");
    }

    private void openFlightSearch() {
        FlightSearchScreen flightSearch = new FlightSearchScreen(username);
        showModuleInSameWindow(flightSearch, "✈ Flight Search & Booking");
    }

    private void openReservations() {
        ReservationManagementScreen reservations = new ReservationManagementScreen(username);
        showModuleInSameWindow(reservations, "📋 My Reservations");
    }

    private void openAdminPanel() {
        if (!userType.equals("Staff")) {
            showError("Admin panel is only accessible to staff members.");
            return;
        }
        AdminPanel adminPanel = new AdminPanel(username);
        showModuleInSameWindow(adminPanel, "⚙ Admin Panel");
    }

    // Bir modül ekranını aynı pencerede geri butonuyla gösterir
    private void showModuleInSameWindow(BorderPane moduleScreen, String title) {
        // Geri butonunu oluştur
        BorderPane wrapper = new BorderPane();

        
        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(10, 15, 10, 15));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #34495e, #2c3e50);");

        Button backButton = new Button("← Back to Dashboard");
        backButton.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 12px; -fx-padding: 8 15; -fx-background-radius: 5;");
        backButton.setOnAction(e -> {
            // Ana panele dön
            Scene scene = new Scene(new DashboardScreen(primaryStage, username, userType),
                    primaryStage.getScene().getWidth(), primaryStage.getScene().getHeight());
            primaryStage.setScene(scene);
            primaryStage.setTitle("✈ Airline Management System - Dashboard");
        });

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label(username + " (" + userType + ")");
        userLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ecf0f1;");

        topBar.getChildren().addAll(backButton, titleLabel, spacer, userLabel);

        wrapper.setTop(topBar);
        wrapper.setCenter(moduleScreen);

        Scene scene = new Scene(wrapper, primaryStage.getScene().getWidth(), primaryStage.getScene().getHeight());
        primaryStage.setScene(scene);
        primaryStage.setTitle(title);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("An error occurred");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void logout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Are you sure you want to logout?");
        confirm.setContentText("You will be returned to the login screen.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                LoginScreen loginScreen = new LoginScreen(primaryStage);
                Scene scene = new Scene(loginScreen, 700, 550);
                primaryStage.setScene(scene);
                primaryStage.setTitle("✈ Airline Management - Login");
            }
        });
    }
}
