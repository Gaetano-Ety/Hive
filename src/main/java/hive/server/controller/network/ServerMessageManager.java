package hive.server.controller.network;

import hive.commons.Message;
import hive.commons.interfaces.MessageManager;
import hive.model.enums.Animal;
import hive.model.enums.Color;
import hive.server.controller.ServerController;
import org.json.JSONArray;
import org.json.JSONObject;

import static hive.commons.Constants.*;
import static hive.commons.mapper.Mapper.toJSON;

public class ServerMessageManager implements MessageManager {
	private final ServerController controller;
	
	public ServerMessageManager(ServerController controller){
		this.controller = controller;
	}
	
	/**
	 * Manage the different type of messages calling they respective methods
	 */
	@Override
	public JSONObject manage(JSONObject request){
		Message message = new Message(request);
		int ack = message.getSequenceNumber();
		
		JSONObject response;
		
		try{
			switch(message.getType()){
				case NICKNAME_MESSAGE -> {
					manageNickName(message.getBody(), message.getId());
					response = generateOK();
				}
				case PLAYER_ID_MESSAGE -> {
					int id = message.getId();
					response = generateId(id);
				}
				case PLACING_MESSAGE -> {
					managePlacing(message.getBody(), message.getId());
					response = generateOK();
				}
				case MOVING_MESSAGE -> {
					manageMoving(message.getBody(), message.getId());
					response = generateOK();
				}
				case SKIP_MESSAGE -> {
					manageSkipping(message.getId());
					response = generateOK();
				}
				default -> throw new RuntimeException(INVALID_MESSAGE);
			}
		}catch(RuntimeException e){
			response = generateError(GAME_ERROR, e.getMessage());
		}
		
		response.put("sequenceNumber", ack);
		return response;
	}
	
	// Managing
	
	/**
	 * When a player sends their nickname, it simply needs to be saved.
	 */
	private void manageNickName(JSONObject requestBody, int id){
		String nickname = requestBody.getString("nickname");
		
		controller.createPlayer(nickname, Color.getById(id));
		controller.updateStatus();
		controller.checkAndStart();
	}
	
	/**
	 * Places a piece in the hive, advances the turn, and performs the usual operations after an action.
	 */
	private void managePlacing(JSONObject requestBody, int id){
		if(controller.getTurn() != id)
			return;
		
		JSONArray cooJson = requestBody.getJSONArray("coordinates");
		Animal animal = Animal.valueOf(requestBody.getString("animal"));
		
		int[] coo = new int[]{cooJson.getInt(0), cooJson.getInt(1), cooJson.getInt(2)};
		Color color = Color.getById(id);
		
		controller.putAPiece(coo, animal, color);
		controller.nextTurn(false);
		controller.updateStatus();
		controller.updatePlayers();
	}
	
	/**
	 * Moves a piece within the hive, advances the turn, and performs the usual operations after an action.
	 */
	private void manageMoving(JSONObject requestBody, int id){
		if(controller.getTurn() != id)
			return;
		
		JSONArray startJson = requestBody.getJSONArray("start");
		JSONArray endJson = requestBody.getJSONArray("end");
		
		int[] cooStart = new int[]{startJson.getInt(0), startJson.getInt(1), startJson.getInt(2)};
		int[] cooEnd = new int[]{endJson.getInt(0), endJson.getInt(1), endJson.getInt(2)};
		
		Color color = Color.getById(id);
		
		controller.moveAPiece(cooStart, cooEnd, color);
		controller.nextTurn(false);
		controller.updateStatus();
		controller.updatePlayers();
	}
	
	/**
	 * Handles the case when a player skips their turn.
	 */
	private void manageSkipping(int id){
		if(controller.getTurn() != id)
			return;
		
		controller.nextTurn(true);
		controller.updateStatus();
		controller.updatePlayers();
	}
	
	// Response type
	
	/**
	 * Generates an OK message.
	 */
	private JSONObject generateOK(){
		Message message = new Message(OK_RESPONSE, null);
		return toJSON(message);
	}
	
	/**
	 * Generates a message to send the player their ID.
	 */
	private JSONObject generateId(int id){
		JSONObject body = new JSONObject();
		body.put("id", id);
		
		Message message = new Message(PLAYER_ID_MESSAGE, body);
		return toJSON(message);
	}
	
	/**
	 * Generates an error message to send to the player.
	 */
	public JSONObject generateError(String errorMessage){
		return generateError(CONNECTION_ERROR, errorMessage);
	}
	
	public JSONObject generateError(String errorCode, String errorMessage){
		JSONObject body = new JSONObject();
		body.put("code", errorCode);
		body.put("message", errorMessage);
		
		Message message = new Message(ERROR_MESSAGE, body);
		return toJSON(message);
	}
}