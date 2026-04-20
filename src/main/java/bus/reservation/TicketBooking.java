package bus.reservation;

import javafx.application.Application;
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
import java.util.ArrayList;
import java.util.List;

public class TicketBooking extends Application {

    private final String PRIMARY_BLUE = "#0d47a1";
    private final String LIGHT_BLUE = "#e3f2fd";
    private final String ACCENT_BLUE = "#1976d2";
    private final String SIDEBAR_BLUE = "#f0f7ff";

    private Connection con;
    private PreparedStatement pst, pst2, pst3, pst4, pst5;
    private ResultSet rs, rs2, rs3, rs4;

    private TextField nameField, mobileField, addressField, seatNoField, seatPriceField, busNoField, dateField, timeField;
    private List<Button> seatButtons = new ArrayList<>();
    private Button resetButton, confirmSeatsButton, reserveButton, cancelButton;
    private TableView<SeatInfo> seatTable;
    private TableColumn<SeatInfo, String> seatCol;
    private TableColumn<SeatInfo, String> priceCol;
    private TableColumn<SeatInfo, String> statusCol;
    private TableColumn<SeatInfo, String> dateCol;
    private TableColumn<SeatInfo, String> timeCol;
    private ObservableList<SeatInfo> seatData = FXCollections.observableArrayList();

    private String userEmail, userName, busRoute, busDate, busTime, busPrice;
    private int selectedSeatCount = 0;
    private List<String> selectedSeats = new ArrayList<>();
    private int[] seatNumbers = new int[36];

    public TicketBooking() {
        for (int i = 0; i < 36; i++) seatNumbers[i] = i + 1;
    }

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
        loadSeatData();
        checkSeatStatus();
        loadUserData();
        
