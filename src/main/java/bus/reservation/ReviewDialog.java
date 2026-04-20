package bus.reservation;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDialog extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    private ComboBox<String> ticketComboBox;
    private ComboBox<Integer> ratingComboBox;
    private TextArea commentArea;
    private Label routeLabel;
    private Label dateLabel;
    private Label seatsLabel;
    private Label priceLabel;
    private Button submitButton;
    private Button cancelButton;
    private Label messageLabel;

    private String userName;
    private String userEmail;
    private List<TicketInfo> userTickets = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
        loadUserTickets();
    }

    public void setUserInfo(String name, String email) {
        this.userName = name;
        this.userEmail = email;
    }

    private void connect() {
        try {
            con = DatabaseConnection.getConnection();
        } catch (Exception e) {
            showAlert("Database Error", "Failed to connect to database: " + e.getMessage());
        }
    }

    private void loadUserTickets() {
        try {
            pst = con.prepareStatement(
                "SELECT id, busno, date, time, seat, price FROM busbook WHERE email = ? ORDER BY date DESC"
            );
            pst.setString(1, userEmail);
            rs = pst.executeQuery();

            userTickets.clear();
            ticketComboBox.getItems().clear();

            while (rs.next()) {
                TicketInfo ticket = new TicketInfo(
                    rs.getInt("id"),
                    rs.getString("busno"),
                    rs.getString("date"),
                    rs.getString("time"),
                    rs.getString("seat"),
                    rs.getString("price")
                );
                userTickets.add(ticket);
                ticketComboBox.getItems().add("Ticket #" + ticket.getId() + " - " + ticket.getBusRoute() + " (" + ticket.getDate() + ")");
            }

            if (userTickets.isEmpty()) {
                messageLabel.setText("❌ You haven't purchased any tickets yet. Please book a ticket first to leave a review.");
                messageLabel.setTextFill(Color.RED);
                submitButton.setDisable(true);
            } else {
                messageLabel.setText("✓ Select a ticket you want to review");
                messageLabel.setTextFill(Color.GREEN);
                submitButton.setDisable(false);
                ticketComboBox.getSelectionModel().selectFirst();
                loadTicketDetails(0);
            }

        } catch (SQLException e) {
            showAlert("Database Error", "Error loading tickets: " + e.getMessage());
        }
    }

    private void loadTicketDetails(int index) {
        if (index >= 0 && index < userTickets.size()) {
            TicketInfo ticket = userTickets.get(index);
            routeLabel.setText(ticket.getBusRoute());
            dateLabel.setText(ticket.getDate() + " (" + ticket.getTime() + ")");
            seatsLabel.setText(ticket.getSeat());
            priceLabel.setText("Tk " + ticket.getPrice());
        }
    }

    private void createUI(Stage primaryStage) {
        BorderPane mainPane = new BorderPane();
        mainPane.setStyle("-fx-background-color: #f0f0f0;");
        mainPane.setPadding(new Insets(15));

        VBox headerBox = createHeader();
        mainPane.setTop(headerBox);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setPadding(new Insets(0));
        
        VBox formBox = createForm();
        scrollPane.setContent(formBox);
        mainPane.setCenter(scrollPane);

        Scene scene = new Scene(mainPane, 650, 750);
        primaryStage.setTitle("Leave a Review");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(650);
        primaryStage.show();
    }

    private VBox createHeader() {
        VBox headerBox = new VBox();
        headerBox.setStyle("-fx-background-color: linear-gradient(to right, #8a2be2, #9b59b6); -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 2);");
        headerBox.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("📝 Share Your Experience");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Your feedback helps us improve our service");
        subtitleLabel.setFont(Font.font("Segoe UI", 14));
        subtitleLabel.setTextFill(Color.rgb(240, 240, 240));

        headerBox.getChildren().addAll(titleLabel, subtitleLabel);
        return headerBox;
    }

    private VBox createForm() {
        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(25));
        formBox.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label sectionTitle = new Label("Review Information");
        sectionTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        sectionTitle.setTextFill(Color.rgb(52, 73, 94));
        sectionTitle.setPadding(new Insets(0, 0, 10, 0));

        Separator separator = new Separator();
        separator.setPadding(new Insets(5, 0, 15, 0));

        VBox nameBox = new VBox(5);
        Label nameLabel = new Label("👤 Customer Name");
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        nameLabel.setTextFill(Color.rgb(44, 62, 80));
        Label nameValue = new Label(userName != null ? userName : "Guest");
        nameValue.setFont(Font.font("Segoe UI", 15));
        nameValue.setTextFill(Color.rgb(52, 73, 94));
        nameValue.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 10 12; -fx-background-radius: 8; -fx-border-color: #e0e0e0; -fx-border-width: 1;");
        nameBox.getChildren().addAll(nameLabel, nameValue);

        VBox emailBox = new VBox(5);
        Label emailLabel = new Label("📧 Email Address");
        emailLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        emailLabel.setTextFill(Color.rgb(44, 62, 80));
        Label emailValue = new Label(userEmail != null ? userEmail : "");
        emailValue.setFont(Font.font("Segoe UI", 15));
        emailValue.setTextFill(Color.rgb(52, 73, 94));
        emailValue.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 10 12; -fx-background-radius: 8; -fx-border-color: #e0e0e0; -fx-border-width: 1;");
        emailBox.getChildren().addAll(emailLabel, emailValue);

        VBox ticketBox = new VBox(5);
        Label ticketLabel = new Label("🎫 Select Your Ticket");
        ticketLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        ticketLabel.setTextFill(Color.rgb(44, 62, 80));
        ticketComboBox = new ComboBox<>();
        ticketComboBox.setPrefWidth(450);
        ticketComboBox.setStyle("-fx-font-size: 14px; -fx-padding: 10; -fx-background-radius: 8; -fx-border-color: #d0d0d0; -fx-border-width: 1;");
        ticketComboBox.setOnAction(e -> {
            int index = ticketComboBox.getSelectionModel().getSelectedIndex();
            loadTicketDetails(index);
        });
        ticketBox.getChildren().addAll(ticketLabel, ticketComboBox);

        VBox tripDetailsBox = new VBox(8);
        Label tripDetailsLabel = new Label("🚌 Trip Details");
        tripDetailsLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        tripDetailsLabel.setTextFill(Color.rgb(44, 62, 80));
        
        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(15);
        detailsGrid.setVgap(12);
        detailsGrid.setPadding(new Insets(12));
        detailsGrid.setStyle("-fx-background-color: #f0f8ff; -fx-background-radius: 10; -fx-border-color: #d0e0f0; -fx-border-width: 1;");

        Label routeTitle = new Label("Route:");
        routeTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        routeTitle.setTextFill(Color.rgb(52, 73, 94));
        routeLabel = new Label("-");
        routeLabel.setFont(Font.font("Segoe UI", 14));
        routeLabel.setTextFill(Color.rgb(41, 128, 185));

        Label dateTitle = new Label("Date & Time:");
        dateTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        dateTitle.setTextFill(Color.rgb(52, 73, 94));
        dateLabel = new Label("-");
        dateLabel.setFont(Font.font("Segoe UI", 14));
        dateLabel.setTextFill(Color.rgb(41, 128, 185));

        Label seatsTitle = new Label("Seats:");
        seatsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        seatsTitle.setTextFill(Color.rgb(52, 73, 94));
        seatsLabel = new Label("-");
        seatsLabel.setFont(Font.font("Segoe UI", 14));
        seatsLabel.setTextFill(Color.rgb(41, 128, 185));

        Label priceTitle = new Label("Price:");
        priceTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        priceTitle.setTextFill(Color.rgb(52, 73, 94));
        priceLabel = new Label("-");
        priceLabel.setFont(Font.font("Segoe UI", 14));
        priceLabel.setTextFill(Color.rgb(41, 128, 185));

        detailsGrid.add(routeTitle, 0, 0);
        detailsGrid.add(routeLabel, 1, 0);
        detailsGrid.add(dateTitle, 0, 1);
        detailsGrid.add(dateLabel, 1, 1);
        detailsGrid.add(seatsTitle, 0, 2);
        detailsGrid.add(seatsLabel, 1, 2);
        detailsGrid.add(priceTitle, 0, 3);
        detailsGrid.add(priceLabel, 1, 3);

        tripDetailsBox.getChildren().addAll(tripDetailsLabel, detailsGrid);

        VBox ratingBox = new VBox(5);
        Label ratingLabel = new Label("⭐ Rating");
        ratingLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        ratingLabel.setTextFill(Color.rgb(44, 62, 80));
        ratingComboBox = new ComboBox<>();
        ratingComboBox.getItems().addAll(5, 4, 3, 2, 1);
        ratingComboBox.setValue(5);
        ratingComboBox.setPrefWidth(120);
        ratingComboBox.setStyle("-fx-font-size: 14px; -fx-padding: 8; -fx-background-radius: 8; -fx-border-color: #d0d0d0; -fx-border-width: 1;");
        ratingComboBox.setCellFactory(param -> new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String stars = "";
                    for (int i = 0; i < item; i++) stars += "★";
                    for (int i = item; i < 5; i++) stars += "☆";
                    setText(stars + " (" + item + "/5)");
                }
            }
        });
        ratingComboBox.setButtonCell(new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String stars = "";
                    for (int i = 0; i < item; i++) stars += "★";
                    for (int i = item; i < 5; i++) stars += "☆";
                    setText(stars + " (" + item + "/5)");
                }
            }
        });
        ratingBox.getChildren().addAll(ratingLabel, ratingComboBox);

        VBox commentBox = new VBox(5);
        Label commentLabel = new Label("💬 Your Review");
        commentLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        commentLabel.setTextFill(Color.rgb(44, 62, 80));
        commentArea = new TextArea();
        commentArea.setPromptText("Share your experience about the trip...\n\n- How was the journey?\n- Was the bus clean and comfortable?\n- Were the staff helpful?\n- Any suggestions for improvement?");
        commentArea.setPrefHeight(150);
        commentArea.setWrapText(true);
        commentArea.setStyle("-fx-font-size: 14px; -fx-padding: 12; -fx-background-radius: 8; -fx-border-color: #d0d0d0; -fx-border-width: 1; -fx-font-family: 'Segoe UI';");
        commentBox.getChildren().addAll(commentLabel, commentArea);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 10, 0));

        submitButton = new Button("✓ Submit Review");
        submitButton.setStyle("-fx-background-color: linear-gradient(to right, #27ae60, #2ecc71); -fx-text-fill: white; -fx-padding: 12 30; -fx-background-radius: 25; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        submitButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        submitButton.setOnAction(e -> submitReview());

        submitButton.setOnMouseEntered(e -> submitButton.setStyle("-fx-background-color: linear-gradient(to right, #2ecc71, #27ae60); -fx-text-fill: white; -fx-padding: 12 30; -fx-background-radius: 25; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;"));

        cancelButton = new Button("✗ Cancel");
        cancelButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 12 30; -fx-background-radius: 25; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        cancelButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        cancelButton.setOnAction(e -> {
            Stage stage = (Stage) cancelButton.getScene().getWindow();
            stage.close();
        });

        cancelButton.setOnMouseEntered(e -> cancelButton.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-padding: 12 30; -fx-background-radius: 25; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;"));

        buttonBox.getChildren().addAll(submitButton, cancelButton);

        messageLabel = new Label();
        messageLabel.setAlignment(Pos.CENTER);
        messageLabel.setFont(Font.font("Segoe UI", 13));
        messageLabel.setPadding(new Insets(10, 0, 0, 0));

        formBox.getChildren().addAll(
            sectionTitle, separator,
            nameBox, emailBox, ticketBox, tripDetailsBox, ratingBox, commentBox,
            buttonBox, messageLabel
        );

        return formBox;
    }

    private void submitReview() {
        int selectedIndex = ticketComboBox.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0) {
            messageLabel.setText("⚠️ Please select a ticket");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        TicketInfo ticket = userTickets.get(selectedIndex);
        int rating = ratingComboBox.getValue();
        String comment = commentArea.getText().trim();

        if (comment.isEmpty()) {
            messageLabel.setText("⚠️ Please write your review");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        try {
            pst = con.prepareStatement(
                "INSERT INTO customer_reviews (customer_name, customer_email, ticket_id, booked_seats, bus_route, travel_date, rating, comment, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pending')"
            );
            pst.setString(1, userName != null ? userName : "Guest");
            pst.setString(2, userEmail);
            pst.setInt(3, ticket.getId());
            pst.setString(4, ticket.getSeat());
            pst.setString(5, ticket.getBusRoute());
            pst.setString(6, ticket.getDate());
            pst.setInt(7, rating);
            pst.setString(8, comment);
            pst.executeUpdate();

            messageLabel.setText("✓ Review submitted successfully! Thank you for your feedback!");
            messageLabel.setTextFill(Color.GREEN);
            
            submitButton.setDisable(true);
            
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(() -> {
                        Stage stage = (Stage) submitButton.getScene().getWindow();
                        stage.close();
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                messageLabel.setText("⚠️ You have already reviewed this ticket!");
                messageLabel.setTextFill(Color.RED);
            } else {
                messageLabel.setText("❌ Error submitting review: " + e.getMessage());
                messageLabel.setTextFill(Color.RED);
            }
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class TicketInfo {
        private final int id;
        private final String busRoute;
        private final String date;
        private final String time;
        private final String seat;
        private final String price;

        public TicketInfo(int id, String busRoute, String date, String time, String seat, String price) {
            this.id = id;
            this.busRoute = busRoute;
            this.date = date;
            this.time = time;
            this.seat = seat;
            this.price = price;
        }

        public int getId() { return id; }
        public String getBusRoute() { return busRoute; }
        public String getDate() { return date; }
        public String getTime() { return time; }
        public String getSeat() { return seat; }
        public String getPrice() { return price; }
    }
}