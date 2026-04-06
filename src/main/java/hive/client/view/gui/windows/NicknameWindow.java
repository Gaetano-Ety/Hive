package hive.client.view.gui.windows;

import hive.client.view.gui.tools.ImagesStore;
import hive.commons.events.Event;
import hive.commons.events.EventsHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Objects;

import static hive.client.controller.events.ClientEvent.CLOSING;
import static hive.client.controller.events.ClientEvent.NICKNAME;
import static hive.client.view.console.Logger.log;
import static hive.client.view.gui.tools.GUIConstants.LITTLE_WINDOW_HIGH;
import static hive.client.view.gui.tools.GUIConstants.LITTLE_WINDOW_LENGTH;
import static hive.commons.Constants.VALID_NICKNAME_CHARS;
import static hive.commons.Utils.isEmpty;

/**
 * Represents a modal window for requesting and validating a player's nickname in the game.
 * This window allows users to enter a nickname, validates it, and triggers an event with the valid nickname.
 * It handles user interactions via key events and provides feedback for errors when the nickname doesn't meet the criteria.
 */

public class NicknameWindow {
	public static final Object requestLock = new Object();
	public static final int MAX_NICKNAME_LENGTH = 32;
	
	private static Stage window;
	final Label label1;
	final Label label2;
	final Button button;
	final TextField textField;
	final Scene mainScene;
	
	/**
	 * Represents a singleton window for requesting a player's nickname.
	 * This ensures that the same window instance is used whenever it is invoked.
	 */
	private NicknameWindow(){
		// Initialize the singleton instance of the window.
		if(Objects.isNull(window)){
			window = new Stage();
			window.initModality(Modality.APPLICATION_MODAL);
		}else window.close();
		
		// Set the title of the window.
		window.setTitle("It's Nickname time!");
		
		// Initialize the labels.
		label1 = new Label("Insert your nickname:");
		label1.setFont(Font.font(28));
		label2 = new Label();
		label2.setFont(Font.font(0));
		VBox.setMargin(label2, new Insets(20, 0, 0, 0));
		
		// Initialize the text field for nickname input.
		textField = new TextField();
		textField.setPromptText("Insert here");
		textField.setMaxSize(320, 32);
		textField.setStyle("-fx-font-size: 22px;");
		VBox.setMargin(textField, new Insets(14));
		
		// Initialize the confirmation button.
		button = new Button("Confirm");
		button.setStyle("-fx-font-size: 22px;");
		button.setOnAction(_ -> readNickname());
		VBox.setMargin(button, new Insets(12,0,0,0));

		// Set up the layout of the window.
		VBox layout = new VBox();
		layout.setAlignment(Pos.CENTER);
		layout.getChildren().addAll(label1, textField, button, label2);
		layout.setPadding(new Insets(10));
		
		// Configure the main scene.
		mainScene = new Scene(layout, LITTLE_WINDOW_LENGTH, LITTLE_WINDOW_HIGH);
		window.setScene(mainScene);
		window.getIcons().add(ImagesStore.getIcon());
		window.setResizable(false);
		
		// Handle window closure.
		window.setOnCloseRequest(_ -> hardClose());
		
		// Handle the Enter key press to confirm the nickname.
		mainScene.setOnKeyPressed(e -> {
			if(e.getCode() == KeyCode.ENTER)
				readNickname();
		});
		
		// Display the window.
		window.show();
	}
	
	/**
	 * Closes the window after triggering the closing event.
	 * The event is handled before the window is closed.
	 */
	private void hardClose(){
		synchronized(requestLock){
			EventsHandler
				.getInstance()
				.handle(new Event(CLOSING.code));
			
			window.close();
			requestLock.notify();
		}
	}
	
	/**
	 * Closes the window without triggering any event to the controller.
	 */
	private void closeWindow(){
		synchronized(requestLock){
			requestLock.notify();
		}
		
		window.close();
	}
	
	/**
	 * Updates the second label to display the given error message. <br>
	 * The label's font is set to size 12, and the window is shown.
	 *
	 * @param error The error message to be displayed.
	 */
	public void showError(String error){
		label2.setText(error);
		label2.setFont(Font.font(12));
		
		window.show();
	}
	
	/**
	 * Reads the nickname from the text field, validates it, and triggers an event with the valid nickname.
	 * If all validations pass, the event is triggered and the window is closed.
	 * <p>
	 * Validations performed:
	 * <ul>
	 *   <li>The nickname cannot be empty.</li>
	 *   <li>The nickname cannot exceed the maximum allowed length.</li>
	 *   <li>The nickname must contain only alphanumeric characters.</li>
	 * </ul>
	 */
	private void readNickname(){
		// Locking the request to ensure no other threads interfere while reading the nickname
		synchronized(requestLock){
			String readNickname = textField.getText();
			
			// Log the nickname being read
			log("Reading nickname: " + readNickname);
			
			// Validate the nickname
			// A server-side check is also performed to ensure no other players have the same nickname
			
			// Check if the nickname is empty
			if(isEmpty(readNickname)){
				showError("Nickname can't be empty!");
				return;
			}
			
			// Check if the nickname exceeds the maximum allowed length
			if(readNickname.length() > MAX_NICKNAME_LENGTH){
				showError("Nickname can't be longer than " + MAX_NICKNAME_LENGTH + " chars!");
				return;
			}
			
			// Check if the nickname contains only alphanumeric characters
			if(!isValid(readNickname)){
				showError("Nickname must contain only alphanumeric characters");
				return;
			}
			
			// Trigger the event with the valid nickname
			EventsHandler
				.getInstance()
				.handle(new Event(NICKNAME.code, readNickname));
			
			// Close the window after successfully reading and validating the nickname
			closeWindow();
		}
	}
	
	/**
	 * Creates or retrieves an instance of the NicknameWindow class
	 * and displays the window with the given error message.
	 *
	 * @param error The error message to be displayed in the window.
	 */
	public static void display(String error){
		new NicknameWindow().showError(error);
	}
	
	/**
	 * Checks if the provided nickname meets the required validation criteria.
	 * The nickname must not be empty and must match the allowed character pattern.
	 *
	 * @param nickName The nickname to be validated.
	 * @return {@code true} if the nickname is valid, {@code false} otherwise.
	 */
	private boolean isValid(String nickName){
		if(isEmpty(nickName))
			return false;
		
		return nickName.matches(VALID_NICKNAME_CHARS);
	}
}