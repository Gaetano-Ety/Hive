package hive.client.view.gui.windows.items;

import hive.client.ClientGame;
import hive.client.controller.events.ClientEvent;
import hive.client.view.gui.tools.ImagesStore;
import hive.commons.events.Event;
import hive.commons.events.EventsHandler;
import hive.commons.interfaces.Observer;
import hive.model.enums.Animal;
import hive.model.enums.Color;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import static hive.client.controller.events.ClientEvent.DESELECTION;
import static hive.commons.Utils.formatName;
import static hive.commons.Utils.getAnimalDescription;

/**
 * This menu displays the players' names, their respective colors, and the player whose turn it currently is.
 */
public class RightMenu extends VBox implements Observer {
	
	// Game data
	private final ClientGame gameData;
	
	// Elements displayed on the screen
	private final VBox labelBox;
	
	private final Label[] nicknameLabels;
	
	private final Label turn;
	private final Label gameEnded;
	private final Button skipButton;
	
	private final VBox selectedBox;
	private final ImageView selectedImage;
	
	private final static int MENU_LENGTH = 220;
	private final static int SIZE_SELECTED = 150;
	
	/**
	 * Constructor for the menu.
	 */
	public RightMenu(ClientGame gameData){
		// Initialize game data
		this.gameData = gameData;
		
		// Initialize elements to display on the screen
		nicknameLabels = new Label[2];
		turn = new Label();
		gameEnded = new Label();
		skipButton = new Button();
		selectedBox = new VBox();
		labelBox = new VBox();
		selectedImage = new ImageView();
		
		// Start the configurations
		configLabels();
		configSkipButton();
		configSelectedBox();
		refresh();
		
		// Align the menu in its container
		this.setPadding(new Insets(12, 32, 0, 0));
		this.setAlignment(Pos.TOP_LEFT);
	}
	
	/**
	 * Configures the initial setup of the labels displayed on the screen and sets their styles.
	 */
	private void configLabels(){
		String[] colors = new String[2];
		colors[0] = formatName(gameData.getMyColor().name());
		colors[1] = formatName(gameData.getOpponentColor().name());
		
		String nameTitleStyle = """
			    -fx-font-weight: bold;
			    -fx-font-size: 20pt;
			""";
		
		Label l1 = new Label("You" + " - " + colors[0]);
		l1.setStyle(nameTitleStyle);
		
		Label l2 = new Label("Opponent" + " - " + colors[1]);
		l2.setStyle(nameTitleStyle);
		
		for(int i = 0; i < 2; i++){
			nicknameLabels[i] = new Label();
			nicknameLabels[i].setStyle("-fx-font-size: 16pt");
			nicknameLabels[i].setEllipsisString("...");
			nicknameLabels[i].setWrapText(false);
		}
		
		VBox turnLabelsBox = new VBox();
		
		turn.setStyle(
			"""
				 -fx-font-size: 20pt;
				 -fx-padding: 10px 0 0 0;
				"""
		);
		gameEnded.setStyle(
			"""
				-fx-font-size: 20pt;
				-fx-font-weight: bold;
				-fx-padding: 0;
				"""
		);
		gameEnded.setVisible(false);
		
		turnLabelsBox.setAlignment(Pos.CENTER);
		turnLabelsBox.getChildren().addAll(turn, gameEnded);
		
		labelBox.getChildren().addAll(l1, nicknameLabels[0], l2, nicknameLabels[1], turnLabelsBox);
		labelBox.setAlignment(Pos.TOP_LEFT);
		
		labelBox.setMinWidth(MENU_LENGTH);
		labelBox.setMaxWidth(MENU_LENGTH);
		
		this.getChildren().add(labelBox);
	}
	
	private void configSkipButton(){
		skipButton.setText("Skip");
		skipButton.setStyle(
			"""
					-fx-font-size: 24pt;
					-fx-padding: 8px 12px 8px 12px;
				""");
		skipButton.setOnAction(_ ->
			EventsHandler
				.getInstance()
				.handle(new Event(ClientEvent.SKIPPED.code, null))
		);
		
		HBox buttonContainer = new HBox(skipButton);
		buttonContainer.setAlignment(Pos.CENTER);
		
		this.getChildren().add(buttonContainer);
	}
	
