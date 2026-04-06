package hive.client.view.gui.windows.items;

import hive.client.ClientGame;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static hive.client.controller.events.ClientEvent.PIECE_INVENTORY;
import static hive.client.controller.events.ClientEvent.RESIZE;
import static hive.commons.Utils.getAnimalDescription;

public class InventoryMenu extends VBox implements Observer {
	// Size of the piece in the inventory
	private static final int SIZE_PIECES = 88;
	
	private final ClientGame gameData;
	
	private Map<Animal, Label> localInventory;
	
	/**
	 * Constructs an InventoryMenu for a player in the game, displaying their inventory and related information.
	 *
	 * <p>
	 * This constructor initializes the menu with the player's game data and color, refreshes the inventory to
	 * update quantities, and creates the necessary UI components, including a title and a list of animals with
	 * their quantities.
	 * </p>
	 * <p>
	 * The menu contains:
	 * - A title for the inventory
	 * - The inventory item
	 * - A button to resize the table
	 * <p/>
	 *
	 * @param gameData The game data that contains player information, including the inventory.
	 */
	public InventoryMenu(ClientGame gameData){
		// Initialize the game data and player color
		this.gameData = gameData;
		
		// Refresh the inventory to ensure quantities are up-to-date
		refreshInventory();
		
		// Add the title of the inventory menu to the layout
		this.getChildren().add(getTitle());
		
		// Create a VBox to hold the list of animals in the inventory
		VBox animalsBox = new VBox();
		
		// Iterate through all animals and add them to the VBox
		for(Animal animal : Animal.values())
			animalsBox.getChildren().add(getAnimalBox(animal, gameData.getMyColor()));
		
		// Apply styling to the VBox (border and spacing)
		animalsBox.setStyle(
			"-fx-border-color: black;" +
				"-fx-border-style: solid;" +
				"-fx-border-width: 0 2 0 2;"
		);
		
		// Add the VBox containing the animals to the main layout of the menu
		this.getChildren().add(animalsBox);
		
		// Creating the button to update the table
		addResizeButton();
	}
	
	/**
	 * This method add the "resize button" under the inventory. <br>
	 * Even if the button refers to the table and not to the inventory, it stays in this menu by esthetic reason.
	 */
	private void addResizeButton(){
		HBox buttonBox = new HBox();
		Button resizeButton = new Button("Resize Table");
		
		Tooltip tooltip = new Tooltip("Reduce the size of the table to minimum");
		tooltip.setFont(Font.font("Arial", 22));
		Tooltip.install(resizeButton, tooltip);
		
		resizeButton.setStyle("-fx-font-size: 24px; padding: 2px;");
		resizeButton.setOnAction(_ ->
			EventsHandler
				.getInstance()
				.handle(new Event(RESIZE.code))
		);
		
		buttonBox.setAlignment(Pos.CENTER);
		VBox.setMargin(buttonBox, new Insets(32, 0, 0, 0));
		
		buttonBox.getChildren().add(resizeButton);
		this.getChildren().add(buttonBox);
	}
	
	/**
	 * Creates a StackPane that represents a title section with a background, corners, and a description label.
	 *
	 * <p>The StackPane contains:</p>
	 * <ul>
	 *   <li>A background rectangle with a light gray color.</li>
	 *   <li>Corner images that match the size of the title area.</li>
	 *   <li>A label with the title "Inventory" displayed in bold font.</li>
	 * </ul>
	 *
	 * @return A StackPane containing the background, corners, and description label.
	 */
	private StackPane getTitle(){
		int titleW = 172;  // Width of the title area
		int titleH = 64;   // Height of the title area
		
		// Create the StackPane to hold the title components
		StackPane stackPane = new StackPane();
		
		// Create a rectangle for the background
		Rectangle backgroundRect = new Rectangle(titleW, titleH);
		backgroundRect.setFill(javafx.scene.paint.Color.LIGHTGRAY);
		
		// Create an ImageView for the corners, matching the background size
		ImageView corners = new ImageView(ImagesStore.getCorners());
		corners.setFitWidth(titleW);
		corners.setFitHeight(titleH);
		corners.setPreserveRatio(false); // Ensure the image stretches properly
		
		// Create a label for the description
		Label descriptionLabel = new Label("Inventory");
		descriptionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
		descriptionLabel.setTextFill(javafx.scene.paint.Color.BLACK);
		descriptionLabel.setAlignment(Pos.CENTER);
		VBox.setMargin(descriptionLabel, new Insets(2));
		
		// Add the background, corners, and label to the StackPane
		stackPane.getChildren().addAll(backgroundRect, corners, descriptionLabel);
		
		return stackPane;
	}
	
