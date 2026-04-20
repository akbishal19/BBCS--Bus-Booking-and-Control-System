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

public class PublicReviews extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;
    private TableView<PublicReview> reviewTable;
    private ComboBox<String> routeFilterComboBox;
    private ComboBox<String> ratingFilterComboBox;
    private Label statusLabel;
    
    private String currentUserName;
    private String currentUserEmail;

    private final String[] ALL_ROUTES = {
        "All Routes", "Dinajpur-Rangpur", "Dinajpur-Bogra", "Dinajpur-Panchagarh",
        "Dinajpur-Dhaka", "Dinajpur-Chattogram", "Dinajpur-Khagrachari",
        "Dinajpur-Bandarban", "Dinajpur-Sirajganj", "Dinajpur-Rajshahi",
        "Dinajpur-Mymensingh", "Dinajpur-Jessore", "Dinajpur-Barishal",
        "Dinajpur-Cumilla", "Dinajpur-Noakhali", "Dinajpur-Cox's Bazar",
        "Dinajpur-Rangamati", "Dinajpur-Feni"
    };

    public void setUserInfo(String name, String email) {
        this.currentUserName = name;
        this.currentUserEmail = email;
    }

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
        loadReviews();
    }

    private void connect() {
        try {
            con = DatabaseConnection.getConnection();
            System.out.println("Database connected successfully");
        } catch (Exception e) {
            System.err.println("DB Connection Failed: " + e.getMessage());
            if (statusLabel != null) {
                statusLabel.setText("Database connection failed!");
            }
        }
    }

    private void createUI(Stage primaryStage) {
        BorderPane mainPane = new BorderPane();
        mainPane.setStyle("-fx-background-color: #f8f9fa;");

        VBox headerBox = new VBox(5);
        headerBox.setStyle("-fx-background-color: #000666; -fx-padding: 30;");
        headerBox.setAlignment(Pos.CENTER);
        Label titleLabel = new Label("⭐ Customer Reviews");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);
        headerBox.getChildren().add(titleLabel);
        mainPane.setTop(headerBox);

        VBox contentBox = new VBox(15);
        contentBox.setPadding(new Insets(20));
        
        HBox filterBox = createFilterSection();
        
        statusLabel = new Label("Loading reviews...");
        statusLabel.setStyle("-fx-text-fill: #666;");
        
        reviewTable = new TableView<>();
        setupTableColumns();

        Button backButton = new Button("← Back to Dashboard");
        backButton.setStyle("-fx-background-color: #1a237e; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        backButton.setOnAction(e -> goBack(primaryStage));

        contentBox.getChildren().addAll(filterBox, statusLabel, reviewTable, backButton);
        mainPane.setCenter(contentBox);

        Scene scene = new Scene(mainPane, 1200, 750);
        primaryStage.setTitle("Public Reviews");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void setupTableColumns() {
        TableColumn<PublicReview, String> nameCol = new TableColumn<>("Customer");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        nameCol.setPrefWidth(150);

        TableColumn<PublicReview, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(new PropertyValueFactory<>("busRoute"));
        routeCol.setPrefWidth(200);

        TableColumn<PublicReview, String> dateCol = new TableColumn<>("Travel Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("travelDate"));
        dateCol.setPrefWidth(120);

        TableColumn<PublicReview, Integer> ratingCol = new TableColumn<>("Rating");
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));
        ratingCol.setPrefWidth(120);
        ratingCol.setCellFactory(col -> new TableCell<PublicReview, Integer>() {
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

        TableColumn<PublicReview, String> commentCol = new TableColumn<>("Review");
        commentCol.setCellValueFactory(new PropertyValueFactory<>("comment"));
        commentCol.setPrefWidth(400);

        TableColumn<PublicReview, String> reviewDateCol = new TableColumn<>("Submitted On");
        reviewDateCol.setCellValueFactory(new PropertyValueFactory<>("reviewDate"));
        reviewDateCol.setPrefWidth(130);

        reviewTable.getColumns().clear();
        reviewTable.getColumns().addAll(nameCol, routeCol, dateCol, ratingCol, commentCol, reviewDateCol);
        reviewTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private HBox createFilterSection() {
        HBox box = new HBox(15);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 0, 15, 0));
        
        Label routeLabel = new Label("Route:");
        routeLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        
        routeFilterComboBox = new ComboBox<>(FXCollections.observableArrayList(ALL_ROUTES));
        routeFilterComboBox.setValue("All Routes");
        routeFilterComboBox.setPrefWidth(200);
        routeFilterComboBox.setStyle("-fx-padding: 5; -fx-background-radius: 5;");
        
        Label ratingLabel = new Label("Rating:");
        ratingLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        
        ratingFilterComboBox = new ComboBox<>(FXCollections.observableArrayList("All Ratings", "5", "4", "3", "2", "1"));
        ratingFilterComboBox.setValue("All Ratings");
        ratingFilterComboBox.setPrefWidth(100);
        ratingFilterComboBox.setStyle("-fx-padding: 5; -fx-background-radius: 5;");
        
        Button applyBtn = new Button("Apply Filter");
        applyBtn.setStyle("-fx-background-color: #006a6a; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");
        applyBtn.setOnAction(e -> loadReviews());
        
        Button resetBtn = new Button("Reset");
        resetBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");
        resetBtn.setOnAction(e -> {
            routeFilterComboBox.setValue("All Routes");
            ratingFilterComboBox.setValue("All Ratings");
            loadReviews();
        });
        
        box.getChildren().addAll(routeLabel, routeFilterComboBox, ratingLabel, ratingFilterComboBox, applyBtn, resetBtn);
        return box;
    }

    private void loadReviews() {
        ObservableList<PublicReview> list = FXCollections.observableArrayList();
        
        try {
            String sql = "SELECT customer_name, bus_route, travel_date, rating, comment, review_date FROM customer_reviews WHERE status = 'approved'";
            
            String selectedRoute = routeFilterComboBox.getValue();
            if (selectedRoute != null && !selectedRoute.equals("All Routes")) {
                sql += " AND bus_route = ?";
            }
            
            String selectedRating = ratingFilterComboBox.getValue();
            if (selectedRating != null && !selectedRating.equals("All Ratings")) {
                sql += " AND rating = ?";
            }
            
            sql += " ORDER BY review_date DESC";
            
            System.out.println("Executing SQL: " + sql);
            
            pst = con.prepareStatement(sql);
            
            int paramIndex = 1;
            if (selectedRoute != null && !selectedRoute.equals("All Routes")) {
                pst.setString(paramIndex++, selectedRoute);
            }
            if (selectedRating != null && !selectedRating.equals("All Ratings")) {
                pst.setInt(paramIndex++, Integer.parseInt(selectedRating));
            }
            
            rs = pst.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                PublicReview review = new PublicReview(
                    rs.getString("customer_name"),
                    rs.getString("bus_route"),
                    rs.getString("travel_date"),
                    rs.getInt("rating"),
                    rs.getString("comment"),
                    rs.getString("review_date")
                );
                list.add(review);
                count++;
            }
            
            reviewTable.setItems(list);
            
            if (count == 0) {
                statusLabel.setText("No reviews found. Be the first to leave a review!");
                statusLabel.setTextFill(Color.GRAY);
            } else {
                statusLabel.setText(count + " review(s) found.");
                statusLabel.setTextFill(Color.GREEN);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Database error: " + e.getMessage());
            statusLabel.setTextFill(Color.RED);
        }
    }

    private void goBack(Stage stage) {
        Dashboard db = new Dashboard();
        db.setUserInfo(currentUserName, currentUserEmail);
        Stage newStage = new Stage();
        db.start(newStage);
        stage.close();
    }

    public static class PublicReview {
        private final SimpleStringProperty customerName;
        private final SimpleStringProperty busRoute;
        private final SimpleStringProperty travelDate;
        private final SimpleIntegerProperty rating;
        private final SimpleStringProperty comment;
        private final SimpleStringProperty reviewDate;

        public PublicReview(String name, String route, String date, int rating, String comment, String reviewDate) {
            this.customerName = new SimpleStringProperty(name != null ? name : "Anonymous");
            this.busRoute = new SimpleStringProperty(route != null ? route : "");
            this.travelDate = new SimpleStringProperty(date != null ? date : "");
            this.rating = new SimpleIntegerProperty(rating);
            this.comment = new SimpleStringProperty(comment != null ? comment : "");
            this.reviewDate = new SimpleStringProperty(reviewDate != null ? reviewDate : "");
        }

        public String getCustomerName() { return customerName.get(); }
        public String getBusRoute() { return busRoute.get(); }
        public String getTravelDate() { return travelDate.get(); }
        public int getRating() { return rating.get(); }
        public String getComment() { return comment.get(); }
        public String getReviewDate() { return reviewDate.get(); }
        
        public SimpleStringProperty customerNameProperty() { return customerName; }
        public SimpleStringProperty busRouteProperty() { return busRoute; }
        public SimpleStringProperty travelDateProperty() { return travelDate; }
        public SimpleIntegerProperty ratingProperty() { return rating; }
        public SimpleStringProperty commentProperty() { return comment; }
        public SimpleStringProperty reviewDateProperty() { return reviewDate; }
    }
}