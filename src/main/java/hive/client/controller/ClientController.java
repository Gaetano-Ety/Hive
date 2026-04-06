package hive.client.controller;

import hive.client.ClientGame;
import hive.client.controller.events.ClientEventsHandler;
import hive.client.controller.network.ClientInterface;
import hive.client.controller.network.ClientMessageManager;
import hive.client.view.gui.UserInterface;
import hive.client.view.gui.windows.LoadingScene;
import hive.commons.events.EventsHandler;
import hive.model.Piece;
import hive.model.entity.Player;
import hive.model.enums.Animal;

import static hive.client.view.console.Logger.log;
import static hive.commons.Config.DEFAULT_SERVER_PORT;
import static hive.commons.Utils.isEmpty;
import static hive.model.enums.Animal.QUEEN;

public class ClientController {
	public final static Object threadLock = new Object();
	
	private final ClientInterface clientInterface;
	private final ClientMessageManager messageManager;
	private final UserInterface userInterface;
	private final ClientGame gameData;
	
	private boolean gameStarted; // Indicate when the game is started for both players
	private boolean connected; // Indicate the connection with the server
	private boolean identified; // Indicate if the server give us an ID
	
	public ClientController(String serverIP){
		this(serverIP, DEFAULT_SERVER_PORT);
	}
	
	public ClientController(String serverIP, int serverPort){
		// Initialize game data
		gameStarted = false;
		connected = false;
		identified = false;
		gameData = new ClientGame();
		
		// Set the event handler for the client
		EventsHandler.configInstance(new ClientEventsHandler(this));
		
		// Initialize the server connection handlers
		messageManager = new ClientMessageManager(this);
		clientInterface = new ClientInterface(messageManager, serverIP, serverPort);
		
		// Initialize the connection handlers for the GUI
		userInterface = new UserInterface(this);
	}
	
	// Network and Threads stuff
	public void unlockController(){
		synchronized(threadLock){
			threadLock.notifyAll();
		}
	}
	
	// Getters / Setters
	
	public ClientGame getGameData(){
		return gameData;
	}
	
	public void setNickname(String nickname){
		gameData.getPlayer().setNickname(nickname);
	}
	
	public void setConnected(boolean connected){
		this.connected = connected;
	}
	
	public void setIdentified(boolean identified){
		this.identified = identified;
	}
	
	/**
	 * This method is intended to be used for testing.
	 */
	public UserInterface getUserInterface(){
		return userInterface;
	}
	
	// Starting stuff
	
