package view;


import view.CardNotificationManager;
import javafx.scene.layout.Priority;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import engine.Game;
import engine.board.SafeZone;
import exception.InvalidCardException;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Cell;
import javafx.event.ActionEvent;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PathTransition;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.ArcTo;
import javafx.scene.shape.Circle;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.card.Card;
import model.player.Player;
import javafx.animation.Animation;

import model.Colour;

public class Main extends Application {
	private VBox notificationContainer;
	private Stage primaryStage;
	private HBox userCardsContainer;
	private VBox bottomContainer, leftPlayer, rightPlayer, topContainer;
	private Button moveButton;
	private ImageView playedCardImageView;
	private Marble selectedMarble;
	private List<Circle> marbleTokens = new ArrayList<>();  
	private int selectedCardIndex = -1;
	private List<Pane> userCards = new ArrayList<>();
	private List<Integer> userCardValues = new ArrayList<>();
	private List<List<Integer>> cpuCardValues = new ArrayList<>();
	private int currentRound = 0;
	private StackPane firePitContainer;
	private Color userColor = Color.RED;
	//Malak
	private MenuItem soundItem;
	//Mohamed
	// Mohamed's part - Fields to store GUI cell Circle references
    private List<Circle> guiTrackCellCircles = new ArrayList<>();
    private Map<model.Colour, List<Circle>> guiSafeZoneLaneCircles = new HashMap<>();
    private Game game; // Engine instance - will be initialized when engine integration is complete

    // Mohamed's part - For visual-only movement testing
    private Map<Marble, Circle> activeMarblePositions = new HashMap<>(); // Tracks GUI Marble (from home) to its current board Circle
    private Map<Marble, Color> marbleViewToPlayerColor = new HashMap<>(); // Tracks GUI Marble (from home) to its player's FX Color
	
	
    // Fixed player colors for visual layout, assuming Bottom, Left, Top, Right order
    // visualPlayerOrderFXColors[0] = RED (Bottom)
    // visualPlayerOrderFXColors[1] = BLUE (Left)
    // visualPlayerOrderFXColors[2] = YELLOW (Top)
    // visualPlayerOrderFXColors[3] = GREEN (Right)
    private final Color[] visualPlayerOrderFXColors = {Color.RED, Color.BLUE, Color.YELLOW, Color.GREEN};
	

//--------------------------------------------------------------------------------------------------------------------------------------
	@Override
	public void start(Stage stage){
		primaryStage = stage;

		InputStream iconStream = getClass().getResourceAsStream("/jackaroo_icon.png");
		if (iconStream != null) {
		    primaryStage.getIcons().add(new Image(iconStream));
		} else {
		    System.err.println("❌ Icon not found: /jackaroo_icon.png");
		}

		//StackPnae to layer background and content
		StackPane root= new StackPane();
		
		// Try loading the background image safely
        InputStream is = getClass().getResourceAsStream("/Jackaroo.FirstWindow.png");
        if (is == null) {
            System.err.println("❌ Image not found: /Jackaroo.firstWindow.png");
        } else {
            Image image = new Image(is);
            BackgroundImage background = new BackgroundImage(
                image,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, false, true)
            );
            root.setBackground(new Background(background));
        }
		//Create the Text
		Text text= new Text();
		text.setText("Welcome To Jakaroo!");
		text.setFont(Font.font("Robot", FontWeight.BOLD, 25));
		text.setFill(Color.WHITE);
		
		//Create TextField
		TextField textField= new TextField();
		textField.setPromptText("Enter your name");
		textField.setAlignment(Pos.CENTER);
		textField.setMaxWidth(Double.MAX_VALUE);
		textField.setFocusTraversable(false);
		
		//Color selection
		Label colorLabel = new Label("Choose your color:");
		colorLabel.setTextFill(Color.WHITE);
		
		HBox colorBox= new HBox(10);
		colorBox.setAlignment(Pos.CENTER);
		
		// Available colors
	    Color[] availableColors = {Color.RED, Color.BLUE, Color.YELLOW, Color.GREEN};
	    List<Circle> colorCircles = new ArrayList<>();
	    
	    for (Color color : availableColors) {
	        Circle circle = new Circle(15, color);
	        circle.setStroke(Color.BLACK);
	        circle.setStrokeWidth(2);
	        
	        // Highlight the default selected color
	        if (color.equals(userColor)) {
	            circle.setStroke(Color.GOLD);
	            circle.setStrokeWidth(3);
	        }
		
	        circle.setOnMouseClicked(e -> {
	            // Reset all strokes
	            for (Circle c : colorCircles) {
	                c.setStroke(Color.BLACK);
	                c.setStrokeWidth(2);
	            }
	            // Highlight selected
	            circle.setStroke(Color.GOLD);
	            circle.setStrokeWidth(3);
	            userColor = color;
	        });
	        
	        colorCircles.add(circle);
	        colorBox.getChildren().add(circle);
	    }
	   
		//Start Button
		Button startButton= new Button ("Start");
		startButton.setMaxWidth(100);
		startButton.setOnAction(e-> {
			String username= textField.getText().trim();
			if(!username.isEmpty()) {
				secondWindow(username);
			}
		});
		
		//VBox to stack the elements above each other
		VBox vbox= new VBox(20, text, textField,colorLabel, colorBox, startButton);//placing them vertically
		vbox.setAlignment(Pos.CENTER);//place in center
		vbox.setPadding(new Insets(20));
		vbox.setMaxWidth(300);
		
		root.getChildren().add(vbox);
		
		//Create Scene
		Scene scene= new Scene(root, 1100, 600);
		stage.setScene(scene);
		stage.setTitle("Jakaroo App");
		stage.setMaximized(true);
		stage.show();
		stage.setOnCloseRequest(event -> {
		    if (!ExceptionHandler.showExitConfirmation()) {
		        event.consume(); // Cancel closing
		    }
		    
		});
	
	}	
