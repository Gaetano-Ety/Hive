package hive.client.view.gui.windows;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;

import static hive.client.view.gui.tools.GUIConstants.WAITING_WINDOW_HIGH;
import static hive.client.view.gui.tools.GUIConstants.WAITING_WINDOW_LENGTH;

/**
 * This class represents a simple loading screen that displays a message.
 */
public class LoadingScene {
	/**
	 * Creates and returns a Scene object representing the loading screen with the specified message.
	 *
	 * @param message The message to display on the loading screen.
	 * @return A Scene object configured with the loading screen layout.
	 */
	public static Scene getLoadingScreen(String message){
		Label text = new Label(message);
		text.setFont(Font.font(28));
		
		StackPane layout = new StackPane();
		layout.getChildren().add(text);
		
		return new Scene(layout, WAITING_WINDOW_LENGTH, WAITING_WINDOW_HIGH);
	}
}