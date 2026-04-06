package hive.client.view.gui.tools;

import hive.model.enums.Animal;
import hive.model.enums.Color;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Objects;

import static hive.client.view.gui.tools.GUIConstants.*;

/**
 * This class is responsible for loading and managing images used in the graphical user interface.
 */
public class ImagesStore {
	
	// Cached images
	private static Image icon;
	private static final HashMap<String, Image> pieces;
	private static Image corners, hexagon, highlighted;
	
	static{
		pieces = new HashMap<>(14);
	}
	
	/**
	 * Generates a key to retrieve the image from the hashmap based on the provided animal and color.
	 * The key is in the format "color/animal", where both color and animal are lowercase strings.
	 *
	 * @param animal The animal for which the image is being retrieved.
	 * @param color  The color of the animal.
	 * @return The generated key in the format "color/animal".
	 */
	private static String getPiecesKey(Animal animal, Color color){
		String a = animal.toString().toLowerCase();
		String c = color.toString().toLowerCase();
		
		return c + "/" + a;
	}
	
	/**
	 * Retrieves the image associated with a specific animal and color.
	 * If the image is not already cached, it loads it from the file system and caches it.
	 *
	 * @param animal The animal for which to retrieve the image.
	 * @param color  The color of the animal.
	 * @return The cached or newly loaded image.
	 */
	public static Image getPiece(Animal animal, Color color){
		// Generate the image key based on animal and color
		String key = getPiecesKey(animal, color);
		
		// If the image is not in the 'pieces' map, load it from the file system
		if(Objects.isNull(pieces.get(key))){
			try(InputStream input = getFile(PIECES_PATH + key + PNG)){
				// Cache the loaded image
				pieces.put(key, new Image(input));
			}catch(IOException e){
				throw new RuntimeException(e);
			}
		}
		
		// Return the cached image
		return pieces.get(key);
	}
	
	/**
	 * Retrieves the image for an empty hexagon cell.
	 *
	 * @return The cached image for an empty hexagon.
	 */
	public static Image getEmptyHexagon(){
		if(Objects.isNull(hexagon)){
			try(InputStream input = getFile(EMPTY_CELL)){
				hexagon = new Image(input);
			}catch(IOException e) {
				throw new RuntimeException(e);
			}
		}
		return hexagon;
	}
	
	/**
	 * Retrieves the image for a highlighted hexagon cell.
	 *
	 * @return The cached image for a highlighted hexagon.
	 */
	public static Image getHighlightedHexagon(){
		if(Objects.isNull(highlighted)){
			try(InputStream input = getFile(HIGHLIGHTED_CELL)) {
				highlighted = new Image(input);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		return highlighted;
	}
	
	/**
	 * Retrieves the icon image used for the application.
	 *
	 * @return The cached icon image.
	 */
	public static Image getIcon(){
		if(Objects.isNull(icon)){
			try(InputStream input = getFile(LOGO_URI)) {
				icon = new Image(input);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		return icon;
	}
	
	/**
	 * Retrieves the image for the corners of the hexagonal grid.
	 *
	 * @return The cached image for the corners.
	 */
	public static Image getCorners(){
		if(Objects.isNull(corners)){
			try(InputStream input = getFile(CORNERS_URI)){
				corners = new Image(input);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		return corners;
	}
	
	/**
	 * Finds and retrieves a file from the resources folder.
	 *
	 * @param uri The path to the file within the resources folder.
	 * @return An InputStream for reading the file.
	 */
	private static InputStream getFile(String uri) {
		return ImagesStore.class.getClassLoader().getResourceAsStream(uri);
	}
}