//--------------------------------------------------------------------------------------------------------------------------------------------------------
	//Second Window Method
	private void secondWindow(String userName) {
		
		        //Hide 1st window
				primaryStage.hide();
				CardNotificationManager.initialize();
				
				// Determine CPU colors (all colors except user's color)
			    List<Color> cpuColors = new ArrayList<>(List.of(Color.RED, Color.BLUE, Color.YELLOW, Color.GREEN));
			    cpuColors.remove(userColor);
			    Collections.shuffle(cpuColors); // Randomize remaining colors
		
			       //Create Menu Bar		
					MenuBar menuBar= new MenuBar();
					menuBar.setStyle("-fx-background-color: #f5f5dc;");
			
					//Create File menu		
					Menu fileMenu= new Menu("☰");
					fileMenu.setStyle("-fx-text-fill: #5c2e0d;");
					
					//Create menu items
					MenuItem soundItem= new MenuItem("Sound On/Off");
					MenuItem exitItem= new MenuItem("Exit");
					
					soundItem.setOnAction(e -> {
			            soundItem.setText(soundItem.getText().equals("Sound On") ? "Sound Off" : "Sound On");
			        });
			        exitItem.setOnAction(e -> {
			            if (ExceptionHandler.showExitConfirmation()) primaryStage.close();
			        });
					
					//Add items to menu
					fileMenu.getItems().addAll(soundItem, exitItem);
					
					//Add menu to menu bar
					menuBar.getMenus().add(fileMenu);
					
					//Create a container for the menu bar to position it
					HBox menuContainer= new HBox(menuBar);
					menuContainer.setPadding(new Insets(5, 0,0,5));
					
				BorderPane root= new BorderPane();
				root.setStyle("-fx-background-color: #5c2e0d;");
				
				//Top: Turn indicator
				topContainer  = new VBox(-60);//Malak
				topContainer.getChildren().addAll(
					        CardNotificationManager.getNotificationContainer(), // Notification bar
					        createPlayerBox("CPU 2", cpuColors.get(0), 4)          // Your existing CPU display
					    );
				topContainer.setAlignment(Pos.CENTER);
				Label turnIndicator = new Label("Waitng for game to start!");
				turnIndicator.setFont(Font.font("Arial", FontWeight.BOLD, 20));
		        //topContainer.getChildren().add(createPlayerBox("CPU 2", Color.YELLOW, 4));
		        root.setTop(topContainer);

		        
		        //Add menu container to top-left
		        StackPane menuPane= new StackPane(menuContainer);
		        menuPane.setAlignment(Pos.TOP_LEFT);
		        root.setTop(new VBox(menuPane, topContainer));
		      
		        //Control buttons at the bottom
		        //Create 4 Players
		        // Bottom: Human player and controls
                bottomContainer = new VBox(10);
                bottomContainer.setAlignment(Pos.CENTER);
                VBox southPlayer = createPlayerBox(userName, userColor, 4);
                HBox controlPanel = new HBox(15);
                controlPanel.setAlignment(Pos.CENTER);
                moveButton = new Button("Move");
                controlPanel.getChildren().addAll(moveButton);
                bottomContainer.getChildren().addAll(southPlayer, controlPanel);
                root.setBottom(bottomContainer);
		     
               // Left: CPU 1 
                leftPlayer = new VBox(5);
                leftPlayer.setAlignment(Pos.CENTER);
                leftPlayer.getChildren().addAll(createPlayerBox("CPU 1", cpuColors.get(1), 4));
                root.setLeft(leftPlayer);
		
               // Right: CPU 3
                rightPlayer = new VBox(10);
                rightPlayer.setAlignment(Pos.CENTER);
                rightPlayer.getChildren().add(createPlayerBox("CPU 3", cpuColors.get(2), 4));
                rightPlayer.setPadding(new Insets(0, 0, 0, 30));
                rightPlayer.setPrefWidth(150);
                root.setRight(rightPlayer);
		
                //Center Circular path track
                Pane boardContainer = createCircularPathBoard(250);
                StackPane centerContainer= new StackPane();
		        centerContainer.setAlignment(Pos.CENTER);
	           	centerContainer.getChildren().add(boardContainer);
                root.setCenter(centerContainer);
        
                leftPlayer.setPrefWidth(120);
                rightPlayer.setPrefWidth(150);
                topContainer.setPrefHeight(150);
                bottomContainer.setPrefHeight(200);
		
                // Display played card
                playedCardImageView = new ImageView();
                playedCardImageView.setFitWidth(90);
                playedCardImageView.setFitHeight(140);
                StackPane.setAlignment(playedCardImageView, Pos.TOP_CENTER);
                centerContainer.getChildren().add(playedCardImageView);
		
                //Initialize fire pit
                firePitContainer = creatFirePit();
                StackPane.setAlignment(firePitContainer, Pos.CENTER);
                centerContainer.getChildren().add(firePitContainer);
      
	        	//Initialize CPU card values
		        cpuCardValues.clear();
		        for(int i= 0; i<3 ; i++) {
			    List<Integer> cpuCards= new ArrayList<>();
			    for(int j=0; j<4 ;j++) {
			    	cpuCards.add((int)(Math.random()*13)+1);
			    	}
			    cpuCardValues.add(cpuCards);
			    } 
                //Malak (Updated)
		        moveButton.setOnAction(event -> {
		            if (selectedCardIndex == -1 || selectedCardIndex >= userCardValues.size()) {
		                System.out.println("Please select a card first!");
		                ExceptionHandler.showAlert("Selection Error", "Please select a card first.", Alert.AlertType.WARNING);
		                return;
		            }
		            if (selectedMarble == null) {
		                System.out.println("Please select a marble from your home to move!");
		                ExceptionHandler.showAlert("Selection Error", "Please select a marble from your home to move.", Alert.AlertType.WARNING);
		                return;
		            }

		            int cardValue = userCardValues.get(selectedCardIndex);
		            System.out.println("Playing card (dummy): " + getCardName(cardValue) + " for " + cardValue + " steps.");
		            String imagePath = getValueImageResource(cardValue);
		            if (imagePath != null) {
		                firePitContainer.getChildren().removeIf(node -> node instanceof ImageView);
		                ImageView cardImage = new ImageView(new Image(getClass().getResourceAsStream(imagePath)));
		                cardImage.setFitWidth(68);
		                cardImage.setFitHeight(108);
		                firePitContainer.getChildren().add(cardImage);
		            }

		            Circle marbleGUICircleToMove = selectedMarble.getCircle();
		            Color playerFXColor = marbleViewToPlayerColor.get(selectedMarble);

		            if (playerFXColor == null) {
		                System.err.println("Error: No player color for selected marble.");
		                return;
		            }

		            int playerVisualIndex = -1;
		            for (int i = 0; i < visualPlayerOrderFXColors.length; i++) {
		                if (visualPlayerOrderFXColors[i].equals(playerFXColor)) {
		                    playerVisualIndex = i;
		                    break;
		                }
		            }
		            if (playerVisualIndex == -1) {
		                System.err.println("Error: Could not map player color to visual index.");
		                return;
		            }

		            List<Circle> animationPath = new ArrayList<>();
		            Circle currentBoardCircle = activeMarblePositions.get(selectedMarble);
		            int currentTrackIndex = -1;

		            if (currentBoardCircle == null) { // Fielding from home
		                int baseCellGlobalTrackIndex = -1;
		                if (playerVisualIndex == 2) baseCellGlobalTrackIndex = 12;           // Top
		                else if (playerVisualIndex == 3) baseCellGlobalTrackIndex = 25 + 12; // Right
		                else if (playerVisualIndex == 0) baseCellGlobalTrackIndex = 50 + 12; // Bottom
		                else if (playerVisualIndex == 1) baseCellGlobalTrackIndex = 75 + 12; // Left

		                if (baseCellGlobalTrackIndex == -1 || baseCellGlobalTrackIndex >= guiTrackCellCircles.size()) {
		                    System.err.println("Invalid base cell index.");
		                    return;
		                }

		                Circle targetGuiCircle = guiTrackCellCircles.get(baseCellGlobalTrackIndex);
		                for (Map.Entry<Marble, Circle> entry : activeMarblePositions.entrySet()) {
		                    if (entry.getValue().equals(targetGuiCircle) && !entry.getKey().equals(selectedMarble)) {
		                        ExceptionHandler.showAlert("Move Error", "Base cell is occupied!", Alert.AlertType.WARNING);
		                        return;
		                    }
		                }
		                animationPath.add(targetGuiCircle);
		            } else { // Marble on board
		                currentTrackIndex = guiTrackCellCircles.indexOf(currentBoardCircle);
		                if (currentTrackIndex == -1) {
		                    // Check if in safe zone
		                    boolean foundInSafeZone = false;
		                    for (Map.Entry<model.Colour, List<Circle>> entry : guiSafeZoneLaneCircles.entrySet()) {
		                        int safeIndex = entry.getValue().indexOf(currentBoardCircle);
		                        if (safeIndex != -1) {
		                            foundInSafeZone = true;
		                            // Safe zone movement logic (simplified for dummy)
		                            model.Colour keyForSafeZone = getEngineColourFromFXColor(playerFXColor);
		                            if (keyForSafeZone != null && guiSafeZoneLaneCircles.containsKey(keyForSafeZone)) {
		                                List<Circle> safeLane = guiSafeZoneLaneCircles.get(keyForSafeZone);
		                                int newSafeIndex = safeIndex + cardValue;
		                                if (newSafeIndex < safeLane.size()) {
		                                    animationPath.add(safeLane.get(newSafeIndex));
		                                }
		                            }
		                            break;
		                        }
		                    }
		                    if (!foundInSafeZone) {
		                        System.err.println("Marble on board but not found in track or safe zone.");
		                        return;
		                    }
		                } else {
		                    int stepsToMove = cardValue;
		                    int entryPointForThisPlayer = -1;
		                    if (playerVisualIndex == 2) entryPointForThisPlayer = 11;           // Top
		                    else if (playerVisualIndex == 3) entryPointForThisPlayer = 25 + 11; // Right
		                    else if (playerVisualIndex == 0) entryPointForThisPlayer = 50 + 11; // Bottom
		                    else if (playerVisualIndex == 1) entryPointForThisPlayer = 75 + 11; // Left

		                    boolean enteringSafeZone = (stepsToMove > 0 && currentTrackIndex < entryPointForThisPlayer && 
		                                               (currentTrackIndex + stepsToMove) >= entryPointForThisPlayer);
		                    if (enteringSafeZone) {
		                        int stepsToEntry = entryPointForThisPlayer - currentTrackIndex;
		                        for (int i = 1; i <= stepsToEntry; i++) {
		                            animationPath.add(guiTrackCellCircles.get((currentTrackIndex + i) % 100));
		                        }
		                        int stepsPastEntry = stepsToMove - stepsToEntry;
		                        model.Colour keyForSafeZone = getEngineColourFromFXColor(playerFXColor);
		                        if (keyForSafeZone != null && guiSafeZoneLaneCircles.containsKey(keyForSafeZone)) {
		                            List<Circle> safeLane = guiSafeZoneLaneCircles.get(keyForSafeZone);
		                            if (stepsPastEntry > 0 && stepsPastEntry <= safeLane.size()) {
		                                animationPath.add(safeLane.get(stepsPastEntry - 1));
		                            }
		                        }
		                    } else {
		                        for (int i = 1; i <= stepsToMove; i++) {
		                            animationPath.add(guiTrackCellCircles.get((currentTrackIndex + i) % 100));
		                        }
		                    }
		                }
		            }

		            if (!animationPath.isEmpty()) {
		                Circle finalTarget = animationPath.get(animationPath.size() - 1);
		                for (Map.Entry<Marble, Circle> entry : activeMarblePositions.entrySet()) {
		                    if (entry.getValue().equals(finalTarget) && !entry.getKey().equals(selectedMarble)) {
		                        ExceptionHandler.showAlert("Move Error", "Target cell is occupied!", Alert.AlertType.WARNING);
		                        return;
		                    }
		                }

		                Pane pathPane = getPathPane();
		                if (pathPane != null && marbleGUICircleToMove.getParent() != pathPane) {
		                    if (marbleGUICircleToMove.getParent() instanceof Pane) {
		                        ((Pane)marbleGUICircleToMove.getParent()).getChildren().remove(marbleGUICircleToMove);
		                    }
		                    pathPane.getChildren().add(marbleGUICircleToMove);
		                    marbleGUICircleToMove.setRadius(8);
		                    marbleGUICircleToMove.setFill(playerFXColor);
		                    marbleGUICircleToMove.setStroke(Color.BLACK);
		                    marbleGUICircleToMove.setStrokeWidth(1);
		                }

		                animateMarbleMovement(marbleGUICircleToMove, animationPath, 300, () -> {
		                    activeMarblePositions.put(selectedMarble, animationPath.get(animationPath.size() - 1));
		                    System.out.println(getPlayerNameFromColor(playerFXColor) + " moved marble.");

		                    if (selectedCardIndex < userCardValues.size() && selectedCardIndex < userCardsContainer.getChildren().size()) {
		                        userCardValues.remove(selectedCardIndex);
		                        userCards.remove(selectedCardIndex);
		                        userCardsContainer.getChildren().remove(selectedCardIndex);
		                    }
		                    selectedCardIndex = -1;

		                    if (userCardsContainer.getChildren().isEmpty()) {
		                        System.out.println("Hand empty, dealing new dummy cards for user.");
		                        userCardValues.clear();
		                        userCards.clear();
		                        for (int i = 0; i < 4; i++) {
		                            int newCV = (int) (Math.random() * 13) + 1;
		                            userCardValues.add(newCV);
		                            Pane nC = createUserCard(visualPlayerOrderFXColors[0], newCV);
		                            userCardsContainer.getChildren().add(nC);
		                            userCards.add(nC);
		                        }
		                    }
		                });
		            } else {
		                System.err.println("No valid animation path found.");
		            }
		        });  
		        
		      //Malak (Updated)
		        moveButton.setOnAction(event -> {
		            if (selectedCardIndex == -1 || selectedCardIndex >= userCardValues.size()) {
		                System.out.println("Please select a card first!");
		                ExceptionHandler.showAlert("Selection Error", "Please select a card first.", Alert.AlertType.WARNING);
		                return;
		            }
		            if (selectedMarble == null) {
		                System.out.println("Please select a marble from your home to move!");
		                ExceptionHandler.showAlert("Selection Error", "Please select a marble from your home to move.", Alert.AlertType.WARNING);
		                return;
		            }

		            int cardValue = userCardValues.get(selectedCardIndex);
		            System.out.println("Playing card (dummy): " + getCardName(cardValue) + " for " + cardValue + " steps.");
		            String imagePath = getValueImageResource(cardValue);
		            Pane selectedCardPane = userCards.get(selectedCardIndex);

		            Circle marbleGUICircleToMove = selectedMarble.getCircle();
		            Color playerFXColor = marbleViewToPlayerColor.get(selectedMarble);

		            if (playerFXColor == null) {
		                System.err.println("Error: No player color for selected marble.");
		                return;
		            }

		            int playerVisualIndex = -1;
		            for (int i = 0; i < visualPlayerOrderFXColors.length; i++) {
		                if (visualPlayerOrderFXColors[i].equals(playerFXColor)) {
		                    playerVisualIndex = i;
		                    break;
		                }
		            }
		            if (playerVisualIndex == -1) {
		                System.err.println("Error: Could not map player color to visual index.");
		                return;
		            }

		            List<Circle> animationPath = new ArrayList<>();
		            Circle currentBoardCircle = activeMarblePositions.get(selectedMarble);
		            int currentTrackIndex = -1;

		            if (currentBoardCircle == null) {
		                int baseCellGlobalTrackIndex = -1;
		                if (playerVisualIndex == 2) baseCellGlobalTrackIndex = 12;
		                else if (playerVisualIndex == 3) baseCellGlobalTrackIndex = 25 + 12;
		                else if (playerVisualIndex == 0) baseCellGlobalTrackIndex = 50 + 12;
		                else if (playerVisualIndex == 1) baseCellGlobalTrackIndex = 75 + 12;

		                if (baseCellGlobalTrackIndex == -1 || baseCellGlobalTrackIndex >= guiTrackCellCircles.size()) {
		                    System.err.println("Invalid base cell index.");
		                    return;
		                }

		                Circle targetGuiCircle = guiTrackCellCircles.get(baseCellGlobalTrackIndex);
		                for (Map.Entry<Marble, Circle> entry : activeMarblePositions.entrySet()) {
		                    if (entry.getValue().equals(targetGuiCircle) && !entry.getKey().equals(selectedMarble)) {
		                        ExceptionHandler.showAlert("Move Error", "Base cell is occupied!", Alert.AlertType.WARNING);
		                        return;
		                    }
		                }
		                animationPath.add(targetGuiCircle);
		            } else {
		                currentTrackIndex = guiTrackCellCircles.indexOf(currentBoardCircle);
		                if (currentTrackIndex == -1) {
		                    boolean foundInSafeZone = false;
		                    for (Map.Entry<Colour, List<Circle>> entry : guiSafeZoneLaneCircles.entrySet()) {
		                        int safeIndex = entry.getValue().indexOf(currentBoardCircle);
		                        if (safeIndex != -1) {
		                            foundInSafeZone = true;
		                            Colour keyForSafeZone = getEngineColourFromFXColor(playerFXColor);
		                            if (keyForSafeZone != null && guiSafeZoneLaneCircles.containsKey(keyForSafeZone)) {
		                                List<Circle> safeLane = guiSafeZoneLaneCircles.get(keyForSafeZone);
		                                int newSafeIndex = safeIndex + cardValue;
		                                if (newSafeIndex < safeLane.size()) {
		                                    animationPath.add(safeLane.get(newSafeIndex));
		                                }
		                            }
		                            break;
		                        }
		                    }
		                    if (!foundInSafeZone) {
		                        System.err.println("Marble on board but not found in track or safe zone.");
		                        return;
		                    }
		                } else {
		                    int stepsToMove = cardValue;
		                    int entryPointForThisPlayer = -1;
		                    if (playerVisualIndex == 2) entryPointForThisPlayer = 11;
		                    else if (playerVisualIndex == 3) entryPointForThisPlayer = 25 + 11;
		                    else if (playerVisualIndex == 0) entryPointForThisPlayer = 50 + 11;
		                    else if (playerVisualIndex == 1) entryPointForThisPlayer = 75 + 11;

		                    boolean enteringSafeZone = (stepsToMove > 0 && currentTrackIndex < entryPointForThisPlayer && 
		                                               (currentTrackIndex + stepsToMove) >= entryPointForThisPlayer);
		                    if (enteringSafeZone) {
		                        int stepsToEntry = entryPointForThisPlayer - currentTrackIndex;
		                        for (int i = 1; i <= stepsToEntry; i++) {
		                            animationPath.add(guiTrackCellCircles.get((currentTrackIndex + i) % 100));
		                        }
		                        int stepsPastEntry = stepsToMove - stepsToEntry;
		                        Colour keyForSafeZone = getEngineColourFromFXColor(playerFXColor);
		                        if (keyForSafeZone != null && guiSafeZoneLaneCircles.containsKey(keyForSafeZone)) {
		                            List<Circle> safeLane = guiSafeZoneLaneCircles.get(keyForSafeZone);
		                            if (stepsPastEntry > 0 && stepsPastEntry <= safeLane.size()) {
		                                animationPath.add(safeLane.get(stepsPastEntry - 1));
		                            }
		                        }
		                    } else {
		                        for (int i = 1; i <= stepsToMove; i++) {
		                            animationPath.add(guiTrackCellCircles.get((currentTrackIndex + i) % 100));
		                        }
		                    }
		                }
		            }

		            if (!animationPath.isEmpty()) {
		                Circle finalTarget = animationPath.get(animationPath.size() - 1);
		                for (Map.Entry<Marble, Circle> entry : activeMarblePositions.entrySet()) {
		                    if (entry.getValue().equals(finalTarget) && !entry.getKey().equals(selectedMarble)) {
		                        ExceptionHandler.showAlert("Move Error", "Target cell is occupied!", Alert.AlertType.WARNING);
		                        return;
		                    }
		                }

		                moveButton.setDisable(true);

		                animateCardPlacement(selectedCardPane, firePitContainer, () -> {
		                    // Update fire pit
		                    firePitContainer.getChildren().removeIf(node -> node instanceof ImageView);
		                    ImageView cardImage = new ImageView(new Image(getClass().getResourceAsStream(imagePath)));
		                    cardImage.setFitWidth(68);
		                    cardImage.setFitHeight(108);
		                    firePitContainer.getChildren().add(cardImage);

		                    // 1-second delay before marble animation
		                    PauseTransition delay = new PauseTransition(Duration.seconds(1));
		                    delay.setOnFinished(e -> {
		                        // Marble animation
		                        Pane pathPane = getPathPane();
		                        if (pathPane != null && marbleGUICircleToMove.getParent() != pathPane) {
		                            if (marbleGUICircleToMove.getParent() instanceof Pane) {
		                                ((Pane)marbleGUICircleToMove.getParent()).getChildren().remove(marbleGUICircleToMove);
		                            }
		                            pathPane.getChildren().add(marbleGUICircleToMove);
		                            marbleGUICircleToMove.setRadius(8);
		                            marbleGUICircleToMove.setFill(playerFXColor);
		                            marbleGUICircleToMove.setStroke(Color.BLACK);
		                            marbleGUICircleToMove.setStrokeWidth(1);
		                        }

		                        animateMarbleMovement(marbleGUICircleToMove, animationPath, 300, () -> {
		                            activeMarblePositions.put(selectedMarble, animationPath.get(animationPath.size() - 1));
		                            System.out.println(getPlayerNameFromColor(playerFXColor) + " moved marble.");

		                            // Update hand
		                            if (selectedCardIndex < userCardValues.size() && selectedCardIndex < userCardsContainer.getChildren().size()) {
		                                userCardValues.remove(selectedCardIndex);
		                                userCards.remove(selectedCardIndex);
		                                userCardsContainer.getChildren().remove(selectedCardIndex);
		                            }
		                            selectedCardIndex = -1;

		                            if (userCardsContainer.getChildren().isEmpty()) {
		                                System.out.println("Hand empty, dealing new dummy cards for user.");
		                                userCardValues.clear();
		                                userCards.clear();
		                                for (int i = 0; i < 4; i++) {
		                                    int newCV = (int) (Math.random() * 13) + 1;
		                                    userCardValues.add(newCV);
		                                    Pane nC = createUserCard(visualPlayerOrderFXColors[0], newCV);
		                                    userCardsContainer.getChildren().add(nC);
		                                    userCards.add(nC);
		                                }
		                            }

		                            moveButton.setDisable(false);
		                        });
		                    });
		                    delay.play();
		                });
		            } else {
		                System.err.println("No valid animation path found.");
		                moveButton.setDisable(false);
		            }
		        });
		    
		Scene secondScene= new Scene(root, 1100, 600 );
		secondScene.getStylesheets().add(getClass().getResource("/view/application.css").toExternalForm());
		primaryStage.setScene(secondScene);
		primaryStage.show();
		 
	}
