package bus.reservation;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class SeatReservation extends Application {

    private Connection con;
    private PreparedStatement pst, pst1, pst4, pst5, pst6, pst7;
    private ResultSet rs4;

    private ComboBox<String> busNoComboBox;
    private ComboBox<String> timeComboBox;
    private ComboBox<String> priceComboBox;
    private TableView<BusSchedule> scheduleTable;
    private ObservableList<BusSchedule> scheduleData = FXCollections.observableArrayList();

    private final String PRIMARY = "#000666";
    private final String SECONDARY = "#4355b9";
    private final String BG_SURFACE = "#f9f9fb";
    private final String SIDEBAR_BG = "#f1f5f9";
    private final String TEXT_MUTED = "#64748b";

    // All 17 routes (3 old + 14 new)
    private final String[] ALL_ROUTES = {
        // Old routes
        "Dinajpur-Rangpur", "Dinajpur-Bogra", "Dinajpur-Panchagarh",
        // New 14 routes
        "Dinajpur-Dhaka", "Dinajpur-Chattogram", "Dinajpur-Khagrachari",
        "Dinajpur-Bandarban", "Dinajpur-Sirajganj", "Dinajpur-Rajshahi",
        "Dinajpur-Mymensingh", "Dinajpur-Jessore", "Dinajpur-Barishal",
        "Dinajpur-Cumilla", "Dinajpur-Noakhali", "Dinajpur-Cox's Bazar",
        "Dinajpur-Rangamati", "Dinajpur-Feni"
    };

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
        loadSchedule();
    }

    private void connect() {
        try {
            con = DatabaseConnection.getConnection();
        } catch (Exception e) {
            showAlert("Database Error", "Failed to connect: " + e.getMessage());
        }
    }

    private void createUI(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_SURFACE + ";");

        HBox topNav = createTopNav();
        root.setTop(topNav);

        VBox sideNav = createSideNav();
        root.setLeft(sideNav);

        VBox mainContent = new VBox(25);
        mainContent.setPadding(new Insets(30));
        
        Label welcomeLbl = new Label("Hello Dear Customer");
        welcomeLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: 800; -fx-text-fill: " + PRIMARY + ";");
        
        HBox bodyLayout = new HBox(30);
        VBox formPanel = createFormPanel();
        VBox tablePanel = createTablePanel();
        HBox.setHgrow(tablePanel, Priority.ALWAYS);
        bodyLayout.getChildren().addAll(formPanel, tablePanel);

        mainContent.getChildren().addAll(welcomeLbl, bodyLayout);
        
        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1300, 850);
        primaryStage.setTitle("Sovereign Logistician | Customer Portal");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createTopNav() {
        HBox nav = new HBox();
        nav.setPadding(new Insets(0, 30, 0, 30));
        nav.setPrefHeight(70);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;");

        Label logo = new Label("The Sovereign Logistician");
        logo.setStyle("-fx-font-size: 20px; -fx-font-weight: 800; -fx-text-fill: " + PRIMARY + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label customerTag = new Label("CUSTOMER ACCESS");
        customerTag.setStyle("-fx-background-color: #e0e7ff; -fx-text-fill: #3730a3; -fx-padding: 5 12; -fx-background-radius: 15; -fx-font-weight: bold; -fx-font-size: 11px;");

        nav.getChildren().addAll(logo, spacer, customerTag);
        return nav;
    }

    private VBox createSideNav() {
        VBox nav = new VBox(15);
        nav.setPadding(new Insets(30, 20, 30, 20));
        nav.setPrefWidth(280);
        nav.setStyle("-fx-background-color: " + SIDEBAR_BG + ";");

        Label sectionTitle = new Label("RESERVATIONS");
        sectionTitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-letter-spacing: 1px;");

        Button btnAdd = createSideBtn("🎫 Book a Seat", true);
        Button btnDelete = createSideBtn("🗑 Cancel Trip", false);
        btnDelete.setOnAction(e -> handleScheduleDelete());
        
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = new Button("LOGOUT");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #ef4444; -fx-font-weight: bold; -fx-border-color: #fecaca; -fx-border-radius: 5;");
        btnLogout.setOnAction(e -> handleLogout());

        nav.getChildren().addAll(sectionTitle, btnAdd, btnDelete, spacer, btnLogout);
        return nav;
    }

    private VBox createFormPanel() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(25));
        panel.setPrefWidth(380);
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 5);");

        Label title = new Label("Reserve Your Trip");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY + ";");

        busNoComboBox = createStyledCombo(ALL_ROUTES);
        timeComboBox = createStyledCombo("9AM", "12PM", "3PM");
        priceComboBox = createStyledCombo("200", "500", "800", "1000", "1200", "1500");

        Label dateLabel = new Label("Departure Date: " + LocalDate.now());
        dateLabel.setStyle("-fx-text-fill: " + SECONDARY + "; -fx-font-weight: bold;");

        Button addBtn = new Button("Confirm Booking");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setPrefHeight(45);
        addBtn.setStyle("-fx-background-color: " + PRIMARY + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");
        addBtn.setOnAction(e -> handleSeatAdd());

        panel.getChildren().addAll(title, new Label("Select Route"), busNoComboBox, 
                                   new Label("Departure Time"), timeComboBox, 
                                   new Label("Fare Selection"), priceComboBox, 
                                   dateLabel, addBtn);
        return panel;
    }

    private VBox createTablePanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(25));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #e2e8f0;");

        Label title = new Label("Available Bus Fleet");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY + ";");

        scheduleTable = new TableView<>();
        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<BusSchedule, String> busNoCol = new TableColumn<>("Bus Route");
        busNoCol.setCellValueFactory(new PropertyValueFactory<>("busNo"));
        busNoCol.setPrefWidth(200);

        TableColumn<BusSchedule, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(120);

        TableColumn<BusSchedule, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
        timeCol.setPrefWidth(100);

        TableColumn<BusSchedule, String> priceCol = new TableColumn<>("Price (BDT)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(100);

        TableColumn<BusSchedule, Integer> seatsCol = new TableColumn<>("Seats Left");
        seatsCol.setCellValueFactory(new PropertyValueFactory<>("seatsAvailable"));
        seatsCol.setPrefWidth(100);

        scheduleTable.getColumns().addAll(busNoCol, dateCol, timeCol, priceCol, seatsCol);
        scheduleTable.setItems(scheduleData);
        
        panel.getChildren().addAll(title, scheduleTable);
        VBox.setVgrow(scheduleTable, Priority.ALWAYS);
        return panel;
    }

    private Button createSideBtn(String text, boolean active) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        if (active) {
            btn.setStyle("-fx-background-color: " + PRIMARY + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 15; -fx-background-radius: 8;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-weight: bold; -fx-padding: 12 15;");
        }
        return btn;
    }

    private ComboBox<String> createStyledCombo(String... items) {
        ComboBox<String> combo = new ComboBox<>(FXCollections.observableArrayList(items));
        combo.setValue(items[0]);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 5; -fx-padding: 5;");
        return combo;
    }

    private void handleSeatAdd() {
        String busNo = busNoComboBox.getValue();
        String time = timeComboBox.getValue();
        String price = priceComboBox.getValue();
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        try {
            // Check if schedule already exists
            PreparedStatement checkStmt = con.prepareStatement(
                "SELECT COUNT(*) FROM bus_schedule WHERE busno = ? AND date = ? AND time = ?"
            );
            checkStmt.setString(1, busNo);
            checkStmt.setString(2, currentDate);
            checkStmt.setString(3, time);
            ResultSet checkRs = checkStmt.executeQuery();
            checkRs.next();
            if (checkRs.getInt(1) > 0) {
                showAlert("Duplicate Schedule", "This schedule already exists for " + busNo + " at " + time);
                return;
            }

            for (int i = 1; i <= 36; i++) {
                pst = con.prepareStatement("INSERT INTO seats (busno, seat, price, date, time, status) VALUES (?, ?, ?, ?, ?, ?)");
                pst.setString(1, busNo);
                pst.setInt(2, i);
                pst.setString(3, price);
                pst.setString(4, currentDate);
                pst.setString(5, time);
                pst.setString(6, "Unbooked");
                pst.executeUpdate();
            }
            pst1 = con.prepareStatement("INSERT INTO bus_schedule (busno, date, time, price, seats_available) VALUES (?, ?, ?, ?, ?)");
            pst1.setString(1, busNo);
            pst1.setString(2, currentDate);
            pst1.setString(3, time);
            pst1.setString(4, price);
            pst1.setInt(5, 36);
            pst1.executeUpdate();

            loadSchedule();
            showInfo("Success", "Booking processed for " + busNo);
        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void handleScheduleDelete() {
        BusSchedule selected = scheduleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Required", "Select a trip from the table to cancel.");
            return;
        }
        try {
            pst5 = con.prepareStatement("DELETE FROM bus_schedule WHERE busno = ? AND date = ? AND time = ?");
            pst5.setString(1, selected.getBusNo());
            pst5.setString(2, selected.getDate());
            pst5.setString(3, selected.getTime());
            pst5.executeUpdate();
            
            pst6 = con.prepareStatement("DELETE FROM seats WHERE busno = ? AND date = ? AND time = ?");
            pst6.setString(1, selected.getBusNo());
            pst6.setString(2, selected.getDate());
            pst6.setString(3, selected.getTime());
            pst6.executeUpdate();
            
            loadSchedule();
            showInfo("Cancelled", "Trip removed successfully.");
        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    public void loadSchedule() {
        try {
            pst4 = con.prepareStatement("SELECT busno, date, time, price, seats_available FROM bus_schedule ORDER BY busno");
            rs4 = pst4.executeQuery();
            scheduleData.clear();
            while (rs4.next()) {
                scheduleData.add(new BusSchedule(
                    rs4.getString("busno"), rs4.getString("date"),
                    rs4.getString("time"), rs4.getString("price"),
                    rs4.getInt("seats_available")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void handleLogout() {
        BusReservation busReservation = new BusReservation();
        Stage loginStage = new Stage();
        busReservation.start(loginStage);
        ((Stage) busNoComboBox.getScene().getWindow()).close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class BusSchedule {
        private final SimpleStringProperty busNo, date, time, price;
        private final SimpleIntegerProperty seatsAvailable;

        public BusSchedule(String busNo, String date, String time, String price, int seatsAvailable) {
            this.busNo = new SimpleStringProperty(busNo);
            this.date = new SimpleStringProperty(date);
            this.time = new SimpleStringProperty(time);
            this.price = new SimpleStringProperty(price);
            this.seatsAvailable = new SimpleIntegerProperty(seatsAvailable);
        }
        public String getBusNo() { return busNo.get(); }
        public String getDate() { return date.get(); }
        public String getTime() { return time.get(); }
        public String getPrice() { return price.get(); }
        public int getSeatsAvailable() { return seatsAvailable.get(); }
        
        public SimpleStringProperty busNoProperty() { return busNo; }
        public SimpleStringProperty dateProperty() { return date; }
        public SimpleStringProperty timeProperty() { return time; }
        public SimpleStringProperty priceProperty() { return price; }
        public SimpleIntegerProperty seatsAvailableProperty() { return seatsAvailable; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}