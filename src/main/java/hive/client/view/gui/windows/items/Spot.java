package hive.client.view.gui.windows.items;

import hive.client.ClientGame;
import hive.client.controller.events.dataType.CellClickedInfo;
import hive.client.view.gui.tools.ImagesStore;
import hive.commons.events.Event;
import hive.commons.events.EventsHandler;
import hive.model.Piece;
import javafx.geometry.Pos;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;

import java.util.List;

import static hive.client.controller.events.ClientEvent.CELL_CLICKED;
import static hive.client.view.console.Logger.log;
import static hive.commons.Utils.formatName;

public class Spot extends StackPane {
	private final int x;
	private final int y;
	
	private Piece piece;
	private ClientGame gameData;
	private int firstY;
	private boolean toHighlight;
	private boolean alreadyHighlighted;
	private boolean isShowing;

	public static final int SIZE = 90;
	private static final float RESIZING_FACTOR = 0.85F;

	public Spot(int x, int y){
		this.x = x;
		this.y = y;
		
		setPrefSize(SIZE, SIZE);
		setMinSize(SIZE, SIZE);
		setMaxSize(SIZE, SIZE);
		
		setAlignment(Pos.CENTER);
		
		setOnMouseClicked(_ -> onClick());
		clear();
	}
	
	// Getters / Setters //
	
	public int getX(){
		return x;
	}
	
	public int getY(){
		return y;
	}
	
	/**
	 * Sets the first Y-coordinate, which is required for calculating the coordinates to display.
	 * <p>
	 * The first Y-coordinate is determined externally and passed to this method.
	 * This value is essential for proper computation of the coordinates shown in the application.
	 * </p>
	 *
	 * @param y the initial Y-coordinate to set.
	 */
	public void setFirstY(int y){
		firstY = y;
	}
	
	/**
	 * Calculates the virtual X-coordinate on the Hive grid that this spot should display.
	 * <p>
	 * The X-coordinate is adjusted based on the current Y-coordinate and the initial Y-coordinate (`firstY`).
	 * This adjustment ensures the proper alignment of the spot within the hexagonal grid structure of the Hive.
	 * </p>
	 * <p>
	 * Note that the Y-coordinate of the spot remains identical to the Y-coordinate in the Hive grid.
	 * </p>
	 *
	 * @return the calculated virtual X-coordinate for this spot.
	 */
	public int findVirtualX(){
		return x - (y - firstY) / 2;
	}
	
	public void setGameData(ClientGame game){
		gameData = game;
	}
	
	/**
	 * Marks this spot to be highlighted or not on the next refresh.
	 */
	public void setHighlight(boolean toHighlight){
		this.toHighlight = toHighlight;
	}
	
	// Functionalities //
	
	/**
	 * Resets the cell to its initial state by removing all visual elements,
	 * clearing any assigned piece, and disabling the highlighted status.
	 */
	public void clear(){
		this.getChildren().clear();
		piece = null;
		toHighlight = false;
		alreadyHighlighted = false;
		isShowing = false;
	}
	
	/**
	 * Updates the image displayed by this spot to match its correct state.
	 *
	 * <p>
	 * This method performs the following steps:
	 * </p>
	 * <ol>
	 *   <li>Checks if the current state of the spot matches what is already displayed; if so, no changes are made.</li>
	 *   <li>Updates the state of the spot if necessary.</li>
	 *   <li>Refreshes the display based on the new state, choosing between:
	 *     <ul>
	 *       <li>Empty cell without highlight</li>
	 *       <li>Empty cell with highlight</li>
	 *       <li>Cell with a piece without highlight</li>
	 *       <li>Cell with a piece with highlight</li>
	 *     </ul>
	 *   </li>
	 * </ol>
	 */
	public void refreshImage(){
		// Retrieve the top piece from the Hive
		Piece newPiece = gameData.getHive().getTopPiece(findVirtualX(), y);
		
		// Skip updates if the current state is already correct
		if(
			isShowing &&
				Piece.equals(piece, newPiece) &&
				toHighlight == alreadyHighlighted
		) return;
		
		// Update the state
		piece = newPiece;
		isShowing = true;
		
		// Clear any existing images
		this.getChildren().clear();
		
		if(toHighlight){
			if(piece == null){
				// Show pure highlight for an empty cell
				showPureHighlight();
			}else{
				// Show the piece with a transparent overlay
				showPiece();
				showShadowHighlight();
			}
			alreadyHighlighted = true;
		}else{
			// Show the appropriate state without highlight
			if(piece == null)
				showEmpty();
			else
				showPiece();
			alreadyHighlighted = false;
		}
	}
	