	private void configSelectedBox(){
		selectedBox.setPadding(new Insets(56, 0, 0, 0));
		selectedBox.setAlignment(Pos.CENTER);
		
		// Config text
		Label label = new Label("Selected Piece");
		label.setStyle(
			"""
				 -fx-font-size: 22pt;
				 -fx-padding: 10px 0 0 0;
				"""
		);
		label.setPadding(new Insets(0, 0, 26, 0));
		selectedBox.getChildren().add(label);
		
		// Config Image
		selectedImage.setFitHeight(SIZE_SELECTED);
		selectedImage.setFitWidth(SIZE_SELECTED);
		selectedBox.getChildren().add(selectedImage);
		updateSelection();
		
		// Config deselect button
		Button deselectButton = new Button("Deselect");
		deselectButton.setStyle("-fx-font-size: 16pt;");
		VBox.setMargin(deselectButton, new Insets(16, 0, 0, 0));
		deselectButton.setOnAction(_ ->
			EventsHandler
				.getInstance()
				.handle(new Event(DESELECTION.code))
		);
		selectedBox.getChildren().add(deselectButton);
		
		this.getChildren().add(selectedBox);
	}
	
	private void updateSelection(){
		selectedImage.setImage(null);
		
		Animal animal = gameData.getSelected();
		
		if(animal == null){
			selectedBox.setVisible(false);
			return;
		}
		
		if(gameData.isGameEnded())
			return;
		
		Color color = gameData.getMyColor();
		
		// Associates a tooltip with the image, displaying a description when hovered over with the mouse
		Tooltip tooltip = new Tooltip(getAnimalDescription(animal, color));
		tooltip.setFont(Font.font("Arial", 22));
		Tooltip.install(selectedImage, tooltip);
		
		selectedImage.setImage(ImagesStore.getPiece(animal, color));
		selectedBox.setVisible(true);
	}
	
	private void updateTurnBox(){
		if(!gameData.isGameEnded()){
			// Update the turn indicator based on the current player's turn.
			if(gameData.isMyTurn()){
				// Show the skip button and indicate it's the player's turn.
				skipButton.setVisible(true);
				turn.setText("It's your turn");
				Tooltip tooltip = new Tooltip("Make a Move!");
				tooltip.setFont(Font.font("Arial", 22));
				Tooltip.install(turn, tooltip);
			}else{
				// Hide the skip button and show the opponent's turn.
				skipButton.setVisible(false);
				turn.setText("It's turn of " + gameData.getOpponentNickname());
				Tooltip tooltip = new Tooltip(gameData.getOpponentNickname());
				tooltip.setFont(Font.font("Arial", 22));
				Tooltip.install(turn, tooltip);
			}
		}else{
			String message = gameData.getEndingMessage();
			
			skipButton.setVisible(false);
			gameEnded.setVisible(true);
			turn.setText("Game Over");
			gameEnded.setText(message);
		}
	}
	
	private void updateNicknames(){
		// Retrieve nicknames for the player and opponent.
		String[] text = {
			gameData.getMyNickname(),
			gameData.getOpponentNickname()
		};
		
		// Update nickname labels with proper text and tooltips for each player.
		for(int i = 0; i < 2; i++){
			nicknameLabels[i].setText("  " + text[i]);
			Tooltip tooltip = new Tooltip(text[i]);
			tooltip.setFont(Font.font("Arial", 22));
			Tooltip.install(nicknameLabels[i], tooltip);
		}
	}
	
	/**
	 * Refreshes the displayed game data in the right menu.
	 * <p>
	 * This method updates the nicknames displayed in the UI, indicates whose turn it is,
	 * and performs a refresh of the current selection.
	 */
	private void refresh(){
		// Update the nicknames
		updateNicknames();
		
		// Update the turn box
		updateTurnBox();
		
		// Refresh the current selection in the UI.
		updateSelection();
	}
	
	
	/**
	 * Updates the UI by calling the refresh method on the JavaFX application thread.
	 */
	@Override
	public void update(){
		Platform.runLater(this::refresh);
	}
}