//------------------------------------------------------------------------------------------------------------------------------------
	 
	// Mohamed's part - Helper to determine player color for a track segment (based on visual base colors)
    private Color getPlayerColorForTrackSegment(int trackIndex) {
        if (trackIndex >=0 && trackIndex < 25) return visualPlayerOrderFXColors[2]; // Top segment -> Yellow player
        if (trackIndex >=25 && trackIndex < 50) return visualPlayerOrderFXColors[3]; // Right segment -> Green player
        if (trackIndex >=50 && trackIndex < 75) return visualPlayerOrderFXColors[0]; // Bottom segment -> Red player
        if (trackIndex >=75 && trackIndex < 100) return visualPlayerOrderFXColors[1]; // Left segment -> Blue player
        return null;
    }
    
//--------------------------------------------------------------------------------------------------------------------------------------------------------------------
	
    // Mohamed's part - Helper to map FX Color back to engine's model.Colour (needs engine running)
    private model.Colour getEngineColourFromFXColor(Color fxColor){
        if(game != null && game.getPlayers() != null && !game.getPlayers().isEmpty()){
            for(model.player.Player p : game.getPlayers()){
                if(fxColor(p.getColour()).equals(fxColor)){
                    return p.getColour();
                }
            }
        }
        // Fallback for visual testing if engine not fully integrated, or if color not found
        if(fxColor.equals(Color.RED)) return model.Colour.RED;
        if(fxColor.equals(Color.BLUE)) return model.Colour.BLUE;
        if(fxColor.equals(Color.YELLOW)) return model.Colour.YELLOW;
        if(fxColor.equals(Color.GREEN)) return model.Colour.GREEN;
        return null; // Or throw exception
    }

    
