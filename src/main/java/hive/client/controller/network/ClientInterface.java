package hive.client.controller.network;

import hive.commons.events.Event;
import hive.commons.events.EventsHandler;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import static hive.client.controller.events.ClientEvent.*;
import static hive.client.view.console.Logger.log;
import static hive.commons.Config.PING_SENDER_TIME;

public final class ClientInterface extends Thread {
	private PrintWriter output;
	private BufferedReader input;
	
	private final String serverIP;
	private final int port;
	private final ClientMessageManager messageManager;
	
	private boolean active;
	private int sequenceNumber;
	
	private final Thread pingSender;
	
	public ClientInterface(ClientMessageManager mm, String ip, int p){
		pingSender = new Thread(this::sendPing);
		messageManager = mm;
		serverIP = ip;
		port = p;
		sequenceNumber = 0;
		active = true;
	}
	
	public int getSequenceNumber(){
		return sequenceNumber;
	}
	
	@Override
	public void run(){
		try(Socket s = new Socket(serverIP, port)){
			log("Connected with the server - IP = " + serverIP + ", port = " + port);
			
			// Triggering the event for a successful connection to the server.
			EventsHandler.getInstance().handle(new Event(CONNECTED.code));
			
			// Initialize input and output streams for communication with the server.
			input = new BufferedReader(new InputStreamReader(s.getInputStream()));
			output = new PrintWriter(s.getOutputStream(), true);
			
			// Start sending periodic ping messages to the server.
			pingSender.start();
			
			// Main loop to handle incoming messages from the server.
			while(!isInterrupted()){
				JSONObject received = new JSONObject(input.readLine());
				log("Received from the server: ", received);
				messageManager.manage(received);
			}
		}catch(Exception e){
			log("Fatal Error: ", e.getMessage());
			
			// Error message that is contained in the exception for a refused connection.
			String refused = "Connection refused: connect";
			
			// Handle the specific case of a refused connection by triggering the corresponding event.
			if(e.getMessage().equals(refused)){
				log("Unable to connect to the server.");
				
				EventsHandler.getInstance()
					.handle(new Event(SERVER_UNREACHABLE.code));
				
				active = false;
				return;
			}
			
			// Handle the case of a disconnection after a successful connection.
			// The error is triggered only if the communication is still considered active; otherwise, the session is considered properly closed.
			if(active){
				active = false;
				
				EventsHandler.getInstance()
					.handle(new Event(NETWORK_ERROR.code));
				
				throw new RuntimeException(e);
			}
		}
	}

	/**
	 * Send a message to the server
	 */
	public void sendMessage(JSONObject message){
		addSequenceNumberToMessage(message);
		
		log("Send to the server: " + message);
		output.println(message);
	}
	
	/**
	 * Add the sequence number to the message and advance it, this is used to track better the message
	 */
	private void addSequenceNumberToMessage(JSONObject message){
		sequenceNumber++;
		message.put("sequenceNumber", sequenceNumber);
	}
	
	/**
	 * Close the connection with the server
	 */
	public void shutDown(){
		try{
			active = false;
			pingSender.interrupt();
			
			if(output != null) output.close();
			if(input != null) input.close();
		}catch(IOException e){
			log("Error while closing connection: " + e.getMessage());
		}
		
		log("The connection is closed");
	}
	
	/**
	 * This method is invoked by the Thread pingSender to send a ping to the server periodically.
	 */
	private void sendPing(){
		try{
			while(active){
				// If the thread or pingSender is interrupted, terminate the method.
				if(this.isInterrupted() || pingSender.isInterrupted())
					return;
				
				// Send a ping message to the server.
				output.println(messageManager.generatePing());
				
				// This log is used for debugging but may cause spam. Remove temporarily if needed.
				// log("Ping sent");
				
				// Wait for the defined ping interval before sending the next ping.
				sleep(PING_SENDER_TIME);
			}
		}catch(InterruptedException _){
			// Handle interruption gracefully.
		}finally{
			// Log the closure of the ping sender.
			log("Closing Ping Sender");
		}
	}
}