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

public class CustomerChoice extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    private ComboBox<String> routeComboBox;
    private TableView<BusSchedule> scheduleTable;
    private Label messageLabel;

    private String userEmail;
    private String userName;
    private TicketBooking ticketBooking;

    private ObservableList<BusSchedule> scheduleData = FXCollections.observableArrayList();

    // Professional Blue Theme Colors
    private final String DEEP_BLUE = "#0f172a";    // Sidebar/Header
    private final String COBALT = "#2563eb";       // Primary Actions
    private final String SKY_LIGHT = "#f1f5f9";    // Background
    private final String BORDER_COLOR = "#e2e8f0";

    private final String[] ALL_ROUTES = {
        "Dinajpur-Rangpur", "Dinajpur-Bogra", "Dinajpur-Panchagarh",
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
    }

    public void setUserInfo(String email, String name) {
        this.userEmail = email;
        this.userName = name;
        this.ticketBooking = new TicketBooking();
    }

    private void connect() {
        try {
            con = DatabaseConnection.getConnection();
        } catch (Exception e) {
            showAlert("Database Error", "Failed to connect: " + e.getMessage());
        }
    }

    private void createUI(Stage primaryStage) {
        BorderPane mainPane = new BorderPane();
        mainPane.setStyle("-fx-background-color: " + SKY_LIGHT + ";");

        // Top Navigation Bar
        HBox topNav = createTopNav();
        mainPane.setTop(topNav);

        // Content Area
        HBox contentBox = new HBox(30);
        contentBox.setPadding(new Insets(30));
        contentBox.setAlignment(Pos.TOP_CENTER);

        VBox leftPanel = createLeftPanel();
        VBox rightPanel = createRightPanel();
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        contentBox.getChildren().addAll(leftPanel, rightPanel);
        mainPane.setCenter(contentBox);

        Scene scene = new Scene(mainPane, 1300, 800);
        primaryStage.setTitle("Sovereign Logistician | Secure Booking");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createTopNav() {
        HBox nav = new HBox();
        nav.setPadding(new Insets(15, 40, 15, 40));
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setStyle("-fx-background-color: " + DEEP_BLUE + ";");

        Label logoLabel = new Label("SOVEREIGN LOGISTICIAN");
        logoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white; -fx-letter-spacing: 2px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("Logged in as: " + (userName != null ? userName : "User"));
        userLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-weight: bold;");

        nav.getChildren().addAll(logoLabel, spacer, userLabel);
        return nav;
    }

    private VBox createLeftPanel() {
        VBox panel = new VBox(25);
        panel.setPadding(new Insets(30));
        panel.setPrefWidth(380);
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 15, 0, 0, 8);");

        Label searchTitle = new Label("Plan Your Journey");
        searchTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: 800; -fx-text-fill: " + DEEP_BLUE + ";");

        // Styled Combo Box
        VBox fieldGroup = new VBox(8);
        Label lbl = new Label("SELECT DESTINATION");
        lbl.setStyle("-fx-text-fill: #64748b; -fx-font-weight: bold; -fx-font-size: 11px;");
        
        routeComboBox = new ComboBox<>();
        routeComboBox.getItems().addAll(ALL_ROUTES);
        routeComboBox.setValue(ALL_ROUTES[0]);
        routeComboBox.setMaxWidth(Double.MAX_VALUE);
        routeComboBox.setPrefHeight(45);
        routeComboBox.setStyle("-fx-background-color: #f8fafc; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 8; -fx-background-radius: 8;");
        fieldGroup.getChildren().addAll(lbl, routeComboBox);

        Button searchButton = new Button("FIND BUSES");
        searchButton.setMaxWidth(Double.MAX_VALUE);
        searchButton.setPrefHeight(50);
        searchButton.setStyle("-fx-background-color: " + COBALT + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;");
        searchButton.setOnAction(e -> searchSchedule());

        Button backButton = new Button("Return to Dashboard");
        backButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        backButton.setOnAction(e -> goBackToDashboard());

        Separator sep = new Separator();
        
        Button reviewButton = new Button("📝 Submit Feedback");
        reviewButton.setMaxWidth(Double.MAX_VALUE);
        reviewButton.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-font-weight: bold; -fx-padding: 10; -fx-background-radius: 8;");
        reviewButton.setOnAction(e -> openReviewWindow());

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-style: italic;");
        messageLabel.setWrapText(true);

        panel.getChildren().addAll(searchTitle, fieldGroup, searchButton, backButton, sep, reviewButton, messageLabel);
        return panel;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(30));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 15, 0, 0, 8);");

        Label tableTitle = new Label("Live Availability");
        tableTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + DEEP_BLUE + ";");

        scheduleTable = new TableView<>();
        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        scheduleTable.setStyle("-fx-background-radius: 8; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 8;");
        
        // CSS for a professional table look
        scheduleTable.setFixedCellSize(45);

        createTableColumns();

        scheduleTable.setRowFactory(tv -> {
            TableRow<BusSchedule> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    openTicketBooking(row.getItem());
                }
            });
            return row;
        });

        scheduleTable.setItems(scheduleData);
        
        Label hint = new Label("Double-click a row to start booking your seat.");
        hint.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px;");

        panel.getChildren().addAll(tableTitle, scheduleTable, hint);
        VBox.setVgrow(scheduleTable, Priority.ALWAYS);
        return panel;
    }

    private void createTableColumns() {
        TableColumn<BusSchedule, String> busNoCol = new TableColumn<>("Route Details");
        busNoCol.setCellValueFactory(new PropertyValueFactory<>("busNo"));

        TableColumn<BusSchedule, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<BusSchedule, String> timeCol = new TableColumn<>("Departure");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));

        TableColumn<BusSchedule, String> priceCol = new TableColumn<>("Fare (BDT)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<BusSchedule, Integer> seatsCol = new TableColumn<>("Seats Left");
        seatsCol.setCellValueFactory(new PropertyValueFactory<>("seatsAvailable"));

        scheduleTable.getColumns().addAll(busNoCol, dateCol, timeCol, priceCol, seatsCol);
    }

    // Logic Methods (Kept identical to your core functionality)
    private void searchSchedule() {
        loadSchedule(routeComboBox.getValue());
    }

    private void loadSchedule(String busNo) {
        try {
            pst = con.prepareStatement("SELECT busno, date, time, price, seats_available FROM bus_schedule WHERE busno = ?");
            pst.setString(1, busNo);
            rs = pst.executeQuery();
            scheduleData.clear();

            while (rs.next()) {
                scheduleData.add(new BusSchedule(
                    rs.getString("busno"), rs.getString("date"),
                    rs.getString("time"), rs.getString("price"),
                    rs.getInt("seats_available")
                ));
            }

            messageLabel.setText(scheduleData.isEmpty() ? "No active schedules for this route." : "");
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    private void openTicketBooking(BusSchedule schedule) {
        try {
            pst = con.prepareStatement("SELECT mobile, location FROM customer_account WHERE email = ?");
            pst.setString(1, userEmail);
            rs = pst.executeQuery();

            if (rs.next()) {
                ticketBooking.setUserInfo(userName, userEmail, rs.getString("mobile"));
                ticketBooking.setLocation(rs.getString("location"));
            }

            ticketBooking.setBusInfo(schedule.getBusNo(), schedule.getDate(), schedule.getTime(), schedule.getPrice());

            Stage stage = new Stage();
            ticketBooking.start(stage);
            ((Stage) scheduleTable.getScene().getWindow()).close();
        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void goBackToDashboard() {
        Dashboard dashboard = new Dashboard();
        dashboard.setUserInfo(userName, userEmail);
        Stage stage = new Stage();
        dashboard.start(stage);
        ((Stage) scheduleTable.getScene().getWindow()).close();
    }

    private void openReviewWindow() {
        ReviewDialog rd = new ReviewDialog();
        rd.setUserInfo(userName, userEmail);
        rd.start(new Stage());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.show();
    }

    // Modern POJO using JavaFX properties for the TableView
    public static class BusSchedule {
        private final SimpleStringProperty busNo, date, time, price;
        private final SimpleIntegerProperty seatsAvailable;

        public BusSchedule(String busNo, String date, String time, String price, int seats) {
            this.busNo = new SimpleStringProperty(busNo);
            this.date = new SimpleStringProperty(date);
            this.time = new SimpleStringProperty(time);
            this.price = new SimpleStringProperty(price);
            this.seatsAvailable = new SimpleIntegerProperty(seats);
        }
        public String getBusNo() { return busNo.get(); }
        public String getDate() { return date.get(); }
        public String getTime() { return time.get(); }
        public String getPrice() { return price.get(); }
        public int getSeatsAvailable() { return seatsAvailable.get(); }
    }

    public static void main(String[] args) { launch(args); }
}