//------------------------------------------------------------------------------------------------------------------------------------------------------------------

    // Mohamed's part - Helper to get player name from FX Color
 private String getPlayerNameFromColor(Color fxColor) {
    if(fxColor.equals(visualPlayerOrderFXColors[0])) return "Player (Red)";
    if(fxColor.equals(visualPlayerOrderFXColors[1])) return "CPU 1 (Blue)";
    if(fxColor.equals(visualPlayerOrderFXColors[2])) return "CPU 2 (Yellow)";
    if(fxColor.equals(visualPlayerOrderFXColors[3])) return "CPU 3 (Green)";
    return "Unknown Player";
}
 
//--------------------------------------------------------------------------------------------------------------------------------------------------------------------------

 //Mohamed's part - Helper method to get PathPane

 private Pane getPathPane() {
    if(primaryStage==null||primaryStage.getScene()==null||primaryStage.getScene().getRoot()==null) return null;
    Node centerNode = ((BorderPane)primaryStage.getScene().getRoot()).getCenter();
    if(!(centerNode instanceof StackPane)) return null;
    StackPane centerStackPane = (StackPane)centerNode;
    for(Node n : centerStackPane.getChildren()){
        if(n instanceof StackPane){ // This is boardContainer from createCircularPathBoard
            StackPane boardContainer = (StackPane)n;
            // pathPane is usually the first child before the local firepit
            if(!boardContainer.getChildren().isEmpty() && boardContainer.getChildren().get(0) instanceof Pane) {
                Pane potentialPathPane = (Pane) boardContainer.getChildren().get(0);
                // Check if it contains track circles (radius 6)
                if(potentialPathPane.getChildren().stream().anyMatch(child -> child instanceof Circle && ((Circle)child).getRadius()==6.0)){
                    return potentialPathPane;
                }
            }
        }
    }
    System.err.println("PathPane not found by getPathPane()");
    return null;
}
//--------------------------------------------------------------------------------------------------------------------------------------------------------
	
private void updateBoard() { /* Your dummy updateBoard */
	 for(Node n:((Pane)((StackPane)((BorderPane)primaryStage.getScene().getRoot()).getCenter()).getChildren().get(0)).getChildren()){
		if(n instanceof Circle){
			Circle c=(Circle)n;
			Paint p=c.getFill();
			if(p.equals(Color.RED)||p.equals(Color.BLUE)||p.equals(Color.YELLOW)||p.equals(Color.GREEN)){
				c.setStroke(Color.GOLD);
				c.setStrokeWidth(3);
				}
				}
				}System.out.println("✅ updateBoard called");}


//------------------------------------------------------------------------------------------------------------

	private Pane createCircularPathBoard(double size) {
	    StackPane boardContainer = new StackPane();
	    boardContainer.setAlignment(Pos.CENTER);
	    
	    //Container for the path Circles
	    Pane pathPane = new Pane();
	    pathPane.setMinSize(size, size);
	    pathPane.setMaxSize(size, size);
	    
	    // Create the circular path
	    int circlesPerSide = 25;
	    double circleRadius = 6;
	    double spacing = 3;
	    double pathWidth = (circlesPerSide - 1) * (2 * circleRadius + spacing) + 2 * circleRadius;
	    double offset = (size - pathWidth) / 2;
	    
	    
//MOHAMED"S PART
        this.guiTrackCellCircles.clear();
        List<Circle> allCirclesForPathPane = new ArrayList<>();

	    for(int i=0;i<circlesPerSide;i++)
		{Circle c=new Circle(circleRadius);
		if(i==12){c.setFill(Color.BLACK);
		c.setStroke(visualPlayerOrderFXColors[2]);
		c.setStrokeWidth(1.5);
		}else{
			c.setFill(Color.WHITE);
			c.setStroke(Color.BLACK);
			c.setStrokeWidth(1.0);
			}
			c.setCenterX(offset+i*(2*circleRadius+spacing));
			c.setCenterY(offset);
			this.guiTrackCellCircles.add(c); 
			allCirclesForPathPane.add(c);
			}



	    for(int i=0;i<circlesPerSide;i++){
			Circle c=new Circle(circleRadius);
			if(i==12){c.setFill(Color.BLACK);
			c.setStroke(visualPlayerOrderFXColors[3]);
			c.setStrokeWidth(1.5);
			}else{
				c.setFill(Color.WHITE);
				c.setStroke(Color.BLACK);
				c.setStrokeWidth(1.0);
				}
				c.setCenterX(size-offset);
				c.setCenterY(offset+i*(2*circleRadius+spacing));
				this.guiTrackCellCircles.add(c);
				 allCirclesForPathPane.add(c);
				 }


	    for(int i=0;i<circlesPerSide;i++){
			Circle c=new Circle(circleRadius);
			if(i==12){c.setFill(Color.BLACK);
			c.setStroke(visualPlayerOrderFXColors[0]);
			c.setStrokeWidth(1.5);
			}else{
				c.setFill(Color.WHITE);
				c.setStroke(Color.BLACK);
				c.setStrokeWidth(1.0);
				}
				c.setCenterX(size-offset-i*(2*circleRadius+spacing));
				c.setCenterY(size-offset);
				this.guiTrackCellCircles.add(c);
				 allCirclesForPathPane.add(c);
				 }


	    for(int i=0;i<circlesPerSide;i++){
			Circle c=new Circle(circleRadius);
			if(i==12){
				c.setFill(Color.BLACK);
				c.setStroke(visualPlayerOrderFXColors[1]);
				c.setStrokeWidth(1.5);
				}else{
					c.setFill(Color.WHITE);
					c.setStroke(Color.BLACK);
					c.setStrokeWidth(1.0);
					}
					c.setCenterX(offset);
					c.setCenterY(size-offset-i*(2*circleRadius+spacing));
					this.guiTrackCellCircles.add(c); 
					allCirclesForPathPane.add(c);
					}

	    pathPane.getChildren().addAll(allCirclesForPathPane);
        createSafeZones(pathPane, size, circleRadius, spacing, offset);

        StackPane firePitInBoard = creatFirePit(); // Local one as per your original structure
        if (firePitInBoard != null) {
            StackPane.setAlignment(firePitInBoard, Pos.CENTER);
            boardContainer.getChildren().addAll(pathPane, firePitInBoard);
        } else {
            boardContainer.getChildren().add(pathPane);
        }
        return boardContainer;
	}
