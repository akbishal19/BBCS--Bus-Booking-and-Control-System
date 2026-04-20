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

public class Register extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    private TextField firstNameField;
    private TextField lastNameField;
    private TextField professionField;
    private TextField birthDateField;
    private TextField nidField;
    private TextField locationField;
    private TextField emailField;
    private TextField phoneField;
    private ComboBox<String> genderComboBox;
    private CheckBox termsCheckBox;
    private Button nextButton;
    private Button cancelButton;
    private TextArea termsArea;

    private final String PRIMARY = "#000666";
    private final String BG_SURFACE = "#f9f9fb";
    private final String TEXT_MUTED = "#64748b";

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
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

        VBox topNav = new VBox();
        topNav.setPadding(new Insets(40, 0, 40, 0));
        topNav.setAlignment(Pos.CENTER);
        topNav.setStyle("-fx-background-color: white; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;");
        
        Label logo = new Label("The Sovereign Logistician");
        logo.setStyle("-fx-font-size: 14px; -fx-text-fill: " + PRIMARY + "; -fx-font-weight: bold; -fx-letter-spacing: 2px;");
        
        Label titleLabel = new Label("CREATE CUSTOMER ACCOUNT");
        titleLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: 800; -fx-text-fill: " + PRIMARY + ";");
        topNav.getChildren().addAll(logo, titleLabel);
        root.setTop(topNav);

        VBox mainContent = new VBox(30);
        mainContent.setPadding(new Insets(40));
        mainContent.setAlignment(Pos.TOP_CENTER);

        VBox formContainer = new VBox(25);
        formContainer.setMaxWidth(900);
        formContainer.setPadding(new Insets(40));
        formContainer.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 15, 0, 0, 10);");

        Label sectionTitle = new Label("Personal Details");
        sectionTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY + ";");

        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);

        firstNameField = createStyledTextField("First Name");
        lastNameField = createStyledTextField("Last Name");
        professionField = createStyledTextField("Occupation");
        birthDateField = createStyledTextField("YYYY-MM-DD");
        nidField = createStyledTextField("National ID Number");
        locationField = createStyledTextField("Full Address");
        emailField = createStyledTextField("Email Address");
        phoneField = createStyledTextField("Phone Number");

        genderComboBox = new ComboBox<>();
        genderComboBox.getItems().addAll("Male", "Female", "Other");
        genderComboBox.setPromptText("Select Gender");
        genderComboBox.setMaxWidth(Double.MAX_VALUE);
        genderComboBox.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-padding: 8;");

        addFormField(grid, "First Name", firstNameField, 0, 0);
        addFormField(grid, "Last Name", lastNameField, 1, 0);
        addFormField(grid, "Occupation", professionField, 0, 1);
        addFormField(grid, "Birth Date", birthDateField, 1, 1);
        addFormField(grid, "NID No", nidField, 0, 2);
        addFormField(grid, "Gender", genderComboBox, 1, 2);
        addFormField(grid, "Address", locationField, 0, 3, 2);
        addFormField(grid, "Email", emailField, 0, 4);
        addFormField(grid, "Contact", phoneField, 1, 4);

        VBox termsSection = new VBox(15);
        termsSection.setPadding(new Insets(20));
        termsSection.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 10;");

        termsArea = new TextArea(getTermsAndConditions());
        termsArea.setEditable(false);
        termsArea.setPrefHeight(120);
        termsArea.setWrapText(true);
        termsArea.setStyle("-fx-control-inner-background: #f1f5f9; -fx-background-color: transparent; -fx-border-color: transparent;");

        termsCheckBox = new CheckBox("I agree to the terms and conditions");
        termsCheckBox.setStyle("-fx-font-weight: bold; -fx-text-fill: " + PRIMARY + ";");
        termsCheckBox.setOnAction(e -> nextButton.setDisable(!termsCheckBox.isSelected()));

        termsSection.getChildren().addAll(termsArea, termsCheckBox);

        HBox actionButtons = new HBox(20);
        actionButtons.setAlignment(Pos.CENTER_RIGHT);

        cancelButton = new Button("CANCEL");
        cancelButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #ef4444; -fx-font-weight: bold; -fx-padding: 12 30;");
        cancelButton.setOnAction(e -> handleCancel());

        nextButton = new Button("PROCEED TO PASSWORD");
        nextButton.setDisable(true);
        nextButton.setStyle("-fx-background-color: " + PRIMARY + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 40; -fx-background-radius: 8;");
        nextButton.setOnAction(e -> handleNext());

        actionButtons.getChildren().addAll(cancelButton, nextButton);

        formContainer.getChildren().addAll(sectionTitle, grid, termsSection, actionButtons);
        mainContent.getChildren().add(formContainer);

        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1200, 850);
        primaryStage.setTitle("Sovereign Logistician | Customer Registration");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private TextField createStyledTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8; -fx-padding: 12;");
        return tf;
    }

    private void addFormField(GridPane grid, String labelText, Control field, int col, int row) {
        addFormField(grid, labelText, field, col, row, 1);
    }

    private void addFormField(GridPane grid, String labelText, Control field, int col, int row, int colSpan) {
        VBox box = new VBox(8);
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-weight: bold; -fx-font-size: 12px;");
        box.getChildren().addAll(lbl, field);
        grid.add(box, col, row, colSpan, 1);
        if (colSpan > 1) GridPane.setHgrow(box, Priority.ALWAYS);
    }

    private void handleNext() {
        if (phoneField.getText().length() != 11) {
            showAlert("Format Error", "Phone number must be 11 digits.");
            return;
        }

        try {
            pst = con.prepareStatement("SELECT email FROM customer_account WHERE email = ?");
            pst.setString(1, emailField.getText());
            rs = pst.executeQuery();

            if (rs.next()) {
                showAlert("Account Exists", "This email is already registered.");
                return;
            }
            openSetPassword();
        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void openSetPassword() {
        SetPassword setPassword = new SetPassword();
        setPassword.setRegistrationData(
            firstNameField.getText(), lastNameField.getText(),
            firstNameField.getText() + " " + lastNameField.getText(),
            professionField.getText(), birthDateField.getText(),
            nidField.getText(), locationField.getText(),
            emailField.getText(), genderComboBox.getValue(),
            phoneField.getText()
        );
        Stage stage = new Stage();
        setPassword.start(stage);
        ((Stage) nextButton.getScene().getWindow()).close();
    }

    private void handleCancel() {
        BusReservation busReservation = new BusReservation();
        Stage stage = new Stage();
        busReservation.start(stage);
        ((Stage) cancelButton.getScene().getWindow()).close();
    }

    private String getTermsAndConditions() {
        return "1. Minimum age 18 years.\n2. Tickets non-refundable after 24h.\n3. Timings subject to change.\n4. Valid ID required during travel.";
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.show();
    }

    public static void main(String[] args) { launch(args); }
}