package bus.reservation;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.sql.*;

public class Dashboard extends Application {

    private TextField usernameField;
    private TextField emailField;
    private String userName;
    private String userEmail;
    private Connection con;

    @Override
    public void start(Stage primaryStage) {
        connect();
        createUI(primaryStage);
    }

    public void setUserInfo(String name, String email) {
        this.userName = name;
        this.userEmail = email;
        if (usernameField != null) {
            usernameField.setText(name);
            emailField.setText(email);
        }
    }

    private void connect() {
        try {
            con = DatabaseConnection.getConnection();
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
    }

    private void createUI(Stage primaryStage) {
        HBox mainRoot = new HBox();
        mainRoot.setPrefSize(1000, 750);
        mainRoot.setStyle("-fx-background-color: #f8f9fa;");

        VBox sidebar = createSidebar();
        VBox contentArea = createContentArea();

        mainRoot.getChildren().addAll(sidebar, contentArea);
        HBox.setHgrow(contentArea, Priority.ALWAYS);

        Scene scene = new Scene(mainRoot, 1100, 800);
        primaryStage.setTitle("HSTU Bus Control - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        if (userName != null) {
            usernameField.setText(userName);
            emailField.setText(userEmail);
        }
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPrefWidth(280);
        sidebar.setPadding(new Insets(40, 20, 40, 20));
        sidebar.setStyle("-fx-background-color: #000666;");
        sidebar.setAlignment(Pos.TOP_CENTER);

        Label brand = new Label("HSTU BUS CONTROL");
        brand.setStyle("-fx-text-fill: #93f2f2; -fx-font-weight: 800; -fx-font-size: 14px; -fx-letter-spacing: 1px;");
        
        Circle avatarCircle = new Circle(40, Color.web("#1A237E"));
        avatarCircle.setStroke(Color.web("#93f2f2"));
        avatarCircle.setStrokeWidth(2);
        
        Label userInitial = new Label("U");
        userInitial.setStyle("-fx-text-fill: white; -fx-font-size: 30px; -fx-font-weight: bold;");
        StackPane avatar = new StackPane(avatarCircle, userInitial);
        avatar.setPadding(new Insets(20, 0, 30, 0));

        Button btnPersonal = createNavButton("👤 Personal Details", this::openPersonalInfo);
        Button btnReserve = createNavButton("🎫 Reservation", this::openReservation);
        Button btnMyReview = createNavButton("📝 My Reviews", this::openMyReviews);
        Button btnPublicReview = createNavButton("⭐ Public Reviews", this::openPublicReviews);
        Button btnChangePassword = createNavButton("🔐 Change Password", this::openChangePassword);
        
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = createNavButton("🚪 Log Out", this::logout);
        btnLogout.setStyle("-fx-background-color: #ba1a1a; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");

        sidebar.getChildren().addAll(brand, avatar, btnPersonal, btnReserve, btnMyReview, btnPublicReview, btnChangePassword, spacer, btnLogout);
        return sidebar;
    }

    private VBox createContentArea() {
        VBox content = new VBox(30);
        content.setPadding(new Insets(60));
        content.setStyle("-fx-background-color: #f3f4f5;");

        VBox header = new VBox(5);
        Label welcome = new Label("Welcome Back,");
        welcome.setStyle("-fx-text-fill: #454652; -fx-font-size: 18px;");
        
        Text nameDisplay = new Text(userName != null ? userName : "User");
        nameDisplay.setStyle("-fx-font-size: 42px; -fx-font-weight: 900; -fx-fill: #000666;");
        
        Rectangle line = new Rectangle(60, 5, Color.web("#006a6a"));
        line.setArcHeight(5); 
        line.setArcWidth(5);
        
        header.getChildren().addAll(welcome, nameDisplay, line);

        VBox profileCard = new VBox(20);
        profileCard.setPadding(new Insets(30));
        profileCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 5);");

        Label cardTitle = new Label("Account Summary");
        cardTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #000666;");

        GridPane grid = new GridPane();
        grid.setHgap(40);
        grid.setVgap(15);

        usernameField = createDisplayField("Username");
        emailField = createDisplayField("Registered Email");

        grid.add(new Label("FULL NAME"), 0, 0);
        grid.add(usernameField, 0, 1);
        grid.add(new Label("EMAIL ADDRESS"), 1, 0);
        grid.add(emailField, 1, 1);

        profileCard.getChildren().addAll(cardTitle, grid);

        content.getChildren().addAll(header, profileCard);
        return content;
    }