//--------------------------------------------------------------------------------------------------------------------------------------------------------

	//Create Safe Zone
    // Mohamed's part - Modified createSafeZones for black cells with player color stroke
	private void createSafeZones(Pane pathPane, double size, double circleRadius, double spacing, double offset) {
	    String[] playerPositions = {"BOTTOM", "LEFT", "TOP", "RIGHT"};

        this.guiSafeZoneLaneCircles.clear(); 
	    int safeZoneVisualStartIndex = 12; 
		int safeZoneLength = 4;

	    for (int i = 0; i < 4; i++) {
	        String position = playerPositions[i]; 
			Color playerColorForStroke = visualPlayerOrderFXColors[i];
            model.Colour enginePlayerColourKey = getEngineColourFromFXColor(playerColorForStroke); // Helper
            List<Circle> currentLaneCircles = new ArrayList<>();
	        double startX=0,startY=0;
	        switch(position){
				case "TOP":startX=offset+safeZoneVisualStartIndex*(2*circleRadius+spacing);
				startY=offset;
				break;
				case "RIGHT":startX=size-offset;
				startY=offset+safeZoneVisualStartIndex*(2*circleRadius+spacing);
				break;
				case "BOTTOM":startX=size-offset-safeZoneVisualStartIndex*(2*circleRadius+spacing);
				startY=size-offset;
				break;
				case "LEFT":startX=offset;startY=size-offset-safeZoneVisualStartIndex*(2*circleRadius+spacing);
				break;
				}

	        for(int j=1;j<=safeZoneLength;j++){
				Circle sC=new Circle(circleRadius);
				sC.setFill(Color.BLACK);
				sC.setStroke(playerColorForStroke);
				sC.setStrokeWidth(1.5);
	            switch(position){
					case "BOTTOM":sC.setCenterX(startX);
					sC.setCenterY(startY-j*(2*circleRadius+spacing));
					break;
					case "LEFT":sC.setCenterX(startX+j*(2*circleRadius+spacing));
					sC.setCenterY(startY);
					break;
					case "TOP":sC.setCenterX(startX);
					sC.setCenterY(startY+j*(2*circleRadius+spacing));
					break;
					case "RIGHT":sC.setCenterX(startX-j*(2*circleRadius+spacing));
					sC.setCenterY(startY);
					break;
					}

	            pathPane.getChildren().add(sC);
				currentLaneCircles.add(sC);
				}
            if(enginePlayerColourKey!=null)this.guiSafeZoneLaneCircles.put(enginePlayerColourKey,currentLaneCircles);
            else System.err.println("No engine key for FXColor: "+playerColorForStroke+" in createSafeZones");
	    }
	}
//----------------------------------------------------------------------------------------------------------------------------------------------------------
  
	// Mohamed's part - Modified createMarbleHome
		private Pane createMarbleHome(Color color, String playerName) {
		    StackPane homeContainer = new StackPane();
		    homeContainer.setPadding(new Insets(10));
		    Pane circlesPane = new Pane();
		    double radius = 6;

		    Circle[] marblesGuiCircles = new Circle[4];
		    marblesGuiCircles[0] = new Circle(radius, color); 
			marblesGuiCircles[0].setCenterX(25);
		    marblesGuiCircles[0].setCenterY(10);
			 
		    marblesGuiCircles[1] = new Circle(radius, color);
			marblesGuiCircles[1].setCenterX(35); 
			marblesGuiCircles[1].setCenterY(25);
			
		    marblesGuiCircles[2] = new Circle(radius, color);
			marblesGuiCircles[2].setCenterX(25); 
			marblesGuiCircles[2].setCenterY(40);
			
		    marblesGuiCircles[3] = new Circle(radius, color); 
			marblesGuiCircles[3].setCenterX(15);
			marblesGuiCircles[3].setCenterY(25);

		    for (Circle c : marblesGuiCircles) { c.setStroke(Color.BLACK); c.setStrokeWidth(1); }
		    circlesPane.getChildren().addAll(marblesGuiCircles);

		    if (!playerName.startsWith("CPU")) {
		        for (Circle c : marblesGuiCircles) {
		            Marble marbleViewWrapper = new Marble(c); // Your GUI Marble wrapper
		            marbleViewToPlayerColor.put(marbleViewWrapper, color); // Store its color association
		            c.setOnMouseClicked(e -> {
		                if (selectedMarble != null && selectedMarble.getCircle() != null) {
		                    selectedMarble.getCircle().setStroke(Color.BLACK);
		                    selectedMarble.getCircle().setStrokeWidth(1);
		                }
		                selectedMarble = marbleViewWrapper; // Update selectedMarble (the wrapper)
		                selectedMarble.getCircle().setStroke(Color.GOLD);
		                selectedMarble.getCircle().setStrokeWidth(3);
		                System.out.println("Home marble selected for player: " + getPlayerNameFromColor(color));
		            });
		        }
		    }
		    homeContainer.getChildren().add(circlesPane);
		    return homeContainer;
		}
	
//-----------------------------------------------------------------------------------------------------------------------------------	
	
		// This method seems redundant if selectMarble(Circle) is only called from createMarbleHome's click handler.
		// The logic is now inside createMarbleHome's lambda.
		// private void selectMarble(Circle marble) { /* ... */ }

		/*public void dealInitialHands(List<model.player.Player> players){ 
			updateBoard();
			 }
*/
	
//-------------------------------------------------------------------------------------------------------------------------------------------------------------------------	

	//Malak
	private void selectMarble(Circle marble) {
		// Deselect previous marble (if any)
	    if (selectedMarble != null) {
	        selectedMarble.getCircle().setStroke(Color.BLACK);
	        selectedMarble.getCircle().setStrokeWidth(1);
	    }

	    // Select new marble
	    selectedMarble = new Marble(marble);
	    marble.setStroke(Color.GOLD); // Highlight selected marble
	    marble.setStrokeWidth(3);

	    System.out.println("Marble selected for movement!");
}

//----------------------------------------------------------------------------------------------------------------------------------------------------------
	//Helper Methods
		
	//RENAD GHYART EL METHOD DE
		public void dealInitialHands(List<model.player.Player> players) {
		    // Clear existing cards
		    userCardValues.clear();
		    userCards.clear();
		    userCardsContainer.getChildren().clear();
		    cpuCardValues.clear();
		    
		    // Deal 4 cards to each player
		    for (Player player : players) {
		        List<Integer> newCards = new ArrayList<>();
		        for (int i = 0; i < 4; i++) {
		            newCards.add((int)(Math.random() * 13) + 1);
		        }
		        if (player.getName().equals(player.getName())) { 
		            userCardValues.addAll(newCards);
		            for (int value : newCards) {
		                Pane card = createUserCard(Color.RED, value);
		                userCardsContainer.getChildren().add(card);
		                userCards.add(card);
		            }
		        } else {
		            cpuCardValues.add(newCards);
		        }
		    }
		    
		    // Update CPU player boxes
		    leftPlayer.getChildren().clear();
		    leftPlayer.getChildren().add(createPlayerBox("CPU 1", Color.BLUE, 4));
		    rightPlayer.getChildren().clear();
		    rightPlayer.getChildren().add(createPlayerBox("CPU 3", Color.GREEN, 4));
		    topContainer.getChildren().set(1, createPlayerBox("CPU 2", Color.YELLOW, 4));
		    
		    updateBoard(); // Update board visuals
		    System.out.println("✅ Initial hands dealt to all players.");
		}
