package hive.client.controller.events.dataType;

import hive.model.Piece;

/**
 * Represents information about a clicked cell in a graphical interface. <br>
 * This class stores details about the cell, including its coordinates, <br>
 * any piece present in the cell, and whether the cell is highlighted.
 * <p>
 * The class is a data container with only fields, getters, and setters. <br>
 * It does not implement any logic or behavior beyond these basic operations.
 * </p>
 */
public class CellClickedInfo {
	// The coordinates of a cell
	private int x, y;
	
	// The piece located in the cell, or null if the cell is empty.
	private Piece piece;
	
	// Indicates whether the cell is currently highlighted.
	private boolean highlighted;
	
	/**
	 * Retrieves the X-coordinate of the cell.
	 *
	 * @return the X-coordinate of the cell.
	 */
	public int getX(){
		return x;
	}
	
	/**
	 * Sets the X-coordinate of the cell.
	 *
	 * @param x the X-coordinate to set.
	 */
	public void setX(int x){
		this.x = x;
	}
	
	/**
	 * Retrieves the Y-coordinate of the cell.
	 *
	 * @return the Y-coordinate of the cell.
	 */
	public int getY(){
		return y;
	}
	
	/**
	 * Sets the Y-coordinate of the cell.
	 *
	 * @param y the Y-coordinate to set.
	 */
	public void setY(int y){
		this.y = y;
	}
	
	/**
	 * Retrieves the piece located in the cell.
	 *
	 * @return the piece in the cell, or null if no piece is present.
	 */
	public Piece getPiece(){
		return piece;
	}
	
	/**
	 * Sets the piece located in the cell.
	 *
	 * @param piece the piece to set, or null to clear the cell.
	 */
	public void setPiece(Piece piece){
		this.piece = piece;
	}
	
	/**
	 * Checks whether the cell is highlighted.
	 *
	 * @return true if the cell is highlighted, false otherwise.
	 */
	public boolean isHighlighted(){
		return highlighted;
	}
	
	/**
	 * Sets the highlight status of the cell.
	 *
	 * @param highlighted true to highlight the cell, false to remove the highlight.
	 */
	public void setHighlighted(boolean highlighted){
		this.highlighted = highlighted;
	}
}