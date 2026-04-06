package hive.commons;

import org.json.JSONObject;

public class Message {
	private final String type;
	private final JSONObject body;
	private int id; // ID of the player sent this message
	private int sequenceNumber; // Number that identify the message
	
	// Constructors //
	
	public Message(JSONObject message){
		type = message.has("type") ? message.getString("type") : null;
		body = message.has("body") ? message.getJSONObject("body") : null;
		id = message.has("id") ? message.getInt("id") : -1;
		sequenceNumber = message.has("sequenceNumber") ? message.getInt("sequenceNumber") : -1;
	}
	
	public Message(String type, JSONObject body){
		this.type = type;
		this.body = body;
	}
	
	public Message(String type){
		this.type = type;
		this.body = null;
	}
	
	// Getters / Setters //
	
	public String getType(){
		return type;
	}
	
	public JSONObject getBody(){
		return body;
	}
	
	public int getId(){
		return id;
	}
	
	public void setSequenceNumber(int sequenceNumber){
		this.sequenceNumber = sequenceNumber;
	}
	
	public int getSequenceNumber(){
		return sequenceNumber;
	}
}