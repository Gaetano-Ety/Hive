package hive.server.controller.network;

import hive.server.controller.ServerController;

import java.io.IOException;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;

import static hive.client.view.console.Logger.log;
import static hive.client.view.console.Printer.println;
import static hive.commons.Config.*;
import static hive.commons.Constants.CONNECTION_ERROR;
import static hive.commons.Utils.isEmpty;

public final class ServerInterface {
	private static ServerInterface instance;
	private ServerSocket serverSocket;
	private boolean active = false;
	private static boolean isOnline = DEFAULT_ONLINE_GAME;
	
	private ServerInterface(){
	}
	
	public static ServerInterface getServer(){
		if(Objects.isNull(instance)) instance = new ServerInterface();
		return instance;
	}
	
	public static void setOnlineMode(boolean on){
		isOnline = on;
	}
	
	/**
	 * Initializes and starts the server to handle player connections and game management.
	 *
	 * <p>This method starts the game, opens a server socket on the specified port, and
	 * continuously listens for new player connections, creating a player manager for each.</p>
	 *
	 * <p>Any IOException during player connection attempts is ignored to keep the server active.
	 * Critical errors are logged if the server encounters issues while starting.</p>
	 *
	 * @param controller the {@code ServerController} responsible for game logic and player management.
	 * @param port The port that the server opens. If not specified, a default port is used.
	 */
	public void launch(ServerController controller, int port) throws BindException{
		try{
			// Open the server socket and set server as active
			active = true;
			serverSocket = new ServerSocket(port);
			
			// Display the server IP for player connection
			println("- The server is ready -");
			String ip = getMyIP();
			port = getMyPort();
			
			if(isEmpty(ip))
				println("Unable to retrieve IP address");
			else
				println("The server IP is: " + ip + ":" + port);
			
			// Continuously listen for player connections
			do{
				try{
					Socket s = serverSocket.accept();
					controller.newPlayerManager(s);
				}catch(IOException e){
					// Ignore failed connection attempts and keep the server running
					if(active)
						log("Something happened in the connection with a user: ", e.getMessage());
				}
			}while(active);
		}catch(BindException e){
			if(active){
				println(CONNECTION_ERROR);
				println("message: " + e.getMessage());
				throw (e);
			}
		}catch(IOException e){
			if(active){
				println(CONNECTION_ERROR);
				println(e.getMessage());
			}
		}
	}
	
	public void closeConnection() throws IOException{
		// Deactivate the server and close the server socket
		active = false;
		serverSocket.close();
	}
	
	/**
	 * Retrieve the IP address of the current machine
	 *
	 * @return the machine's IP address as a String, or null if it fails
	 */
	private String getMyIP(){
		if(isOnline)
			try(Socket socket = new Socket()){
				socket.connect(new InetSocketAddress(TEST_IP_DOMAIN, 80));
				return socket.getLocalAddress().getHostAddress();
			}catch(Exception e){
				return null;
			}
		else return DEFAULT_IP;
	}
	
	/**
	 * Retrieve the IP address of the current machine
	 *
	 * @return the machine's IP address as a String, or null if it fails
	 */
	private int getMyPort(){
		return serverSocket.getLocalPort();
	}
}