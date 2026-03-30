package com.airline.ui;

import com.airline.model.Staff;
import com.airline.model.User;
import com.airline.service.SharedDataService;
import com.airline.service.StaffManager;
import com.airline.service.UserManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Optional;

//Login Paneli
public class LoginScreen extends VBox {

    private Stage primaryStage;
    private ComboBox<String> userTypeCombo;
    private TextField usernameField;
    private PasswordField passwordField;
    private Button loginButton;
    private Button registerButton;
    private Label messageLabel;
    private Label usernameLabel;

    private SharedDataService dataService;
    private StaffManager staffManager;
    private UserManager userManager;

    public LoginScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.dataService = SharedDataService.getInstance();
        this.dataService.initializeSampleData();
        this.staffManager = dataService.getStaffManager();
        this.userManager = dataService.getUserManager();
        initializeUI();
    }

    private void initializeUI() {
        setSpacing(20);
        setPadding(new Insets(40));
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: linear-gradient(to bottom, #2c3e50, #3498db);");

        // Logo/Başlık
        Label titleLabel = new Label("✈ Airline Management System");
        titleLabel.setStyle(
                "-fx-font-size: 32px; -fx-font-weight: bold; " +
                        "-fx-text-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");

        // Giriş formu
        VBox formBox = createLoginForm();

        // Mesaj etiketi
        messageLabel = new Label("");
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        getChildren().addAll(titleLabel, formBox, messageLabel);
    }

    private VBox createLoginForm() {
        VBox formBox = new VBox(15);
        formBox.setMaxWidth(420);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(30));
        formBox.setStyle(
                "-fx-background-color: white; " +
                        "-fx-background-radius: 15; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);");

        Label formTitle = new Label("Login");
        formTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Kullanıcı tipi seçimi
        HBox userTypeBox = new HBox(10);
        userTypeBox.setAlignment(Pos.CENTER_LEFT);
        Label userTypeLabel = new Label("Login as:");
        userTypeLabel.setStyle("-fx-font-size: 14px; -fx-min-width: 100;");

        userTypeCombo = new ComboBox<>();
        userTypeCombo.getItems().addAll("User", "Staff");
        userTypeCombo.setValue("User");
        userTypeCombo.setPrefWidth(250);
        userTypeCombo.setStyle("-fx-font-size: 14px;");
        userTypeCombo.setOnAction(e -> updateFormLabels());

        userTypeBox.getChildren().addAll(userTypeLabel, userTypeCombo);

        // Kullanıcı adı/E-posta alanı
        HBox usernameBox = new HBox(10);
        usernameBox.setAlignment(Pos.CENTER_LEFT);
        usernameLabel = new Label("Username:");
        usernameLabel.setStyle("-fx-font-size: 14px; -fx-min-width: 100;");

        usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setPrefWidth(250);
        usernameField.setStyle("-fx-font-size: 14px;");

        usernameBox.getChildren().addAll(usernameLabel, usernameField);

        // Şifre alanı
        HBox passwordBox = new HBox(10);
        passwordBox.setAlignment(Pos.CENTER_LEFT);
        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle("-fx-font-size: 14px; -fx-min-width: 100;");

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setPrefWidth(250);
        passwordField.setStyle("-fx-font-size: 14px;");

        passwordBox.getChildren().addAll(passwordLabel, passwordField);

        // Butonlar
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        loginButton = new Button("Login");
        loginButton.setPrefWidth(165);
        loginButton.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-font-weight: bold; " +
                        "-fx-padding: 12; -fx-background-radius: 5;");
        loginButton.setOnAction(e -> handleLogin());

        registerButton = new Button("Register");
        registerButton.setPrefWidth(165);
        registerButton.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                        "-fx-font-size: 14px; -fx-font-weight: bold; " +
                        "-fx-padding: 12; -fx-background-radius: 5;");
        registerButton.setOnAction(e -> showRegisterDialog());

        buttonBox.getChildren().addAll(loginButton, registerButton);

        passwordField.setOnAction(e -> handleLogin());

        // Bilgi etiketi
        Label infoLabel = new Label("💡 Staff: use email + password | User: use username + password");
        infoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");
        infoLabel.setWrapText(true);

        formBox.getChildren().addAll(
                formTitle,
                new Separator(),
                userTypeBox,
                usernameBox,
                passwordBox,
                buttonBox,
                infoLabel);

        return formBox;
    }

    private void updateFormLabels() {
        String userType = userTypeCombo.getValue();
        if ("Staff".equals(userType)) {
            usernameLabel.setText("Email:");
            usernameField.setPromptText("Enter staff email");
            registerButton.setDisable(true);
            registerButton.setStyle(
                    "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
                            "-fx-font-size: 14px; -fx-font-weight: bold; " +
                            "-fx-padding: 12; -fx-background-radius: 5;");
        } else {
            usernameLabel.setText("Username:");
            usernameField.setPromptText("Enter username");
            registerButton.setDisable(false);
            registerButton.setStyle(
                    "-fx-background-color: #27ae60; -fx-text-fill: white; " +
                            "-fx-font-size: 14px; -fx-font-weight: bold; " +
                            "-fx-padding: 12; -fx-background-radius: 5;");
        }
    }

    private void handleLogin() {
        String usernameOrEmail = usernameField.getText().trim();
        String password = passwordField.getText();
        String userType = userTypeCombo.getValue();

        // Doğrulama
        if (usernameOrEmail.isEmpty() || password.isEmpty()) {
            showMessage("Please enter both username/email and password", false);
            return;
        }

        if ("Staff".equals(userType)) {
            // Personel girişi - e-posta ile
            Optional<Staff> staffOpt = staffManager.authenticate(usernameOrEmail, password);
            if (staffOpt.isPresent()) {
                Staff staff = staffOpt.get();
                showMessage("Welcome, " + staff.getFullName() + "!", true);
                navigateToDashboard(staff.getFullName(), userType);
            } else {
                showMessage("Invalid staff email or password", false);
            }
        } else {
            // Kullanıcı girişi - kullanıcı adı ile
            Optional<User> userOpt = userManager.authenticate(usernameOrEmail, password);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                showMessage("Welcome, " + user.getFullName() + "!", true);
                navigateToDashboard(user.getUsername(), userType);
            } else {
                showMessage("Invalid username or password. Register if you don't have an account.", false);
            }
        }
    }

    private void navigateToDashboard(String username, String userType) {
        // Kısa bir süre bekleme ve paneli gösterme
        new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            javafx.application.Platform.runLater(() -> showDashboard(username, userType));
        }).start();
    }

    private void showRegisterDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Register New User");
        dialog.setHeaderText("Create a new account");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose a username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Choose a password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm password");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Your full name");

        TextField emailField = new TextField();
        emailField.setPromptText("your@email.com");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label("Confirm:"), 0, 2);
        grid.add(confirmPasswordField, 1, 2);
        grid.add(new Label("Full Name:"), 0, 3);
        grid.add(fullNameField, 1, 3);
        grid.add(new Label("Email:"), 0, 4);
        grid.add(emailField, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();

            // Doğrulama
            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
                showMessage("Please fill in all required fields", false);
                return;
            }

            if (!password.equals(confirmPassword)) {
                showMessage("Passwords do not match", false);
                return;
            }

            if (userManager.isUsernameTaken(username)) {
                showMessage("Username already taken", false);
                return;
            }

            // Yeni kullanıcı oluşturma
            String userId = userManager.generateUserId();
            User newUser = new User(userId, username, password, fullName, email);

            if (userManager.registerUser(newUser)) {
                dataService.saveDataToFiles();
                showMessage("Registration successful! You can now login.", true);
                this.usernameField.setText(username);
            } else {
                showMessage("Registration failed. Please try again.", false);
            }
        }
    }

    private void showMessage(String message, boolean success) {
        messageLabel.setText(message);
        if (success) {
            messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
        } else {
            messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        }
    }

    private void showDashboard(String username, String userType) {
        DashboardScreen dashboard = new DashboardScreen(primaryStage, username, userType);
        Scene scene = new Scene(dashboard, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("✈ Airline Management - Dashboard");
    }
}
