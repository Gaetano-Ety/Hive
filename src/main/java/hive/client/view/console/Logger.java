package hive.client.view.console;

import hive.model.Hive;

import java.util.List;

import static hive.client.view.console.Printer.print;
import static hive.client.view.console.Printer.println;
import static hive.commons.Config.LOGGING;

/**
 * Logger utility class for handling various types of log outputs.
 *
 * <p>
 * This class provides multiple methods to log different types of messages and objects.
 * The logging can be enabled or disabled using the `enableLogging()` method.
 * </p>
 */
public class Logger {
	// Boolean variable indicating if logging is enabled.
	// Default value can be changed as needed.
	private static boolean log = LOGGING;
	
	/**
	 * Enables or disables logging.
	 *
	 * @param enable `true` to enable logging, `false` to disable.
	 */
	public static void enableLogging(boolean enable){
		log = enable;
	}
	
	/**
	 * Logs a simple string message.
	 *
	 * @param message The message to log.
	 */
	public static void log(String message){
		if (log){
			println(message);
		}
	}
	
	/**
	 * Logs a message along with the `toString()` representation of an object.
	 *
	 * @param message The message to log.
	 * @param obj     The object to log, converted to its `toString()` representation.
	 */
	public static void log(String message, Object obj) {
		if (log) {
			print(message);
			println(obj);
		}
	}
	
	/**
	 * Logs a list of int arrays (commonly used for coordinate lists).
	 *
	 * @param message The message to log.
	 * @param list    The list of int arrays to log.
	 */
	public static void log(String message, List<int[]> list) {
		if(log){
			print(message);
			println(list);
		}
	}
	
	/**
	 * Logs a `Hive` object with its formatted output.
	 *
	 * @param message The message to log.
	 * @param hive    The `Hive` object to log.
	 */
	public static void log(String message, Hive hive){
		if(log){
			print(message);
			println(hive);
		}
	}
	
	/**
	 * Logs an array of integers.
	 *
	 * @param message The message to log.
	 * @param array   The array of integers to log.
	 */
	public static void log(String message, int[] array) {
		if (log) {
			print(message);
			println(array);
		}
	}
}