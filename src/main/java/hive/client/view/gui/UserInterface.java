package hive.client.view.gui;

import hive.client.controller.ClientController;
import hive.client.view.gui.windows.MainScene;
import hive.client.view.gui.windows.MessageWindow;
import hive.client.view.gui.windows.NicknameWindow;
import javafx.application.Platform;
import javafx.scene.Scene;

public class UserInterface {
	private Window window;
	private final Thread windowThread;
	private final MainScene mainScene;
	
	// Thread stuff
	
	public UserInterface(ClientController controller){
		// In this way the GUI will not be scaled automatically
		System.setProperty("prism.allowhidpi", "false");

		mainScene = new MainScene(controller.getGameData());
		windowThread = new Thread(() -> new Window().initialize());
	}
	
	/**
	 * Starts the graphical interface thread and initializes necessary components.
	 *
	 * <p>
	 * This method starts the thread responsible for managing the GUI, <br />
	 * It sets up the main application window and prepares it for user interaction.
	 * </p>
	 */
	public void start(){
		windowThread.start();
		window = Window.getInstance();
	}
	
	/**
	 * Waits until the GUI thread is closed.
	 * */
	public void waitThread() throws InterruptedException{
		windowThread.join();
	}
	
	// GUI stuff
	
	/**
	 * Change the scene
	 */
	public void newScene(Scene scene){
		Platform.runLater(() -> window.showScene(scene));
	}
	
	// Actions
	
	public void createMainScene(){
		newScene(mainScene.getMainScene());
	}
	
	/**
	 * Open the Nickname Window without anu error message
	 */
	public void askNickname(){
		askNickname("");
	}
	
	/**
	 * Open the Nickname Window showing a specific error message
	 */
	public void askNickname(String errorMessage){
		try{
			synchronized(NicknameWindow.requestLock){
				Platform.runLater(() -> NicknameWindow.display(errorMessage));
				NicknameWindow.requestLock.wait();
			}
		}catch(InterruptedException e){
			throw new RuntimeException(e);
		}
	}
	
	/**
	 *
	 * Open the window for a message to the user.
	 *
	 * <p>
	 * This method creates and displays a message window with the specified title, message, button text,
	 * and a flag that determines if the button should close the game or not.
	 * </p>
	 */
	public void openMessageWindow(String title, String message, String button, boolean closing){
		try{
			synchronized(MessageWindow.requestLock){
				Platform.runLater(() -> {
					MessageWindow window = new MessageWindow();
					window.setWindowName(title);
					window.setTitle(title);
					window.setSubTitle(message);
					window.setButtonText(button);
					window.letButtonCloseTheGame(closing);
					window.show();
				});
				
				// Waits until the window is closed before proceeding
				MessageWindow.requestLock.wait();
			}
		}catch(InterruptedException e){
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Opens the Game Over window with a custom message.
	 *
	 * @param message The message to display in the Game Over window.
	 */
	public void gameOver(String message){
		openMessageWindow("Game Over", message, "Close", true);
	}
	
	/**
	 * Opens the network error window with a custom message.
	 *
	 * @param message The message to display in the network error window.
	 */
	public void networkError(String message){
		openMessageWindow("Network Error", message, "Close", true);
	}
	
	/**
	 * Opens a window to inform the user that the server has too many players.
	 */
	public void tooManyPlayers(){
		openMessageWindow("You can't connect", "There are too many players", "Close", true);
	}
	
	/**
	 * Closes all windows of the user interface.
	 */
	public void close(){
		window.close();
	}
}