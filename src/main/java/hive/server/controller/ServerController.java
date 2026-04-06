package hive.server.controller;

import hive.model.entity.Game;
import hive.model.entity.Player;
import hive.model.enums.Animal;
import hive.model.enums.Color;
import hive.server.controller.network.PlayerManager;
import hive.server.controller.network.ServerInterface;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static hive.client.view.console.Logger.log;
import static hive.commons.Constants.*;

public class ServerController {
	/**
	 * An array of PlayerManager objects responsible for handling interactions with connected clients (players).
	 */
	private final PlayerManager[] playerManagers;
	
	/**
	 * A boolean array that tracks the connection status of players.
	 * Each index corresponds to a specific player, with `true` indicating a connected player.
	 */
	private final boolean[] playersConnected;
	
	/**
	 * The data model representing the current state of the game.
	 */
	private final Game gameData;
	
	/**
	 * Initializes a new instance of the ServerController class.
	 * Sets up the game data and connection tracking arrays without starting the server.
	 */
	public ServerController(){
		gameData = new Game();
		
		playersConnected = new boolean[NUMBER_OF_PLAYERS];
		playerManagers = new PlayerManager[NUMBER_OF_PLAYERS];
		
		// Set all players as initially disconnected
		for(int i = 0; i < NUMBER_OF_PLAYERS; i++)
			playersConnected[i] = false;
	}
	
	/**
	 * Finds the first available free ID or returns a non-valid ID if none are available.
	 *
	 * @return a random free ID if available, or NUMBER_OF_PLAYERS if no free IDs exist.
	 */
	private int findFirstFreeId(){
		// Find all free ids
		List<Integer> freeIds = new ArrayList<>();
		for(int idx = 0; idx < NUMBER_OF_PLAYERS; idx++)
			if(!playersConnected[idx])
				freeIds.add(idx);
		
		// If there is no free id, I return the number of players that is always a non-valid id
		if(freeIds.isEmpty())
			return NUMBER_OF_PLAYERS;
		
		// Get a random id from the free list
		int random = new Random().nextInt(freeIds.size());
		return freeIds.get(random);
	}
	
	// Network Stuff and game stuff
	
	/**
	 * Initializes and starts a new thread to manage a connected player.
	 *
	 * @param s The socket associated with the player's connection.
	 * @throws IOException If an I/O error occurs when initializing the player manager.
	 */
	synchronized public void newPlayerManager(Socket s) throws IOException{
		int playerId = findFirstFreeId();
		
		// For each player manager, starts its thread after initialize it
		PlayerManager pm = new PlayerManager(s, playerId, this);
		pm.start();
		
		// Update the status variable to track the new player
		if(playerId < NUMBER_OF_PLAYERS){
			playerManagers[playerId] = pm;
			playersConnected[playerId] = true;
			gameData.addObserver(pm);
		}
	}
	
	/**
	 * Notifies all connected players with updated game state information.
	 * <p>
	 * This method ensures that after any game state change, each connected player
	 * receives the latest information. <br>
	 * To do this, the observer/observable pattern is used on gameData.
	 * </p>
	 */
	synchronized public void updatePlayers(){
		gameData.updateAllObservers();
	}
	
	/**
	 * Handles the crash of a specific player identified by their ID.
	 * Ensures the player's data is cleared and updates other players as necessary.
	 *
	 * @param id the ID of the player who crashed.
	 *           If the ID is invalid (greater than or equal to the number of players), no action is taken.
	 */
	synchronized public void crashAPlayer(int id){
		// If the ID does not exist, do nothing.
		if(id >= playersConnected.length)
			return;
		
		// Clear the player's data, making their slot available for others.
		playersConnected[id] = false;
		playerManagers[id] = null;
		gameData.destroyPlayer(id);
		
		// Notify other players about the crash only if the game has already started.
		// If the game is still in the creation phase, no notifications are sent, as the crashed player never connected.
		if(!gameData.getStatus().equals(CREATING)){
			// Alert the remaining players about the crash.
			
			for(PlayerManager pm : playerManagers)
				if(pm != null) // Skip null PlayerManager entries, which represent disconnected players.
					pm.alertCrash();
			
			// Restart the server after notifying the players.
			closeTheGame();
		}
	}
	