        if (busRoute != null) {
            busNoField.setText(busRoute);
            dateField.setText(busDate);
            timeField.setText(busTime);
        }
    }

    // ========== PUBLIC METHODS FOR CUSTOMERCHOICE ==========
    
    public void setUserInfo(String name, String email, String mobile) {
        this.userName = name;
        this.userEmail = email;
        if (mobileField != null) mobileField.setText(mobile);
        if (nameField != null) nameField.setText(name);
    }
    
    public void setLocation(String location) {
        if (addressField != null) addressField.setText(location);
    }
    
    public void setBusInfo(String busNo, String date, String time, String price) {
        this.busRoute = busNo;
        this.busDate = date;
        this.busTime = time;
        this.busPrice = price;
        if (busNoField != null) {
            busNoField.setText(busNo);
            dateField.setText(date);
            timeField.setText(time);
        }
    }

    // ========== DATABASE METHODS ==========

    private void connect() {
        try {
            con = DatabaseConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUserData() {
        try {
            if (userEmail != null && !userEmail.isEmpty()) {
                pst = con.prepareStatement("SELECT user, mobile, location FROM customer_account WHERE email = ?");
                pst.setString(1, userEmail);
                rs = pst.executeQuery();
                if (rs.next()) {
                    if (nameField != null) nameField.setText(rs.getString("user"));
                    if (mobileField != null) mobileField.setText(rs.getString("mobile"));
                    if (addressField != null) addressField.setText(rs.getString("location"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadSeatData() {
        try {
            if (busRoute != null) {
                pst = con.prepareStatement("SELECT seat, price, status, date, time FROM seats WHERE busno = ? AND date = ? AND time = ?");
                pst.setString(1, busRoute);
                pst.setString(2, busDate);
                pst.setString(3, busTime);
                rs = pst.executeQuery();
                
                seatData.clear();
                
                while (rs.next()) {
                    SeatInfo seatInfo = new SeatInfo(
                        rs.getString("seat"),
                        rs.getString("price"),
                        rs.getString("status"),
                        rs.getString("date"),
                        rs.getString("time")
                    );
                    seatData.add(seatInfo);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void checkSeatStatus() {
        for (int i = 0; i < seatButtons.size(); i++) {
            String status = getSeatStatus(String.valueOf(seatNumbers[i]));
            if (status.equals("Seat_Reserved")) {
                seatButtons.get(i).setStyle("-fx-background-color: #9e9e9e; -fx-border-color: #757575; -fx-background-radius: 5; -fx-border-radius: 5; -fx-text-fill: white;");
            }
        }
    }

    private String getSeatStatus(String seat) {
        try {
            pst2 = con.prepareStatement("SELECT status FROM seats WHERE seat = ? AND busno = ? AND date = ? AND time = ?");
            pst2.setString(1, seat);
            pst2.setString(2, busRoute);
            pst2.setString(3, busDate);
            pst2.setString(4, busTime);
            rs2 = pst2.executeQuery();
            if (rs2.next()) return rs2.getString(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return "Unbooked";
    }

    private void tempDisableSeat(int seat) {
        try {
            pst = con.prepareStatement("UPDATE seats SET status = ? WHERE busno = ? AND seat = ? AND date = ? AND time = ?");
            pst.setString(1, "Seat_Reserved");
            pst.setString(2, busRoute);
            pst.setInt(3, seat);
            pst.setString(4, busDate);
            pst.setString(5, busTime);
            pst.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void enableSeat(int seat) {
        try {
            pst = con.prepareStatement("UPDATE seats SET status = ? WHERE busno = ? AND seat = ? AND date = ? AND time = ?");
            pst.setString(1, "Unbooked");
            pst.setString(2, busRoute);
            pst.setInt(3, seat);
            pst.setString(4, busDate);
            pst.setString(5, busTime);
            pst.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ========== UI CREATION ==========

    private void createUI(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: white;");

        VBox header = createHeader();
        root.setTop(header);

        HBox mainContent = new HBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setAlignment(Pos.CENTER);

        VBox left = createInputPanel();
        VBox center = createGridPanel();
        VBox right = createStatusPanel();

        mainContent.getChildren().addAll(left, center, right);
        HBox.setHgrow(right, Priority.ALWAYS);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 1350, 800);
        primaryStage.setTitle("Blue Line Bus Reservation System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: " + PRIMARY_BLUE + ";");
        
        Label title = new Label("BUS Ticket RESERVATION");
        title.setFont(Font.font("System", FontWeight.BOLD, 22));
        title.setTextFill(Color.WHITE);
        
        Label subtitle = new Label("Secure Online Booking System");
        subtitle.setFont(Font.font("System", 12));
        subtitle.setTextFill(Color.web("#bbdefb"));
        
        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createInputPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(320);
        panel.setStyle("-fx-background-color: " + SIDEBAR_BLUE + "; -fx-background-radius: 12; -fx-border-color: #bbdefb; -fx-border-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");

        Label titleLabel = new Label("Passenger Information");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web(PRIMARY_BLUE));

        Separator separator = new Separator();
        separator.setPadding(new Insets(5, 0, 5, 0));

        // Bus Route
        Label busLabel = new Label("Bus Route:");
        busLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        busLabel.setTextFill(Color.web("#455a64"));
        busNoField = new TextField();
        busNoField.setEditable(false);
        busNoField.setStyle("-fx-background-color: white; -fx-border-color: #bbdefb; -fx-border-radius: 6; -fx-padding: 8;");

        // Full Name
        Label nameLabel = new Label("Full Name:");
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        nameLabel.setTextFill(Color.web("#455a64"));
        nameField = new TextField();
        nameField.setStyle("-fx-background-color: white; -fx-border-color: #bbdefb; -fx-border-radius: 6; -fx-padding: 8;");

        // Phone
        Label mobileLabel = new Label("Phone Number:");
        mobileLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        mobileLabel.setTextFill(Color.web("#455a64"));
        mobileField = new TextField();
        mobileField.setStyle("-fx-background-color: white; -fx-border-color: #bbdefb; -fx-border-radius: 6; -fx-padding: 8;");

        // Address
        Label addressLabel = new Label("Address:");
        addressLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        addressLabel.setTextFill(Color.web("#455a64"));
        addressField = new TextField();
        addressField.setStyle("-fx-background-color: white; -fx-border-color: #bbdefb; -fx-border-radius: 6; -fx-padding: 8;");

        // Selected Seats
        Label seatLabel = new Label("Selected Seats:");
        seatLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        seatLabel.setTextFill(Color.web("#455a64"));
        seatNoField = new TextField();
        seatNoField.setEditable(false);
        seatNoField.setStyle("-fx-background-color: #e3f2fd; -fx-border-color: #90caf9; -fx-border-radius: 6; -fx-padding: 8; -fx-text-fill: #0d47a1; -fx-font-weight: bold;");

        // Total Fare
        Label priceLabel = new Label("Total Fare (BDT):");
        priceLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        priceLabel.setTextFill(Color.web("#455a64"));
        seatPriceField = new TextField();
        seatPriceField.setEditable(false);
        seatPriceField.setStyle("-fx-background-color: #e8f5e9; -fx-border-color: #a5d6a7; -fx-border-radius: 6; -fx-padding: 8; -fx-text-fill: #2e7d32; -fx-font-weight: bold;");

        // Date Field
        Label dateLabel = new Label("Travel Date:");
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        dateLabel.setTextFill(Color.web("#455a64"));
        dateField = new TextField();
        dateField.setEditable(false);
        dateField.setStyle("-fx-background-color: #f1f8e9; -fx-border-color: #c5e1a5; -fx-border-radius: 6; -fx-padding: 8;");

        // Time Field
        Label timeLabel = new Label("Departure Time:");
        timeLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        timeLabel.setTextFill(Color.web("#455a64"));
        timeField = new TextField();
        timeField.setEditable(false);
        timeField.setStyle("-fx-background-color: #f1f8e9; -fx-border-color: #c5e1a5; -fx-border-radius: 6; -fx-padding: 8;");

        panel.getChildren().addAll(titleLabel, separator,
            busLabel, busNoField,
            nameLabel, nameField,
            mobileLabel, mobileField,
            addressLabel, addressField,
            seatLabel, seatNoField,
            priceLabel, seatPriceField,
            dateLabel, dateField,
            timeLabel, timeField);
        
        return panel;
    }

    private VBox createGridPanel() {
        VBox panel = new VBox(15);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");

        Label titleLabel = new Label("Select Your Seats");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web(PRIMARY_BLUE));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(10));

        // Driver and Entrance Labels
        Label driverLabel = new Label("🚍 DRIVER");
        driverLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        driverLabel.setTextFill(Color.RED);
        driverLabel.setStyle("-fx-background-color: #ffebee; -fx-padding: 4 10; -fx-background-radius: 10;");
        grid.add(driverLabel, 0, 0);
        GridPane.setHalignment(driverLabel, javafx.geometry.HPos.CENTER);
        
        Label entranceLabel = new Label("🚪 ENTRANCE");
        entranceLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        entranceLabel.setTextFill(Color.web("#2e7d32"));
        entranceLabel.setStyle("-fx-background-color: #e8f5e9; -fx-padding: 4 10; -fx-background-radius: 10;");
        grid.add(entranceLabel, 4, 0);
        GridPane.setHalignment(entranceLabel, javafx.geometry.HPos.CENTER);

        int idx = 0;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 5; col++) {
                if (col == 2) {
                    Label aisle = new Label("AISLE");
                    aisle.setFont(Font.font("System", FontWeight.BOLD, 9));
                    aisle.setTextFill(Color.GRAY);
                    aisle.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 2 5; -fx-background-radius: 8;");
                    grid.add(aisle, col, row + 1);
                    GridPane.setHalignment(aisle, javafx.geometry.HPos.CENTER);
                } else if (idx < 36) {
                    Button seatBtn = createSeatButton(seatNumbers[idx]);
                    grid.add(seatBtn, col, row + 1);
                    seatButtons.add(seatBtn);
                    idx++;
                }
            }
        }

        // Legend
        HBox legend = new HBox(20);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(10, 0, 5, 0));
        
        HBox availBox = new HBox(5);
        availBox.setAlignment(Pos.CENTER);
        Label availColor = new Label("⬜");
        availBox.getChildren().addAll(availColor, new Label("Available"));
        
        HBox selectedBox = new HBox(5);
        selectedBox.setAlignment(Pos.CENTER);
        Label selectedColor = new Label("🟨");
        selectedBox.getChildren().addAll(selectedColor, new Label("Selected"));
        
        HBox bookedBox = new HBox(5);
        bookedBox.setAlignment(Pos.CENTER);
        Label bookedColor = new Label("⬛");
        bookedBox.getChildren().addAll(bookedColor, new Label("Booked"));
        
        legend.getChildren().addAll(availBox, selectedBox, bookedBox);

        confirmSeatsButton = new Button("✓ Confirm Selection");
        confirmSeatsButton.setPrefWidth(220);
        confirmSeatsButton.setPrefHeight(40);
        confirmSeatsButton.setStyle("-fx-background-color: " + ACCENT_BLUE + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        confirmSeatsButton.setOnAction(e -> handleConfirmSeats());

        resetButton = new Button("⟳ Reset Selection");
        resetButton.setPrefWidth(220);
        resetButton.setPrefHeight(40);
        resetButton.setStyle("-fx-background-color: #757575; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        resetButton.setOnAction(e -> handleReset());

        HBox buttonRow = new HBox(15);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.getChildren().addAll(confirmSeatsButton, resetButton);

        panel.getChildren().addAll(titleLabel, grid, legend, buttonRow);
        return panel;
    }

    private Button createSeatButton(int seatNumber) {
        Button btn = new Button(String.valueOf(seatNumber));
        btn.setPrefSize(55, 48);
        btn.setFont(Font.font("System", FontWeight.BOLD, 12));
        btn.setStyle("-fx-background-color: white; -fx-border-color: " + ACCENT_BLUE + "; -fx-background-radius: 6; -fx-border-radius: 6; -fx-cursor: hand;");
        btn.setOnAction(e -> handleSeatClick(btn, seatNumber));
        return btn;
    }

    private VBox createStatusPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(380);
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");

        Label titleLabel = new Label("Seat Availability Details");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web(PRIMARY_BLUE));

        seatTable = new TableView<>();
        seatTable.setPrefHeight(350);
        seatTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        seatTable.setStyle("-fx-font-size: 13px;");

        seatCol = new TableColumn<>("Seat");
        seatCol.setCellValueFactory(new PropertyValueFactory<>("seat"));
        seatCol.setPrefWidth(60);
        seatCol.setStyle("-fx-alignment: CENTER;");

        priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(80);
        priceCol.setStyle("-fx-alignment: CENTER;");

        statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        statusCol.setStyle("-fx-alignment: CENTER;");
        statusCol.setCellFactory(col -> new TableCell<SeatInfo, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    if (item.equals("Seat_Reserved")) {
                        setTextFill(Color.RED);
                        setStyle("-fx-font-weight: bold;");
                    } else {
                        setTextFill(Color.GREEN);
                        setStyle("-fx-font-weight: bold;");
                    }
                }
            }
        });

        dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(100);
        dateCol.setStyle("-fx-alignment: CENTER;");

        timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
        timeCol.setPrefWidth(80);
        timeCol.setStyle("-fx-alignment: CENTER;");

        seatTable.getColumns().addAll(seatCol, priceCol, statusCol, dateCol, timeCol);
        seatTable.setItems(seatData);

        reserveButton = new Button("💳 Pay & Reserve Now");
        reserveButton.setPrefHeight(45);
        reserveButton.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        reserveButton.setMaxWidth(Double.MAX_VALUE);
        reserveButton.setOnAction(e -> handleReserve());

        cancelButton = new Button("✗ Cancel Booking");
        cancelButton.setPrefHeight(40);
        cancelButton.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        cancelButton.setMaxWidth(Double.MAX_VALUE);
        cancelButton.setOnAction(e -> handleCancel());

        panel.getChildren().addAll(titleLabel, seatTable, reserveButton, cancelButton);
        return panel;
    }

    // ========== EVENT HANDLERS ==========

    private void handleSeatClick(Button seatBtn, int seatNumber) {
        String seatNum = String.valueOf(seatNumber);
        String status = getSeatStatus(seatNum);

        if (status.equals("Seat_Reserved")) {
            showAlert("Seat Reserved", "Sorry! Seat Already Reserved.");
            return;
        }

        if (selectedSeats.contains(seatNum)) {
            selectedSeats.remove(seatNum);
            selectedSeatCount--;
            seatBtn.setStyle("-fx-background-color: white; -fx-border-color: " + ACCENT_BLUE + "; -fx-background-radius: 6; -fx-border-radius: 6; -fx-cursor: hand;");
            enableSeat(seatNumber);
        } else {
            if (selectedSeatCount >= 4) {
                showAlert("Limit Exceeded", "Sorry! You cannot reserve more than 4 seats!");
                return;
            }
            selectedSeats.add(seatNum);
            selectedSeatCount++;
            seatBtn.setStyle("-fx-background-color: #fef08a; -fx-border-color: #ca8a04; -fx-background-radius: 6; -fx-border-radius: 6; -fx-font-weight: bold; -fx-cursor: hand;");
            tempDisableSeat(seatNumber);
        }
        
        updateSeatInfoDisplay();
    }

    private void updateSeatInfoDisplay() {
        StringBuilder seatDisplay = new StringBuilder();
        for (int i = 0; i < selectedSeats.size(); i++) {
            if (i == selectedSeats.size() - 1) {
                seatDisplay.append(selectedSeats.get(i));
            } else {
                seatDisplay.append(selectedSeats.get(i)).append(", ");
            }
        }
        seatNoField.setText(seatDisplay.toString());
        
        try {
            pst3 = con.prepareStatement("SELECT price FROM seats WHERE busno = ? AND date = ? AND time = ?");
            pst3.setString(1, busRoute);
            pst3.setString(2, busDate);
            pst3.setString(3, busTime);
            rs3 = pst3.executeQuery();

            if (rs3.next()) {
                int pricePerSeat = Integer.parseInt(rs3.getString(1));
                int totalPrice = pricePerSeat * selectedSeats.size();
                seatPriceField.setText(String.valueOf(totalPrice));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void handleConfirmSeats() {
        if (selectedSeats.isEmpty()) {
            showAlert("No Seats", "Please select at least one seat.");
            return;
        }
        showInfo("Seats Confirmed", selectedSeats.size() + " seat(s) selected. Total: Tk " + seatPriceField.getText());
    }

    private void handleReset() {
        for (String seat : selectedSeats) {
            int seatNum = Integer.parseInt(seat);
            enableSeat(seatNum);
            for (Button btn : seatButtons) {
                if (btn.getText().equals(seat)) {
                    btn.setStyle("-fx-background-color: white; -fx-border-color: " + ACCENT_BLUE + "; -fx-background-radius: 6; -fx-border-radius: 6; -fx-cursor: hand;");
                    break;
                }
            }
        }

        selectedSeats.clear();
        selectedSeatCount = 0;
        seatNoField.clear();
        seatPriceField.clear();
        loadSeatData();
        checkSeatStatus();
    }

    private void handleReserve() {
        if (selectedSeats.isEmpty()) {
            showAlert("No Seats", "Please select seats first.");
            return;
        }

        String amount = seatPriceField.getText();
        
        if (amount == null || amount.isEmpty()) {
            showAlert("Error", "Please confirm seats first.");
            return;
        }

        boolean paymentSuccess = Payment.showPaymentDialog(amount, 
            (Stage) reserveButton.getScene().getWindow());
        
        if (!paymentSuccess) {
            showAlert("Payment Failed", "Payment was not completed. Please try again.");
            return;
        }

        try {
            for (String seat : selectedSeats) {
                pst = con.prepareStatement("INSERT INTO busbook (busno, seat, customer, email, mobile, address, date, time, price) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
                pst.setString(1, busRoute);
                pst.setString(2, seat);
                pst.setString(3, nameField.getText());
                pst.setString(4, userEmail);
                pst.setString(5, mobileField.getText());
                pst.setString(6, addressField.getText());
                pst.setString(7, busDate);
                pst.setString(8, busTime);
                pst.setString(9, seatPriceField.getText());
                pst.executeUpdate();
            }

            int x = 0;
            pst4 = con.prepareStatement("SELECT seats_available FROM bus_schedule WHERE busno = ? AND date = ? AND time = ?");
            pst4.setString(1, busRoute);
            pst4.setString(2, busDate);
            pst4.setString(3, busTime);
            rs4 = pst4.executeQuery();
            if (rs4.next()) x = rs4.getInt(1);

            int seatsAvailable = x - selectedSeats.size();
            pst5 = con.prepareStatement("UPDATE bus_schedule SET seats_available = ? WHERE busno = ? AND date = ? AND time = ?");
            pst5.setInt(1, seatsAvailable);
            pst5.setString(2, busRoute);
            pst5.setString(3, busDate);
            pst5.setString(4, busTime);
            pst5.executeUpdate();

            showInfo("Success", "Payment successful! Seat Successfully Reserved, Thank You.");
            openReceipt();

        } catch (SQLException e) {
            showAlert("Database Error", "Error reserving seats: " + e.getMessage());
        }
    }

    private void handleCancel() {
        for (String seat : selectedSeats) {
            enableSeat(Integer.parseInt(seat));
        }

        CustomerChoice customerChoice = new CustomerChoice();
        customerChoice.setUserInfo(userEmail, userName);
        Stage choiceStage = new Stage();
        customerChoice.start(choiceStage);
        Stage currentStage = (Stage) cancelButton.getScene().getWindow();
        currentStage.close();
    }

    private void openReceipt() {
        Receipt receipt = new Receipt();
        receipt.setUserInfo(userName, userEmail);
        receipt.setReceiptData(
            busRoute, 
            seatNoField.getText(), 
            busTime, 
            busDate, 
            mobileField.getText()
        );
        
        Stage receiptStage = new Stage();
        receipt.start(receiptStage);
        
        Stage currentStage = (Stage) reserveButton.getScene().getWindow();
        currentStage.close();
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

    // ========== INNER CLASS ==========

    public static class SeatInfo {
        private final SimpleStringProperty seat;
        private final SimpleStringProperty price;
        private final SimpleStringProperty status;
        private final SimpleStringProperty date;
        private final SimpleStringProperty time;

        public SeatInfo(String seat, String price, String status, String date, String time) {
            this.seat = new SimpleStringProperty(seat);
            this.price = new SimpleStringProperty(price);
            this.status = new SimpleStringProperty(status);
            this.date = new SimpleStringProperty(date);
            this.time = new SimpleStringProperty(time);
        }

        public String getSeat() { return seat.get(); }
        public String getPrice() { return price.get(); }
        public String getStatus() { return status.get(); }
        public String getDate() { return date.get(); }
        public String getTime() { return time.get(); }
        
        public SimpleStringProperty seatProperty() { return seat; }
        public SimpleStringProperty priceProperty() { return price; }
        public SimpleStringProperty statusProperty() { return status; }
        public SimpleStringProperty dateProperty() { return date; }
        public SimpleStringProperty timeProperty() { return time; }
    }
}