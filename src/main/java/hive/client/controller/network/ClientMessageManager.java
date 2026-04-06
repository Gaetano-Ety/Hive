package hive.client.controller.network;

import hive.client.ClientGame;
import hive.client.controller.ClientController;
import hive.commons.Message;
import hive.commons.interfaces.MessageManager;
import hive.model.Piece;
import hive.model.enums.Animal;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static hive.client.view.console.Logger.log;
import static hive.commons.Constants.*;
import static hive.commons.mapper.Mapper.toJSON;

/**
 * Manages client messages, handles communication with the server, and processes incoming and outgoing messages.
 */
public class ClientMessageManager implements MessageManager {
	
	/**
	 * The client controller to manage game logic and interactions.
	 */
	private final ClientController controller;
	
	/**
	 * Stores game-related data for the client.
	 */
	private final ClientGame gameData;
	
	/**
	 * Tracks acknowledgment numbers of successfully received messages.
	 */
	private final Set<Integer> receivedACK;
	
	/**
	 * Tracks acknowledgment numbers of messages that resulted in errors.
	 */
	private final Set<Integer> errorACK;
	
	/**
	 * Initializes the message manager with the specified client controller.
	 *
	 * @param controller the client controller.
	 */
	public ClientMessageManager(ClientController controller){
		this.controller = controller;
		this.gameData = controller.getGameData();
		
		receivedACK = new HashSet<>();
		errorACK = new HashSet<>();
	}
	
	/**
	 * Checks if the specified acknowledgment number corresponds to an error.
	 *
	 * @param ack the acknowledgment number to check.
	 * @return true if the acknowledgment corresponds to an error, false otherwise.
	 */
	public boolean wasAnError(int ack){
		return errorACK.contains(ack);
	}
	
	/**
	 * Checks if the specified acknowledgment number was previously received successfully.
	 *
	 * @param ack the acknowledgment number to check.
	 * @return true if the acknowledgment was received, false otherwise.
	 */
	public boolean wasReceived(int ack){
		return receivedACK.contains(ack);
	}
	
	/**
	 * Processes an incoming message and performs the appropriate actions based on its type.
	 *
	 * @param messageJSON the JSON object containing the message data.
	 * @return a response object if applicable, or null otherwise.
	 */
	@Override
	public JSONObject manage(JSONObject messageJSON){
		Message message = new Message(messageJSON);
		
		switch(message.getType()){
			case OK_RESPONSE -> {
				receivedACK.add(message.getSequenceNumber());
				manageOK();
			}
			case ERROR_MESSAGE -> {
				receivedACK.add(message.getSequenceNumber());
				errorACK.add(message.getSequenceNumber());
				manageError(message.getBody());
			}
			case PLAYER_ID_MESSAGE -> manageId(message.getBody());
			case UPDATE_MESSAGE -> manageUpdate(message.getBody());
			default -> throw new RuntimeException(INVALID_MESSAGE);
		}
		
		return null;
	}
	
	/**
	 * Handles the acknowledgment of a successful operation.
	 */
	private void manageOK(){
		controller.unlockController();
	}
	
	/**
	 * Processes a message containing the player's ID.
	 *
	 * @param message the JSON object containing the player's ID.
	 */
	private void manageId(JSONObject message){
		gameData.setId(message.getInt("id"));
		controller.setIdentified(true);
		controller.unlockController();
	}
	