	/**
	 * Creates an HBox containing an image of the animal and its quantity in the inventory.
	 *
	 * <p>The HBox consists of two elements:</p>
	 * <ul>
	 *   <li>An ImageView displaying the animal's image.</li>
	 *   <li>A Label showing the animal's quantity in the inventory.</li>
	 * </ul>
	 *
	 * @param animal The animal whose image and quantity are to be displayed.
	 * @param color  The color associated with the animal.
	 * @return An HBox containing the animal's image and its inventory quantity.
	 */
	private HBox getAnimalBox(Animal animal, Color color){
		// Create an ImageView for the animal's image
		ImageView pieceImage = new ImageView(ImagesStore.getPiece(animal, color));
		pieceImage.setFitHeight(SIZE_PIECES);
		pieceImage.setFitWidth(SIZE_PIECES);
		
		// Set the appropriate event on the image
		configTakeEvent(pieceImage, animal);
		
		// Associates a tooltip with the image, displaying a description when hovered over with the mouse
		Tooltip tooltip = new Tooltip(getAnimalDescription(animal, color));
		tooltip.setFont(Font.font("Arial", 22));
		Tooltip.install(pieceImage, tooltip);
		
		// Create a label for the quantity
		Label quantityLabel = localInventory.get(animal);
		quantityLabel.setFont(new Font("Arial", 20)); // Set font style and size
		quantityLabel.setTextFill(javafx.scene.paint.Color.BLACK); // Set text color to black
		
		// Create an HBox to combine the image and the quantity label
		HBox animalBox = new HBox(18); // Set spacing between the image and the label
		animalBox.setAlignment(Pos.CENTER);
		animalBox.getChildren().addAll(pieceImage, quantityLabel);
		
		// Add margin to the top and bottom of the HBox
		VBox.setMargin(animalBox, new Insets(2, 0, 2, 0));
		
		// Add a border to the HBox (only bottom border)
		animalBox.setStyle(
			"-fx-border-color: black;" +
				"-fx-border-style: solid;" +
				"-fx-border-width: 0 0 1 0;" +
				"-fx-padding: 5 2 5 2;"
		);
		
		return animalBox;
	}
	
	/**
	 * Configure the event when the user click some piece from inventory
	 */
	private void configTakeEvent(ImageView item, Animal animal){
		String code = PIECE_INVENTORY.code;
		Event e = new Event(code, animal);
		
		item.setOnMouseClicked(_ ->
			EventsHandler
				.getInstance()
				.handle(e)
		);
	}
	
	/**
	 * Refreshes the local inventory by updating the quantities of animals in the player's inventory.
	 *
	 * <p>This method populates the local inventory of labels with updated quantities of each animal,
	 * creating pre-populated labels for each animal so they can be easily inserted into the view.</p>
	 */
	private void refreshInventory(){
		// Initialize localInventory if it is null
		if(localInventory == null)
			localInventory = new HashMap<>(7); // Start with a capacity of 7 entries (existing number of animals)
		
		// Retrieve the list of animals in the player's inventory
		List<Animal> playerInventory = gameData.getPlayer().getInventory();
		
		// Iterate through all animals
		for(Animal animal : Animal.values()){
			// Count the occurrences of the current animal in the player's inventory
			int qnt = (int) playerInventory.stream().filter(x -> x == animal).count();
			
			// If the animal is not in the local inventory, add it with a new label
			if(!localInventory.containsKey(animal))
				localInventory.put(animal, new Label());
			
			// Pre-populate the label for easy insertion into the view
			// Update the label's text to reflect the quantity of the animal
			localInventory.get(animal).setText("x" + qnt);
		}
	}
	
	@Override
	public void update(){
		Platform.runLater(this::refreshInventory);
	}
}