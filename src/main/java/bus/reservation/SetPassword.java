package bus.reservation;

import javafx.application.Application;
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

public class SetPassword extends Application {

    private Connection con;
    private PreparedStatement pst, pst2;
    private ResultSet rs;

    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private CheckBox ruleLengthCheckBox;
    private CheckBox ruleSpecialCheckBox;
    private CheckBox ruleComplexityCheckBox;
    private Label confirmationLabel;
    private Button finishButton;
    private Button backButton;

    private String firstName;
    private String lastName;
    private String fullName;
    private String profession;
    private String birthDate;
    private String nid;
    private String address;
    private String email;
    private String gender;
    private String mobile;

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
    }

    public void setRegistrationData(String fName, String lName, String fFullName, 
                                    String prof, String bDate, String n, 
                                    String addr, String mail, String gen, String mob) {
        this.firstName = fName;
        this.lastName = lName;
        this.fullName = fFullName;
        this.profession = prof;
        this.birthDate = bDate;
        this.nid = n;
        this.address = addr;
        this.email = mail;
        this.gender = gen;
        this.mobile = mob;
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

        VBox centerBox = createCenterContent();
        mainPane.setCenter(centerBox);

        Scene scene = new Scene(mainPane, 800, 600);
        primaryStage.setTitle("Set Password - Bus Reservation System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createCenterContent() {
        VBox centerBox = new VBox(20);
        centerBox.setStyle("-fx-background-color: #8a2be2; -fx-padding: 40; -fx-background-radius: 10;");
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setMaxWidth(600);
        centerBox.setMaxHeight(550);

        Label titleLabel = new Label("Enter Password");
        titleLabel.setFont(Font.font("Calibri Light", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setStyle("-fx-border-color: white; -fx-border-width: 3; -fx-padding: 10 30;");
        titleLabel.setAlignment(Pos.CENTER);

        VBox rulesBox = new VBox(10);
        rulesBox.setPadding(new Insets(15));
        rulesBox.setStyle("-fx-background-color: #f0f0f0; -fx-background-radius: 5;");

        Label rulesTitle = new Label("Password must contain these following rules:");
        rulesTitle.setFont(Font.font("Times New Roman", FontWeight.NORMAL, 16));
        rulesTitle.setTextFill(Color.rgb(44, 62, 80));

        ruleLengthCheckBox = new CheckBox("8 Digits Long");
        ruleLengthCheckBox.setFont(Font.font("Times New Roman", FontWeight.BOLD, 14));
        ruleLengthCheckBox.setDisable(true);
        ruleLengthCheckBox.setStyle("-fx-opacity: 1;");

        ruleSpecialCheckBox = new CheckBox("Must Contain Special Characters such as $, @, #, %");
        ruleSpecialCheckBox.setFont(Font.font("Times New Roman", FontWeight.BOLD, 14));
        ruleSpecialCheckBox.setDisable(true);
        ruleSpecialCheckBox.setStyle("-fx-opacity: 1;");

        ruleComplexityCheckBox = new CheckBox("Must Contain digits, Uppercase and Lowercase Letters");
        ruleComplexityCheckBox.setFont(Font.font("Times New Roman", FontWeight.BOLD, 14));
        ruleComplexityCheckBox.setDisable(true);
        ruleComplexityCheckBox.setStyle("-fx-opacity: 1;");

        rulesBox.getChildren().addAll(rulesTitle, ruleLengthCheckBox, ruleSpecialCheckBox, ruleComplexityCheckBox);

        VBox passwordBox = new VBox(5);
        passwordBox.setAlignment(Pos.CENTER_LEFT);
        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(Font.font("Times New Roman", FontWeight.BOLD, 18));
        passwordLabel.setTextFill(Color.WHITE);
        passwordField = new PasswordField();
        passwordField.setFont(Font.font("Times New Roman", 14));
        passwordField.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 2; -fx-padding: 10 15; -fx-background-color: white; -fx-background-radius: 5;");
        passwordField.setPrefHeight(40);
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> validatePassword());
        passwordBox.getChildren().addAll(passwordLabel, passwordField);

        VBox confirmBox = new VBox(5);
        confirmBox.setAlignment(Pos.CENTER_LEFT);
        Label confirmLabel = new Label("Confirm Password:");
        confirmLabel.setFont(Font.font("Times New Roman", FontWeight.BOLD, 18));
        confirmLabel.setTextFill(Color.WHITE);
        confirmLabel.setStyle("-fx-border-color: white; -fx-border-width: 3; -fx-padding: 5 15;");
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setFont(Font.font("Times New Roman", 14));
        confirmPasswordField.setStyle(passwordField.getStyle());
        confirmPasswordField.setPrefHeight(40);
        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> validatePassword());
        confirmBox.getChildren().addAll(confirmLabel, confirmPasswordField);

        confirmationLabel = new Label();
        confirmationLabel.setFont(Font.font("Times New Roman", FontWeight.BOLD, 16));
        confirmationLabel.setAlignment(Pos.CENTER);
        confirmationLabel.setPrefWidth(400);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        finishButton = new Button("Complete");
        finishButton.setFont(Font.font("Times New Roman", FontWeight.BOLD, 18));
        finishButton.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
        finishButton.setDisable(true);
        finishButton.setPrefWidth(150);
        finishButton.setOnAction(e -> handleFinish());

        finishButton.setOnMouseEntered(e -> {
            if (!finishButton.isDisable()) {
                finishButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5; -fx-cursor: hand;");
            }
        });
        finishButton.setOnMouseExited(e -> {
            if (!finishButton.isDisable()) {
                finishButton.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
            }
        });

        backButton = new Button("Back");
        backButton.setFont(Font.font("Calibri Light", FontWeight.BOLD, 14));
        backButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 8 25; -fx-background-radius: 5;");
        backButton.setPrefWidth(100);
        backButton.setOnAction(e -> handleBack());
        backButton.setOnMouseEntered(e -> backButton.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-padding: 8 25; -fx-background-radius: 5; -fx-cursor: hand;"));
        backButton.setOnMouseExited(e -> backButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 8 25; -fx-background-radius: 5;"));

        buttonBox.getChildren().addAll(finishButton, backButton);

        centerBox.getChildren().addAll(titleLabel, rulesBox, passwordBox, confirmBox, confirmationLabel, buttonBox);
        return centerBox;
    }

    private void validatePassword() {
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        ruleLengthCheckBox.setSelected(false);
        ruleSpecialCheckBox.setSelected(false);
        ruleComplexityCheckBox.setSelected(false);
        confirmationLabel.setText("");
        finishButton.setDisable(true);

        if (password.isEmpty()) return;

        boolean lengthValid = password.length() >= 8;
        ruleLengthCheckBox.setSelected(lengthValid);

        boolean specialValid = password.matches(".*[#$@%].*");
        ruleSpecialCheckBox.setSelected(specialValid);

        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*[0-9].*");
        boolean complexityValid = hasUppercase && hasLowercase && hasDigit;
        ruleComplexityCheckBox.setSelected(complexityValid);

        boolean allRulesValid = lengthValid && specialValid && complexityValid;

        if (allRulesValid) {
            if (!confirmPassword.isEmpty()) {
                if (password.equals(confirmPassword)) {
                    confirmationLabel.setText("✓ Password Confirmed");
                    confirmationLabel.setTextFill(Color.LIGHTGREEN);
                    finishButton.setDisable(false);
                } else {
                    confirmationLabel.setText("✗ Password Not Matched");
                    confirmationLabel.setTextFill(Color.ORANGE);
                    finishButton.setDisable(true);
                }
            }
        } else if (!confirmPassword.isEmpty()) {
            confirmationLabel.setText("Password does not meet requirements");
            confirmationLabel.setTextFill(Color.ORANGE);
        }
    }

    private void handleFinish() {
        String password = passwordField.getText();
        String hashedPassword = PasswordUtils.hashPassword(password);
        
        try {
            pst = con.prepareStatement(
                "INSERT INTO customer_account (fname, lname, user, profession, birth_date, nid, gender, email, mobile, password, location) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            pst.setString(1, firstName);
            pst.setString(2, lastName);
            pst.setString(3, fullName);
            pst.setString(4, profession);
            pst.setString(5, birthDate);
            pst.setString(6, nid);
            pst.setString(7, gender);
            pst.setString(8, email);
            pst.setString(9, mobile);
            pst.setString(10, hashedPassword);
            pst.setString(11, address);
            pst.executeUpdate();

            pst2 = con.prepareStatement(
                "INSERT INTO account_comments (user, email, comments) VALUES (?, ?, ?)"
            );
            pst2.setString(1, fullName);
            pst2.setString(2, email);
            pst2.setString(3, "No Incoming Messages");
            pst2.executeUpdate();

            showInfo("Success", "Account Creation Successful!");

            Dashboard dashboard = new Dashboard();
            dashboard.setUserInfo(fullName, email);
            Stage dashboardStage = new Stage();
            dashboard.start(dashboardStage);
            Stage currentStage = (Stage) finishButton.getScene().getWindow();
            currentStage.close();

        } catch (SQLException e) {
            showAlert("Database Error", "Error creating account: " + e.getMessage());
        }
    }

    private void handleBack() {
        Register register = new Register();
        Stage registerStage = new Stage();
        register.start(registerStage);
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

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}