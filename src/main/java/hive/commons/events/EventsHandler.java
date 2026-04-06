package hive.commons.events;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Abstract class for handling events using the Singleton pattern.
 * Subclasses must implement the specific event handling logic.
 */
public abstract class EventsHandler {
	// Lock object to ensure thread safety
	private static final Object lock = new Object();
	
	// Singleton instance of EventsHandler
	private static EventsHandler instance;
	
	// Map to store event types and their corresponding listeners
	private static Map<String, List<EventListener>> listeners;
	
	/**
	 * Private constructor to enforce the Singleton pattern.
	 */
	protected EventsHandler(){
	}
	
	/**
	 * Adds an EventListener to the list of listeners for a specific event type.
	 * If the event type doesn't exist, it creates a new list and adds the listener to it.
	 *
	 * @param eventType the type of event to listen to
	 * @param listener  the EventListener to add
	 */
	public void addListener(String eventType, EventListener listener){
		if(listeners == null)
			return;
		
		synchronized(lock){
			if(listeners.containsKey(eventType)){
				listeners.get(eventType).add(listener);
			}else{
				List<EventListener> list = new LinkedList<>();
				list.add(listener);
				listeners.put(eventType, list);
			}
		}
	}
	
	/**
	 * Removes an EventListener from the list of listeners for a specific event type.
	 * If no listeners are left for that event type, it removes the event type from the map.
	 *
	 * @param eventType the type of event to remove the listener from
	 * @param listener  the EventListener to remove
	 */
	public void removeListener(String eventType, EventListener listener){
		if(listeners == null)
			return;
		
		synchronized(lock){
			if(!listeners.containsKey(eventType))
				return;
			
			List<EventListener> list = listeners.get(eventType);
			list.remove(listener);
			
			if(list.isEmpty())
				listeners.remove(eventType);
		}
	}
	
	/**
	 * Updates all listeners for a specific event type by calling their `callEvent` method.
	 *
	 * @param event the event to notify the listeners about
	 */
	protected void updateAllListeners(Event event){
		if(listeners == null || !listeners.containsKey(event.getCode()))
			return;
		
		List<EventListener> list = listeners.get(event.getCode());
		
		if(list != null)
			for(EventListener listener : list)
				listener.callEvent(event);
	}
	
	/**
	 * Configures the Singleton instance with a specific implementation of EventsHandler.
	 * This method sets the instance and initializes the listeners map.
	 *
	 * @param handler the specific EventsHandler implementation to set as the Singleton instance
	 */
	public static void configInstance(EventsHandler handler){
		instance = handler;
		listeners = new HashMap<>();
	}
	
	/**
	 * Retrieves the Singleton instance of EventsHandler.
	 *
	 * @return the current instance of EventsHandler
	 */
	public static EventsHandler getInstance(){
		return instance;
	}
	
	/**
	 * Abstract method for handling events.
	 * This method must be implemented by specific subclasses to define custom event handling logic.
	 *
	 * @param e the event to handle
	 */
	public abstract void handle(Event e);
}