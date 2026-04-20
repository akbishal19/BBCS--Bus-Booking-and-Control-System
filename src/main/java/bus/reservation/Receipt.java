package bus.reservation;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class Receipt extends Application {

    private String userName = "Guest";
    private String userEmail = "";
    private String busRoute = "Not Selected";
    private String seatNumber = "None";
    private String departureTime = "--:--";
    private String departureDate = "----/--/--";
    private String mobileNumber = "Not Provided";
    private final String paymentStatus = "PAID";

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f0f2f5;");

        VBox ticket = createModernTicket();
        
        HBox controls = new HBox(15);
        controls.setAlignment(Pos.CENTER);
        
        Button btnPrint = new Button("🖨️ Print Ticket");
        styleButton(btnPrint, "#1a237e");
        btnPrint.setOnAction(e -> printTicket(ticket));

        Button btnBack = new Button("← Dashboard");
        styleButton(btnBack, "#546e7a");
        btnBack.setOnAction(e -> goBackToDashboard(primaryStage));

        controls.getChildren().addAll(btnPrint, btnBack);
        root.getChildren().addAll(ticket, controls);

        Scene scene = new Scene(root, 500, 750);
        primaryStage.setTitle("E-Receipt - Bus Reservation System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Public methods to set data from TicketBooking
    public void setUserInfo(String name, String email) {
        this.userName = name != null ? name : "Guest";
        this.userEmail = email != null ? email : "";
    }

    public void setReceiptData(String route, String seat, String time, String date, String mobile) {
        this.busRoute = route != null ? route : "Not Selected";
        this.seatNumber = seat != null ? seat : "None";
        this.departureTime = time != null ? time : "--:--";
        this.departureDate = date != null ? date : "----/--/--";
        this.mobileNumber = mobile != null ? mobile : "Not Provided";
    }

    private VBox createModernTicket() {
        VBox card = new VBox(0);
        card.setMaxWidth(400);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 20;");
        
        DropShadow shadow = new DropShadow();
        shadow.setRadius(20);
        shadow.setColor(Color.rgb(0, 0, 0, 0.15));
        card.setEffect(shadow);

        // Top Branding
        VBox header = new VBox(10);
        header.setPadding(new Insets(30));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: #1a237e; -fx-background-radius: 20 20 0 0;");
        
        Label company = new Label("HSTU Travels");
        company.setTextFill(Color.WHITE);
        company.setFont(Font.font("System", FontWeight.BOLD, 22));
        
        Label tagline = new Label("Secure Digital Booking");
        tagline.setTextFill(Color.web("#9fa8da"));
        header.getChildren().addAll(company, tagline);

        // Main Content
        GridPane body = new GridPane();
        body.setPadding(new Insets(30));
        body.setHgap(40);
        body.setVgap(25);

        addInfo(body, "PASSENGER", userName, 0);
        addInfo(body, "PHONE", mobileNumber, 1);
        addInfo(body, "ROUTE", busRoute, 2);
        addInfo(body, "SEATS", seatNumber, 3);
        addInfo(body, "DATE", departureDate, 4);
        addInfo(body, "TIME", departureTime, 5);

        // Separator
        Separator separator = new Separator();
        separator.setPadding(new Insets(10, 20, 10, 20));
        separator.setStyle("-fx-background-color: #eeeeee;");

        // Footer / Status
        VBox footer = new VBox(15);
        footer.setPadding(new Insets(30));
        footer.setAlignment(Pos.CENTER);

        Label status = new Label(paymentStatus);
        status.setStyle("-fx-background-color: #e8f5e9; -fx-text-fill: #2e7d32; -fx-padding: 8 25; -fx-background-radius: 20; -fx-font-weight: bold;");
        
        Label footerNote = new Label("Thank you for choosing Blue Line Travels");
        footerNote.setTextFill(Color.GRAY);
        footerNote.setFont(Font.font(11));

        Label footerNote2 = new Label("Please carry a valid ID proof during travel");
        footerNote2.setTextFill(Color.GRAY);
        footerNote2.setFont(Font.font(10));

        footer.getChildren().addAll(status, footerNote, footerNote2);
        card.getChildren().addAll(header, body, separator, footer);

        return card;
    }

    private void addInfo(GridPane grid, String title, String val, int row) {
        Label t = new Label(title);
        t.setTextFill(Color.DARKGRAY);
        t.setFont(Font.font("System", FontWeight.BOLD, 10));
        
        Label v = new Label(val);
        v.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        v.setTextFill(Color.web("#1a237e"));
        
        grid.add(t, 0, row);
        grid.add(v, 1, row);
    }

    private void styleButton(Button b, String color) {
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 10 25; -fx-font-weight: bold; -fx-cursor: hand;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 10 25; -fx-font-weight: bold; -fx-cursor: hand; -fx-opacity: 0.9;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 10 25; -fx-font-weight: bold; -fx-cursor: hand; -fx-opacity: 1;"));
    }

    private void printTicket(VBox node) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(node.getScene().getWindow())) {
            boolean success = job.printPage(node);
            if (success) {
                job.endJob();
                showAlert("Print Success", "Ticket has been sent to printer.", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Print Failed", "Failed to print the ticket.", Alert.AlertType.ERROR);
            }
        }
    }

    private void goBackToDashboard(Stage currentStage) {
        Dashboard dashboard = new Dashboard();
        dashboard.setUserInfo(userName, userEmail);
        
        Stage dashboardStage = new Stage();
        dashboard.start(dashboardStage);
        
        currentStage.close();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) { 
        launch(args); 
    }
}