package hive.client.controller.events;

import hive.client.controller.events.dataType.CellClickedInfo;

import static hive.commons.Constants.INVALID_EVENT;

/**
 * Represents the different types of events that can occur in the client application.
 */
public enum ClientEvent {
	/**
	 * The user deselected his piece
	 */
	DESELECTION,
	
	/**
	 * The user has selected a piece from their inventory.
	 */
	PIECE_INVENTORY,
	
	/**
	 * The user has clicked on a cell in the hive.
	 *
	 * @see CellClickedInfo
	 */
	CELL_CLICKED,
	
	/**
	 * The user has pressed the button to skip their turn.
	 */
	SKIPPED,
	
	/**
	 * The user inserted his nickname
	 */
	NICKNAME,
	
	/**
	 * The user pressed the resize button
	 */
	RESIZE,
	
	/**
	 * Closing the game
	 */
	CLOSING,
	
	/**
	 * Connection to the server was successful
	 */
	CONNECTED,
	
	/**
	 * Generic Network error - Connection with the server lose
	 */
	NETWORK_ERROR,
	
	/**
	 * Network error - Unable to connect to the server.
	 */
	SERVER_UNREACHABLE;
	
	public final String code;
	
	/**
	 * Default constructor for the ClientEvent enum.
	 * <p>
	 * Initializes the event code by assigning it the string representation of the enum constant.
	 * This ensures that the `code` field is automatically set to match the name of the enum constant.
	 * </p>
	 */
	ClientEvent(){
		this.code = this.toString();
	}
	
	
	/**
	 * Retrieves a ClientEvent instance based on its code. <br>
	 * The code is the string representation of an event
	 *
	 * @param code the code corresponding to the desired ClientEvent.
	 * @return the ClientEvent associated with the specified code.
	 * @throws IllegalArgumentException if the provided code does not match any ClientEvent.
	 */
	public static ClientEvent getByCode(String code){
		for(ClientEvent event : ClientEvent.values())
			if(event.code.equals(code))
				return event;
		
		throw new IllegalArgumentException(INVALID_EVENT);
	}
}