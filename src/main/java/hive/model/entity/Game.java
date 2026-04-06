package hive.model.entity;

import hive.commons.Utils;
import hive.commons.interfaces.Observable;
import hive.commons.interfaces.Observer;
import hive.model.Hive;
import hive.model.Piece;
import hive.model.enums.Animal;
import hive.model.enums.Color;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static hive.commons.Constants.*;
import static hive.model.enums.Animal.QUEEN;
import static hive.model.enums.Color.BLACK;
import static hive.model.enums.Color.WHITE;

public class Game implements Observable {
	private final List<Observer> stalkers;
	
	private final Player[] players;
	private Hive hive;
	
	// Indicate how many turns were already completed (each player did his move)
	private int turnCounter;
	
	// Indicate the ID of tha player that is playing
	private int turn;
	
	// Counts the consecutive times a player has skipped a turn
	// Will be reset to 0 each time a player doesn't skipp the turn
	private int skipCounter;
	
	private String gameStatus;
	
	public Game(){
		gameStatus = CREATING;
		skipCounter = 0;
		turn = 0;
		turnCounter = 0;
		hive = new Hive();
		players = new Player[NUMBER_OF_PLAYERS];
		stalkers = new ArrayList<>();
	}
	
	// Getters
	
	public Hive getHive(){
		return hive;
	}
	
	public int getTurn(){
		return turn;
	}
	
	public int getTurnCounter(){
		return turnCounter;
	}
	
	public Player[] getPlayers(){
		return players;
	}
	
	public Player getPlayer(Color color){
		return players[color.id];
	}
	
	public Player getPlayer(int id){
		return players[id];
	}
	
	public int getSkipCounter(){
		return skipCounter;
	}
	
	public String getStatus(){
		return gameStatus;
	}
	
	public String getNickname(int playerId){
		return players[playerId].getNickname();
	}
	
	// Setters
	
	protected void setHive(Hive hive){
		this.hive = hive;
	}
	
	public void setHive(@NotNull String hiveString){
		setHive(hiveString, new int[]{0, 0});
	}
	
	public void setHive(@NotNull String hiveString, int[] offsets){
		hive = new Hive(hiveString, offsets);
	}
	
	public void setNicknames(String[] nicknames){
		players[0].setNickname(nicknames[0]);
		players[1].setNickname(nicknames[1]);
	}
	
	public void setTurnCounter(int turnCounter){
		this.turnCounter = turnCounter;
	}
	
	public void setSkipCounter(int skipCounter){
		this.skipCounter = skipCounter;
	}
	
	public void setTurn(int turn){
		this.turn = turn;
	}
	
	public void setTurn(Color turn){
		this.turn = turn.id;
	}
	
	public void setStatus(String gameStatus){
		this.gameStatus = gameStatus;
	}
	
	// Observer/Observable stuff
	
	@Override
	public void updateAllObservers(){
		for(Observer obs : stalkers)
			if(obs != null)
				obs.update();
	}
	
	@Override
	public void addObserver(Observer obs){
		stalkers.add(obs);
	}
	
	// Functionalities
	
	/**
	 * Creates a new player with the specified nickname and color.
	 *
	 * @param nickName The nickname for the new player.
	 * @param color    The color associated with the player, used as a unique identifier.
	 * @throws RuntimeException if the nickname is invalid or if a player with
	 *                          the specified color already exists.
	 */
	public void createPlayer(@NotNull String nickName, @NotNull Color color){
		// Validate input: check that the nickname is valid and the color slot is unoccupied
		boolean isValid = nicknameValidation(nickName) && players[color.id] == null;
		if(!isValid) throw new RuntimeException(INVALID_ACTION);
		
		players[color.id] = new Player(nickName, color);
		players[color.id].resetInventory();
	}
	
	/**
	 * Thi method remove a player from the memory
	 */
	public void destroyPlayer(int id){
		if(id >= players.length || id < 0)
			return;
		
		players[id] = null;
	}
	