	/**
	 * Initializes and starts the game by setting up the user interface,
	 * communicating with the server, and preparing the main game scene.
	 */
	public void startGame(){
		try{
			// Set the initial ID to -1 until it is updated by the server.
			gameData.setId(-1);
			
			// Initialize and start the GUI and the connection with the server.
			userInterface.start();
			startConnectionWithServer();
			
			// Ask the player for the nickname and sync with the server
			startNicknameGeneration();
			
			// Launch the main game scene once the ID is set.
			openMainScene();
			
			// Wait for inputs from the graphical user interface.
			userInterface.waitThread();
		}catch(InterruptedException e){
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Initiates the connection process with the server, including the setup of user and client interfaces.
	 *
	 * <p>
	 * The method performs the following steps:
	 * <ul>
	 *   <li>Switches the user interface to a loading screen indicating the connection process.</li>
	 *   <li>Starts the client interface for communication with the server.</li>
	 *   <li>Waits for the connection to be established using a synchronized lock mechanism.</li>
	 *   <li>Sends a request to the server for the player ID.</li>
	 *   <li>Generates and sends the player's nickname to the server.</li>
	 *   <li>Logs the player's nickname for debugging purposes.</li>
	 *   <li>Waits for the server to set the player ID, again using a synchronized lock mechanism.</li>
	 * </ul>
	 *
	 * @throws InterruptedException if the thread is interrupted while waiting for the connection or identification.
	 */
	private void startConnectionWithServer() throws InterruptedException{
		userInterface.newScene(LoadingScene.getLoadingScreen("Connecting with the server..."));
		clientInterface.start();
		
		// Waiting for the connection to be successfully established.
		synchronized(threadLock){
			while(!connected)
				threadLock.wait();
		}
	}
	
	/**
	 * Initiates the process of generating and synchronizing the player ID and nickname with the server.
	 *
	 * <p>
	 * This method performs the following steps:
	 * <ul>
	 *   <li> Sends a request to the server to retrieve the player ID. </li>
	 *   <li> Generates and sends the player's nickname to the server. </li>
	 *   <li> Logs the player's nickname for debugging purposes. </li>
	 *   <li> Waits for the server to assign a player ID, using a synchronized lock mechanism to ensure thread safety. </li>
	 * </ul>
	 *
	 * @throws InterruptedException if the thread is interrupted while waiting for the server response.
	 */
	private void startNicknameGeneration() throws InterruptedException{
		// Request the player ID from the server as the first action.
		clientInterface.sendMessage(messageManager.generateID());
		
		// Generate and send the player's nickname to the server.
		generateNickname();
		
		// Log the player's nickname for debugging purposes.
		log("Nickname set: ", gameData.getMyNickname());
		
		// Wait until the player ID is set by the server.
		synchronized(threadLock){
			while(!identified)
				threadLock.wait();
		}
	}
	
	/**
	 * Guides the player through the process of entering their nickname and sends it to the server.
	 * If the server responds with an error (e.g., duplicate nickname), the user is prompted to enter a new nickname.
	 *
	 * @throws InterruptedException if the thread is interrupted while waiting for server responses.
	 */
	private void generateNickname() throws InterruptedException{
		synchronized(threadLock){
			String error = "";
			boolean thereWasAnError;
			
			do{
				// Capture the current sequence number to calculate the expected acknowledgment (ACK).
				int waitingACK = clientInterface.getSequenceNumber() + 1;
				
				// Prompt the user to enter a nickname, showing an error message if applicable.
				userInterface.askNickname(error);
				
				// Send the entered nickname to the server.
				clientInterface.sendMessage(messageManager.generateNickname(gameData.getMyNickname()));
				
				// Wait for the server's acknowledgment of the nickname message.
				do{
					threadLock.wait();
				}while(!messageManager.wasReceived(waitingACK));
				
				// If the server indicates an error, prepare an error message and retry.
				error = "This nickname already exists!";
				thereWasAnError = messageManager.wasAnError(waitingACK);
			}while(thereWasAnError);
		}
	}
	
	// Functionalities
	
	/**
	 * Updates the game state and ensures the user sees the latest data.
	 * Additionally, it checks if the game has ended and invokes the appropriate method if necessary.
	 */
	public void update(){
		// On the first update, unlock the main scene view.
		if(!gameStarted){
			gameStarted = true;
			unlockController();
		}
		
		// Update the view with the latest game data.
		updateView();
		
		// If the game has ended, display the result.
		if(gameData.isGameEnded())
			gameEnd();
	}
	
	/**
	 * Displays the game over screen with the ending message.
	 *
	 * @see ClientGame#getEndingMessage()
	 * @see #gameEnd(String)
	 */
	public void gameEnd(){
		gameEnd("");
	}
	
	/**
	 * Displays the game over screen with the given message.
	 * If the message is empty, the game's status is retrieved from the game data and displayed instead.
	 *
	 * @param message The message to be shown on the game over screen. If empty, the ending message from the game data is used.
	 * @see ClientGame#getEndingMessage()
	 */
	public void gameEnd(String message){
		log("Game Ended: " + gameData.getStatus());
		clientInterface.shutDown();
		
		// Show the game over screen with the appropriate message
		if(isEmpty(message))
			userInterface.gameOver(gameData.getEndingMessage());
		else
			userInterface.gameOver(message);
	}
	
	/**
	 * Displays an error message to the user and shuts down the server interface.
	 *
	 * @param refuseConnection Indicates if the server rejected the connection.
	 */
	public void networkError(boolean refuseConnection){
		clientInterface.shutDown();
		if(refuseConnection)
			userInterface.networkError("Server unreachable");
		else
			userInterface.networkError("Connection to server interrupted");
	}
	
	/**
	 * Displays an error message to the user when they are an extra player, <br>
	 * and the server is already full.
	 */
	public void tooManyPlayers(){
		clientInterface.shutDown();
		userInterface.tooManyPlayers();
	}
	
	/**
	 * Closes the game with the specified exit code. <br>
	 * This method shuts down the connection with the server, closes the GUI, and exits the system with the given code.
	 *
	 * @param exitCode The exit code for the system exit.
	 */
	public void close(int exitCode){
		log("Closing all windows");
		
		// Closing the communication with the server
		clientInterface.shutDown();
		
		// Closing the GUI
		userInterface.close();
		
		System.exit(exitCode);
	}
	
	/**
	 * Closes the game with a controlled exit, using an exit code of 0. <br>
	 * This method calls the {@link #close(int)} method with an exit code of 0.
	 *
	 * @see #close(int)
	 */
	public void close(){
		close(0);
	}
	
	// User Actions
	
	/**
	 * Selects a piece of the specified animal type from the player's inventory.
	 * If a piece is already selected, it is deselected before selecting the new piece.
	 *
	 * @param animal the type of animal piece to select
	 */
	public void selectFromInventory(Animal animal){
		// If the player has already selected this animal from their inventory, then deselect it
		if(gameData.getSelected() == animal && gameData.getSelectedPiece() == null){
			deselectPiece();
			return;
		}
		
		// Deselect the currently selected piece.
		gameData.deselectAll();
		
		// I can select the inventory pieces only if:
		// - Is my turn
		// - I can actually put that piece into the hive
		// 		That means (User has already placed the queen OR It's not the 4th turn or more OR The selected animal is the queen)
		
		boolean queenBefore5Turn =
			!gameData.getPlayer().hasAQueen() ||
				gameData.getTurnCounter() < 3 ||    // Turn counter starts from 0
				animal == QUEEN;
		
		if(gameData.isMyTurn() && queenBefore5Turn){
			Player player = gameData.getPlayer();
			
			// Check if the player has the requested animal piece, in that case select it.
			if(player.hasAnimal(animal))
				gameData.selectFromInventory(animal);
			else
				log("Player does not have: " + animal);
		}else
			log("Can't select this piece");
		
		updateView();
	}
	
	/**
	 * This method:
	 * - places a piece in the local data, so that the view is immediately updated before receiving the update from the server.
	 * - sends the placing message to the server, ensuring the systems remain synchronized.
	 * <p>
	 * The placement action is balanced by the variables "selected" and "selectedPiece" in the game data. {see comments in ClientGame}.
	 */
	public void placeThePiece(int[] coos){
		// If no animal is selected, there is nothing to place
		if(gameData.getSelected() == null)
			return;
		
		try{
			// If selectedPiece is not null, it means a piece was selected from the hive, so a move action is being performed
			// Otherwise, a placement action is being performed
			
			if(gameData.getSelectedPiece() != null){
				// Move action
				
				// Set the initial (selected piece) and target coordinates.
				// Coordinates are in (x, y, z) format.
				int[] selected = gameData.getSelectedPiece().getPosition();
				int[] targetPoint = new int[3];
				
				/*
					Calculate the target coordinates:
					- X and Y are those selected by the user
				 	- Z is the first available coordinate at that position
				 */
				{
					Piece eventuallyPiece = gameData.getHive().getTopPiece(coos[0], coos[1]);
					
					targetPoint[0] = coos[0];
					targetPoint[1] = coos[1];
					targetPoint[2] = eventuallyPiece == null ? 0 : eventuallyPiece.getZ() + 1;
				}
				
				// Update local data and perform the move action
				{
					gameData.deselectAll();
					gameData.moveAPiece(selected, targetPoint, gameData.getMyColor());
					gameData.nextTurn(false);
				}
				
				// Update the view to reflect the new data
				updateView();
				
				// Send the move data to the server
				clientInterface.sendMessage(
					messageManager.generateMoving(
						selected, targetPoint
					)
				);
			}else{
				// Placement action
				
				// Update local data by placing the new animal
				{
					Animal animal = gameData.getSelected();
					
					gameData.deselectAll();
					gameData.putAPiece(coos, animal, gameData.getMyColor());
					gameData.nextTurn(false);
				}
				
				// Update the view to reflect the new data
				updateView();
				
				// Send the placement data to the server
				clientInterface.sendMessage(
					messageManager.generatePlacing(
						gameData.getHive().getPiece(coos[0], coos[1], 0)
					)
				);
			}
		}catch(RuntimeException e){
			// If an error occurs, log the error without crashing the program
			log("There was an error in this action: {" + e.getMessage() + "}");
		}
	}
	
	/**
	 * Selects a piece from the hive
	 */
	public void selectFromHive(int[] coos){
		Piece oldSelected = gameData.getSelectedPiece();
		Piece newSelected = gameData.getHive().getTopPiece(coos[0], coos[1]);
		
		gameData.deselectAll();
		
		// If a player clicked on already selected piece, then just deselect it
		if(!Piece.equals(oldSelected, newSelected))
			// A piece can only be selected during the player's turn and if the player has already placed his queen
			if(gameData.isMyTurn() && !gameData.getPlayer().hasAQueen())
				gameData.selectFromTheHive(coos);
		
		updateView();
	}
	
	/**
	 * Skips the current turn.
	 * <p>
	 * This method allows the player to skip their turn, if it is their turn. <br>
	 * It updates the local game state, the view and sync with the server.
	 */
	public void skipTheTurn(){
		// A turn can only be skipped during the player's turn.
		if(!gameData.isMyTurn()){
			return;
		}
		
		try{
			// Update the local game state to reflect the turn skip.
			gameData.nextTurn(true);
			gameData.deselectAll();
			
			// Refresh the user interface to show the updated state.
			updateView();
			
			// Notify the server of the turn skip to maintain synchronized game data.
			clientInterface.sendMessage(
				messageManager.generateSkip()
			);
		}catch(RuntimeException e){
			// If an error occurs, log the error without crashing the program
			log("There was an error in this action: {" + e.getMessage() + "}");
		}
	}
	
	// GUI Stuff
	
	/**
	 * Launches the main game scene on the GUI.
	 * Displays a loading screen until the game is ready to start.
	 *
	 * @throws InterruptedException if the thread is interrupted while waiting for the game to start.
	 */
	public void openMainScene() throws InterruptedException{
		// Display the loading screen with a new message.
		userInterface.newScene(LoadingScene.getLoadingScreen("Waiting the other players..."));
		
		// Wait until the game has started.
		synchronized(threadLock){
			while(!gameStarted)
				threadLock.wait();
		}
		
		// Create and display the main game scene.
		userInterface.createMainScene();
	}
	
	/**
	 * Deselect the piece selected
	 */
	public void deselectPiece(){
		gameData.deselectAll();
		updateView();
	}
	
	/**
	 * Does a data refresh for all the observers of the game data, un this case the GUI elements
	 */
	public void updateView(){
		gameData.updateAllObservers();
	}
}