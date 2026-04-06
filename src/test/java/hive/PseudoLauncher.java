package hive;

import hive.client.controller.ClientLauncher;
import hive.server.controller.ServerLauncher;

import static hive.commons.Config.DEFAULT_IP;

public class PseudoLauncher {
	// SERVER
	static class MyServerLauncher {
		public static void main(String[] args){
			ServerLauncher.start();
		}
	}
	
	// CLIENTS
	
	static class MyClientLauncher0 {
		public static void main(String[] args){
			ClientLauncher.start(DEFAULT_IP);
		}
	}
	
	static class MyClientLauncher1 {
		public static void main(String[] args){
			ClientLauncher.start(DEFAULT_IP);
		}
	}
	
	static class MyClientLauncher2 {
		public static void main(String[] args){
			ClientLauncher.start(DEFAULT_IP);
		}
	}
}