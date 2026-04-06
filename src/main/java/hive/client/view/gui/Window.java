package hive.client.view.gui;

import hive.client.view.gui.tools.ImagesStore;
import hive.client.view.gui.windows.LoadingScene;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

import static hive.client.view.gui.tools.GUIConstants.TITLE;

/**
 * Window class for managing the GUI application window.
 *
 * <p>
 * This class extends JavaFX's `Application` and handles the creation, initialization,
 * and management of the main application window. <br>
 * It ensures that there is only one instance of the window throughout the application lifecycle.
 * </p>
 */
public class Window extends Application {
	private static Window instance;
	private static final Object instanceLock = new Object();
	private Stage stage;
	
	/**
	 * Returns the singleton instance of the Window.
	 *
	 * <p>
	 * This method uses a synchronized block to ensure that only one instance of
	 * the Window is created and returned, waiting if necessary.
	 * </p>
	 *
	 * @return The singleton instance of the Window.
	 */
	public static Window getInstance(){
		synchronized(instanceLock){
			while(Objects.isNull(instance)){
				try{
					instanceLock.wait();
				}catch(InterruptedException e){
					System.exit(1);
				}
			}
		}
		
		return instance;
	}
	
	/**
	 * Starts the JavaFX application and sets up the initial window.
	 *
	 * <p>
	 * This method is overridden from `Application`. It initializes the window with
	 * the title, loading scene, and other configurations. The window is shown
	 * to the user when the application starts.
	 * </p>
	 *
	 * @param primaryStage The primary stage of the application.
	 * @throws Exception If an error occurs during startup.
	 */
	@Override
	public void start(Stage primaryStage) throws Exception{
		instance = this;
		
		synchronized(instanceLock){
			instanceLock.notifyAll();
		}
		
		stage = primaryStage;
		stage.setTitle(TITLE);
		stage.setScene(LoadingScene.getLoadingScreen("Waiting..."));
		stage.setResizable(false);
		stage.getIcons().add(ImagesStore.getIcon());
		stage.show();
		stage.setOnCloseRequest(_ -> System.exit(0));
	}
	
	/**
	 * Initializes the application window by launching JavaFX.
	 */
	public void initialize(){
		launch();
	}
	
	/**
	 * Switches the current scene of the window.
	 *
	 * @param scene The new scene to display.
	 */
	public void showScene(Scene scene){
		stage.setScene(scene);
	}
	
	/**
	 * Closes the application window.
	 */
	public void close(){
		Platform.runLater(() -> stage.close());
	}
}