	/**
	 * Closes the game and restarts the server. <br>
	 * This method ensures that all player connections are properly closed before attempting to shut down the server.
	 */
	synchronized public void closeTheGame(){
		// Send the last update message to the player
		updatePlayers();
		
		// Close all active player connections.
		for(PlayerManager pm : playerManagers)
			if(pm != null)
				pm.closeConnection();
		
		// Attempt to close the server connection.
		try{
			ServerInterface.getServer().closeConnection();
		}catch(IOException _){
			// Exception intentionally ignored as the server is being restarted.
		}
		
		// Throw a runtime exception to indicate the server is closing.
		throw new RuntimeException(CLOSING_CONNECTION);
	}
	
	// Getters //
	
	public int getTurn(){
		return gameData.getTurn();
	}
	
	public Game getGameData(){
		return gameData;
	}
	
	// Functionality methods //
	
	/**
	 * This method checks if both players have been defined. <br />
	 * If they are, it sends an update message to them, effectively starting the game on the front-end side.
	 */
	synchronized public void checkAndStart(){
		Player[] players = gameData.getPlayers();
		if(players[0] != null && players[1] != null)
			updatePlayers();
	}
	
	/**
	 * Creates a new player with the specified nickname and color.
	 *
	 * @param nickName The nickname for the new player.
	 * @param color    The color associated with the player, used as a unique identifier.
	 * @throws RuntimeException if the nickname is invalid or if a player with
	 *                          the specified color already exists.
	 */
	synchronized public void createPlayer(String nickName, Color color){
		gameData.createPlayer(nickName, color);
	}
	
	/**
	 * Updates the status of the game based on the current conditions.<br>
	 * <br>
	 * This method evaluates the game state by checking:<br>
	 * 1. If a player has won (using the `hive.whoWon()` method):<br>
	 * - If the result is `0`, the white player has won.<br>
	 * - If the result is `1`, the black player has won.<br>
	 * - Any other non-negative result indicates a draw.<br>
	 * <br>
	 * 2. If all players have passed their turn consecutively (`passCounter` is equal
	 * to the number of players), the game is marked as a draw.<br>
	 * <br>
	 * 3. If both players are present and the above conditions are not met,
	 * the game is marked as active.<br>
	 */
	synchronized public void updateStatus(){
		gameData.updateStatus();
		
		String status = gameData.getStatus();
		
		// If the game is ended I proceed to close the game
		if(!status.equals(CREATING) && !status.equals(ACTIVE)){
			log("Game ended with status: " + status);
			closeTheGame();
		}
	}
	
	/**
	 * Coordinates with 2 fields (x, y). 						<br/>
	 * A placed piece will always have a z-coordinate of zero.
	 *
	 * @param coordinates the (x, y) coordinates where the piece will be placed
	 * @param animal      the type of animal piece to place
	 * @param color       the color of the piece (corresponding to the player)
	 */
	synchronized public void putAPiece(int[] coordinates, Animal animal, Color color){
		// Resize the coordinates because "putAPiece" needs only (x, y) stuff
		int[] coo = new int[]{coordinates[0], coordinates[1]};
		gameData.putAPiece(coo, animal, color);
	}
	
	/**
	 * Moves a game piece from the specified start coordinates to the end coordinates.
	 * <p>
	 * This method performs a validation check on the move before executing it.
	 * If the move is invalid, it throws a runtime exception. If valid, it updates
	 * the piece's coordinates.
	 * </p>
	 *
	 * @param startCoordinates The current position of the piece, represented as an array of three integers [x, y, z].
	 * @param endCoordinates   The target position for the piece, represented as an array of three integers [x, y, z].
	 * @param color            The color of the player attempting to move the piece.
	 * @throws RuntimeException if the move is invalid according to game rules.
	 */
	synchronized public void moveAPiece(int[] startCoordinates, int[] endCoordinates, Color color){
		gameData.moveAPiece(startCoordinates, endCoordinates, color);
		updatePlayers();
	}
	
	/**
	 * Advances the turn to the next player and updates related counters.<br>
	 * <br>
	 * This method performs the following actions:<br>
	 * 1. If the current player decides to skip (`skip` is true), the `passCounter` is incremented.<br>
	 * Otherwise, the `passCounter` is reset to 0.<br>
	 * <br>
	 * 2. Switches the turn to the other player. The `turn` alternates between 0 and 1.<br>
	 * <br>
	 * 3. If the turn returns to player 0 (indicating a full round has completed),
	 * the `turnCounter` is incremented to track the number of full rounds played.<br>
	 *
	 * @param skip true if the current player passes their turn, false otherwise.
	 */
	synchronized public void nextTurn(boolean skip){
		gameData.nextTurn(skip);
	}
}