//---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
				
		
		// Mohamed's part - Corrected updateBoard for engine cell access and uses stored GUI circles for positioning
		public void updateBoard(List<engine.board.Cell> trackFromEngine, List<SafeZone> safeZonesFromEngine) {
		    if(primaryStage==null||primaryStage.getScene()==null||primaryStage.getScene().getRoot()==null)return;
	        Pane pathPane = getPathPane(); // Use helper to get the correct pane
	        if(pathPane==null){System.err.println("❌ pathPane not found for updateBoard.");return;}

		    pathPane.getChildren().removeIf(node -> node instanceof Circle && ((Circle)node).getRadius()==8.0 && "engine_marble".equals(node.getId()));

		    if(guiTrackCellCircles.size() == trackFromEngine.size()){
		        for(int i=0; i<trackFromEngine.size(); i++){
		            engine.board.Cell engineCell = trackFromEngine.get(i);
		            model.player.Marble engineMarble = engineCell.getMarble(); // Corrected
		            if(engineMarble != null){
		                Circle trackCellGuiCircle = guiTrackCellCircles.get(i);
		                Circle marbleViewCircle = new Circle(8, fxColor(engineMarble.getColour()));
		                marbleViewCircle.setStroke(Color.BLACK);
		                marbleViewCircle.setCenterX(trackCellGuiCircle.getCenterX());
		                marbleViewCircle.setCenterY(trackCellGuiCircle.getCenterY());
		                marbleViewCircle.setId("engine_marble");
		                marbleViewCircle.setUserData(engineMarble);
		                // TODO: Add onMouseClicked for selecting engine marbles on board when engine integrated
		                pathPane.getChildren().add(marbleViewCircle);
		            }
		        }
		    } else { System.err.println("❌ Mismatch track size GUI vs Engine: " + guiTrackCellCircles.size() + " vs " + trackFromEngine.size()); }

		    if (safeZonesFromEngine != null && guiSafeZoneLaneCircles != null && !guiSafeZoneLaneCircles.isEmpty()) {
		        for (SafeZone engineSafeZone : safeZonesFromEngine) {
		            model.Colour playerColourKey = engineSafeZone.getColour();
		            List<Circle> playerSafeLaneGuiCircles = guiSafeZoneLaneCircles.get(playerColourKey);
		            List<engine.board.Cell> engineSafeZoneCells = engineSafeZone.getCells();
		            if (playerSafeLaneGuiCircles != null && playerSafeLaneGuiCircles.size() == engineSafeZoneCells.size()) {
		                for (int i = 0; i < engineSafeZoneCells.size(); i++) {
		                    engine.board.Cell engineCell = engineSafeZoneCells.get(i);
		                    model.player.Marble engineMarble = engineCell.getMarble(); // Corrected
		                    if (engineMarble != null) {
		                        Circle safeCellGuiCircle = playerSafeLaneGuiCircles.get(i);
		                        Circle marbleViewCircle = new Circle(8, fxColor(engineMarble.getColour()));
		                        marbleViewCircle.setStroke(Color.BLACK);
		                        marbleViewCircle.setCenterX(safeCellGuiCircle.getCenterX());
		                        marbleViewCircle.setCenterY(safeCellGuiCircle.getCenterY());
		                        marbleViewCircle.setId("engine_marble");
		                        marbleViewCircle.setUserData(engineMarble);
		                        // TODO: Add onMouseClicked for selecting engine marbles on board
		                        pathPane.getChildren().add(marbleViewCircle);
		                    }
		                }
		            } else {System.err.println("❌ Mismatch/missing GUI safe zone for player: "+playerColourKey);}
		        }
		    }
		    System.out.println("Board updated with engine marbles (if any defined).");
		}
	
//-----------------------------------------------------------------------------------------------------------------------------------------------------------------------
	
		// Enable or disable the Move button
		public void enableMove(boolean canMove) {
		    if (moveButton != null) moveButton.setDisable(!canMove);
		}

		// Clear card option buttons (e.g. for split options like "7 or split 4 and 3")
		public void clearOptions() {
		    if (userCardsContainer != null) userCardsContainer.getChildren().clear();
		}
//----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
	
		private void createPlayerMarbles(Pane boardContainer) {
		    Color playerColor = Color.RED;
		    for (int i = 0; i < 4; i++) {
		        Circle marble = new Circle(6, playerColor);
		        marble.setStroke(Color.BLACK);
		        marble.setTranslateX(-100 + (i * 30));
		        marble.setTranslateY(50);
		        boardContainer.getChildren().add(marble);
		        marbleTokens.add(marble);

		        // Use wrapper for game logic reference
		        Marble m = new Marble(marble); 
		        marble.setOnMouseClicked(e -> {
		            if (selectedMarble != null) {
		                selectedMarble.getCircle().setStroke(Color.BLACK);
		            }
		            selectedMarble = m;
		            selectedMarble.getCircle().setStroke(Color.GOLD);
		        });
		    }
		}

		private static class Marble {
		    private final Circle circle;
		    public Marble(Circle circle) {
		        this.circle = circle;
		    }
		    public Circle getCircle() {
		        return circle;
		    }
		}

//--------------------------------------------------------------------------------------------------------------------------------------------------------------------	
	//Malak (Change)
	//Helper Methods
	private VBox createPlayerBox(String playerName, Color color, int cardCount) {
		VBox playerBox= new VBox(5);
		playerBox.setAlignment(Pos.CENTER);
		playerBox.setPadding(new Insets(15));
		
		
		//Player Name
		Text name= new Text(playerName);
		name.setFont(Font.font("Arial", FontWeight.BOLD, 16));
		name.setFill(Color.WHITE);
		
		//Player token
		Circle token= new Circle(20, color);
		token.setStroke(Color.BLACK);
		
		//Player cards placeholder
		HBox cards= new HBox(5);
		cards.setAlignment(Pos.CENTER);
	
		//Malak
		// Marble home
	    Pane marbleHome = createMarbleHome(color,  playerName);
	    
		boolean isUser= !playerName.startsWith("CPU");
		
		if(isUser) {
			this.userCardsContainer = cards;
			// Initialize user cards
            userCardValues.clear();
            for(int i = 0; i < cardCount; i++) {
                userCardValues.add((int)(Math.random() * 13) + 1);
            }

		}
		//Add cards to the container
		cards.getChildren().clear();		
		for(int i=0; i<cardCount; i++) {
			Pane card;
			if(isUser) {
				 card = createUserCard(color, userCardValues.get(i));
	                userCards.add(card);
			}
			else {
				//Card back for CPU
				card= createCardBack(color);
			}
			cards.getChildren().add(card);
		}
		
		// Arrange components based on player position
		HBox content;
		if (playerName.equals("CPU 1")) { // Left player
			content = new HBox(40);
			content.setAlignment(Pos.CENTER);
		    content.getChildren().addAll(cards, marbleHome);
		    playerBox.getChildren().addAll(name, token, content);
		} 
		
		else if (playerName.equals("CPU 3")) { // Right player
		    content = new HBox(45);
		    content.setAlignment(Pos.CENTER);
		    content.getChildren().addAll(marbleHome, cards);
		    playerBox.getChildren().addAll(name, token, content);
		} 
		
		else if (playerName.equals("CPU 2")) { // Top player
			    content = new HBox(40);
			    content.setAlignment(Pos.CENTER);
		        content.getChildren().addAll(cards, marbleHome);
		        content.setPadding(new Insets(0, 0, 0, 85)); 
		        playerBox.getChildren().addAll(name, token, content);
		} 
		
		else { // Bottom player (user)
			 Region spacer = new Region();
		        spacer.setPrefHeight(20);
		        content = new HBox(40);
		        content.setAlignment(Pos.CENTER);
		        content.getChildren().addAll(cards, marbleHome);
		        content.setPadding(new Insets(0, 0, 0, 85));
		        playerBox.getChildren().addAll(name, token, spacer, content);
		}
		
		return playerBox;
	
	}

