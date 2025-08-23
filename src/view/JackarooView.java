package view;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import model.Colour;
import model.card.Card;
import model.card.standard.Standard;
import model.card.wild.Wild;
import model.player.Marble;
import model.player.Player;

import java.util.ArrayList;
import java.util.List;

import engine.board.Cell;
import engine.board.CellType;
import engine.board.SafeZone;
import exception.InvalidCardException;

public class JackarooView {
    private final Pane boardPane; // Pane containing the board (track and safe zones)
    private final Pane handsPane; // Pane for displaying player hands
    private final Pane firepitPane; // Pane for displaying the firepit
    private final JackarooController controller; // Singleton controller instance
    private final double cellSize = 40.0; // Size of each cell for layout (adjust as needed)
    private final double marbleRadius = 15.0; // Radius of marble circles (adjust as needed)

    // Constructor: Initialize with the board pane and other UI components
    public JackarooView(Pane boardPane, Pane handsPane, Pane firepitPane) {
        this.boardPane = boardPane;
        this.handsPane = handsPane;
        this.firepitPane = firepitPane;
        this.controller = JackarooController.getInstance();
    }

    // Main method to update the entire view
    public void updateView() {
        // Ensure controller is initialized
        if (controller == null) {
            System.out.println("❌ Controller not initialized");
            return;
        }

        // Fetch game state from controller
        ArrayList<Cell> track = controller.getTrack();
        ArrayList<SafeZone> safeZones = controller.getSafeZones();
        ArrayList<Player> players = controller.getPlayers();
        ArrayList<Card> firepit = controller.getFirepit();
        List<Integer> trapCells = controller.getTrapCells(); // Assuming this returns indices of trap cells

        // Update UI components
        updateBoard(track, safeZones, trapCells);
        updatePlayerHands(players);
        updateFirepit(firepit);
        updateTrapCells(trapCells);

        System.out.println("✅ View updated");
    }

    // Update the board with track and safe zones
    private void updateBoard(ArrayList<Cell> track, ArrayList<SafeZone> safeZones, List<Integer> trapCells) {
        if (track == null || safeZones == null || trapCells == null) {
            System.out.println("❌ Invalid board data");
            return;
        }

        // Clear existing marbles (but keep cell backgrounds if they exist)
        boardPane.getChildren().removeIf(node -> node instanceof Circle);

        // Update track cells (100 cells)
        for (int i = 0; i < track.size(); i++) {
            Cell cell = track.get(i);
            if (cell == null) continue;

            // Calculate position (example: linear layout along x-axis, adjust for your board design)
            double x = (i % 10) * cellSize; // Example: 10 cells per row
            double y = (i / 10) * cellSize; // Example: 10 rows

            // Update marble if present
            if (cell.getMarble() != null) {
                Marble marble = cell.getMarble();
                Circle marbleCircle = new Circle(x + cellSize / 2, y + cellSize / 2, marbleRadius);
                marbleCircle.setFill(getColorForMarble(marble.getColour()));
                marbleCircle.setStroke(trapCells.contains(i) ? Color.RED : Color.BLACK); // Highlight trap cells
                marbleCircle.setStrokeWidth(trapCells.contains(i) ? 3.0 : 1.0);
                boardPane.getChildren().add(marbleCircle);
            }

            // Update cell background (optional, if cells are visually represented)
            Rectangle cellRect = (Rectangle) boardPane.getChildren().stream()
                    .filter(node -> node instanceof Rectangle && node.getId() != null && node.getId().equals("cell_" ))
                    .findFirst()
                    .orElse(null);
            if (cellRect != null) {
                cellRect.setFill(getColorForCellType(cell.getCellType(), trapCells.contains(i)));
            }
        }

        // Update safe zones (4 zones, each with 4 cells)
        for (SafeZone safeZone : safeZones) {
            ArrayList<Cell> safeCells = safeZone.getCells();
            if (safeCells == null) continue;

            // Example layout: Place safe zones in a corner of the board
            double baseX = boardPane.getWidth() - cellSize * 5; // Adjust based on your layout
            double baseY = 0; // Adjust based on your layout
            Colour zoneColour = safeZone.getColour();

            for (int i = 0; i < safeCells.size(); i++) {
                Cell cell = safeCells.get(i);
                if (cell == null) continue;

                double x = baseX + (i % 2) * cellSize;
                double y = baseY + (i / 2) * cellSize;

                if (cell.getMarble() != null) {
                    Marble marble = cell.getMarble();
                    Circle marbleCircle = new Circle(x + cellSize / 2, y + cellSize / 2, marbleRadius);
                    marbleCircle.setFill(getColorForMarble(marble.getColour()));
                    marbleCircle.setStroke(Color.BLACK);
                    marbleCircle.setStrokeWidth(1.0);
                    boardPane.getChildren().add(marbleCircle);
                }
            }
        }

        System.out.println("✅ Board updated");
    }

