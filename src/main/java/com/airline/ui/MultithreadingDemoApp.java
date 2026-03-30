package com.airline.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

//Multithreading demo uygulaması - koltuk rezervasyonu ve rapor üretimi senaryoları
public class MultithreadingDemoApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(0));
        root.setStyle("-fx-background-color: #ecf0f1;");

        // Geri butonlu üst çubuk
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #2c3e50;");

        Button backButton = new Button("← Ana Menüye Dön");
        backButton.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                        "-fx-font-size: 13px; -fx-padding: 8 15; -fx-background-radius: 5;");
        backButton.setOnAction(e -> primaryStage.close());

        topBar.getChildren().add(backButton);
        root.setTop(topBar);

        // TabPane oluştur
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Tab 1: Koltuk Rezervasyon Simülatörü
        Tab seatTab = new Tab("Scenario 1: Concurrent Seat Reservation");
        seatTab.setContent(new SeatReservationPanel());
        seatTab.setStyle("-fx-font-size: 13px;");

        // Tab 2: Asenkron Rapor Üretici
        Tab reportTab = new Tab("Scenario 2: Async Report Generation");
        reportTab.setContent(new ReportGeneratorPanel());
        reportTab.setStyle("-fx-font-size: 13px;");

        tabPane.getTabs().addAll(seatTab, reportTab);

        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1000, 800);

        primaryStage.setTitle("✈ Airline Management - Multithreading Demo");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
