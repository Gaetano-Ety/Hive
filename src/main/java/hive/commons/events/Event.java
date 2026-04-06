package hive.commons.events;

import java.time.Instant;

/**
 * Represents an event with a specific code, associated data, and timestamp.
 * Events are used for communication between different parts of the system, such as game actions or state changes.
 * The event captures the code that identifies the type of event, any associated data related to the event, and the exact time the event occurred.
 */
public class Event {
	private String code;
	private Object data;
	private final Instant time;
	
	public Event(){
		time = Instant.now();
	}
	
	public Event(String code){
		this.code = code;
		time = Instant.now();
	}
	
	public Event(String code, Object obj){
		this.code = code;
		this.data = obj;
		time = Instant.now();
	}
	
	public String getCode(){
		return code;
	}
	
	public Object getData(){
		return data;
	}
	
	public Instant getTime(){
		return time;
	}
	
	@Override
	public String toString(){
		return """
			Event {
			    code='%s',
			    data=%s,
			    time=%s
			}
			""".formatted(code, data, time);
	}
}