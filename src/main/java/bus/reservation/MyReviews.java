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

public class MyReviews extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    private TableView<CustomerReview> reviewTable;
    private Button backButton;
    private Label messageLabel;
    private String userName;
    private String userEmail;

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
        loadReviews();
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

    private void createUI(Stage primaryStage) {
        BorderPane mainPane = new BorderPane();
        mainPane.setStyle("-fx-background-color: #f0f0f0;");
        mainPane.setPadding(new Insets(10));

        VBox headerBox = createHeader();
        mainPane.setTop(headerBox);

        VBox centerBox = createContent();
        mainPane.setCenter(centerBox);

        Scene scene = new Scene(mainPane, 1000, 600);
        primaryStage.setTitle("My Reviews");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createHeader() {
        VBox headerBox = new VBox();
        headerBox.setStyle("-fx-background-color: #8a2be2; -fx-padding: 15;");
        headerBox.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("📝 My Travel Reviews");
        titleLabel.setFont(Font.font("Calibri Light", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Your approved reviews will appear here");
        subtitleLabel.setFont(Font.font("Calibri Light", 12));
        subtitleLabel.setTextFill(Color.rgb(200, 200, 200));

        headerBox.getChildren().addAll(titleLabel, subtitleLabel);
        return headerBox;
    }

    private VBox createContent() {
        VBox contentBox = new VBox(15);
        contentBox.setPadding(new Insets(20));
        contentBox.setStyle("-fx-background-color: #ecf0f1;");

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Calibri Light", 14));
        messageLabel.setAlignment(Pos.CENTER);

        reviewTable = new TableView<>();
        reviewTable.setStyle("-fx-font-size: 13px; -fx-font-family: 'Times New Roman';");
        reviewTable.setPrefHeight(450);

        TableColumn<CustomerReview, Integer> ticketCol = new TableColumn<>("Ticket ID");
        ticketCol.setCellValueFactory(new PropertyValueFactory<>("ticketId"));
        ticketCol.setPrefWidth(70);
        ticketCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<CustomerReview, String> seatsCol = new TableColumn<>("Seats");
        seatsCol.setCellValueFactory(new PropertyValueFactory<>("bookedSeats"));
        seatsCol.setPrefWidth(80);
        seatsCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<CustomerReview, String> routeCol = new TableColumn<>("Bus Route");
        routeCol.setCellValueFactory(new PropertyValueFactory<>("busRoute"));
        routeCol.setPrefWidth(150);

        TableColumn<CustomerReview, String> travelDateCol = new TableColumn<>("Travel Date");
        travelDateCol.setCellValueFactory(new PropertyValueFactory<>("travelDate"));
        travelDateCol.setPrefWidth(100);
        travelDateCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<CustomerReview, Integer> ratingCol = new TableColumn<>("Rating");
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));
        ratingCol.setPrefWidth(100);
        ratingCol.setStyle("-fx-alignment: CENTER;");
        ratingCol.setCellFactory(col -> new TableCell<CustomerReview, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String stars = "";
                    for (int i = 0; i < item; i++) stars += "★";
                    for (int i = item; i < 5; i++) stars += "☆";
                    setText(stars);
                    if (item >= 4) setTextFill(Color.GREEN);
                    else if (item >= 3) setTextFill(Color.ORANGE);
                    else setTextFill(Color.RED);
                }
            }
        });

        TableColumn<CustomerReview, String> commentCol = new TableColumn<>("Review");
        commentCol.setCellValueFactory(new PropertyValueFactory<>("comment"));
        commentCol.setPrefWidth(350);

        TableColumn<CustomerReview, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(80);
        statusCol.setStyle("-fx-alignment: CENTER;");
        statusCol.setCellFactory(col -> new TableCell<CustomerReview, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toUpperCase());
                    if (item.equals("approved")) {
                        setTextFill(Color.GREEN);
                        setStyle("-fx-background-color: #e8f5e9; -fx-padding: 4 8; -fx-background-radius: 10;");
                    } else if (item.equals("rejected")) {
                        setTextFill(Color.RED);
                        setStyle("-fx-background-color: #ffebee; -fx-padding: 4 8; -fx-background-radius: 10;");
                    } else {
                        setTextFill(Color.ORANGE);
                        setStyle("-fx-background-color: #fff3e0; -fx-padding: 4 8; -fx-background-radius: 10;");
                    }
                }
            }
        });

        TableColumn<CustomerReview, String> reviewDateCol = new TableColumn<>("Submitted");
        reviewDateCol.setCellValueFactory(new PropertyValueFactory<>("reviewDate"));
        reviewDateCol.setPrefWidth(120);
        reviewDateCol.setStyle("-fx-alignment: CENTER;");

        reviewTable.getColumns().addAll(ticketCol, seatsCol, routeCol, travelDateCol, ratingCol, commentCol, statusCol, reviewDateCol);

        backButton = new Button("← Back to Dashboard");
        backButton.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5;");
        backButton.setFont(Font.font("Calibri Light", FontWeight.BOLD, 14));
        backButton.setOnAction(e -> goBack());
        backButton.setOnMouseEntered(e -> backButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        backButton.setOnMouseExited(e -> backButton.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5;"));

        contentBox.getChildren().addAll(messageLabel, reviewTable, backButton);
        return contentBox;
    }

    private void loadReviews() {
        try {
            pst = con.prepareStatement(
                "SELECT * FROM customer_reviews WHERE customer_email = ? AND status = 'approved' ORDER BY review_date DESC"
            );
            pst.setString(1, userEmail);
            rs = pst.executeQuery();

            ObservableList<CustomerReview> reviewList = FXCollections.observableArrayList();

            while (rs.next()) {
                CustomerReview review = new CustomerReview(
                    rs.getString("bus_route"),
                    rs.getString("travel_date"),
                    rs.getInt("rating"),
                    rs.getString("comment"),
                    rs.getString("status"),
                    rs.getString("review_date"),
                    rs.getInt("ticket_id"),
                    rs.getString("booked_seats")
                );
                reviewList.add(review);
            }

            reviewTable.setItems(reviewList);

            if (reviewList.isEmpty()) {
                messageLabel.setText("No approved reviews yet. Your reviews will appear here after manager approval.");
                messageLabel.setTextFill(Color.GRAY);
                messageLabel.setAlignment(Pos.CENTER);
            } else {
                messageLabel.setText("");
            }

        } catch (SQLException e) {
            showAlert("Database Error", "Error loading reviews: " + e.getMessage());
        }
    }

    private void goBack() {
        Dashboard dashboard = new Dashboard();
        dashboard.setUserInfo(userName, userEmail);
        Stage dashboardStage = new Stage();
        dashboard.start(dashboardStage);
        Stage currentStage = (Stage) backButton.getScene().getWindow();
        currentStage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class CustomerReview {
        private final SimpleStringProperty busRoute;
        private final SimpleStringProperty travelDate;
        private final SimpleIntegerProperty rating;
        private final SimpleStringProperty comment;
        private final SimpleStringProperty status;
        private final SimpleStringProperty reviewDate;
        private final SimpleIntegerProperty ticketId;
        private final SimpleStringProperty bookedSeats;

        public CustomerReview(String route, String date, int rating, String comment, 
                              String status, String reviewDate, int ticketId, String seats) {
            this.busRoute = new SimpleStringProperty(route);
            this.travelDate = new SimpleStringProperty(date);
            this.rating = new SimpleIntegerProperty(rating);
            this.comment = new SimpleStringProperty(comment);
            this.status = new SimpleStringProperty(status);
            this.reviewDate = new SimpleStringProperty(reviewDate);
            this.ticketId = new SimpleIntegerProperty(ticketId);
            this.bookedSeats = new SimpleStringProperty(seats);
        }

        public String getBusRoute() { return busRoute.get(); }
        public String getTravelDate() { return travelDate.get(); }
        public int getRating() { return rating.get(); }
        public String getComment() { return comment.get(); }
        public String getStatus() { return status.get(); }
        public String getReviewDate() { return reviewDate.get(); }
        public int getTicketId() { return ticketId.get(); }
        public String getBookedSeats() { return bookedSeats.get(); }
    }
}