    // Update player hands (placeholder)
    private void updatePlayerHands(ArrayList<Player> players) {
        if (players == null) {
            System.out.println("❌ Invalid players data");
            return;
        }

        handsPane.getChildren().clear();
        // Example: Display cards for each player
        for (Player player : players) {
            ArrayList<Card> hand = player.getHand();
            if (hand == null) continue;

            // Example layout: Display cards horizontally per player
            double baseX = 0;
            double baseY = players.indexOf(player) * 100; // Stack vertically
            for (int i = 0; i < hand.size(); i++) {
                Card card = hand.get(i);
                Rectangle cardRect = new Rectangle(baseX + i * 60, baseY, 50, 70);
                cardRect.setFill(getColorForCard(card));
                handsPane.getChildren().add(cardRect);
                // Add text or image for card name/suit (implement as needed)
            }
        }

        System.out.println("✅ Player hands updated");
    }

    // Update firepit (placeholder)
    private void updateFirepit(ArrayList<Card> firepit) {
        if (firepit == null) {
            System.out.println("❌ Invalid firepit data");
            return;
        }

        firepitPane.getChildren().clear();
        // Example: Display last card in firepit
        if (!firepit.isEmpty()) {
            Card lastCard = firepit.get(firepit.size() - 1);
            Rectangle cardRect = new Rectangle(0, 0, 50, 70);
            cardRect.setFill(getColorForCard(lastCard));
            firepitPane.getChildren().add(cardRect);
            // Add text or image for card name/suit (implement as needed)
        }

        System.out.println("✅ Firepit updated");
    }

    // Update trap cells (placeholder)
    private void updateTrapCells(List<Integer> trapCells) {
        if (trapCells == null) {
            System.out.println("❌ Invalid trap cells data");
            return;
        }

        // Trap cells are already highlighted in updateBoard via red stroke
        System.out.println("✅ Trap cells updated (handled in board)");
    }

    // Helper: Convert Colour enum to JavaFX Color
    private Color getColorForMarble(Colour colour) {
        switch (colour) {
            case RED:
                return Color.RED;
            case GREEN:
                return Color.GREEN;
            case BLUE:
                return Color.BLUE;
            case YELLOW:
                return Color.YELLOW;
            default:
                return Color.GRAY;
        }
    }

    // Helper: Get color for cell type
    private Color getColorForCellType(CellType type, boolean isTrap) {
        if (isTrap) return Color.DARKRED;
        switch (type) {
            case NORMAL:
                return Color.LIGHTGRAY;
            case SAFE:
                return Color.LIGHTBLUE;
            case BASE:
                return Color.DARKGRAY;
            case ENTRY:
                return Color.PURPLE;
            default:
                return Color.WHITE;
        }
    }

