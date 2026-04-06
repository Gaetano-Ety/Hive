package hive.client.controller;

public class ClientLauncher {
	/**
	 * Starts the game controller with the default server port.
	 *
	 * <p>
	 * This method creates a new `ClientController` instance using the provided server IP
	 * and the default port, then start the controller (and the game for the user).
	 * </p>
	 *
	 * @param serverIP The IP address of the server to connect to.
	 */
	public static void start(String serverIP){
		ClientController controller = new ClientController(serverIP);
		controller.startGame();
	}
	
	/**
	 * Starts the game controller with a specific server port.
	 *
	 * <p>
	 * This method creates a new `ClientController` instance using the provided server IP
	 * and port, then start the controller (and the game for the user).
	 * </p>
	 *
	 * @param serverIP   The IP address of the server to connect to.
	 * @param serverPort The specific port of the server to connect to.
	 */
	public static void start(String serverIP, int serverPort) {
		ClientController controller = new ClientController(serverIP, serverPort);
		controller.startGame();
	}
}