//------------------------------------------------------------------------------------------------------------------------------------------------------------------
	
	//Helper method (CARD)
	//RENAD CHANGED THIS METHOD
	private Pane createUserCard(Color playerColor, int cardValue) {
	    StackPane card = new StackPane();
	    card.setPrefSize(60, 100);
	    
	    Rectangle bg = new Rectangle(58, 98);
	    bg.setFill(Color.LIGHTBLUE);
	    bg.setStroke(Color.BLACK);
	    bg.setStrokeWidth(2);
	    bg.setArcWidth(13);
	    bg.setArcHeight(13);
	    
	    ImageView valueImage = new ImageView();
	    valueImage.setFitWidth(58);
	    valueImage.setFitHeight(98);
	    String valueResource = getValueImageResource(cardValue);
	    if (valueResource != null) {
	        Image value = new Image(getClass().getResourceAsStream(valueResource));
	        valueImage.setImage(value);
	    }
	    
	    StackPane.setAlignment(valueImage, Pos.CENTER);
	    card.getChildren().addAll(bg, valueImage);
	    
	    
	    //Renad
	    // Add click handler
	    card.setOnMouseClicked(event -> {
	        int clickedIndex = userCardsContainer.getChildren().indexOf(card);
	        if (clickedIndex != -1 && clickedIndex < userCards.size()) {
	            selectCard(clickedIndex);
	            // Show popup with card description
	            
	            CardNotificationManager.getCardDescription(String.valueOf(cardValue));
	        }
	    });
	    
	    return card;
	    }
	

//------------------------------------------------------------------------------------------------------------------------------------------------------------------------------	
	
private String getValueImageResource(int cardValue) {
	switch(cardValue) {
	      case 1: return "/A.png";
	      case 2: return "/2.png";
	      case 3: return "/3.png";
	      case 4: return "/4.png";
	      case 5: return "/5.png";
	      case 6: return "/6.png";
	      case 7: return "/7.png";
	      case 8: return "/8.png";
	      case 9: return "/9.png";
	      case 10: return "/10.png";
	      case 11: return "/Jack.png";
	      case 12: return "/Queen.png";
	      case 13: return "/King.png";
	      default: return null;
	}
}

//-----------------------------------------------------------------------------------------------------------------------------------------------------------------

	private void selectCard(int cardIndex) {
		
		// Validate the card index
        if (cardIndex < 0 || cardIndex >= userCards.size()) {
            selectedCardIndex = -1;
            return;
        }
		
	    // Deselect previously selected card
	    if(selectedCardIndex != -1 && selectedCardIndex < userCards.size()) {
	        Rectangle prevBg = (Rectangle) ((StackPane)userCards.get(selectedCardIndex)).getChildren().get(0);
	        prevBg.setStroke(Color.BLACK);
	        prevBg.setStrokeWidth(2);
	    }
	    
	    // Select new card
	    selectedCardIndex = cardIndex;
	    Rectangle newBg = (Rectangle) ((StackPane)userCards.get(selectedCardIndex)).getChildren().get(0);
	    newBg.setStroke(Color.GOLD); // Highlight selected card
	    newBg.setStrokeWidth(4);
	       
	}
	
//------------------------------------------------------------------------------------------------------------------------------------------------------------	
	
	//Helper Method (CARD NAME)
	private String getCardName(int value) {
		switch(value) {
		case 1: return "A";
		case 11: return "J";
		case 12: return "Q";
		case 13: return "K";
		default: return String.valueOf(value);
		}
	}
	
//---------------------------------------------------------------------------------------------------------------------------------------------------------------------
    //Helper Method (Background design)
	private Pane createCardBack(Color color) {
		StackPane  card=new StackPane();
		card.setPrefSize(68,108);
		
		ImageView bgImage= new ImageView(
			new Image(getClass().getResourceAsStream("/Back.png"))	
			
				);
		bgImage.setFitWidth(68);
		bgImage.setFitHeight(108);
		bgImage.setEffect(new ColorAdjust(0, 0,0, 0.2));//Slight tint
		card.getChildren().add(bgImage);
		return card;
	}
//-------------------------------------------------------------------------------------------------
	
	
	private Color fxColor(model.Colour col) {
	    switch (col) {
	        case RED: return Color.RED;
	        case BLUE: return Color.BLUE;
	        case GREEN: return Color.GREEN;
	        case YELLOW: return Color.YELLOW;
	        default: return Color.GRAY;
	    }
	}
//------------------------------------------------------------------------------------------------------------------------------------	
	
	//Renad el method kanet fadia renad ghyrtha
		public void updateView() {
		    JackarooController controller = JackarooController.getInstance(); // Replace with actual controller access
		    updateBoard(controller.getTrack(), controller.getSafeZones());
		    updatePlayerHands(controller.getPlayers());
		    updateFirepit(controller.getFirepit());
		    updateTrapCells(controller.getTrapCells());
		}


//-------------------------------------------------------------------------------------------------------------------------------------------
	//Renad kanet method fadia renad changed it
		public void updateTrapCells(List<Integer> list) {
		    StackPane centerPane = (StackPane) ((BorderPane) primaryStage.getScene().getRoot()).getCenter();
		    Pane boardPane = (Pane) centerPane.getChildren().get(0);
		    
		    // Reset l track circles lel default
		    for (Node node : boardPane.getChildren()) {
		        if (node instanceof Circle && ((Circle) node).getRadius() == 4) {
		            ((Circle) node).setFill(Color.WHITE); 
		        }
		    }
		    
		    // Highlight el trap cells
		    double boardSize = boardPane.getWidth();
		    double circleRadius = 4;
		    double spacing = 1.5;
		    int circlesPerSide = 25;
		    double pathWidth = (circlesPerSide - 1) * (2 * circleRadius + spacing) + 2 * circleRadius;
		    double offset = (boardSize - pathWidth) / 2;
		    
		    for (int index : list) {
		        double x = 0, y = 0;
		        if (index < 25) {
		            x = offset + index * (2 * circleRadius + spacing);
		            y = offset;
		        } else if (index < 50) {
		            x = boardSize - offset;
		            y = offset + (index - 25) * (2 * circleRadius + spacing);
		        } else if (index < 75) {
		            x = boardSize - offset - (index - 50) * (2 * circleRadius + spacing);
		            y = boardSize - offset;
		        } else {
		            x = offset;
		            y = boardSize - offset - (index - 75) * (2 * circleRadius + spacing);
		        }
		        for (Node node : boardPane.getChildren()) {
		            if (node instanceof Circle && ((Circle) node).getRadius() == 4) {
		                Circle circle = (Circle) node;
		                if (Math.abs(circle.getCenterX() - x) < 1 && Math.abs(circle.getCenterY() - y) < 1) {
		                    circle.setFill(Color.RED); // Highlight trap cell
		                    break;
		                }
		            }
		        }
		    }
		}

	//-------------------------------------------------------------------------------------------------------------------------------------------------------------
	//method kanet fadia renad changed it
		public void updatePlayerHands(ArrayList<Player> players) {
		    //lesa fadia maarftsh a edit
		}
	//-----------------------------------------------------------------------------------------------------------------------------------------------------------------------
		public void updateMarblePositions(ArrayList<Player> players) {
			// TODO Auto-generated method stub
			
		}
//-----------------------------------------------------------------------------------------------------------------------------------
 //Malak
	private StackPane creatFirePit() {
		 StackPane firePit = new StackPane();
		    firePit.setPrefSize(70, 110); // Same size as cards
		    
		    // Background with fire-like colors
		    Rectangle bg = new Rectangle(68, 108);
		    bg.setFill(Color.rgb(255, 100, 0, 0.7)); // Orange with transparency
		    bg.setStroke(Color.rgb(255, 200, 0)); // Gold border
		    bg.setStrokeWidth(2);
	  	    bg.setArcWidth(13);
		    bg.setArcHeight(13);
		    
		    firePit.getChildren().addAll(bg);
		    firePit.setVisible(true);
		    
		    
		 // Add glowing effect
		    Glow glow = new Glow(0.7);
		    DropShadow shadow = new DropShadow(BlurType.GAUSSIAN, Color.GREY, 10, 0.5, 0, 0);
		    glow.setInput(shadow);
		    bg.setEffect(glow);
		    
		 // Add fire animation
	        addFireAnimation(firePit);
		    
		    return firePit;}
//---------------------------------------------------------------------------------------------------------------------------------------------
	
	// Mohamed's part - Modified updateFirepit
		public void updateFirepit(ArrayList<Card> firePitFromEngine) {
			if (firePitContainer == null) return;
		    firePitContainer.getChildren().removeIf(node -> node instanceof ImageView);
		    if (firePitFromEngine != null && !firePitFromEngine.isEmpty()) {
		        Card topCard = firePitFromEngine.get(firePitFromEngine.size() - 1);
	            int displayValue = 1; // Default to Ace for image if specific logic fails
	            if (topCard instanceof model.card.standard.Standard) {
	                displayValue = ((model.card.standard.Standard) topCard).getRank();
	            } else { // For Wild cards or others
	                String name = topCard.getName().toUpperCase();
	                if (name.contains("KING")) displayValue = 13;
	                else if (name.contains("QUEEN")) displayValue = 12;
	                else if (name.contains("JACK")) displayValue = 11;
	                // Add more specific mappings for wild cards by name if you have images for them
	                // e.g. if (name.equals("BURNER")) displayValue = 14;
	            }
		        String imagePath = getValueImageResource(displayValue);
		        if (imagePath != null) {
		            ImageView cardImage = new ImageView(new Image(getClass().getResourceAsStream(imagePath)));
		            cardImage.setFitWidth(68); cardImage.setFitHeight(108);
		            firePitContainer.getChildren().add(cardImage);
		        } else { System.err.println("Could not get image for firepit card: " + topCard.getName() + "(val: "+displayValue+")"); }
		    }
		}
	
	
