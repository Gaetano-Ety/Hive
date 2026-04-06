package hive.client;


import hive.model.Piece;
import hive.model.entity.Game;
import hive.model.entity.Player;
import hive.model.enums.Animal;
import hive.model.enums.Color;

import java.util.ArrayList;
import java.util.List;

import static hive.commons.Constants.*;
import static hive.model.enums.Color.BLACK;
import static hive.model.enums.Color.WHITE;


// Questa classe serve di supporto per tutte le operazioni del client,
// estende la classe dei dati da gioco, in modo da poter aggiungere variabili, anche temporanee, utili solo al client

public class ClientGame extends Game {
	/*
	 * The variables 'selected' and 'selectedPiece' have specific meanings depending on their state:
	 * - No piece selected: both are null.
	 * - Piece selected from the inventory: 'selected' is an Animal object, while 'selectedPiece' is null.
	 * - Piece selected from the hive: 'selected' is an Animal object, while 'selectedPiece' is a Piece object.
	 */
	private Animal selected;
	private Piece selectedPiece;
	private int id;
	
	public ClientGame(){
		super();
		createEmptyPlayers();
	}
	
	// Getters / Setters //
	
	public void setId(int id){
		this.id = id;
	}
	
	public int getId(){
		return id;
	}
	
	public Color getMyColor(){
		return Color.getById(id);
	}
	
	public Color getOpponentColor(){
		return Color.getById(1 - id);
	}
	
	public String getMyNickname(){
		return getNickname(id);
	}
	
	public String getOpponentNickname(){
		return getNickname(1 - id);
	}
	
	public Player getPlayer(){
		return super.getPlayer(id);
	}
	
	public List<Animal> getInventory(){
		return super.getPlayer(id).getInventory();
	}
	
	public Animal getSelected(){
		return selected;
	}
	
	public Piece getSelectedPiece(){
		return selectedPiece;
	}
	
	/**
	 * @return the first z free of that position
	 */
	public int getFirstZ(int x, int y){
		return getHive().getStack(x, y).size();
	}
	
	// Check stuff //
	
	/**
	 * @return true if it is th user turn, false otherwise or if the game is ended
	 */
	public boolean isMyTurn(){
		return id == getTurn() && !isGameEnded();
	}
	
	/**
	 * On the first move the hive is empty.
	 *
	 * @return true if it is the first move, false otherwise.
	 */
	public boolean isFirstMove(){
		return getHive().isEmpty();
	}
	
	/**
	 * Checks if the game has ended.
	 * <p>
	 * The game is considered ended if the status is one of the following:
	 * {@code DRAW}, {@code WHITE_WON}, {@code BLACK_WON}
	 *
	 * @return {@code true} if the game is over; {@code false} otherwise.
	 */
	public boolean isGameEnded(){
		String status = getStatus();
		
		if(status == null)
			return false;
		
		return status.equals(DRAW) || status.equals(WHITE_WON) || status.equals(BLACK_WON);
	}
	
	// Actions //
	
	/**
	 * Selects a piece from the inventory after the user clicks on a piece.
	 *
	 * <p>
	 * This method sets the `selected` field to the piece clicked by the user, clears
	 * the previously selected piece, and prepares for the next action.
	 * </p>
	 *
	 * @param selected The piece clicked by the user to select.
	 */
	public void selectFromInventory(Animal selected){
		this.selected = selected;
		selectedPiece = null;
	}
	
	/**
	 * Deselects any previously selected piece.
	 *
	 * <p>
	 * This method clears the `selected` and `selectedPiece` fields,
	 * effectively resetting the selection.
	 * </p>
	 */
	public void deselectAll(){
		selected = null;
		selectedPiece = null;
	}
	
	/**
	 * Selects a piece from the hive based on the coordinates clicked by the user.
	 *
	 * <p>
	 * This method retrieves the piece from the hive at the specified coordinates. <br>
	 * If a piece is double-clicked, it will be deselected. <br>
	 * Otherwise, it sets the `selectedPiece` and updates the `selected` field if necessary.
	 * </p>
	 *
	 * @param coo The coordinates clicked by the user to select a piece.
	 */
	public void selectFromTheHive(int[] coo){
		// Double-clicking causes deselecting
		Piece piece = getHive().getTopPiece(coo[0], coo[1]);
		
		// A double click cause the deselection
		if(piece == selectedPiece){
			deselectAll();
			return;
		}else
			selectedPiece = piece;
		
		if(selectedPiece == null)
			selected = null;
		else if(selectedPiece.getColor() != getMyColor())
			deselectAll();
		else
			selected = selectedPiece.getAnimal();
	}
	
	// Functionalities //
	
	/**
	 * Determines the possible moves based on the currently selected piece.
	 *
	 * @return a list of possible moves represented as integer coordinate pairs.
	 * Returns an empty list if no piece is selected.
	 */
	public List<int[]> getNextMoves(){
		// If no piece is selected, return an empty list as no moves are possible.
		if(selected == null)
			return new ArrayList<>();
		
		// If a piece is selected but 'selectedPiece' is still null,
		// it means the piece was picked from the inventory and needs to be placed.
		// Return the set of coordinates where the piece can be placed.
		if(selectedPiece == null)
			return getHive().findPlacementOptions(getMyColor());
		
		// Otherwise, 'selectedPiece' refers to a piece already on the hive,
		// so return the possible movement options for this piece.
		return getHive().findNextSteps(selectedPiece);
	}
	
	/**
	 * Generates the ending message based on the game result.
	 * <p>
	 * <ul>
	 *   <li>If the game is a draw, returns "Draw".</li>
	 *   <li>If the player wins, returns "You Won!".</li>
	 *   <li>If the opponent wins, indicates which color won.</li>
	 * </ul>
	 *
	 * @return A string representing the game's outcome message.
	 */
	public String getEndingMessage(){
		Color myColor = getMyColor();
		
		return switch(getStatus()){
			case DRAW -> "Draw";
			case WHITE_WON -> myColor == WHITE ? "You Won!" : "White Won";
			case BLACK_WON -> myColor == BLACK ? "You Won!" : "Black Won";
			default -> "";
		};
	}
}