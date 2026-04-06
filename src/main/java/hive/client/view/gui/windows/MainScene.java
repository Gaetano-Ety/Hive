package hive.client.view.gui.windows;

import hive.client.ClientGame;
import hive.client.view.gui.windows.items.GameTable;
import hive.client.view.gui.windows.items.InventoryMenu;
import hive.client.view.gui.windows.items.RightMenu;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;

import static hive.client.view.gui.tools.GUIConstants.*;

/**
 * This class represents the main graphical scene of the game, consisting of the game board,
 * inventory menu, and right-hand menu.
 *
 * <p>
 * The scene is built using a BorderPane layout where:
 * - The left side contains the inventory menu,<br>
 * - The center displays the game table,<br>
 * - The right side features the right-hand menu.<br>
 * </p>
 * <p>
 * The `gameData` object, which holds all game-related data, is used to update these components dynamically.
 *
 * <p>
 * The scene is designed to be displayed in a large window with specific dimensions.
 * </p>
 */
public class MainScene extends BorderPane {
	private final ClientGame gameData;
	
	/**
	 * Constructor for creating the main game scene with the specified game data.
	 *
	 * @param gameData An object containing all the game data to be used in updating the UI components.
	 */
	public MainScene(ClientGame gameData) {
		this.gameData = gameData;
	}
	
	/**
	 * Constructs and returns the main game scene with its UI components.
	 *
	 * <p>
	 * This method sets up the main scene by adding an InventoryMenu to the left, a GameTable in the center,
	 * and a RightMenu to the right. <br>
	 * The gameData is observed by these components to allow real-time updates based on game changes.
	 * </p>
	 *
	 * @return A Scene object representing the main game UI.
	 */
	public Scene getMainScene(){
		// Set the style for padding around the scene
		this.setStyle("-fx-padding: 5px;");
		
		// Create the individual UI components
		InventoryMenu inventory = new InventoryMenu(gameData);
		GameTable table = new GameTable(gameData);
		RightMenu rightMenu = new RightMenu(gameData);
		
		// Register the game data observer for UI updates
		gameData.addObserver(inventory);
		gameData.addObserver(table);
		gameData.addObserver(rightMenu);
		
		// Add the UI components to the BorderPane layout
		setLeft(inventory);
		setCenter(table);
		setRight(rightMenu);
		
		// Create and return the Scene object with the specified dimensions
		return new Scene(this, BIG_WINDOW_LENGTH, BIG_WINDOW_HIGH);
	}
}