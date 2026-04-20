package bus.reservation;

import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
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
import java.util.HashMap;
import java.util.Map;

public class ManagerDashboard extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    // UI Components
    private PieChart salesPieChart;
    private Label totalBookingsLabel, totalRevenueLabel, activeUsersLabel, availableBusesLabel;
    private TableView<SalesData> salesTable;
    private TableView<CustomerReview> reviewTable;
    private ComboBox<String> routeFilterComboBox, timeFilterComboBox, reviewRouteFilterComboBox, reviewStatusFilterComboBox;
    private DatePicker startDatePicker, endDatePicker;
    private Button logoutButton;

    private ObservableList<SalesData> salesDataList = FXCollections.observableArrayList();
    private ObservableList<CustomerReview> reviewList = FXCollections.observableArrayList();

    private final String[] ALL_ROUTES = {
            "All Routes", "Dinajpur-Rangpur", "Dinajpur-Bogra", "Dinajpur-Dhaka",
            "Dinajpur-Chattogram", "Dinajpur-Cox's Bazar", "Dinajpur-Rajshahi"
    };

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
        loadDashboardData();
        loadReviews();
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
        mainPane.setStyle("-fx-background-color: #f5f7fa;");

        // Top Header
        VBox headerBox = new VBox(8);
        headerBox.setStyle("-fx-background-color: linear-gradient(to right, #1a2a3a, #2c3e50); -fx-padding: 20;");
        Label titleLabel = new Label("MANAGER DASHBOARD");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        headerBox.getChildren().add(titleLabel);
        mainPane.setTop(headerBox);

        // Content Area
        VBox contentBox = new VBox(25);
        contentBox.setPadding(new Insets(25));

        // 1. Summary Cards
        HBox summaryBox = new HBox(20);
        summaryBox.setAlignment(Pos.CENTER);
        totalBookingsLabel = createCard(summaryBox, "Total Bookings", "0", "#3498db");
        totalRevenueLabel = createCard(summaryBox, "Total Revenue", "Tk 0", "#27ae60");
        activeUsersLabel = createCard(summaryBox, "Active Users", "0", "#e67e22");
        availableBusesLabel = createCard(summaryBox, "Available Buses", "0", "#9b59b6");
        contentBox.getChildren().add(summaryBox);

        // 2. Middle Section: Chart & Filters
        HBox middleRow = new HBox(25);
        middleRow.getChildren().addAll(createChartBox(), createFilterSection());
        contentBox.getChildren().add(middleRow);

        // 3. Sales Table
        contentBox.getChildren().add(createTableBox());

        // 4. Reviews Section
        contentBox.getChildren().add(createReviewSection());

        // 5. Footer / Logout
        logoutButton = new Button("🚪 Logout");
        logoutButton.setStyle(btnStyleLarge("#e74c3c"));
        logoutButton.setOnAction(e -> handleLogout());
        HBox footer = new HBox(logoutButton);
        footer.setAlignment(Pos.CENTER_RIGHT);
        contentBox.getChildren().add(footer);

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        mainPane.setCenter(scrollPane);

        primaryStage.setTitle("Bus Reservation System - Manager");
        primaryStage.setScene(new Scene(mainPane, 1300, 850));
        primaryStage.show();
    }

    private Label createCard(HBox parent, String title, String value, String color) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 12;");
        card.setAlignment(Pos.CENTER);

        Label tLabel = new Label(title);
        tLabel.setTextFill(Color.WHITE);
        Label vLabel = new Label(value);
        vLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        vLabel.setTextFill(Color.WHITE);

        card.getChildren().addAll(tLabel, vLabel);
        parent.getChildren().add(card);
        return vLabel;
    }

    private VBox createChartBox() {
        VBox box = new VBox(10);
        box.setStyle(cardStyle());
        box.setPadding(new Insets(15));
        HBox.setHgrow(box, Priority.ALWAYS);

        salesPieChart = new PieChart();
        salesPieChart.setTitle("Sales Distribution");
        box.getChildren().add(salesPieChart);
        return box;
    }

    private VBox createFilterSection() {
        VBox box = new VBox(15);
        box.setStyle(cardStyle());
        box.setPadding(new Insets(15));
        box.setPrefWidth(400);

        routeFilterComboBox = new ComboBox<>(FXCollections.observableArrayList(ALL_ROUTES));
        routeFilterComboBox.setValue("All Routes");
        timeFilterComboBox = new ComboBox<>(FXCollections.observableArrayList("All Times", "9AM", "12PM", "3PM", "10PM"));
        timeFilterComboBox.setValue("All Times");
        
        startDatePicker = new DatePicker(LocalDate.now().minusMonths(1));
        endDatePicker = new DatePicker(LocalDate.now());

        Button apply = new Button("Apply Filters");
        apply.setStyle(btnStyle("#2980b9"));
        apply.setOnAction(e -> loadDashboardData());

        box.getChildren().addAll(new Label("Route:"), routeFilterComboBox, new Label("Time:"), timeFilterComboBox, 
                                 new Label("Date Range:"), startDatePicker, endDatePicker, apply);
        return box;
    }

    private VBox createTableBox() {
        VBox box = new VBox(10);
        box.setStyle(cardStyle());
        box.setPadding(new Insets(15));

        salesTable = new TableView<>();
        salesTable.getColumns().addAll(
                col("Route", "route", 300, false),
                col("Bookings", "bookings", 150, true),
                col("Revenue (Tk)", "revenue", 150, true),
                col("Occupancy %", "occupancyRate", 150, true)
        );
        salesTable.setItems(salesDataList);
        box.getChildren().addAll(new Label("Route Analysis"), salesTable);
        return box;
    }

    private VBox createReviewSection() {
        VBox box = new VBox(15);
        box.setStyle(cardStyle());
        box.setPadding(new Insets(15));

        reviewTable = new TableView<>();
        reviewTable.getColumns().addAll(
                col("Customer", "customerName", 150, false),
                col("Route", "busRoute", 150, false),
                col("Rating", "rating", 80, true),
                col("Comment", "comment", 300, false),
                col("Status", "status", 100, true)
        );
        reviewTable.setItems(reviewList);

        HBox actions = new HBox(15);
        Button appBtn = new Button("Approve"); appBtn.setStyle(btnStyle("#27ae60"));
        appBtn.setOnAction(e -> updateReviewStatus("approved"));
        
        Button rejBtn = new Button("Reject"); rejBtn.setStyle(btnStyle("#e74c3c"));
        rejBtn.setOnAction(e -> updateReviewStatus("rejected"));

        actions.getChildren().addAll(appBtn, rejBtn);
        box.getChildren().addAll(new Label("Customer Feedback Moderation"), reviewTable, actions);
        return box;
    }

    private void loadDashboardData() {
        salesDataList.clear();
        try {
            // Simplified summary calculation
            pst = con.prepareStatement("SELECT COUNT(*) as b, SUM(CAST(price AS DECIMAL)) as r FROM busbook");
            rs = pst.executeQuery();
            if (rs.next()) {
                totalBookingsLabel.setText(String.valueOf(rs.getInt("b")));
                totalRevenueLabel.setText("Tk " + rs.getDouble("r"));
            }

            // Route Breakdown
            pst = con.prepareStatement("SELECT busno, COUNT(*) as b, SUM(CAST(price AS DECIMAL)) as r FROM busbook GROUP BY busno");
            rs = pst.executeQuery();
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            
            while (rs.next()) {
                String route = rs.getString("busno");
                int b = rs.getInt("b");
                int r = rs.getInt("r");
                salesDataList.add(new SalesData(route, b, r, b, 75.0));
                pieData.add(new PieChart.Data(route, b));
            }
            salesPieChart.setData(pieData);

        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void loadReviews() {
        reviewList.clear();
        try {
            pst = con.prepareStatement("SELECT * FROM customer_reviews ORDER BY review_date DESC");
            rs = pst.executeQuery();
            while (rs.next()) {
                reviewList.add(new CustomerReview(
                        rs.getString("customer_name"), rs.getString("customer_email"),
                        rs.getInt("id"), rs.getString("booked_seats"),
                        rs.getString("bus_route"), rs.getString("travel_date"),
                        rs.getInt("rating"), rs.getString("comment"),
                        rs.getString("status"), rs.getString("review_date")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void updateReviewStatus(String newStatus) {
        CustomerReview selected = reviewTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a review first.");
            return;
        }

        try {
            pst = con.prepareStatement("UPDATE customer_reviews SET status = ? WHERE id = ?");
            pst.setString(1, newStatus);
            pst.setInt(2, selected.getReviewId());
            if (pst.executeUpdate() > 0) {
                showInfo("Success", "Review " + newStatus);
                loadReviews();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void handleLogout() {
        try {
            // Open Login Screen (Assumes your login class is BusReservation)
            new BusReservation().start(new Stage());
            // Close current window
            ((Stage) logoutButton.getScene().getWindow()).close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- Helper Styles & Tables ---
    private <S, T> TableColumn<S, T> col(String heading, String property, double w, boolean center) {
        TableColumn<S, T> c = new TableColumn<>(heading);
        c.setCellValueFactory(new PropertyValueFactory<>(property));
        c.setPrefWidth(w);
        if (center) c.setStyle("-fx-alignment: CENTER;");
        return c;
    }

    private String cardStyle() {
        return "-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);";
    }

    private String btnStyle(String hex) {
        return "-fx-background-color: " + hex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;";
    }

    private String btnStyleLarge(String hex) {
        return "-fx-background-color: " + hex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 5; -fx-cursor: hand;";
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    // --- Data Models ---
    public static class SalesData {
        private final SimpleStringProperty route;
        private final SimpleIntegerProperty bookings, revenue, seatsSold;
        private final SimpleDoubleProperty occupancyRate;

        public SalesData(String r, int b, int rev, int s, double o) {
            this.route = new SimpleStringProperty(r);
            this.bookings = new SimpleIntegerProperty(b);
            this.revenue = new SimpleIntegerProperty(rev);
            this.seatsSold = new SimpleIntegerProperty(s);
            this.occupancyRate = new SimpleDoubleProperty(o);
        }
        public String getRoute() { return route.get(); }
        public int getBookings() { return bookings.get(); }
        public int getRevenue() { return revenue.get(); }
        public double getOccupancyRate() { return occupancyRate.get(); }
    }

    public static class CustomerReview {
        private final SimpleStringProperty customerName, status, busRoute, comment;
        private final SimpleIntegerProperty reviewId, rating;

        public CustomerReview(String name, String email, int id, String seats, String route, String date, int rating, String comment, String status, String rDate) {
            this.customerName = new SimpleStringProperty(name);
            this.reviewId = new SimpleIntegerProperty(id);
            this.busRoute = new SimpleStringProperty(route);
            this.rating = new SimpleIntegerProperty(rating);
            this.comment = new SimpleStringProperty(comment);
            this.status = new SimpleStringProperty(status);
        }
        public String getCustomerName() { return customerName.get(); }
        public int getReviewId() { return reviewId.get(); }
        public String getBusRoute() { return busRoute.get(); }
        public int getRating() { return rating.get(); }
        public String getComment() { return comment.get(); }
        public String getStatus() { return status.get(); }
    }

    public static void main(String[] args) { launch(args); }
}