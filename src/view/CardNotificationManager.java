package view;

import javafx.animation.PauseTransition;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class CardNotificationManager {
    private static Label notificationLabel;
    private static HBox notificationBar;
    private static StackPane notificationContainer;
    private static final PseudoClass NEW_MESSAGE = PseudoClass.getPseudoClass("new-message");

    public static void initialize() {
        notificationLabel = new Label("Click a card to see its effect");
        notificationBar = new HBox(notificationLabel);
        notificationContainer = new StackPane(notificationBar);
        
        setupStyles();
    }

    private static void setupStyles() {
        notificationBar.getStyleClass().add("card-notification-bar");
        notificationLabel.getStyleClass().add("card-notification-label");
        notificationBar.setAlignment(Pos.TOP_LEFT);
        notificationContainer.setAlignment(Pos.TOP_LEFT);
        notificationContainer.setPickOnBounds(false);
    }

    public static void showCardInfo(String cardName, String description) {
        String formattedText = String.format("%s: %s", cardName, description);
        notificationLabel.setText(formattedText);
        
        PauseTransition delay = new PauseTransition(Duration.seconds(15));
        delay.setOnFinished(e -> {
            notificationLabel.setText("");
            notificationBar.pseudoClassStateChanged(NEW_MESSAGE, false);
        });
        delay.play();
    }

    public static StackPane getNotificationContainer() {
        return notificationContainer;
    }
   
   
    public static boolean getCardDescription(String cardType) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        try {
            int value = Integer.parseInt(cardType);
            switch(value) {
            case 4:
            	alert.setTitle("Four");
                alert.setHeaderText(null);
                alert.setContentText("Moves your marble 4 steps BACKWARDS (following movement rules)");
                alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            case 5:
            	alert.setTitle("Five");
                alert.setHeaderText(null);
                alert.setContentText("Moves ANY marble on track 5 steps forward");
                alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            case 7:
            	alert.setTitle("Seven");
                alert.setHeaderText(null);
                alert.setContentText("Splits 7 steps between 2 marbles (choose split from 1-6) OR acts as standard card");
                alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
             default:
            	 alert.setTitle(String.valueOf(value));
                 alert.setHeaderText(null);
                 alert.setContentText("Moves one of your own marbles " + value + " steps forward based on the rank, adhering to all movement rules");
                 alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            }
        } catch (NumberFormatException e) {
            switch(cardType.toUpperCase()) {
            case "ACE":
            case "A":
            alert.setTitle("Exit Game");
            alert.setHeaderText(null);
            alert.setContentText("Fields a marble from Home Zone (following fielding rules)OR acts as a standard card (1 step forward)");
            alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            case "KING":
            case "K":
            alert.setTitle("King");
            alert.setHeaderText(null);
            alert.setContentText("Are you sure you want to quit? Progress will be lost.");
            alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            case "QUEEN":
            case "Q": 
            alert.setTitle("Queen");
            alert.setHeaderText(null);
            alert.setContentText("Fields a marble from Home Zone OR moves 13 steps forward (destroys all marbles in path, bypasses blocking rules)");
            alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            case "JACK":
            case "J": 
            alert.setTitle("Jack");
            alert.setHeaderText(null);
            alert.setContentText("Swaps your marble with opponent's marble (following swapping rules) OR acts as a standard card");
            alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            case "TEN":
            case "10":
            alert.setTitle("Ten");
            alert.setHeaderText(null);
            alert.setContentText("Discards random card from next player's hand (skips their turn) OR acts as standard card");
            alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            case "BURNER":
            alert.setTitle("Burner");
            alert.setHeaderText(null);
            alert.setContentText("Destroys opponent's marble (except in Base/Safe zones)");
            alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            case "SAVER": 
            alert.setTitle("Saver");
            alert.setHeaderText(null);
            alert.setContentText("Teleports your marble to random empty Safe Zone cell");
            alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            default: 
            	alert.setTitle("default");
                alert.setHeaderText(null);
                alert.setContentText("Standard move: varies by card value");
                alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
            
            }
        }
        finally {
        return alert.showAndWait().get() == ButtonType.OK;}
    
}
}