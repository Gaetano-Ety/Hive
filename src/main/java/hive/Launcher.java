package hive;

import hive.client.controller.ClientLauncher;
import hive.client.view.console.Logger;
import hive.server.controller.ServerLauncher;
import hive.server.controller.network.ServerInterface;

import static hive.commons.Config.DEFAULT_IP;
import static hive.commons.Config.DEFAULT_SERVER_PORT;

public class Launcher {
	/**
	 * Entry point of the application. Parses command-line arguments to configure the program.
	 * <p>
	 * Supported arguments:
	 * <ul>
	 *     <li><b>-ip &lt;address&gt;</b>: Specifies the IP address of the server for clients.
	 *         <ul>
	 *             <li>Default: <code>localhost</code>.</li>
	 *         </ul>
	 *     </li>
	 *     <li><b>-port &lt;number&gt;</b>: Specifies the port number to be used.
	 *         <ul>
	 *             <li>Must be an integer between <code>1</code> and <code>65535</code>.</li>
	 *             <li>Default: <code>1234</code>.</li>
	 *         </ul>
	 *     </li>
	 *     <li><b>-mode &lt;type&gt;</b>: Specifies the operating mode.
	 *         <ul>
	 *             <li>Accepted values:
	 *                 <ul>
	 *                     <li><code>server</code>: Runs the application in server mode.</li>
	 *                     <li><code>client</code> (default): Runs the application in client mode.</li>
	 *                 </ul>
	 *             </li>
	 *         </ul>
	 *     </li>
	 *     <li><b>-debug &lt;true/false&gt;</b>: Enables or disables debug mode.
	 *         <ul>
	 *             <li>Default: <code>false</code>.</li>
	 *         </ul>
	 *     </li>
	 * </ul>
	 * <p>
	 * If any parameter is invalid, the program will terminate with an error message.
	 *
	 * @param args Command-line arguments for configuring the application.
	 */
	public static void main(String[] args){
		try{
			String ip = getIp(args);
			int port = getPort(args);
			String mode = getMode(args);
			boolean debug = getDebug(args);
			
			Logger.enableLogging(debug);
			ServerInterface.setOnlineMode(true);
			
			if(mode.equals("server"))
				ServerLauncher.start(port);
			
			if(mode.equals("client"))
				ClientLauncher.start(ip, port);
			
		}catch(Exception e){
			System.out.println("Fatal Error: " + e.getMessage());
		}
	}
	
	/**
	 * Extracts the debug flag (true/false) from the given command-line arguments.
	 * If the "-debug" flag is not provided, the default value is as the configuration.
	 *
	 * @param args The array of command-line arguments.
	 * @return The extracted debug flag if specified and valid; otherwise, false.
	 * @throws RuntimeException If the "-debug" flag is followed by an invalid or missing value.
	 */
	private static boolean getDebug(String[] args){
		// Default debug value is false
		
		// Length of the arguments array
		int n = args.length;
		
		for(int i = 0; i < n; i++){
			String param = args[i];
			
			// Skip empty parameters
			if(param.isEmpty())
				continue;
			
			// Check if the current argument is the "-debug" flag
			if(args[i].equals("-debug")){
				i++;
				
				// Throw an exception if the next argument is missing or not a valid boolean
				if(i >= n || (!args[i].equalsIgnoreCase("true") && !args[i].equalsIgnoreCase("false")))
					throw new RuntimeException("Invalid Debug Value");
				
				// Parse the boolean value and return it
				return Boolean.parseBoolean(args[i]);
			}
		}
		
		// Return the default debug value if no "-debug" argument is found
		return false;
	}
	
	/**
	 * Extracts the mode ("server" or "client") from the given command-line arguments.
	 * If no valid mode is specified using the "-mode" flag, the default mode "client" is returned.
	 *
	 * @param args The array of command-line arguments.
	 * @return The extracted mode if specified and valid; otherwise, the default mode "client".
	 * @throws RuntimeException If the "-mode" flag is followed by an invalid or missing mode value.
	 */
	private static String getMode(String[] args){
		// Default mode to return if no valid mode is provided
		String mode = "client";
		
		// Length of the arguments array
		int n = args.length;
		
		// Iterate through the arguments array
		for(int i = 0; i < n; i++){
			String param = args[i];
			
			// Skip empty parameters
			if(param.isEmpty())
				continue;
			
			// Check if the current argument is the "-mode" flag
			if(args[i].equals("-mode")){
				i++;
				
				// Throw an exception if the next argument is missing or not a valid mode
				// The mode should be "server" or "client"
				if(i >= n || (!args[i].equals("server") && !args[i].equals("client")))
					throw new RuntimeException("Invalid Mode");
				
				return args[i];
			}
		}
		
		// Return the default mode if no valid "-mode" argument is found
		return mode;
	}
	
