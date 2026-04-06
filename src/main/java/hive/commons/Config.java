package hive.commons;


import hive.model.enums.Animal;

import java.util.List;

import static hive.model.enums.Animal.*;

/**
 * Contains various configuration settings for the game.
 * This class provides default values for game configurations and is designed to be immutable.
 */
public final class Config {
	
	// Default configurations
	
	// GAME //
	
	/**
	 * Enables or disables logging in the game (only for IntelliJ usage).
	 */
	public static final boolean LOGGING = true;
	
	/**
	 * Specifies whether the game can be played online.
	 */
	public static final boolean DEFAULT_ONLINE_GAME = false;
	
	/**
	 * Specifies the default inventory of pieces each player starts with at the beginning of a game.
	 * <p>
	 * Each player has the following pieces:
	 * <ul>
	 *     <li><b>x3</b> Ant</li>
	 *     <li><b>x3</b> Grasshopper</li>
	 *     <li><b>x2</b> Spider</li>
	 *     <li><b>x2</b> Beetle</li>
	 *     <li><b>x1</b> Mosquito</li>
	 *     <li><b>x1</b> Ladybug</li>
	 *     <li><b>x1</b> Queen</li>
	 * </ul>
	 * <p>
	 * The pieces are represented as constants of type <code>Animal</code>.
	 */
	public static final List<Animal> STARTING_INVENTORY = List.of(A, A, A, G, G, G, S, S, B, B, M, L, Q);
	
	// NETWORK //
	
	/**
	 * Domain to check the own IP
	 */
	public static final String TEST_IP_DOMAIN = "google.com";
	
	/**
	 * Default IP address for the game server.
	 */
	public static final String DEFAULT_IP = "localhost";
	
	/**
	 * Default server port for the game.
	 */
	public static final Integer DEFAULT_SERVER_PORT = 1234;
	
	/**
	 * Time elapsed between pings from the client in milliseconds *
	 */
	public static final Integer PING_SENDER_TIME = 512;
	
	/**
	 * Waiting time between ping checks by the server
	 */
	public static final Integer PING_CHECKER_TIME = 5000;
}