	/**
	 * Creates placeholder players with default values. <br>
	 * This method is useful in scenarios where player details have not yet been decided
	 * and will be set later after the initial creation.
	 */
	public void createEmptyPlayers(){
		players[BLACK.id] = new Player("", BLACK);
		players[WHITE.id] = new Player("", WHITE);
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
	 * 2. If all players have skipped their turn consecutively (`skipCounter` is equal
	 * to the number of players), the game is marked as a draw.<br>
	 * <br>
	 * 3. If both players are present and the above conditions are not met,
	 * the game is marked as active.<br>
	 */
	public void updateStatus(){
		int who = hive.whoWon();
		
		if(who != -1){
			if(who == 0)
				gameStatus = WHITE_WON;
			else if(who == 1)
				gameStatus = BLACK_WON;
			else gameStatus = DRAW;
		}else if(skipCounter >= NUMBER_OF_PLAYERS)
			gameStatus = DRAW;
		else if(players[0] != null && players[1] != null)
			gameStatus = ACTIVE;
	}
	
	/**
	 * Coordinates with 2 fields (x, y). 						<br/>
	 * A placed piece will always have a z-coordinate of zero.
	 *
	 * @param coordinates the (x, y) coordinates where the piece will be placed
	 * @param animal      the type of animal piece to place
	 * @param color       the color of the piece (corresponding to the player)
	 */
	public void putAPiece(int @NotNull [] coordinates, @NotNull Animal animal, @NotNull Color color){
		Player player = players[color.id];
		
		// Input validation
		boolean isValid = puttingValidation(coordinates, animal, color);
		if(!isValid) throw new RuntimeException(INVALID_ACTION);
		
		// Remove the piece from the player's inventory
		player.removeFromInventory(animal);
		
		// Place the piece on the hive at the specified coordinates
		Piece piece = new Piece(coordinates[0], coordinates[1], color, animal);
		hive.addPieces(piece);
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
	public void moveAPiece(int[] startCoordinates, int[] endCoordinates, Color color){
		// Input validation
		boolean isValid = movingValidation(startCoordinates, endCoordinates, color);
		if(!isValid) throw new RuntimeException(INVALID_ACTION);
		
		Piece piece = hive.getPiece(startCoordinates[0], startCoordinates[1], startCoordinates[2]);
		
		hive.removePiece(startCoordinates[0], startCoordinates[1], startCoordinates[2]);
		
		piece.setX(endCoordinates[0]);
		piece.setY(endCoordinates[1]);
		piece.setZ(endCoordinates[2]);
		
		hive.addPieces(piece);
	}
	
	/**
	 * Advances the turn to the next player and updates related counters.<br>
	 * <br>
	 * This method performs the following actions:<br>
	 * 1. If the current player decides to skip (`skip` is true), the `skipCounter` is incremented.<br>
	 * Otherwise, the `skipCounter` is reset to 0.<br>
	 * <br>
	 * 2. Switches the turn to the other player. The `turn` alternates between 0 and 1.<br>
	 * <br>
	 * 3. If the turn returns to player 0 (indicating a full round has completed),
	 * the `turnCounter` is incremented to track the number of full rounds played.<br>
	 *
	 * @param skip true if the current player skip his turn, false otherwise.
	 */
	public void nextTurn(boolean skip){
		if(skip)
			skipCounter++;
		else skipCounter = 0;
		
		turn = 1 - turn;
		if(turn == 0) turnCounter++;
	}
	
	// Validation methods
	
	/**
	 * Validates if a piece can move from the start coordinates to the end coordinates.
	 *
	 * @param startCoordinates The starting position of the piece, represented as an array of three integers [x, y, z].
	 * @param endCoordinates   The target position for the piece, represented as an array of three integers [x, y, z].
	 * @param color            The color of the player attempting to move the piece.
	 * @return {@code true} if the move is valid according to the game rules, {@code false} otherwise.
	 */
	private boolean movingValidation(int[] startCoordinates, int[] endCoordinates, Color color){
		Piece piece = hive.getPiece(startCoordinates[0], startCoordinates[1], startCoordinates[2]);
		
		// Check if a piece exists at the start position.
		if(piece == null) return false;
		
		// Ensure the piece belongs to the player of the specified color.
		if(piece.getColor() != Color.getById(color.id)) return false;
		
		// The player has already put his queen
		if(players[color.id].hasAQueen()) return false;
		
		// Validate that the destination is reachable according to the allowed steps for this piece.
		List<int[]> possibleSteps = hive.findNextSteps(startCoordinates[0], startCoordinates[1], startCoordinates[2]);
		return Utils.listContainsArr(possibleSteps, endCoordinates);
	}
	
	/**
	 * Validates the provided nickname to ensure it is not empty and
	 * is unique among all existing players.
	 *
	 * @param nickname The nickname to validate.
	 * @return true if the nickname is a valid string and not already used
	 * by another player; false otherwise.
	 */
	private boolean nicknameValidation(String nickname){
		if(!nickname.matches(VALID_NICKNAME_CHARS)) return false;
		
		// Ensure no existing player has the same nickname
		for(Player player : players)
			if(player != null && player.getNickname().equals(nickname))
				return false;
		
		return true;
	}
	
	/**
	 * Validates if a player can place a specific piece at the specified coordinates.
	 *
	 * @param coordinates The target position for placing the piece, represented as an array of two integers [x, y].
	 * @param animal      The type of piece (animal) the player wants to place.
	 * @param color       The color representing the player placing the piece.
	 * @return {@code true} if the piece can be placed at the given coordinates, {@code false} otherwise.
	 */
	private boolean puttingValidation(int[] coordinates, Animal animal, Color color){
		Player player = players[color.id];
		
		// Ensure the player has the piece in their inventory.
		if(!player.hasAnimal(animal))
			return false;
		
		// The player has to place his queen before the 5th turn
		if(player.hasAQueen() && turnCounter >= 3 && animal != QUEEN)
			return false;
		
		// If the hive is empty, a piece can be placed everywhere
		if(hive.isEmpty())
			return true;
		
		List<int[]> options = hive.findPlacementOptions(color);
		
		// If options is null, then the piece can be placed everywhere
		if(options == null)
			return true;
		
		// Check that the target cell is one of the possibilities
		return Utils.listContainsArr(options, coordinates);
	}
}