	/**
	 * Extracts the port number from the given command-line arguments.
	 * If no valid port is specified using the "-port" flag, the default as the configuration.
	 *
	 * @param args The array of command-line arguments.
	 * @return The extracted port number if specified and valid; otherwise, the default port 1234.
	 * @throws RuntimeException If the "-port" flag is followed by an invalid or missing port number.
	 */
	private static int getPort(String[] args){
		// Default port to return if no valid port is provided
		int port = DEFAULT_SERVER_PORT;
		
		int n = args.length;
		
		for(int i = 0; i < n; i++){
			String param = args[i];
			
			if(param.isEmpty())
				continue;
			
			// Check if the current argument is the "-port" flag
			if(args[i].equals("-port")){
				i++;
				
				// Validate the presence and correctness of the port number
				if(i < n && isValidPort(args[i])){
					return Integer.parseInt(args[i]);
				}else{
					// Throw an exception if the port number is invalid or missing
					throw new RuntimeException("Invalid Port");
				}
			}
		}
		
		// Return the default port number if no valid "-port" argument is found
		return port;
	}
	
	/**
	 * Extracts the IP address from the given command-line arguments.
	 * If no valid IP is specified using the "-ip" flag, the default IP  is returned.
	 *
	 * @param args The array of command-line arguments.
	 * @return The extracted IP address if specified and valid; otherwise, as the configuration.
	 * @throws RuntimeException If the "-ip" flag is followed by an invalid or missing IPv4 address.
	 */
	private static String getIp(String[] args){
		// Length of the arguments array
		int n = args.length;
		
		// Iterate through the arguments array
		for(int i = 0; i < n; i++){
			String param = args[i];
			
			// Skip empty parameters
			if(param.isEmpty())
				continue;
			
			// Check if the current argument is the "-ip" flag
			if(args[i].equals("-ip")){
				// Move to the next argument, which should be the IP address
				i++;
				
				// Validate the presence and correctness of the IP address and return it
				if(i < n && isValidIP(args[i])){
					return args[i];
				}else{
					// Throw an exception if the IP address is invalid or missing
					throw new RuntimeException("Invalid IPv4");
				}
			}
		}
		
		// Return the default IP address if no valid "-ip" argument is found
		return DEFAULT_IP;
	}
	
	/**
	 * Checks if the given string is a valid IPv4 address. <br>
	 * A valid IPv4 address consists of four decimal numbers (0-255) separated by dots. <br>
	 * "localhost" is also a valid IP.
	 *
	 * @param ip The string to validate as an IPv4 address.
	 * @return true if the input string is a valid IPv4 address, false otherwise.
	 */
	private static boolean isValidIP(String ip){
		if(ip == null || ip.isEmpty())
			return false;
		
		if(ip.equals("localhost"))
			return true;
		
		// Split the string by dots
		String[] parts = ip.split("\\.");
		
		// An IPv4 address must have exactly 4 parts
		if(parts.length != 4)
			return false;
		
		for(String part : parts){
			try{
				// Each part must be a valid integer between 0 and 255
				int number = Integer.parseInt(part);
				if(number < 0 || number > 255)
					return false;
				
				// Prevent parts like "01", "001" (leading zeros are invalid in IPv4)
				if(!part.equals(String.valueOf(number)))
					return false;
				
			}catch(NumberFormatException e){
				// Non-numeric parts are invalid
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * Checks if the given string represents a valid port number.
	 * A valid port number is an integer between 1 and 65535 inclusive.
	 *
	 * @param port The string to validate as a port number.
	 * @return true if the input string is a valid port number, false otherwise.
	 */
	private static boolean isValidPort(String port){
		try{
			int number = Integer.parseInt(port);
			
			// Check if the number is within the valid range for port numbers
			if(number >= 1 && number <= 65535)
				return true;
		}catch(NumberFormatException e){
			// Non-numeric values are not valid port numbers
			return false;
		}
		
		return false;
	}
}