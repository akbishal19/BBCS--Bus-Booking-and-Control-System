package bus.reservation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.net.URL;

public class Payment {
    
    private String totalAmount;
    private boolean paymentSuccess = false;
    private Stage mainPaymentStage;
    private Stage parentStage;
    
    public Payment(String amount, Stage parentStage) {
        this.totalAmount = amount;
        this.parentStage = parentStage;
    }
    
    public boolean isPaymentSuccess() {
        return paymentSuccess;
    }
    
    public void show() {
        mainPaymentStage = new Stage();
        mainPaymentStage.initModality(Modality.APPLICATION_MODAL);
        mainPaymentStage.setTitle("Payment Gateway - Bus Reservation");
        mainPaymentStage.initOwner(parentStage);
        
        VBox root = new VBox(25);
        root.setStyle("-fx-background-color: #f8f9fa;");
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("💰 Payment Gateway");
        titleLabel.setFont(Font.font("Manrope", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#000666"));
        
        Label amountLabel = new Label("Total Amount: Tk " + totalAmount);
        amountLabel.setFont(Font.font("Manrope", FontWeight.BOLD, 20));
        amountLabel.setTextFill(Color.web("#2e7d32"));
        amountLabel.setStyle("-fx-background-color: #e8f5e9; -fx-padding: 10 20; -fx-background-radius: 10;");
        
        GridPane buttonGrid = new GridPane();
        buttonGrid.setHgap(20);
        buttonGrid.setVgap(20);
        buttonGrid.setAlignment(Pos.CENTER);
        
        // Creating Payment Buttons
        Button bkashBtn = createPaymentButton("bKash", "#E2136E", "/images/bkash.png");
        Button nagadBtn = createPaymentButton("Nagad", "#F26522", "/images/nagad.png");
        Button rocketBtn = createPaymentButton("Rocket", "#6C3C9E", "/images/rocket.png");
        Button cashBtn = createPaymentButton("Cash", "#2ecc71", null);
        cashBtn.setText("💰 Cash (Counter)");
        
        // Action Handlers
        bkashBtn.setOnAction(e -> showMobilePayment("bKash", "#E2136E", "/images/bkash.png", "12345"));
        nagadBtn.setOnAction(e -> showMobilePayment("Nagad", "#F26522", "/images/nagad.png", "12345"));
        rocketBtn.setOnAction(e -> showMobilePayment("Rocket", "#6C3C9E", "/images/rocket.png", "12345mvn "));
        cashBtn.setOnAction(e -> showCashPayment());
        
        buttonGrid.add(bkashBtn, 0, 0);
        buttonGrid.add(nagadBtn, 1, 0);
        buttonGrid.add(rocketBtn, 0, 1);
        buttonGrid.add(cashBtn, 1, 1);
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 30; -fx-background-radius: 25; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> {
            paymentSuccess = false;
            mainPaymentStage.close();
        });
        
        root.getChildren().addAll(titleLabel, amountLabel, buttonGrid, cancelBtn);
        
        Scene scene = new Scene(root, 550, 500);
        mainPaymentStage.setScene(scene);
        mainPaymentStage.setResizable(false);
        mainPaymentStage.showAndWait();
    }
    
    private Button createPaymentButton(String text, String color, String iconPath) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Manrope", FontWeight.BOLD, 16));
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand; -fx-padding: 12 30;");
        btn.setMaxWidth(Double.MAX_VALUE);
        
        if (iconPath != null) {
            ImageView imageView = loadImageView(iconPath, 30, 30);
            if (imageView != null) {
                btn.setGraphic(imageView);
                btn.setContentDisplay(ContentDisplay.LEFT);
                btn.setGraphicTextGap(10);
            }
        }
        return btn;
    }

    private void showMobilePayment(String provider, String color, String iconPath, String correctPin) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(provider + " Payment");
        stage.initOwner(mainPaymentStage);

        VBox root = new VBox(20);
        root.setStyle("-fx-background-color: " + color + "; -fx-padding: 30;");
        root.setAlignment(Pos.CENTER);

        ImageView logoView = loadImageView(iconPath, 80, 80);
        if (logoView != null) root.getChildren().add(logoView);

        Label amountLabel = new Label("Pay: Tk " + totalAmount);
        amountLabel.setFont(Font.font("Manrope", FontWeight.BOLD, 24));
        amountLabel.setTextFill(Color.WHITE);

        VBox formBox = new VBox(15);
        formBox.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 25;");
        formBox.setPrefWidth(350);

        TextField mobileField = new TextField();
        mobileField.setPromptText(provider + " Number (11 digits)");
        mobileField.setStyle("-fx-padding: 12; -fx-background-radius: 8;");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter PIN");
        pinField.setStyle("-fx-padding: 12; -fx-background-radius: 8;");

        Button payButton = new Button("Confirm Payment");
        payButton.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 25; -fx-cursor: hand;");
        payButton.setMaxWidth(Double.MAX_VALUE);

        payButton.setOnAction(e -> {
            if (mobileField.getText().length() == 11 && pinField.getText().equals(correctPin)) {
                paymentSuccess = true;
                stage.close();
                mainPaymentStage.close();
                showSuccessAndProceed();
            } else if (mobileField.getText().length() != 11) {
                showErrorDialog("Invalid Phone Number! Must be 11 digits.");
            } else {
                showErrorDialog("Invalid PIN!");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ccc; -fx-text-fill: #333; -fx-padding: 10; -fx-background-radius: 25;");
        cancelBtn.setMaxWidth(Double.MAX_VALUE);
        cancelBtn.setOnAction(e -> stage.close());

        formBox.getChildren().addAll(mobileField, pinField, payButton, cancelBtn);
        root.getChildren().addAll(amountLabel, formBox);

        Scene scene = new Scene(root, 400, 580);
        stage.setScene(scene);
        stage.showAndWait();
    }

    private void showCashPayment() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Cash Payment");
        confirmAlert.setHeaderText("Offline Payment at Counter");
        confirmAlert.setContentText("Please pay Tk " + totalAmount + " at the bus counter.");
        
        ButtonType confirmBtn = new ButtonType("Confirm Booking");
        ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmAlert.getButtonTypes().setAll(confirmBtn, cancelBtn);
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == confirmBtn) {
                paymentSuccess = true;
                mainPaymentStage.close();
                showSuccessAndProceed();
            }
        });
    }

    private ImageView loadImageView(String path, double width, double height) {
        try {
            URL resourceUrl = getClass().getResource(path);
            if (resourceUrl != null) {
                Image logo = new Image(resourceUrl.toExternalForm());
                ImageView imageView = new ImageView(logo);
                imageView.setFitWidth(width);
                imageView.setFitHeight(height);
                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);
                return imageView;
            }
        } catch (Exception e) {
            System.err.println("Error loading image: " + path);
        }
        return null;
    }

    private void showSuccessAndProceed() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Payment Successful");
        alert.setHeaderText(null);
        alert.setContentText("✓ Payment successful! Your ticket has been confirmed.");
        alert.showAndWait();
    }

    private void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Payment Failed");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean showPaymentDialog(String amount, Stage parentStage) {
        Payment payment = new Payment(amount, parentStage);
        payment.show();
        return payment.isPaymentSuccess();
    }
}