package bus.reservation;

import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.Cursor;

public class ModernUIHelper {
    
    public static final Color PRIMARY_COLOR = Color.rgb(41, 128, 185);
    public static final Color SECONDARY_COLOR = Color.rgb(52, 152, 219);
    public static final Color ACCENT_COLOR = Color.rgb(46, 204, 113);
    public static final Color DANGER_COLOR = Color.rgb(231, 76, 60);
    public static final Color WHITE_COLOR = Color.WHITE;
    public static final Color TEXT_COLOR = Color.rgb(52, 73, 94);
    
    public static final Font TITLE_FONT = Font.font("Calibri Light", FontWeight.BOLD, 48);
    public static final Font SUBTITLE_FONT = Font.font("Calibri Light", FontWeight.BOLD, 24);
    public static final Font BUTTON_FONT = Font.font("Calibri Light", FontWeight.BOLD, 16);
    
    public static void stylePrimaryButton(Button button) {
        button.setFont(BUTTON_FONT);
        button.setTextFill(WHITE_COLOR);
        button.setStyle("-fx-background-color: #2980b9; -fx-background-radius: 5; -fx-padding: 12 30;");
        button.setCursor(Cursor.HAND);
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #3498db; -fx-background-radius: 5; -fx-padding: 12 30;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #2980b9; -fx-background-radius: 5; -fx-padding: 12 30;"));
    }
    
    public static void styleSuccessButton(Button button) {
        button.setFont(BUTTON_FONT);
        button.setTextFill(WHITE_COLOR);
        button.setStyle("-fx-background-color: #27ae60; -fx-background-radius: 5; -fx-padding: 12 30;");
        button.setCursor(Cursor.HAND);
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #2ecc71; -fx-background-radius: 5; -fx-padding: 12 30;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #27ae60; -fx-background-radius: 5; -fx-padding: 12 30;"));
    }
    
    public static void styleDangerButton(Button button) {
        button.setFont(BUTTON_FONT);
        button.setTextFill(WHITE_COLOR);
        button.setStyle("-fx-background-color: #e74c3c; -fx-background-radius: 5; -fx-padding: 12 30;");
        button.setCursor(Cursor.HAND);
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #c0392b; -fx-background-radius: 5; -fx-padding: 12 30;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #e74c3c; -fx-background-radius: 5; -fx-padding: 12 30;"));
    }
}