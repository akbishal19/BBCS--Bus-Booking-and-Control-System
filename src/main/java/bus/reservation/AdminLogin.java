package bus.reservation;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.sql.*;

public class AdminLogin extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;
    private PasswordField pinField;
    private Label messageLabel;

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
    }

    private void connect() {
        try {
            con = DatabaseConnection.getConnection();
        } catch (Exception e) {
            showAlert("Database Error", "Failed to connect to database: " + e.getMessage());
        }
    }

    private void createUI(Stage primaryStage) {
        HBox mainRoot = new HBox();
        mainRoot.setPrefSize(1100, 750);

        VBox leftPane = createLeftPane();
        VBox rightPane = createRightPane();

        mainRoot.getChildren().addAll(leftPane, rightPane);
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        Scene scene = new Scene(mainRoot);
        primaryStage.setTitle("System Authentication - HSTU Bus Control");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private VBox createLeftPane() {
        VBox leftPane = new VBox(25);
        leftPane.setPrefWidth(450);
        leftPane.setStyle("-fx-background-color: #000666;");
        leftPane.setPadding(new Insets(60, 50, 60, 50));
        leftPane.setAlignment(Pos.CENTER_LEFT);

        Label brandLabel = new Label("HSTU Bus Control");
        brandLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.4); -fx-font-size: 14px; -fx-font-weight: bold;");

        Label terminalLabel = new Label("🚌 OFFICIAL TERMINAL");
        terminalLabel.setStyle("-fx-text-fill: #93f2f2; -fx-font-weight: 800; -fx-font-size: 12px; -fx-letter-spacing: 1px;");

        Text title = new Text("Staff\nAuthentication");
        title.setStyle("-fx-font-size: 48px; -fx-font-weight: 900; -fx-fill: white;");
        
        Label description = new Label("Secure access for administrative personnel and system managers.");
        description.setStyle("-fx-text-fill: #bdc2ff; -fx-font-size: 15px;");
        description.setWrapText(true);

        leftPane.getChildren().addAll(brandLabel, terminalLabel, title, description);
        return leftPane;
    }

    private VBox createRightPane() {
        VBox rightPane = new VBox(25);
        rightPane.setPadding(new Insets(60, 100, 60, 100));
        rightPane.setAlignment(Pos.CENTER_LEFT);
        rightPane.setStyle("-fx-background-color: #f8f9fa;");

        Label headerTitle = new Label("Internal Login");
        headerTitle.setStyle("-fx-font-size: 32px; -fx-font-weight: 900; -fx-text-fill: #000666;");

        Rectangle line = new Rectangle(50, 5, Color.web("#006a6a"));
        line.setArcHeight(5); line.setArcWidth(5);

        VBox inputGroup = new VBox(10);
        Label pinLabel = new Label("AUTHENTICATION PIN");
        pinLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #454652; -fx-font-size: 12px;");
        
        pinField = new PasswordField();
        pinField.setPromptText("••••••••");
        pinField.setPrefHeight(50);
        pinField.setStyle("-fx-background-color: transparent; -fx-border-color: #e1e3e4; -fx-border-width: 0 0 1 0; -fx-font-size: 16px;");

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #ba1a1a; -fx-font-size: 13px;");

        inputGroup.getChildren().addAll(pinLabel, pinField, messageLabel);

        Button adminButton = new Button("Log In as Admin");
        stylePrimaryButton(adminButton, "#000666");
        adminButton.setOnAction(e -> handleAdminLogin());

        Button managerButton = new Button("Log In as Manager");
        styleSecondaryButton(managerButton);
        managerButton.setOnAction(e -> handleManagerLogin());

        Button goBackButton = new Button("← Back to System");
        goBackButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #006a6a; -fx-font-weight: bold; -fx-cursor: hand;");
        goBackButton.setOnAction(e -> goBack());

        rightPane.getChildren().addAll(headerTitle, line, inputGroup, adminButton, managerButton, goBackButton);
        return rightPane;
    }

    private void stylePrimaryButton(Button btn, String color) {
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(50);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
    }

    private void styleSecondaryButton(Button btn) {
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(50);
        btn.setStyle("-fx-background-color: #f0f0f3; -fx-text-fill: #000666; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
    }

    private void handleAdminLogin() {
        String pin = pinField.getText().trim();
        try {
            pst = con.prepareStatement("SELECT password FROM admin_credentials WHERE username = ? AND role = ?");
            pst.setString(1, "admin");
            pst.setString(2, "admin");
            rs = pst.executeQuery();
            
            if (rs.next()) {
                if (PasswordUtils.verifyHexPassword(pin, rs.getString("password"))) {
                    openSeatReservation();
                } else {
                    messageLabel.setText("Incorrect PIN for Admin");
                    pinField.clear();
                }
            }
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    private void handleManagerLogin() {
        String pin = pinField.getText().trim();
        try {
            pst = con.prepareStatement("SELECT password FROM admin_credentials WHERE username = ? AND role = ?");
            pst.setString(1, "manager");
            pst.setString(2, "manager");
            rs = pst.executeQuery();
            
            if (rs.next()) {
                if (PasswordUtils.verifyHexPassword(pin, rs.getString("password"))) {
                    openManagerDashboard();
                } else {
                    messageLabel.setText("Incorrect PIN for Manager");
                    pinField.clear();
                }
            }
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    private void openSeatReservation() {
        new SeatReservation().start(new Stage());
        closeCurrent();
    }

    private void openManagerDashboard() {
        new ManagerDashboard().start(new Stage());
        closeCurrent();
    }

    private void goBack() {
        new BusReservation().start(new Stage());
        closeCurrent();
    }

    private void closeCurrent() {
        ((Stage) pinField.getScene().getWindow()).close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}