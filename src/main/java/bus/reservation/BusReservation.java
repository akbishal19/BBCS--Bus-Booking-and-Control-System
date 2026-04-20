package bus.reservation;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.sql.*;
import java.util.Random;

public class BusReservation extends Application {

    private Connection con;
    private PreparedStatement pst;
    private ResultSet rs;

    private TextField emailField;
    private PasswordField passwordField;
    private TextField visiblePasswordField;
    private CheckBox showPasswordCheckBox;
    private Button loginButton;
    private Button signUpButton;
    private Button adminButton;
    private Hyperlink forgotPasswordLink;
    private Label messageLabel;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        connect();
        
        HBox root = new HBox();
        root.setPrefSize(1000, 700);
        root.setStyle("-fx-background-color: #f8f9fa;");

        VBox leftPanel = createLeftPanel();
        VBox rightPanel = createRightPanel();

        root.getChildren().addAll(leftPanel, rightPanel);

        StackPane mainStack = new StackPane();
        HBox titleOverlay = new HBox();
        titleOverlay.setPadding(new Insets(20, 30, 0, 30));
        titleOverlay.setPickOnBounds(false);
        Label topLogo = new Label("HSTU Bus Control");
        topLogo.setStyle("-fx-text-fill: rgba(255,255,255,0.3); -fx-font-weight: 800; -fx-font-size: 14px;");
        titleOverlay.getChildren().add(topLogo);

        mainStack.getChildren().addAll(root, titleOverlay);

        Scene scene = new Scene(mainStack, 1000, 700);
        primaryStage.setTitle("HSTU Bus Control - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private VBox createLeftPanel() {
        VBox left = new VBox(20);
        left.setPrefWidth(416);
        left.setPadding(new Insets(50));
        left.setAlignment(Pos.BOTTOM_LEFT);
        left.setStyle("-fx-background-color: #000666;");

        Label tag = new Label("OFFICIAL TERMINAL");
        tag.setStyle("-fx-text-fill: #93f2f2; -fx-font-size: 11px; -fx-font-weight: bold; -fx-letter-spacing: 1px;");

        Text title = new Text("Bus Path\nChecker");
        title.setFont(Font.font("System", FontWeight.BOLD, 52));
        title.setFill(Color.WHITE);

        Label desc = new Label("Real-time fleet management and logistical coordination for the HSTU inter-city transport network.");
        desc.setWrapText(true);
        desc.setMaxWidth(320);
        desc.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.6); -fx-font-size: 13px; -fx-line-spacing: 5px;");

        StackPane imageFrame = new StackPane();
        imageFrame.setPrefHeight(220);
        imageFrame.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 10; -fx-border-color: rgba(255,255,255,0.2); -fx-border-radius: 10;");
        
        ImageView busView = new ImageView();
        try {
            String imagePath = getClass().getResource("/images/bus.png").toExternalForm();
            Image busImg = new Image(imagePath);
            busView.setImage(busImg);
            busView.setFitWidth(316);
            busView.setFitHeight(216);
            busView.setPreserveRatio(false); 
            
            Rectangle clip = new Rectangle(316, 216);
            clip.setArcWidth(20);
            clip.setArcHeight(20);
            busView.setClip(clip);
        } catch (Exception e) {
            System.out.println("Error loading image: " + e.getMessage());
        }
        