//-------------------------------------------------------------------------------------------------------------------------------------------------	
	//Malak
	private void addFireAnimation(StackPane firePit) {
	    Rectangle flame1 = new Rectangle(10, 20, Color.rgb(255, 150, 0, 0.8));
	    Rectangle flame2 = new Rectangle(15, 30, Color.rgb(255, 100, 0, 0.8));
	    // Position flames as needed
	    firePit.getChildren().addAll(flame1, flame2);
	    
	    FadeTransition ft = new FadeTransition(Duration.millis(800), flame1);
	    ft.setFromValue(0.8);
	    ft.setToValue(0.3);
	    ft.setCycleCount(Animation.INDEFINITE);
	    ft.setAutoReverse(true);
	    ft.play();
	    
	    // Similar animation for flame2
	    FadeTransition ft2 = new FadeTransition(Duration.millis(800), flame2);
	    ft2.setFromValue(0.8);
	    ft2.setToValue(0.3);
	    ft2.setCycleCount(Animation.INDEFINITE);
	    ft2.setAutoReverse(true);
	    ft2.play();
	}
	
//-----------------------------------------------------------------------------------------------------	
	
	//Malak
	  private void animateMarbleMovement(Circle marbleGUICircle, List<Circle> path, double stepDurationMs, Runnable onFinish) {
	        if (marbleGUICircle == null || path == null || path.isEmpty()) {
	            System.err.println("Error: Invalid marble or path in animateMarbleMovement.");
	            if (onFinish != null) onFinish.run();
	            return;
	        }

	        // Disable moveButton during animation
	        moveButton.setDisable(true);

	        // Add glow effect
	        Glow glow = new Glow(0.6);
	        marbleGUICircle.setEffect(glow);

	        // Create a Path for the animation
	        Path animationPath = new Path();
	        animationPath.getElements().add(new MoveTo(marbleGUICircle.getCenterX(), marbleGUICircle.getCenterY()));

	        // Board geometry for slight curvature
	        double boardSize = 250;
	        double pathWidth = (25 - 1) * (2 * 6 + 3) + 2 * 6;
	        double offset = (boardSize - pathWidth) / 2;
	        double centerX = boardSize / 2;
	        double centerY = boardSize / 2;
	        double radius = pathWidth / 2;

	        // Build path using exact cell coordinates with slight curvature for track
	        for (int i = 0; i < path.size(); i++) {
	            Circle target = path.get(i);
	            boolean isSafeZone = false;
	            for (List<Circle> safeLane : guiSafeZoneLaneCircles.values()) {
	                if (safeLane.contains(target)) {
	                    isSafeZone = true;
	                    break;
	                }
	            }
	            if (isSafeZone) {
	                // Linear movement for safe zones
	                animationPath.getElements().add(new LineTo(target.getCenterX(), target.getCenterY()));
	            } else {
	                // Use exact coordinates with a slight curve
	                int trackIndex = guiTrackCellCircles.indexOf(target);
	                if (trackIndex == -1) continue;
	                double targetX = target.getCenterX();
	                double targetY = target.getCenterY();
	                // Add a small ArcTo for curvature
	                double midAngle = -Math.toRadians((trackIndex * 3.6) - 90);
	                double midX = centerX + radius * Math.cos(midAngle);
	                double midY = centerY + radius * Math.sin(midAngle);
	                ArcTo arcTo = new ArcTo(radius * 0.5, radius * 0.5, 0, targetX, targetY, false, true);
	                animationPath.getElements().add(arcTo);
	            }
	        }

	        // Create PathTransition
	        PathTransition pathTransition = new PathTransition();
	        pathTransition.setNode(marbleGUICircle);
	        pathTransition.setPath(animationPath);
	        pathTransition.setDuration(Duration.millis(stepDurationMs * path.size()));
	        pathTransition.setInterpolator(Interpolator.EASE_BOTH);
	        pathTransition.setCycleCount(1);

	        // Scale animation for bounce effect
	        Timeline scaleTimeline = new Timeline();
	        for (int i = 0; i < path.size(); i++) {
	            double time = stepDurationMs * (i + 0.5);
	            KeyValue scaleUpX = new KeyValue(marbleGUICircle.scaleXProperty(), 1.3, Interpolator.EASE_OUT);
	            KeyValue scaleUpY = new KeyValue(marbleGUICircle.scaleYProperty(), 1.3, Interpolator.EASE_OUT);
	            KeyValue scaleDownX = new KeyValue(marbleGUICircle.scaleXProperty(), 1.0, Interpolator.EASE_IN);
	            KeyValue scaleDownY = new KeyValue(marbleGUICircle.scaleYProperty(), 1.0, Interpolator.EASE_IN);
	            scaleTimeline.getKeyFrames().addAll(
	                new KeyFrame(Duration.millis(time), scaleUpX, scaleUpY),
	                new KeyFrame(Duration.millis(time + stepDurationMs * 0.5), scaleDownX, scaleDownY)
	            );
	        }
	        // Play sound for each step
	        if (isSoundEnabled()) {
	            Timeline soundTimeline = new Timeline();
	            for (int i = 0; i < path.size(); i++) {
	                soundTimeline.getKeyFrames().add(new KeyFrame(
	                    Duration.millis(stepDurationMs * i),
	                    e -> {
	                        AudioClip moveSound = new AudioClip(getClass().getResource("/move_sound.wav").toExternalForm());
	                        moveSound.play();
	                    }
	                ));
	            }
	            soundTimeline.play();
	        }
	        // Handle completion
	        pathTransition.setOnFinished(e -> {
	            marbleGUICircle.setEffect(null); // Remove glow
	            moveButton.setDisable(false); // Re-enable moveButton
	            if (onFinish != null) onFinish.run();
	        });
	        // Start animations
	        pathTransition.play();
	        scaleTimeline.play();
	    }

	    private boolean isSoundEnabled() {
	        return soundItem != null && soundItem.getText().equals("Sound On");
	    }
	    
	  //Malak
	    private void animateCardPlacement(Pane cardPane, StackPane firePitContainer, Runnable onFinish) {
	        if (cardPane == null || firePitContainer == null) {
	            System.err.println("Error: Invalid card pane or fire pit in animateCardPlacement.");
	            if (onFinish != null) onFinish.run();
	            return;
	        }

	        // Extract ImageView from cardPane
	        ImageView cardImage = null;
	        for (Node node : cardPane.getChildren()) {
	            if (node instanceof ImageView) {
	                cardImage = (ImageView) node;
	                break;
	            }
	        }
	        if (cardImage == null) {
	            System.err.println("Error: No ImageView found in cardPane.");
	            if (onFinish != null) onFinish.run();
	            return;
	        }

	        // Create temporary ImageView for animation
	        ImageView animatedCard = new ImageView(cardImage.getImage());
	        animatedCard.setFitWidth(58);
	        animatedCard.setFitHeight(98);

	        // Get scene coordinates of cardPane (start position)
	        Point2D cardScenePos = cardPane.localToScene(0, 0);
	        double startX = cardScenePos.getX() + cardPane.getWidth() / 2 - 29; // Center of card
	        double startY = cardScenePos.getY() + cardPane.getHeight() / 2 - 49;

	        // Get scene coordinates of firePitContainer center (target position)
	        Point2D firePitScenePos = firePitContainer.localToScene(firePitContainer.getWidth() / 2, firePitContainer.getHeight() / 2);
	        double targetX = firePitScenePos.getX() - 29; // Adjust for card size
	        double targetY = firePitScenePos.getY() - 49;

	        // Add animatedCard to scene’s root pane
	        Pane rootPane = (Pane) cardPane.getScene().getRoot();
	        rootPane.getChildren().add(animatedCard);
	        animatedCard.setTranslateX(startX);
	        animatedCard.setTranslateY(startY);

	        // Straight path with LineTo
	        Path path = new Path();
	        path.getElements().add(new MoveTo(startX, startY));
	        path.getElements().add(new LineTo(targetX, targetY));

	        // Path transition
	        PathTransition pathTransition = new PathTransition();
	        pathTransition.setNode(animatedCard);
	        pathTransition.setPath(path);
	        pathTransition.setDuration(Duration.millis(800)); // 800ms for gentle motion
	        pathTransition.setInterpolator(Interpolator.EASE_BOTH);
	        pathTransition.setCycleCount(1);

	        // Completion
	        pathTransition.setOnFinished(e -> {
	            rootPane.getChildren().remove(animatedCard);
	            if (onFinish != null) onFinish.run();
	        });

	        // Start animation
	        pathTransition.play();
	    }
	public static void main(String[] args) {
		launch(args);
	}
}