    private Button createNavButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(12, 15, 12, 15));
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #bdc2ff; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #bdc2ff; -fx-font-size: 14px; -fx-font-weight: bold;"));
        
        btn.setOnAction(e -> {
            System.out.println("Button clicked: " + text);
            action.run();
        });
        return btn;
    }

    private TextField createDisplayField(String prompt) {
        TextField f = new TextField();
        f.setEditable(false);
        f.setPrefWidth(250);
        f.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e1e3e4; -fx-border-radius: 5; -fx-padding: 10; -fx-text-fill: #191c1d; -fx-font-weight: bold;");
        return f;
    }

    private void openChangePassword() {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setTitle("Change Password");
        dialogStage.setResizable(false);
        
        VBox dialogVBox = new VBox(20);
        dialogVBox.setPadding(new Insets(30));
        dialogVBox.setAlignment(Pos.CENTER);
        dialogVBox.setStyle("-fx-background-color: white; -fx-background-radius: 15;");
        
        Label titleLabel = new Label("Change Password");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.web("#000666"));
        
        Label infoLabel = new Label("for account: " + userEmail);
        infoLabel.setFont(Font.font("System", 12));
        infoLabel.setTextFill(Color.web("#666666"));
        
        // Current Password Field
        VBox currentPassBox = new VBox(5);
        Label currentPassLabel = new Label("Current Password");
        currentPassLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        currentPassLabel.setTextFill(Color.web("#454652"));
        PasswordField currentPassField = new PasswordField();
        currentPassField.setPromptText("Enter your current password");
        currentPassField.setStyle("-fx-padding: 10; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        currentPassBox.getChildren().addAll(currentPassLabel, currentPassField);
        
        // New Password Field
        VBox newPassBox = new VBox(5);
        Label newPassLabel = new Label("New Password");
        newPassLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        newPassLabel.setTextFill(Color.web("#454652"));
        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("Enter new password");
        newPassField.setStyle("-fx-padding: 10; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        newPassBox.getChildren().addAll(newPassLabel, newPassField);
        
        // Confirm Password Field
        VBox confirmPassBox = new VBox(5);
        Label confirmPassLabel = new Label("Confirm New Password");
        confirmPassLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        confirmPassLabel.setTextFill(Color.web("#454652"));
        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Confirm new password");
        confirmPassField.setStyle("-fx-padding: 10; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        confirmPassBox.getChildren().addAll(confirmPassLabel, confirmPassField);
        
        // Password Strength Indicator
        ProgressBar strengthBar = new ProgressBar(0);
        strengthBar.setPrefWidth(300);
        strengthBar.setStyle("-fx-accent: #e74c3c;");
        Label strengthLabel = new Label("Password Strength: ");
        strengthLabel.setFont(Font.font("System", 11));
        
        newPassField.textProperty().addListener((obs, oldVal, newVal) -> {
            int strength = PasswordUtils.getPasswordStrength(newVal);
            double progress = strength / 100.0;
            strengthBar.setProgress(progress);
            if (strength < 30) {
                strengthBar.setStyle("-fx-accent: #e74c3c;");
                strengthLabel.setText("Password Strength: Weak");
                strengthLabel.setTextFill(Color.RED);
            } else if (strength < 60) {
                strengthBar.setStyle("-fx-accent: #f39c12;");
                strengthLabel.setText("Password Strength: Medium");
                strengthLabel.setTextFill(Color.ORANGE);
            } else if (strength < 80) {
                strengthBar.setStyle("-fx-accent: #3498db;");
                strengthLabel.setText("Password Strength: Good");
                strengthLabel.setTextFill(Color.BLUE);
            } else {
                strengthBar.setStyle("-fx-accent: #27ae60;");
                strengthLabel.setText("Password Strength: Strong");
                strengthLabel.setTextFill(Color.GREEN);
            }
        });
        
        HBox strengthBox = new HBox(10);
        strengthBox.setAlignment(Pos.CENTER_LEFT);
        strengthBox.getChildren().addAll(strengthBar, strengthLabel);
        
        // Message Label
        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 12px;");
        
        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button updateButton = new Button("Update Password");
        updateButton.setStyle("-fx-background-color: #1a237e; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 8; -fx-cursor: hand;");
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 8; -fx-cursor: hand;");
        cancelButton.setOnAction(e -> dialogStage.close());
        
        updateButton.setOnAction(e -> {
            String currentPassword = currentPassField.getText();
            String newPassword = newPassField.getText();
            String confirmPassword = confirmPassField.getText();
            
            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                messageLabel.setText("❌ Please fill all fields");
                messageLabel.setTextFill(Color.RED);
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                messageLabel.setText("❌ New password and confirm password do not match");
                messageLabel.setTextFill(Color.RED);
                return;
            }
            
            if (newPassword.length() < 6) {
                messageLabel.setText("❌ Password must be at least 6 characters long");
                messageLabel.setTextFill(Color.RED);
                return;
            }
            
            try {
                // First verify current password
                pst = con.prepareStatement("SELECT password FROM customer_account WHERE email = ?");
                pst.setString(1, userEmail);
                rs = pst.executeQuery();
                
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (PasswordUtils.verifyPassword(currentPassword, storedHash)) {
                        // Update to new password
                        String newHashedPassword = PasswordUtils.hashPassword(newPassword);
                        pst = con.prepareStatement("UPDATE customer_account SET password = ? WHERE email = ?");
                        pst.setString(1, newHashedPassword);
                        pst.setString(2, userEmail);
                        int rowsAffected = pst.executeUpdate();
                        
                        if (rowsAffected > 0) {
                            messageLabel.setText("✓ Password updated successfully!");
                            messageLabel.setTextFill(Color.GREEN);
                            
                            // Clear fields
                            currentPassField.clear();
                            newPassField.clear();
                            confirmPassField.clear();
                            
                            // Close dialog after 2 seconds
                            new Thread(() -> {
                                try {
                                    Thread.sleep(2000);
                                    javafx.application.Platform.runLater(dialogStage::close);
                                } catch (InterruptedException ex) {
                                    ex.printStackTrace();
                                }
                            }).start();
                        } else {
                            messageLabel.setText("❌ Failed to update password");
                            messageLabel.setTextFill(Color.RED);
                        }
                    } else {
                        messageLabel.setText("❌ Current password is incorrect");
                        messageLabel.setTextFill(Color.RED);
                        currentPassField.clear();
                    }
                }
            } catch (SQLException ex) {
                messageLabel.setText("❌ Database error: " + ex.getMessage());
                messageLabel.setTextFill(Color.RED);
                ex.printStackTrace();
            }
        });
        
        buttonBox.getChildren().addAll(updateButton, cancelButton);
        
        dialogVBox.getChildren().addAll(
            titleLabel, infoLabel, 
            currentPassBox, newPassBox, confirmPassBox,
            strengthBox, messageLabel, buttonBox
        );
        
        Scene dialogScene = new Scene(dialogVBox, 450, 550);
        dialogStage.setScene(dialogScene);
        dialogStage.showAndWait();
    }

    private void openPersonalInfo() {
        System.out.println("Opening Personal Info...");
        PersonalInfo pi = new PersonalInfo();
        pi.setUserInfo(userName, userEmail);
        Stage stage = new Stage();
        pi.start(stage);
        closeDashboard();
    }

    private void openReservation() {
        System.out.println("Opening Reservation...");
        CustomerChoice cc = new CustomerChoice();
        cc.setUserInfo(userEmail, userName);
        Stage stage = new Stage();
        cc.start(stage);
        closeDashboard();
    }

    private void openMyReviews() {
        System.out.println("Opening My Reviews...");
        MyReviews mr = new MyReviews();
        mr.setUserInfo(userName, userEmail);
        Stage stage = new Stage();
        mr.start(stage);
        closeDashboard();
    }

    private void openPublicReviews() {
        System.out.println("Opening Public Reviews...");
        try {
            PublicReviews pr = new PublicReviews();
            pr.setUserInfo(userName, userEmail); 
            Stage stage = new Stage();
            pr.start(stage);
            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            currentStage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void logout() {
        System.out.println("Logging out...");
        BusReservation busReservation = new BusReservation();
        Stage stage = new Stage();
        busReservation.start(stage);
        closeDashboard();
    }

    private void closeDashboard() {
        Stage currentStage = (Stage) usernameField.getScene().getWindow();
        if (currentStage != null) {
            currentStage.close();
        }
    }
    
    private PreparedStatement pst;
    private ResultSet rs;
}