    // Helper: Get color for card (example based on suit or type)
    private Color getColorForCard(Card card) {
        if (card instanceof Wild) {
            return Color.GOLD; // Wild cards
        } else if (card instanceof Standard) {
            Standard standard = (Standard) card;
            switch (standard.getSuit()) {
                case HEART:
                    return Color.RED;
                case DIAMOND:
                    return Color.PINK;
                case SPADE:
                    return Color.BLACK;
                case CLUB:
                    return Color.GREEN;
                default:
                    return Color.GRAY;
            }
        }
        return Color.GRAY;
    }

    // Deal initial hands for all players
    public void dealInitialHands(ArrayList<Player> players) {
        if (players == null || players.isEmpty()) {
            System.out.println("❌ Invalid or empty players list");
            return;
        }

        handsPane.getChildren().clear(); // Clear existing cards

        // Iterate through players to display their hands
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            ArrayList<Card> hand = player.getHand();
            if (hand == null || hand.isEmpty()) {
                System.out.println("❌ No cards in hand for player: " + player.getName());
                continue;
            }

            // Position cards vertically for each player
            double baseY = i * 100.0; // Stack hands vertically
            double baseX = 0.0;

            for (int j = 0; j < hand.size(); j++) {
                Card card = hand.get(j);
                double x = baseX + j * (baseX + 10); // Space cards horizontally

                // Create card rectangle
                Rectangle cardRect = new Rectangle(x, baseY, baseX, baseY);
                cardRect.setFill(getColorForCard(card));
                cardRect.setStroke(Color.BLACK);
                cardRect.setStrokeWidth(1.0);
                cardRect.setId("card_" + player.getName() + "_" + j); // Unique ID for selection

                // Add card details (name, rank, suit)
                Text cardText = new Text(x + 5, baseY + 20, getCardDisplayText(card));
                cardText.setFill(Color.WHITE);
                cardText.setStyle("-fx-font-size: 12;");

                // Make human player's cards clickable for selection
                if (i == 0) { // Assuming human player is first in the list
                    cardRect.setOnMouseClicked(event -> {
						try {
							selectCard(cardRect, card);
						} catch (Exception e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					});
                }

                handsPane.getChildren().addAll(cardRect, cardText);
            }
        }

        System.out.println("✅ Initial hands dealt");
    }

    // Helper: Handle card selection (example)
    private void selectCard(Rectangle cardRect, Card card) throws Exception {
        try {
            controller.selectCard(card); // Update model via controller
            cardRect.setStyle("-fx-stroke: gold; -fx-stroke-width: 3.0;"); // Highlight in UI
            System.out.println("✅ Selected card: " + card.getName());
        } catch (InvalidCardException e) {
            showErrorPopup("Invalid Card Selection", e.getMessage());
        }
    }

    // Helper: Show error popup (placeholder; implement as needed)
    private void showErrorPopup(String title, String message) {
       ExceptionHandler.showAlert(title, message, null);
    }

	// Helper: Get display text for a card
    private String getCardDisplayText(Card card) {
        String name = card.getName();
        if (card instanceof Standard) {
            Standard standard = (Standard) card;
            return name + "\n" + standard.getSuit();
        } else if (card instanceof Wild) {
            return name + "\nWild";
        }
        return name;
    }

	  // Clear all selected cards and marbles in the UI
    public void clearOptions() {
        // Clear card selections
        for (Node node : handsPane.getChildren()) {
            if (node instanceof Rectangle) {
                node.setStyle("-fx-stroke: black; -fx-stroke-width: 1.0;"); // Reset border
            }
        }

        // Clear marble selections
        for (Node node : boardPane.getChildren()) {
            if (node instanceof Circle) {
                Circle circle = (Circle) node;
                // Reset to trap cell stroke or default
                boolean isTrap = controller.getTrapCells().contains(getMarbleIndex(circle));
                circle.setStroke(isTrap ? Color.RED : Color.BLACK);
                circle.setStrokeWidth(isTrap ? 3.0 : 1.0);
            }
        }

        System.out.println("✅ Options cleared");
    }

    // Helper: Get index of marble (placeholder; adjust based on your board logic)
    private int getMarbleIndex(Circle circle) {
        return -1;
    }
}