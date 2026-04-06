package hive.server.controller;

import hive.server.controller.network.ServerInterface;

import java.net.BindException;

import static hive.client.view.console.Printer.println;
import static hive.commons.Config.DEFAULT_SERVER_PORT;

/**
 * This class is responsible for launching the server.
 * It provides methods to initiate the server using the specified or default port.
 * The server is launched in a loop that continues indefinitely until successful.
 */
public class ServerLauncher {
	
	/**
	 * Starts the server using the default port (defined by {@link hive.commons.Config#DEFAULT_SERVER_PORT}).
	 * It uses a new instance of {@link ServerController} to manage server operations.
	 * The server will continue to attempt to start if it fails.
	 */
	public static void start(){
		start(new ServerController(), DEFAULT_SERVER_PORT);
	}
	
	/**
	 * Starts the server on the specified port.
	 * It uses a new instance of {@link ServerController} to manage server operations.
	 * The server will continue to attempt to start if it fails.
	 *
	 * @param port The port number on which the server will listen.
	 */
	public static void start(int port){
		start(new ServerController(), port);
	}
	
	/**
	 * Starts the server using the specified {@link ServerController} instance and the default port.
	 * The server will continue to attempt to start if it fails.
	 *
	 * @param controller The {@link ServerController} instance used to launch the server.
	 */
	public static void start(ServerController controller){
		start(controller, DEFAULT_SERVER_PORT);
	}
	
	/**
	 * Starts the server using the specified {@link ServerController} instance and port.
	 * If the server fails to bind to the given port (e.g., due to the port being in use),
	 * it will attempt to bind to the next available port by incrementing the port number.
	 * The server will continue to attempt to start until successful.
	 *
	 * @param controller The {@link ServerController} instance used to launch the server.
	 * @param port       The port on which the server should listen.
	 */
	public static void start(ServerController controller, int port){
		do{
			try{
				// Attempt to launch the server with the specified controller and port
				ServerInterface.getServer().launch(controller, port);
			}catch(BindException e){
				// If the port is already in use, increment the port and try again
				port = 0;
			}catch(Exception e){
				println("Restarting the server due to error: " + e.getMessage());
			}

			// Create a new controller instance to reset the game state
			controller = new ServerController();
		}while(true);
	}
}