	/**
	 * Updates the game state based on the received message.
	 *
	 * @param message the JSON object containing update data.
	 */
	private void manageUpdate(JSONObject message){
		try{
			int id = gameData.getId();
			
			String hive = message.getString("hive");
			String status = message.getString("status");
			int turn = message.getInt("turn");
			int turnCounter = message.getInt("turnCounter");
			JSONArray inventories = message.getJSONArray("inventories");
			JSONArray nicknames = message.getJSONArray("nicknames");
			JSONArray offsetsHive = message.getJSONArray("offsetsHive");
			
			List<Animal> inventory = inventories
				.getJSONArray(id)
				.toList()
				.stream()
				.map(obj -> Animal.valueOf(obj.toString()))
				.toList();
			
			String[] nicks = new String[NUMBER_OF_PLAYERS];
			nicks[0] = nicknames.getString(0);
			nicks[1] = nicknames.getString(1);
			
			int[] offsets = new int[2];
			offsets[0] = offsetsHive.getInt(0);
			offsets[1] = offsetsHive.getInt(1);
			
			gameData.setHive(hive, offsets);
			gameData.setStatus(status);
			gameData.setTurn(turn);
			gameData.setTurnCounter(turnCounter);
			gameData.setNicknames(nicks);
			gameData.getPlayer().setInventory(inventory);
			
			controller.update();
		}catch(JSONException e){
			log("Update skipped due to an error: " + e.getMessage());
		}
	}
	
	/**
	 * Handles error messages received from the server.
	 *
	 * @param message the JSON object containing error details.
	 */
	private void manageError(JSONObject message){
		String code = message.getString("code");
		String text = message.getString("message");
		
		log("Managing error: " + code);
		
		if(code.equals(CRASH_OF_A_PLAYER))
			controller.gameEnd("Your opponent left the game");
		
		if(code.equals(CONNECTION_ERROR) && text.equals(NUMBER_OF_PLAYER_EXCEEDED))
			controller.tooManyPlayers();
		
		controller.unlockController();
	}
	
	/**
	 * Generates a message to request the player's ID.
	 *
	 * @return the generated JSON message.
	 */
	public JSONObject generateID(){
		Message message = new Message(PLAYER_ID_MESSAGE, null);
		return toJSON(message);
	}
	
	/**
	 * Generates a message to set the player's nickname.
	 *
	 * @param nickname the player's nickname.
	 * @return the generated JSON message.
	 */
	public JSONObject generateNickname(String nickname){
		JSONObject body = new JSONObject();
		body.put("nickname", nickname);
		
		Message message = new Message(NICKNAME_MESSAGE, body);
		return toJSON(message);
	}
	
	/**
	 * Generates a message for placing a piece on the board.
	 *
	 * @param piece the piece to place.
	 * @return the generated JSON message.
	 */
	public JSONObject generatePlacing(Piece piece){
		JSONObject body = new JSONObject();
		
		JSONArray coos = new JSONArray();
		coos.put(0, piece.getX());
		coos.put(1, piece.getY());
		coos.put(2, piece.getZ());
		
		body.put("coordinates", coos);
		body.put("animal", piece.getAnimal().toString());
		
		Message message = new Message(PLACING_MESSAGE, body);
		return toJSON(message);
	}
	
	/**
	 * Generates a message for moving a piece.
	 *
	 * @param start the starting coordinates of the piece.
	 * @param end   the destination coordinates of the piece.
	 * @return the generated JSON message.
	 */
	public JSONObject generateMoving(int[] start, int[] end){
		JSONObject body = new JSONObject();
		
		JSONArray coo1 = new JSONArray();
		coo1.put(0, start[0]);
		coo1.put(1, start[1]);
		coo1.put(2, start[2]);
		
		JSONArray coo2 = new JSONArray();
		coo2.put(0, end[0]);
		coo2.put(1, end[1]);
		coo2.put(2, end[2]);
		
		body.put("start", coo1);
		body.put("end", coo2);
		
		Message message = new Message(MOVING_MESSAGE, body);
		return toJSON(message);
	}
	
	/**
	 * Generates a message to skip the player's turn.
	 *
	 * @return the generated JSON message.
	 */
	public JSONObject generateSkip(){
		Message message = new Message(SKIP_MESSAGE);
		return toJSON(message);
	}
	
	/**
	 * Generates a ping message to check the server connection.
	 *
	 * @return the generated JSON message.
	 */
	public JSONObject generatePing(){
		Message message = new Message(PING_MESSAGE);
		return toJSON(message);
	}
}