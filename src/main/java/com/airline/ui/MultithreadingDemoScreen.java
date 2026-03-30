package com.airline.ui;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;

//Multithreading demo ekranı 
public class MultithreadingDemoScreen extends BorderPane {

    public MultithreadingDemoScreen() {
        initializeUI();
    }

    private void initializeUI() {
        setPadding(new Insets(0));
        setStyle("-fx-background-color: #ecf0f1;");

        // TabPane oluştur
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Tab 1: Koltuk Rezervasyon Simülatörü - ScrollPane ile sarma
        Tab seatTab = new Tab("Scenario 1: Concurrent Seat Reservation");
        ScrollPane seatScrollPane = new ScrollPane(new SeatReservationPanel());
        seatScrollPane.setFitToWidth(true);
        seatScrollPane.setFitToHeight(true);
        seatTab.setContent(seatScrollPane);
        seatTab.setStyle("-fx-font-size: 13px;");

        // Tab 2: Asenkron Rapor Üretici - ScrollPane ile sarma
        Tab reportTab = new Tab("Scenario 2: Async Report Generation");
        ScrollPane reportScrollPane = new ScrollPane(new ReportGeneratorPanel());
        reportScrollPane.setFitToWidth(true);
        reportScrollPane.setFitToHeight(true);
        reportTab.setContent(reportScrollPane);
        reportTab.setStyle("-fx-font-size: 13px;");

        tabPane.getTabs().addAll(seatTab, reportTab);

        setCenter(tabPane);
    }
}
