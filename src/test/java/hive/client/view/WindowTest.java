package hive.client.view;


import hive.client.ClientGame;
import hive.client.controller.ClientController;
import hive.client.view.gui.UserInterface;
import hive.model.entity.Game;

import static hive.model.enums.Animal.QUEEN;
import static hive.model.enums.Color.WHITE;
import static java.lang.Thread.sleep;

public class WindowTest {
	final static String IP = "localhost";
	
	static class Start {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			userInterface.start();
			
			userInterface.waitThread();
		}
	}
	
	static class Players {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			userInterface.start();
			userInterface.askNickname();
			
			ClientGame gameData = controller.getGameData();
			String nickname = gameData.getMyNickname();
			
			if(nickname.equals("banana"))
				userInterface.askNickname("Nickname already used!");
			
			userInterface.waitThread();
		}
	}
	
	static class MainSceneTest1 {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			Game gameData = controller.getGameData();
			gameData.setHive("aaaQQQ  BBB/AAAAAAAAAAa/aaaQQQ  BBB/AAAAAAAAAAa/aaaQQQ  BBB/AAAAAAAAAAa/aaaQQQ  BBB/AAAAAAAAAAa/aaaQQQ  BBB/AAAAAAAAAAa/aaaQQQ  BBB/AAAAAAAAAAa");
			
			userInterface.start();
			userInterface.createMainScene();
			
			sleep(5000);
			
			gameData.getPlayers()[0].removeFromInventory(QUEEN);
			gameData.updateAllObservers();
			
			userInterface.waitThread();
		}
	}
	
	static class MainSceneTest2 {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			ClientGame gameData = controller.getGameData();
			gameData.setHive("");
			gameData.setNicknames(new String[]{"Pippo", "Pluto"});
			gameData.setId(0);
			
			userInterface.start();
			userInterface.createMainScene();
			
			userInterface.waitThread();
		}
	}
	
	static class MainSceneTest3 {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			Game gameData = controller.getGameData();
			gameData.setHive("AqlBm", new int[]{5, 6});
			gameData.putAPiece(new int[]{5, 5}, QUEEN, WHITE);
			
			userInterface.start();
			userInterface.createMainScene();
			
			userInterface.waitThread();
		}
	}
	
	static class MainSceneTest4 {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			Game gameData = controller.getGameData();
			gameData.setHive("  M  /AqlBm", new int[]{-5, -5});
			
			userInterface.start();
			userInterface.createMainScene();
			
			sleep(3000);
			
			gameData.putAPiece(new int[]{-6, -4}, QUEEN, WHITE);
			gameData.updateAllObservers();
			
			userInterface.waitThread();
		}
	}
	
	static class MainSceneTest5 {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			Game gameData = controller.getGameData();
			gameData.setHive("AqlBm", new int[]{5, 6});
			gameData.setNicknames(new String[]{"PippoPippoPippoPippoPippoPippoPippoPippoPippoPippoPippoPippoPippoPippoPippoPippoPippo", "Pluto"});
			gameData.putAPiece(new int[]{5, 5}, QUEEN, WHITE);
			
			userInterface.start();
			userInterface.createMainScene();
			
			userInterface.waitThread();
		}
	}
	
	static class MainSceneTest6 {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			Game gameData = controller.getGameData();
			gameData.setHive("MMmmmmmmMM", new int[]{1, 1});
			gameData.setNicknames(new String[]{"Pippo", "Pluto"});
			gameData.updateStatus();
			
			userInterface.start();
			userInterface.createMainScene();
			
			while(true){
				if(gameData.getTurn() == 1){
					gameData.nextTurn(false);
					controller.updateView();
				}
				sleep(2000);
			}
		}
	}
	
	static class EndingTest {
		public static void main(String[] args) throws InterruptedException{
			ClientController controller = new ClientController(IP);
			UserInterface userInterface = controller.getUserInterface();
			
			Game gameData = controller.getGameData();
			gameData.setHive("aaaaaaa/aaaQaaa/aaaaaaa", new int[]{0, 0});
			gameData.setNicknames(new String[]{"Pippo", "Pluto"});
			gameData.updateStatus();
			
			userInterface.start();
			controller.gameEnd();
		}
	}
	
}