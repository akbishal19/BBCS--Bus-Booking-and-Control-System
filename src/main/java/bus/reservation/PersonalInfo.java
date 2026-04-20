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
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.sql.*;

public class PersonalInfo extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    private Label titleLabel;
    private TableView<PersonalInfoItem> infoTable;
    private Button cancelButton;

    private String userName;
    private String userEmail;

    private TableColumn<PersonalInfoItem, String> fieldColumn;
    private TableColumn<PersonalInfoItem, String> valueColumn;
    private ObservableList<PersonalInfoItem> infoData = FXCollections.observableArrayList();

    private final String PRIMARY_BLUE = "#0052D4";
    private final String SECONDARY_BLUE = "#4361EE";
    private final String BG_GRADIENT = "-fx-background-color: linear-gradient(to bottom right, #ffffff, #eef2f3);";
    private final String CARD_STYLE = "-fx-background-color: white; -fx-background-radius: 20; -fx-border-radius: 20;";

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
    }

    public void setUserInfo(String name, String email) {
        this.userName = name;
        this.userEmail = email;
        if (titleLabel != null) {
            setHeader();
            loadUserInfo();
        }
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
        mainPane.setStyle(BG_GRADIENT);
        mainPane.setPadding(new Insets(40));

        VBox contentCard = new VBox(30);
        contentCard.setStyle(CARD_STYLE);
        contentCard.setPadding(new Insets(40));
        contentCard.setAlignment(Pos.TOP_CENTER);
        
        DropShadow shadow = new DropShadow();
        shadow.setRadius(20);
        shadow.setColor(Color.rgb(0, 0, 0, 0.1));
        contentCard.setEffect(shadow);

        HBox headerBox = createHeaderBox();
        
        infoTable = new TableView<>();
        infoTable.setPrefHeight(450);
        infoTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        infoTable.getStyleClass().add("modern-table");
        infoTable.setStyle("-fx-background-color: transparent; -fx-font-family: 'Segoe UI'; -fx-font-size: 15px;");
        
        createTableColumns();
        infoTable.setItems(infoData);

        cancelButton = new Button("BACK TO DASHBOARD");
        cancelButton.setPrefWidth(280);
        cancelButton.setPrefHeight(50);
        cancelButton.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        cancelButton.setStyle("-fx-background-color: " + PRIMARY_BLUE + "; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;");

        cancelButton.setOnMouseEntered(e -> cancelButton.setStyle("-fx-background-color: " + SECONDARY_BLUE + "; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;"));
        cancelButton.setOnMouseExited(e -> cancelButton.setStyle("-fx-background-color: " + PRIMARY_BLUE + "; -fx-text-fill: white; -fx-background-radius: 25;"));
        cancelButton.setOnAction(e -> goBackToDashboard());

        contentCard.getChildren().addAll(headerBox, infoTable, cancelButton);
        mainPane.setCenter(contentCard);

        Scene scene = new Scene(mainPane, 1000, 800);
        primaryStage.setTitle("User Profile - Modern Bus System");
        primaryStage.setScene(scene);
        primaryStage.show();

        if (userName != null && userEmail != null) {
            setHeader();
            loadUserInfo();
        }
    }

    private HBox createHeaderBox() {
        HBox box = new HBox(20);
        box.setAlignment(Pos.CENTER_LEFT);
        
        Circle profileCircle = new Circle(30, Color.web(PRIMARY_BLUE));
        Label iconLabel = new Label("👤");
        iconLabel.setTextFill(Color.WHITE);
        iconLabel.setFont(Font.font(24));
        StackPane iconPane = new StackPane(profileCircle, iconLabel);

        VBox textStack = new VBox(5);
        titleLabel = new Label();
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2D3436"));
        
        Label subLabel = new Label("Manage your account details and preferences");
        subLabel.setTextFill(Color.web("#636E72"));
        subLabel.setFont(Font.font("Segoe UI", 14));
        
        textStack.getChildren().addAll(titleLabel, subLabel);
        box.getChildren().addAll(iconPane, textStack);
        return box;
    }

    private void createTableColumns() {
        fieldColumn = new TableColumn<>("DETAIL");
        fieldColumn.setCellValueFactory(new PropertyValueFactory<>("field"));
        fieldColumn.setStyle("-fx-alignment: CENTER-LEFT; -fx-padding: 0 0 0 20; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_BLUE + ";");

        valueColumn = new TableColumn<>("INFORMATION");
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        valueColumn.setStyle("-fx-alignment: CENTER-LEFT; -fx-padding: 0 0 0 20; -fx-text-fill: #2D3436;");

        infoTable.getColumns().addAll(fieldColumn, valueColumn);
    }

    private void setHeader() {
        if (userName != null) {
            titleLabel.setText(userName + "'s Profile");
        }
    }

    private void loadUserInfo() {
        try {
            infoData.clear();
            pst = con.prepareStatement(
                "SELECT fname, lname, user, profession, birth_date, nid, gender, email, mobile, location " +
                "FROM customer_account WHERE email = ?"
            );
            pst.setString(1, userEmail);
            rs = pst.executeQuery();

            if (rs.next()) {
                infoData.add(new PersonalInfoItem("Full Name", rs.getString("fname") + " " + rs.getString("lname")));
                infoData.add(new PersonalInfoItem("Username", "@" + rs.getString("user")));
                infoData.add(new PersonalInfoItem("Role / Profession", rs.getString("profession")));
                infoData.add(new PersonalInfoItem("Primary Address", rs.getString("location")));
                infoData.add(new PersonalInfoItem("Date of Birth", rs.getString("birth_date")));
                infoData.add(new PersonalInfoItem("Identity (NID)", rs.getString("nid")));
                infoData.add(new PersonalInfoItem("Gender", rs.getString("gender")));
                infoData.add(new PersonalInfoItem("Email Address", rs.getString("email")));
                infoData.add(new PersonalInfoItem("Mobile Number", rs.getString("mobile")));
            }
        } catch (SQLException e) {
            showAlert("Connection Error", e.getMessage());
        }
    }

    private void goBackToDashboard() {
        Dashboard dashboard = new Dashboard();
        dashboard.setUserInfo(userName, userEmail);
        Stage dashboardStage = new Stage();
        dashboard.start(dashboardStage);
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}