package hive.commons.mapper;

import hive.commons.Message;
import hive.model.entity.Game;
import hive.model.entity.Player;
import org.json.JSONArray;
import org.json.JSONObject;

import static hive.commons.Constants.COORDINATES_TEMPLATE;

/**
 * This class provides methods to map between various data representations, including converting coordinates to strings,
 * parsing coordinates from strings, and transforming game and message data into JSON format.
 */
public class Mapper {
	
	// To String //
	
	public static String stringCoordinates(int x, int y, int z){
		return COORDINATES_TEMPLATE.formatted(x, y, z);
	}
	
	// From String //
	
	public static int[] restoreCoordinates(String coordinates){
		String[] strings = coordinates
			.substring(1, coordinates.length() - 1)
			.replace(": ", "")
			.split(", ");
		
		return new int[]{
			Integer.parseInt(strings[0].substring(1)),
			Integer.parseInt(strings[1].substring(1)),
			Integer.parseInt(strings[2].substring(1))
		};
	}
	
	// To JSON //
	
	// A message
	public static JSONObject toJSON(Message message){
		JSONObject json = new JSONObject();
		json.put("sequenceNumber", message.getSequenceNumber());
		json.put("type", message.getType());
		json.put("body", message.getBody());
		return json;
	}
	
	// All game data
	public static JSONObject toJSON(Game gameData){
		JSONObject messageBody = new JSONObject();
		Player[] players = gameData.getPlayers();
		
		JSONArray nicknames = new JSONArray();
		JSONArray inventories = new JSONArray();
		
		for(Player player : players){
			if(player == null)
				continue;
			
			nicknames.put(player.getNickname());
			inventories.put(player.getInventory());
		}
		
		int[] offsets = new int[]{
			gameData.getHive().getMinX(),
			gameData.getHive().getMinY()
		};
		
		messageBody.put("status", gameData.getStatus());
		messageBody.put("hive", gameData.getHive().toString());
		messageBody.put("offsetsHive", offsets);
		messageBody.put("turn", gameData.getTurn());
		messageBody.put("passCounter", gameData.getSkipCounter());
		messageBody.put("turnCounter", gameData.getTurnCounter());
		messageBody.put("inventories", inventories);
		messageBody.put("nicknames", nicknames);
		
		return messageBody;
	}
}