	/**
	 * Displays an empty cell by adding the corresponding image.
	 */
	private void showEmpty(){
		ImageView pieceImage = getEmptyCellImage();
		this.getChildren().add(pieceImage);
	}
	
	/**
	 * Displays the piece in the cell by adding the appropriate image.
	 */
	private void showPiece(){
		boolean reduce = false;
		
		if(piece != null)
			if(piece.getZ() > 0){
				reduce = true;
				showEmpty();
			}
		
		ImageView pieceImage = getPieceImage(reduce);
		this.getChildren().add(pieceImage);
	}
	
	/**
	 * Displays a pure highlight for the cell by adding the highlight image.
	 */
	private void showPureHighlight(){
		ImageView image = getHighlightImage();
		this.getChildren().add(image);
	}
	
	/**
	 * Displays a semi-transparent highlight for the cell.
	 */
	private void showShadowHighlight(){
		ImageView image = getHighlightImage();
		image.setOpacity(0.5);
		this.getChildren().add(image);
	}
	
	/**
	 * Returns the image representation of the piece in the cell.
	 * If no piece exists, returns the image of an empty cell.
	 */
	private ImageView getPieceImage(boolean reduce){
		if(piece == null)
			return getEmptyCellImage();
		
		ImageView image = new ImageView(
			ImagesStore.getPiece(piece.getAnimal(), piece.getColor())
		);
		
		float size = reduce ? (SIZE * RESIZING_FACTOR) : SIZE;
		
		image.setFitHeight(size);
		image.setFitWidth(size);
		
		Tooltip tooltip = new Tooltip(getDescription());
		tooltip.setFont(Font.font("Arial", 22));
		Tooltip.install(image, tooltip);
		
		return image;
	}
	
	/**
	 * Returns the image for an empty cell.
	 */
	private ImageView getEmptyCellImage(){
		ImageView image = new ImageView(
			ImagesStore.getEmptyHexagon()
		);
		
		image.setFitHeight(SIZE);
		image.setFitWidth(SIZE);
		
		return image;
	}
	
	/**
	 * Returns the image for a highlighted cell.
	 */
	private ImageView getHighlightImage(){
		ImageView image = new ImageView(
			ImagesStore.getHighlightedHexagon()
		);
		
		image.setFitHeight(SIZE);
		image.setFitWidth(SIZE);
		
		return image;
	}
	
	/**
	 * Generates a textual description of the cell based on its current state.
	 * <p>
	 * If the cell contains a piece, the description includes the color and type of the piece.
	 * If the cell is empty, it returns either "Highlighted Cell" (if highlighted) or "Empty Cell".
	 * If multiple pieces are stacked on top of each other, where the N-th piece is the topmost,
	 * the description will show "PieceN > Piece[N-1] > ...".
	 * </p>
	 *
	 * @return a string describing the cell's state
	 */
	private String getDescription(){
		if(piece == null)
			return toHighlight ? "Highlighted Cell" : "Empty Cell";
		
		// If the stack contains only this piece, avoid further steps and return the description of a single piece.
		if(piece.getZ() == 0)
			return getPieceDescription(piece);
		
		// Construct the description for the stack.
		List<Piece> stack = gameData.getHive().getStack(piece.getX(), piece.getY());
		
		StringBuilder description = new StringBuilder();
		boolean first = true;
		
		for(Piece p : stack){
			if(!first)
				description.insert(0, " > ");
			first = false;
			
			description.insert(0, getPieceDescription(p));
		}
		
		return description.toString();
	}
	
	/**
	 * Returns a textual description of a given piece.
	 *
	 * <p>
	 * If the piece is `null`, it returns an empty string. Otherwise, it constructs the description
	 * by formatting the color and animal name of the piece.
	 * </p>
	 *
	 * @param piece the piece whose description is to be generated
	 * @return a string describing the piece's attributes
	 */
	private String getPieceDescription(Piece piece){
		if(piece == null)
			return "";
		return formatName(piece.getColor().name()) + " " + formatName(piece.getAnimal().name());
	}
	
	// Actions //
	
	/**
	 * Handles the click event on the cell.
	 * <p>
	 * When the cell is clicked, it calls an event containing relevant information about the cell
	 * (such as coordinates, piece, and highlight status),
	 * and triggers the appropriate event handler to process the click.
	 */
	private void onClick(){
		log("Clicked: {X: " + findVirtualX() + ", Y: " + y + "}");
		
		// Create and populate an object to store information about the cell click
		CellClickedInfo info = new CellClickedInfo();
		
		info.setX(findVirtualX());
		info.setY(y);
		info.setPiece(piece);
		info.setHighlighted(toHighlight);
		
		// Trigger the event handler with a new event of type CELL_CLICKED
		EventsHandler
			.getInstance()
			.handle(new Event(CELL_CLICKED.code, info));
	}
}