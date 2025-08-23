package view;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import exception.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

public class ExceptionHandler {
	
	private static boolean isErrorException(Exception e) {
		return (e instanceof IllegalMovementException || 
				e instanceof IllegalSwapException || 
				e instanceof CannotFieldException || 
				e instanceof IllegalDestroyException || 
				e instanceof InvalidMarbleException || 
				e instanceof SplitOutOfRangeException || 
				e instanceof CannotDiscardException || 
				e instanceof IOException) ;
	}

	public static void exceptionHandler(Exception e) {
		// Debug logging
        System.out.printf("[%s] Exception: %s - Message: %s%n", 
            LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_TIME),
            e.getClass().getSimpleName(),
            e.getMessage() != null ? e.getMessage() : "No details");
        
        
		String title = "Game Error";
        String message = "An unexpected error occurred.";
        AlertType alertType = isErrorException(e) ? AlertType.ERROR : AlertType.WARNING;
        
        
        if(e instanceof IllegalMovementException) {
        	title = "Invalid Move (Blocked Path)";
        	message = "Invalid Move! Another marble is blocking the path."+ e.getMessage();
        }
        if(e instanceof IllegalSwapException) {
        	title = "Invalid Swap (Marble in Base Cell)";
            message = "Cannot swap with a marble in a Base Cell!"+ e.getMessage();
        }
        if(e instanceof InvalidCardException) {
        	title = "Invalid Card Play (No Valid Target)";
        	message = "No valid action for this card. Try another card."+ e.getMessage();
        	alertType = AlertType.WARNING;
        }
        if(e instanceof CannotFieldException) {
        	title = "Invalid Fielding (Base Occupied)";
        	message = "Cannot field marble: Your Base Cell is occupied!"+ e.getMessage();
        }
        if(e instanceof IllegalDestroyException	) {
        	title = "Invalid Burn (Target Immune)";
        	message = "Cannot burn this marble: It's in a Safe/Base Zone!"+ e.getMessage();
        }
        if(e instanceof InvalidMarbleException) {
        	title = "Invalid Save (Marble Not on Track)";
        	message = "Cannot save: Marble is not on the track!"+ e.getMessage();
        }
        if(e instanceof SplitOutOfRangeException) {
        	title = "Invalid Split Distance (Seven Card)";
        	message = "Split distance must be between 1-6!";
        }
        if(e instanceof CannotDiscardException) {
        	if (e.getMessage() != null && e.getMessage().contains("own card")) {
                title = "Self-Targeting Discard";
                message = "Cannot discard your own card!"+ e.getMessage();
            } else {
                title = "Empty Hand (Discard Attempt)";
                message = "No cards left to discard!"+ e.getMessage();
                alertType = AlertType.WARNING;
            }
        }
        if(e instanceof IOException) {
        	title = "File Load Error";
        	message = "Failed to load Cards.csv. Game cannot start!"+ e.getMessage();
        }
        showAlert(title, message, alertType);
	}
	
	public static void showAlert(String title, String message, AlertType alertType) {
		Alert alert = new Alert(alertType);
		alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        alert.getDialogPane().getStylesheets().add(
        	    Main.class.getResource("/view/application.css").toExternalForm()  // Replace "Main" with your actual class name
        	);

        	// Add the CSS class based on alert type
        	String styleClass;
        	if (alertType == AlertType.ERROR) {
        	    styleClass = "error";
        	} else if (alertType == AlertType.WARNING) {
        	    styleClass = "warning";
        	} else {
        	    styleClass = "info"; // Default for INFORMATION
        	}
        	alert.getDialogPane().getStyleClass().add(styleClass);

        	alert.showAndWait();
	}
	private static void showInformation(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        alert.getDialogPane().getStylesheets().add(
        	    Main.class.getResource("/view/application.css").toExternalForm()  // Replace "Main" with your actual class name
        	);
        	alert.getDialogPane().getStyleClass().add("confirmation");

        	alert.showAndWait();
    }
	
	//info dialog
	public static void showTurnNotification(String playerName) {
		showInformation("Turn Notification", playerName + "'s turn...");
	}
	
	public static void showPlayerTurnStart() {
        showInformation("Your Turn", "Your turn! Play a card.");
    }
	public static void showTrapActivation() {
        showInformation("Trap Activated", "Oops! Your marble hit a trap and was sent home.");
    }
	
	//confirmation dialogs
	public static boolean showGameResult(boolean playerWon, String winnerName) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText(null);
        alert.setContentText(playerWon ? "Congratulations! You won! Play again?" 
                                     : winnerName + " won! Try again?");
        alert.getDialogPane().setStyle("-fx-border-color: #44aa44; -fx-border-width: 2px;");
        return alert.showAndWait().get() == ButtonType.OK;
    }
	
	//exit l game
	public static boolean showExitConfirmation() {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Exit Game");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to quit? Progress will be lost.");
        alert.getDialogPane().setStyle("-fx-border-color: #ff4444; -fx-border-width: 2px;");
        return alert.showAndWait().get() == ButtonType.OK;
    }
	
}