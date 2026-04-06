package hive.client.view.gui.windows;

import hive.client.view.gui.tools.ImagesStore;
import hive.commons.events.Event;
import hive.commons.events.EventsHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Objects;

import static hive.client.controller.events.ClientEvent.CLOSING;
import static hive.client.view.gui.tools.GUIConstants.LITTLE_WINDOW_HIGH;
import static hive.client.view.gui.tools.GUIConstants.LITTLE_WINDOW_LENGTH;

/**
 * A modal window for displaying messages to the user in the game interface.
 * <p>
 * This class uses JavaFX's `Stage` and `Scene` to create a modal window that shows various types of messages,
 * such as notifications, errors, or game status updates. It sets up UI elements like labels and buttons,
 * and configures the layout. The window blocks interaction with other windows until it is closed.
 * </p>
 */
public class MessageWindow {
	public static final Object requestLock = new Object();
	private static Stage window;
	final Label label1;
	final Label label2;
	final Button button;
	final Scene mainScene;
	
	/**
	 * Represents a window that displays a message to the user.
	 * <p>
	 * This class creates a modal window, sets up the required UI elements (labels and button),
	 * and configures the layout. The window can display different types of messages to the user,
	 * and it includes appropriate controls to close it.
	 * </p>
	 */
	public MessageWindow(){
		// Open the window
		if(Objects.isNull(window)){
			window = new Stage();
			window.initModality(Modality.APPLICATION_MODAL);
		}else{
			window.close();
		}
		
		// Initialize and configure UI elements
		label1 = new Label();
		label2 = new Label();
		button = new Button();
		
		// Configure the layout
		VBox layout = new VBox();
		layout.setAlignment(Pos.CENTER);
		layout.getChildren().addAll(label1, label2, button);
		layout.setPadding(new Insets(10));
		
		// Configure the scene
		mainScene = new Scene(layout, LITTLE_WINDOW_LENGTH, LITTLE_WINDOW_HIGH);
		window.setScene(mainScene);
		window.getIcons().add(ImagesStore.getIcon());
		
		// Configure the elements
		configLabels();
		configButton();
	}
	
	// Setters //
	
	public void setWindowName(String str){
		window.setTitle(str);
	}
	
	public void setTitle(String title){
		label1.setText(title);
	}
	
	public void setSubTitle(String subTitle){
		label2.setText(subTitle);
	}
	
	public void setButtonText(String text){
		button.setText(text);
	}
	
	// Configurations //
	
	/**
	 * Configures the styles for the labels used in the interface.
	 */
	private void configLabels(){
		label1.setStyle(
			"""
				-fx-font-weight: bold;
				-fx-font-size: 25pt;
				"""
		);
		
		label2.setStyle(
			"""
				-fx-font-weight: bold;
				-fx-font-size: 22pt;
				"""
		);
		VBox.setMargin(label2, new Insets(24, 0, 0, 0));
	}
	
	/**
	 * Configures the style for the button used in the interface.
	 */
	private void configButton(){
		button.setStyle(
			"""
				-fx-font-size: 18pt;
				"""
		);
		VBox.setMargin(button, new Insets(24, 0, 0, 0));
		letButtonCloseTheGame(false);
	}
	
	/**
	 * Determines whether the button should close the game or just the window. <br>
	 * The button action it's the same of key "enter" pressed effect
	 *
	 * @param close If true, the button closes the entire game.
	 *              If false, the button closes only the window.
	 */
	public void letButtonCloseTheGame(boolean close){
		if(close){
			window.setOnCloseRequest(_ -> closeTheGame());
			
			mainScene.setOnKeyPressed(e -> {
				if(e.getCode() == KeyCode.ENTER){
					closeTheGame();
				}
			});
			
			button.setOnAction(_ -> closeTheGame());
		}else{
			window.setOnCloseRequest(_ -> closeTheWindow());
			
			mainScene.setOnKeyPressed(e -> {
				if(e.getCode() == KeyCode.ENTER){
					closeTheWindow();
				}
			});
			
			button.setOnAction(_ -> closeTheWindow());
		}
	}
	
	/**
	 * Displays the message window after all configurations have been set.
	 */
	public void show(){
		window.show();
	}
	
	// Possible Actions //
	
	/**
	 * Closes the current window.
	 *
	 * <p>
	 * This method synchronizes the close operation to ensure thread safety. <br>
	 * It then closes the window and notifies any waiting threads.
	 * </p>
	 */
	private void closeTheWindow(){
		synchronized(requestLock){
			window.close();
			requestLock.notify();
		}
	}
	
	/**
	 * Closes the entire game.
	 *
	 * <p>
	 * This method synchronizes the close operation and triggers an event indicating that the game is closing. <br>
	 * Afterward, it closes the window and notifies any waiting threads.
	 * </p>
	 */
	private void closeTheGame(){
		synchronized(requestLock){
			// Call the event
			EventsHandler.getInstance()
				.handle(new Event(CLOSING.code));
			
			window.close();
			requestLock.notify();
		}
	}
}