        imageFrame.getChildren().add(busView);
        left.getChildren().addAll(tag, title, desc, imageFrame);
        return left;
    }

    private VBox createRightPanel() {
        VBox right = new VBox(40);
        right.setPrefWidth(584);
        right.setAlignment(Pos.CENTER);
        right.setPadding(new Insets(60));

        VBox form = new VBox(25);
        form.setMaxWidth(380);

        Label loginTitle = new Label("Login");
        loginTitle.setStyle("-fx-text-fill: #000666; -fx-font-size: 38px; -fx-font-weight: 800;");
        Rectangle accent = new Rectangle(40, 4, Color.web("#006a6a"));

        VBox fields = new VBox(15);
        
        Label eLabel = new Label("EMAIL ADDRESS");
        eLabel.setStyle("-fx-text-fill: #454652; -fx-font-size: 11px; -fx-font-weight: bold;");
        emailField = new TextField();
        emailField.setPromptText("admin@hstu.ac.bd");
        applyInputStyle(emailField);

        Label pLabel = new Label("PASSWORD");
        pLabel.setStyle("-fx-text-fill: #454652; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");
        
        passwordField = new PasswordField();
        passwordField.setPromptText("••••••••");
        applyInputStyle(passwordField);

        visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText("••••••••");
        visiblePasswordField.setVisible(false);
        applyInputStyle(visiblePasswordField);

        passwordField.textProperty().bindBidirectional(visiblePasswordField.textProperty());

        StackPane passwordContainer = new StackPane(passwordField, visiblePasswordField);

        HBox options = new HBox();
        showPasswordCheckBox = new CheckBox("Show Password");
        showPasswordCheckBox.setStyle("-fx-font-size: 11px; -fx-text-fill: #454652;");
        showPasswordCheckBox.setOnAction(e -> togglePassword());
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        forgotPasswordLink = new Hyperlink("Forgot password?");
        forgotPasswordLink.setStyle("-fx-text-fill: #006a6a; -fx-font-size: 11px; -fx-font-weight: bold; -fx-cursor: hand;");
        forgotPasswordLink.setOnAction(e -> openForgotPasswordDialog());
        
        options.getChildren().addAll(showPasswordCheckBox, spacer, forgotPasswordLink);

        loginButton = new Button("Log In");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(50);
        loginButton.setStyle("-fx-background-color: #1a237e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        loginButton.setOnAction(e -> handleLogin());

        adminButton = new Button("Admin");
        adminButton.setMaxWidth(Double.MAX_VALUE);
        adminButton.setPrefHeight(45);
        adminButton.setStyle("-fx-background-color: #e1e3e4; -fx-text-fill: #000666; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        adminButton.setOnAction(e -> openAdminLogin());

        messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #ba1a1a; -fx-font-size: 12px;");

        VBox footer = new VBox(15);
        footer.setAlignment(Pos.CENTER);
        Label newHere = new Label("New Here?");
        newHere.setStyle("-fx-text-fill: #454652; -fx-font-size: 12px;");
        signUpButton = new Button("SIGN UP");
        signUpButton.setStyle("-fx-background-color: transparent; -fx-border-color: #006a6a; -fx-border-radius: 25; -fx-text-fill: #006a6a; -fx-font-weight: 800; -fx-padding: 8 40; -fx-cursor: hand;");
        signUpButton.setOnAction(e -> openSignUp());
        footer.getChildren().addAll(newHere, signUpButton);

        fields.getChildren().addAll(eLabel, emailField, pLabel, passwordContainer, options);
        form.getChildren().addAll(loginTitle, accent, fields, loginButton, adminButton, messageLabel, footer);
        right.getChildren().add(form);
        
        return right;
    }

    private void togglePassword() {
        if (showPasswordCheckBox.isSelected()) {
            visiblePasswordField.setVisible(true);
            passwordField.setVisible(false);
        } else {
            visiblePasswordField.setVisible(false);
            passwordField.setVisible(true);
        }
    }

    private void openForgotPasswordDialog() {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Reset Password");
        dialogStage.setResizable(false);
        
        VBox dialogVBox = new VBox(20);
        dialogVBox.setPadding(new Insets(30));
        dialogVBox.setAlignment(Pos.CENTER);
        dialogVBox.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        
        Label titleLabel = new Label("Forgot Password?");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.web("#000666"));
        
        Label instructionLabel = new Label("Enter your email address to reset your password");
        instructionLabel.setFont(Font.font("System", 12));
        instructionLabel.setTextFill(Color.web("#666666"));
        
        TextField resetEmailField = new TextField();
        resetEmailField.setPromptText("Enter your registered email");
        resetEmailField.setPrefWidth(300);
        resetEmailField.setStyle("-fx-padding: 12; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        
        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 12px;");
        
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button sendButton = new Button("Send Reset Link");
        sendButton.setStyle("-fx-background-color: #1a237e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #333; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        cancelButton.setOnAction(e -> dialogStage.close());
        
        sendButton.setOnAction(e -> {
            String email = resetEmailField.getText().trim();
            if (email.isEmpty()) {
                statusLabel.setText("Please enter your email address");
                statusLabel.setTextFill(Color.RED);
                return;
            }
            
            try {
                pst = con.prepareStatement("SELECT * FROM customer_account WHERE email = ?");
                pst.setString(1, email);
                rs = pst.executeQuery();
                
                if (rs.next()) {
                    String tempPassword = generateTempPassword();
                    String hashedPassword = PasswordUtils.hashPassword(tempPassword);
                    
                    pst = con.prepareStatement("UPDATE customer_account SET password = ? WHERE email = ?");
                    pst.setString(1, hashedPassword);
                    pst.setString(2, email);
                    pst.executeUpdate();
                    
                    statusLabel.setText("Password reset successful!");
                    statusLabel.setTextFill(Color.GREEN);
                    
                    showTempPasswordDialog(tempPassword, email);
                    dialogStage.close();
                } else {
                    statusLabel.setText("Email address not found in our records");
                    statusLabel.setTextFill(Color.RED);
                }
            } catch (SQLException ex) {
                statusLabel.setText("Database error. Please try again.");
                statusLabel.setTextFill(Color.RED);
                ex.printStackTrace();
            }
        });
        
        buttonBox.getChildren().addAll(sendButton, cancelButton);
        dialogVBox.getChildren().addAll(titleLabel, instructionLabel, resetEmailField, statusLabel, buttonBox);
        
        Scene dialogScene = new Scene(dialogVBox, 400, 350);
        dialogStage.setScene(dialogScene);
        dialogStage.showAndWait();
    }
    
    private String generateTempPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        Random random = new Random();
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    private void showTempPasswordDialog(String tempPassword, String email) {
        Stage tempStage = new Stage();
        tempStage.initModality(Modality.APPLICATION_MODAL);
        tempStage.setTitle("Password Reset Successful");
        
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(25));
        vbox.setAlignment(Pos.CENTER);
        vbox.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        
        Label successLabel = new Label("✓ Password Reset Successful");
        successLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        successLabel.setTextFill(Color.web("#2e7d32"));
        
        Label infoLabel = new Label("Your temporary password has been generated.");
        infoLabel.setFont(Font.font("System", 12));
        infoLabel.setTextFill(Color.web("#666666"));
        
        Label passwordLabel = new Label("Temporary Password:");
        passwordLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        TextField tempPassField = new TextField(tempPassword);
        tempPassField.setEditable(false);
        tempPassField.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 10; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-text-fill: #1a237e; -fx-font-weight: bold;");
        tempPassField.setAlignment(Pos.CENTER);
        
        Label noteLabel = new Label("Please login with this temporary password and change it immediately.");
        noteLabel.setFont(Font.font("System", 11));
        noteLabel.setTextFill(Color.web("#e65100"));
        
        Button okButton = new Button("OK");
        okButton.setStyle("-fx-background-color: #1a237e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 30; -fx-background-radius: 8; -fx-cursor: hand;");
        okButton.setOnAction(e -> tempStage.close());
        
        HBox buttonBox = new HBox();
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(okButton);
        
        vbox.getChildren().addAll(successLabel, infoLabel, passwordLabel, tempPassField, noteLabel, buttonBox);
        
        Scene scene = new Scene(vbox, 400, 350);
        tempStage.setScene(scene);
        tempStage.showAndWait();
    }

    private void applyInputStyle(TextField f) {
        f.setStyle("-fx-background-color: transparent; -fx-border-color: transparent transparent #c6c5d4 transparent; -fx-border-width: 0 0 1 0; -fx-padding: 10 0; -fx-prompt-text-fill: #adb5bd;");
        f.focusedProperty().addListener((obs, old, newVal) -> {
            if (newVal) f.setStyle("-fx-background-color: transparent; -fx-border-color: transparent transparent #006a6a transparent; -fx-border-width: 0 0 2 0; -fx-padding: 10 0;");
            else f.setStyle("-fx-background-color: transparent; -fx-border-color: transparent transparent #c6c5d4 transparent; -fx-border-width: 0 0 1 0; -fx-padding: 10 0;");
        });
    }

    private void connect() {
        try { con = DatabaseConnection.getConnection(); } 
        catch (Exception e) { System.err.println("DB Connection Failed"); }
    }

    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();
        
        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter email and password");
            return;
        }
        
        try {
            pst = con.prepareStatement("SELECT * FROM customer_account WHERE email = ?");
            pst.setString(1, email);
            rs = pst.executeQuery();
            if (rs.next()) {
                if (PasswordUtils.verifyPassword(password, rs.getString("password"))) {
                    Dashboard d = new Dashboard();
                    d.setUserInfo(rs.getString("user"), email);
                    d.start(new Stage());
                    ((Stage) loginButton.getScene().getWindow()).close();
                } else { 
                    messageLabel.setText("Invalid email or password"); 
                }
            } else { 
                messageLabel.setText("Account not found. Please sign up first."); 
            }
        } catch (SQLException e) { 
            e.printStackTrace();
            messageLabel.setText("Database error. Please try again.");
        }
    }

    private void openSignUp() {
        Register register = new Register();
        Stage registerStage = new Stage();
        register.start(registerStage);
        ((Stage) signUpButton.getScene().getWindow()).close();
    }

    private void openAdminLogin() {
        AdminLogin adminLogin = new AdminLogin();
        Stage adminStage = new Stage();
        adminLogin.start(adminStage);
        ((Stage) adminButton.getScene().getWindow()).close();
    }
}
