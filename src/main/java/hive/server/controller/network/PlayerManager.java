package hive.server.controller.network;

import hive.commons.Config;
import hive.commons.Message;
import hive.commons.interfaces.Observer;
import hive.server.controller.ServerController;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import static hive.client.view.console.Logger.log;
import static hive.commons.Config.PING_CHECKER_TIME;
import static hive.commons.Constants.*;
import static hive.commons.mapper.Mapper.toJSON;


/**
 * The PlayerManager class handles communication between the server and a remote client.
 * It manages message reception and transmission, updates the game controller as needed,
 * and monitors player connectivity using a ping checker.
 * <p>
 * It utilizes streams to read incoming messages and send responses, and continuously ensures
 * the player's connection is active by checking for pings.
 * <p>
 * This class is designed to manage each player's interaction with the server in a multithreaded environment.
 */
public class PlayerManager extends Thread implements Observer {
	private final ServerMessageManager messageManager;
	private final ServerController controller;
	private final BufferedReader input;
	private final PrintWriter output;
	private final int id;                    // Player ID
	private boolean active = true;           // Indicates whether the player is connected
	private final String threadName;
	
	private final Thread pingChecker;
	private boolean pingArrived;
	
	/**
	 * The PlayerManager class represents a thread responsible for handling communication between the server and a remote player.
	 * This class manages the reception and transmission of messages between the server and the player,
	 * and it triggers updates to the controller whenever necessary.
	 * <p>
	 * The PlayerManager reads incoming messages from the player's socket, processes them,
	 * and sends responses back to the player. <br>
	 * It also maintains a ping checker to ensure that the player's connection remains active.
	 * <p>
	 * The communication is performed through streams, and the player’s connection state is continuously monitored.
	 *
	 * @param socket     the socket through which communication with the player occurs
	 * @param playerId   the unique identifier for the player
	 * @param controller the server controller responsible for game state management
	 * @throws IOException if an error occurs while creating input/output streams
	 */
	public PlayerManager(Socket socket, int playerId, ServerController controller) throws IOException{
		// Superclass constructor sets the thread name based on the player ID.
		super(THREAD_NAME_TEMPLATE.formatted(playerId));
		threadName = THREAD_NAME_TEMPLATE.formatted(playerId);
		
		// Create input and output streams for communication with the client.
		input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
		output = new PrintWriter(socket.getOutputStream(), true);
		
		// Store the provided controller instance to manage game state.
		this.controller = controller;
		
		// Instantiate the message manager to handle server-side message processing.
		messageManager = new ServerMessageManager(controller);
		
		// Store the player ID.
		id = playerId;
		
		// Initialize the ping checker thread to monitor client connectivity.
		pingChecker = new Thread(this::checkPing);
		pingArrived = false;
	}
	
	/**
	 * Represents the thread that runs when a player connects.
	 * The thread handles reading messages from the player, passing them to the message manager,
	 * and managing errors or disconnections.
	 */
	@Override
	public void run(){
		log("Player " + id + " is connected");
		
		try{
			// If the connected player exceeds the allowed number of players, reject the connection.
			if(id >= NUMBER_OF_PLAYERS){
				log("Player " + id + " not allowed to connect");
				output.println(messageManager.generateError(NUMBER_OF_PLAYER_EXCEEDED));
				closeConnection();
				return;
			}
			
			// Start the ping checker
			pingChecker.start();
			
			// Continuously read messages from the player and process them.
			do{
				try{
					String message = input.readLine();
					
					// Handle the case where the connection is closed by the player.
					if(message == null){
						throw new RuntimeException(CLOSING_CONNECTION);
					}
					
					JSONObject received = new JSONObject(message);
					
					// Attach the player's ID to the received message for identification.
					received.put("id", id);
					
					if(received.getString("type").equals(PING_MESSAGE)){
						ping();
						continue;
					}
					
					log("Received: " + received);
					
					// Process the received message and generate a response.
					JSONObject response = messageManager.manage(received);
					sendMessage(response);
				}catch(Exception e){
					// Handle player disconnection or other errors.
					log("Player " + id + " disconnected");
					if(!active) return;
					
					log("Error in Player Manager '" + threadName + "': " + e.getMessage());
					controller.crashAPlayer(id);
					closeConnection();
				}
			}while(active);
		}catch(Exception e){
			// Handle severe errors by restarting the server.
			log("Fatal Error: " + e.getMessage());
			anomalyShutDown();
		}
	}
	
	/**
	 * Shut down the player manager alerting the client but not the controller
	 */
	private void anomalyShutDown(){
		log("Anomaly Shut Down for the Player ", id);
		sendMessage(messageManager.generateError("There was some error with the connection"));
		
		try{
			ServerInterface.getServer().closeConnection();
		}catch(IOException e){
			throw new RuntimeException(e);
		}
		
		this.interrupt();
	}
	
	/**
	 * Sends a notification to the player informing them that another player has crashed.
	 */
	public void alertCrash(){
		sendMessage(messageManager.generateError(CRASH_OF_A_PLAYER, "A player crashed"));
	}
	
	/**
	 * Close the connection with this player
	 */
	public void closeConnection(){
		try{
			active = false;
			pingChecker.interrupt();
			output.close();
			input.close();
			this.interrupt();
		}catch(Exception _){
		}
	}
	
	/**
	 * Send the update message to the player, with all the current status of the game
	 */
	@Override
	public void update(){
		if(!active)
			return;
		
		Message message = new Message(UPDATE_MESSAGE, toJSON(controller.getGameData()));
		sendMessage(toJSON(message));
	}
	
	public void sendMessage(JSONObject obj){
		output.println(obj);
	}
	
	/**
	 * This method runs as part of the `pingChecker` thread. <br
	 * It periodically checks for incoming pings from clients to ensure they are still active. <br>
	 * If a ping is not received within the expected time frame, it triggers actions
	 * to handle the absence, such as shutting down the player manager and closing the connection.
	 *
	 * @see Config#PING_CHECKER_TIME
	 */
	private void checkPing(){
		// Initial wait time, equivalent to 3 cycles of PING_CHECKER_TIME
		int waitingFor = PING_CHECKER_TIME * 3;
		
		try{
			do{
				// Wait for the specified amount of time to check for incoming pings
				sleep(waitingFor);
				// log("Checking Ping");  // Optional log to indicate ping checking (commented out)
				
				// If the playerManager thread or the pingChecker is interrupted, terminate
				if(this.isInterrupted() || pingChecker.isInterrupted())
					return;
				
				// If no ping was received within the expected time frame, handle the disconnection
				if(!pingArrived){
					log("Turn off the player manager because of absent ping");
					synchronized(controller){
						// If already inactive, terminate
						if(!active)
							return;
						
						// Notify controller to crash the player and close the connection
						controller.crashAPlayer(id);
						closeConnection();
					}
					return;
				}
				
				// Reset wait time for the next cycle
				waitingFor = PING_CHECKER_TIME;
				pingArrived = false;
			}while(true); // Infinite loop until interrupted
		}catch(InterruptedException _){
		}
	}
	
	/**
	 * Call this method when a ping message arrive
	 */
	private void ping(){
		pingArrived = true;
	}
}