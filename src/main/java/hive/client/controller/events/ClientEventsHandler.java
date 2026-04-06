package hive.client.controller.events;

import hive.client.controller.ClientController;
import hive.client.controller.events.dataType.CellClickedInfo;
import hive.commons.events.Event;
import hive.commons.events.EventsHandler;
import hive.model.enums.Animal;

import static hive.client.view.console.Logger.log;

/**
 * Handles client-side events and acts as the link between the client controller and the event system.
 * <p>
 * This class extends {@link EventsHandler}, inheriting its listener management mechanics.
 * It is responsible for processing client-specific events and invoking the appropriate methods
 * in the {@link ClientController}.
 * </p>
 *
 * @see EventsHandler
 */
public class ClientEventsHandler extends EventsHandler {
	private final ClientController controller;
	
	/**
	 * Constructs a ClientEventsHandler and assigns the provided controller.
	 *
	 * @param controller the client controller to be linked with this event handler.
	 */
	public ClientEventsHandler(ClientController controller){
		this.controller = controller;
	}
	
	/**
	 * Handles a given event by determining its type and executing the corresponding logic.
	 * <p>
	 * This method is invoked by the event generator and ensures that the event is specifically
	 * a client event. If the event type does not match a known client event, an exception is thrown.
	 * </p>
	 *
	 * @param e the event to handle.
	 * @throws IllegalArgumentException if the event is not a valid client event.
	 */
	@Override
	public void handle(Event e){
		
		// Convert the event code to a ClientEvent
		ClientEvent code;
		
		try{
			code = ClientEvent.getByCode(e.getCode());
		}catch(Exception _){
			throw new IllegalArgumentException("Unhandled Event: " + e);
		}
		
		// Handle the event based on its type
		switch(code){
			case PIECE_INVENTORY -> handlePieceInventory(e.getData());
			case CELL_CLICKED -> handleCellClicked(e.getData());
			case SKIPPED -> handleSkipped();
			case NICKNAME -> handleNickname(e.getData());
			case RESIZE -> handleResize();
			case DESELECTION -> handleDeselection();
			case CLOSING -> handleClosing();
			case CONNECTED -> handleConnection();
			case SERVER_UNREACHABLE -> handleNetworkError(true);
			case NETWORK_ERROR -> handleNetworkError(false);
		}
		
		// Notify all registered listeners about the event
		updateAllListeners(e);
	}
	
	/**
	 * Handles a network error event.
	 *
	 * @param object an optional parameter indicating whether the error should cause a refusal of further actions.
	 */
	private void handleNetworkError(Object object){
		log("Handling network error event.");
		
		boolean refuse = false;
		
		if(object != null)
			refuse = (Boolean) object;
		
		controller.networkError(refuse);
	}
	
	/**
	 * Handles the server connection event.
	 * <p>
	 * Marks the client as connected and unlocks the controller for further actions.
	 * </p>
	 */
	private void handleConnection(){
		log("Handling server connection event.");
		controller.setConnected(true);
		controller.unlockController();
	}
	
	/**
	 * Handles the piece inventory selection event.
	 *
	 * @param obj the data associated with the event, representing the selected {@link Animal}.
	 */
	private void handlePieceInventory(Object obj){
		log("Handling piece inventory event.");
		
		Animal animal = (Animal) obj;
		controller.selectFromInventory(animal);
	}
	
	/**
	 * Handles the nickname setting event.
	 *
	 * @param obj the data associated with the event, representing the nickname to be set.
	 */
	private void handleNickname(Object obj){
		log("Handling nickname event.");
		String nickname = (String) obj;
		
		log("Setting nickname: ", nickname);
		controller.setNickname(nickname);
	}
	
	/**
	 * Handles the cell clicked event.
	 * <p>
	 * This method determines the action to perform based on whether the clicked cell is highlighted.
	 * Highlighted cells trigger a piece placement logic, while non-highlighted cells trigger a selection logic.
	 * </p>
	 *
	 * @param obj the data associated with the event, encapsulated in a {@link CellClickedInfo} object.
	 */
	private void handleCellClicked(Object obj){
		log("Handling cell clicked event.");
		
		CellClickedInfo info = (CellClickedInfo) obj;
		
		int[] coos = new int[]{info.getX(), info.getY()};
		
		/*
		 * For highlighted cells, the placement logic is followed.
		 * For non-highlighted cells, the selection logic is executed.
		 */
		if(info.isHighlighted())
			controller.placeThePiece(coos);
		else
			controller.selectFromHive(coos);
	}
	
	/**
	 * Handles the skipped turn event.
	 * <p>
	 * Informs the controller to skip the current turn.
	 * </p>
	 */
	private void handleSkipped(){
		log("Handling skipped event.");
		controller.skipTheTurn();
	}
	
	/**
	 * Handles the resize event.
	 * <p>
	 * Currently just does a log.
	 * </p>
	 */
	private void handleResize(){
		log("Handling resize event.");
	}
	
	/**
	 * Handles the deselection event.
	 * <p>
	 * Informs the controller to deselect the currently selected piece.
	 * </p>
	 */
	private void handleDeselection(){
		log("Handling deselection event.");
		controller.deselectPiece();
	}
	
	/**
	 * Handles the application closing event.
	 * <p>
	 * Signals the controller to perform closing operations, such as releasing resources.
	 * </p>
	 */
	private void handleClosing(){
		log("Handling closing event.");
		controller.close();
	}
}