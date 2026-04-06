package hive.client.view.gui.windows.items;

import hive.client.ClientGame;
import hive.client.controller.events.ClientEvent;
import hive.commons.events.Event;
import hive.commons.events.EventListener;
import hive.commons.events.EventsHandler;
import hive.commons.interfaces.Observer;
import hive.model.Hive;
import hive.model.Piece;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.*;

import static hive.client.controller.events.ClientEvent.CELL_CLICKED;
import static hive.client.controller.events.ClientEvent.RESIZE;
import static hive.client.view.console.Logger.log;
import static hive.client.view.gui.tools.GUIConstants.SHIFTING_FACTOR;
import static hive.commons.Utils.convertCoordinatesToAshSet;
import static hive.commons.mapper.Mapper.stringCoordinates;

public class GameTable extends VBox implements Observer, EventListener {
	//* Useful constants *//
	
	// Internal padding within the game grid
	private final static int PADDING = 8;
	
	// Height and width of the game grid
	private final static int HEIGHT = 875;
	private final static int WIDTH = 1150;
	
	// Minimum number of rows and columns that must appear on the game grid
	private final static int NUM_ROWS_MIN = 13;
	private final static int NUM_COLS_MIN = 13;
	
	// Minimum empty spaces that positioned pieces must leave from the edges
	private final static int NUM_OFFSET = 1;
	
	// Each row is positioned slightly below the previous one.
	// The offset depends on the SHIFTING_FACTOR and the size of the cells.
	// Additionally, a margin is added to adjust the alignment.
	private final static int SHIFT_SIZE =
		Spot.SIZE - (int) (Spot.SIZE * SHIFTING_FACTOR) + 8;
	
	// The margin between horizontal cells
	private final static int SPACE_BETWEEN_CELL = 5;
	
	//* Page elements *//
	
	private final ClientGame gameData;
	private final ScrollPane scrollPane;
	private final StackPane table;
	private final List<Spot> spots;
	
	//* Work fields *//
	
	private int firstX, firstY;
	private int nCols, nRows;
	
	public GameTable(ClientGame gameData){
		// Events that the table will listen
		EventsHandler.getInstance().addListener(RESIZE.code, this);
		EventsHandler.getInstance().addListener(CELL_CLICKED.code, this);
		
		this.gameData = gameData;
		
		table = new StackPane();
		scrollPane = new ScrollPane();
		spots = new LinkedList<>();
		
		firstX = firstY = 0;
		nCols = nRows = 0;
		
		configTable();
		configScrollPane();
		resizeAndRefresh();
	}
	
	/**
	 * Configures the general parameters of the game board - container.
	 */
	private void configTable(){
		table.setAlignment(Pos.TOP_LEFT);
		table.setPrefSize(WIDTH, HEIGHT);
		table.setPadding(new Insets(PADDING));
		table.setStyle("-fx-background-color: #F0C26D;");
	}
	
	/**
	 * Configures the general parameters of the game board - actual board.
	 */
	private void configScrollPane(){
		scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
		scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
		
		scrollPane.setPrefHeight(HEIGHT);
		scrollPane.setMaxHeight(HEIGHT);
		scrollPane.setMinHeight(HEIGHT);
		
		scrollPane.setPrefWidth(WIDTH);
		scrollPane.setMinWidth(WIDTH);
		scrollPane.setMaxWidth(WIDTH);
		
		scrollPane.setContent(table);
		
		VBox.setMargin(scrollPane, new Insets(0, 5, 0, 12));
		
		this.getChildren().add(scrollPane);
	}
	
	/**
	 * Calculates the number of columns required for the game grid display based on the hive's dimensions.
	 * <p>
	 * It returns at least the minimum required columns. Otherwise, it computes the columns needed
	 * to fit the hive, considering additional horizontal offsets for padding.
	 * <p>
	 * The result ensures the number of columns meets the minimum required value and grows as necessary.
	 *
	 * @return the calculated number of columns for the game grid.
	 */
	private int newNumCols(){
		Hive hive = gameData.getHive();
		
		// If the hive is empty, return the minimum required number of columns.
		if(hive.isEmpty())
			return NUM_COLS_MIN;
		
		// Determine the rightmost X coordinate visually displayed,
		// considering the horizontal translation of the hive (shifting right every two rows).
		// Add padding offsets for both left and right sides.
		int lastRightX = findExtremeValueRight();
		int out = (lastRightX - firstX) + NUM_OFFSET * 2;
		
		// Ensure that the number of columns is at least the minimum required.
		// Ensure the table grows.
		return Math.max(
			Math.max(out, nCols),
			NUM_COLS_MIN
		);
	}
	
	/**
	 * Determines the most extreme visual X value to represent in the hive. <br>
	 * This value may not directly correspond to the same X value in the hive due to the transformation
	 * applied to calculate the visual X value. <br>
	 * The method can either find the rightmost or leftmost extreme value based on the provided parameter.
	 *
	 * <p>
	 * Prerequisites: The 'firstY' value must be correctly set, otherwise it may not work as expected.
	 * </p>
	 *
	 * @param right A boolean indicating whether to find the rightmost (true) or leftmost (false) value.
	 * @return The most extreme visual X value in the hive.
	 */
	private int findExtremeValue(boolean right){
		// If there are no pieces in the hive, the default value for any extreme is 0
		if(gameData.getHive().isEmpty())
			return 0;
		
		// Search through all the pieces in the hive
		Collection<Piece> pieces = gameData.getHive().getPieceCollection();
		
		// The formula to find the visual X value from a piece's X in the hive is as follows:
		// ViewX = VirtualX + (VirtualY - firstY) / 2
		
		int extremeValue = 0;
		boolean first = true;
		
		for(Piece p : pieces){
			// Calculate the visual X value
			int viewX = p.getX() + ((p.getY() - firstY) / 2);
			
			// Initialize the search with the first value
			if(first){
				extremeValue = viewX;
				first = false;
				continue;
			}
			
			// From the second value onward, perform simple comparisons
			if(right){
				if(viewX > extremeValue)
					extremeValue = viewX;
			}else if(viewX < extremeValue){
				extremeValue = viewX;
			}
		}
		
		return extremeValue;
	}
	
	/**
	 * Finds the rightmost extreme X value to represent.
	 *
	 * @return The rightmost visual X value.
	 */
	private int findExtremeValueRight(){
		return findExtremeValue(true);
	}
	
	/**
	 * Finds the leftmost extreme X value to represent.
	 *
	 * @return The leftmost visual X value.
	 */
	private int findExtremeValueLeft(){
		return findExtremeValue(false);
	}
	
	/**
	 * Calculates the number of rows required for the game grid display based on the hive's dimensions.
	 * <p>
	 * It returns at least the minimum required rows. Otherwise, it computes the rows needed
	 * to cover the vertical extent of the hive, including padding and a translation factor between the
	 * hive’s Y-coordinates and the displayed rows.
	 * <p>
	 * The result ensures that the number of rows grows as needed and meets the minimum required value.
	 *
	 * @return the calculated number of rows for the game grid.
	 */
	private int newNumsRows(){
		Hive hive = gameData.getHive();
		
		// If the hive has no elements, set the number of rows to the minimum required value and exit.
		if(hive.isEmpty())
			return NUM_ROWS_MIN;
		
		int max = hive.getMaxY();
		int min = hive.getMinY();
		
		// Number of rows in the hive = (max - min + 1)
		// Offset on both sides is doubled because it applies both above and below.
		// Translation factor = The distance between the first Y of the hive and the first Y displayed.
		
		int translation = 0;
		
		if(min > firstY)
			translation = min - firstY - 1;
		
		int out = (max - min + 1) + (NUM_OFFSET * 2) + translation;
		
		// Ensure that the table grows.
		// Ensure the number of rows is at least the minimum required.
		return Math.max(
			Math.max(out, nRows),
			NUM_ROWS_MIN
		);
	}
	
	/**
	 * Updates the game table by refreshing the state of all cells.
	 * <p>
	 * This method highlights valid move options, <br>
	 * updates the visual representation of each cell, <br>
	 * and assigns the appropriate images or highlights based on the current game state and user interactions.
	 * </p>
	 *
	 * <ul>
	 * <li><strong>How highlighting works:</strong></li>
	 * <ul>
	 *   <li>Cells are highlighted only if it is the player's turn, and they have selected a piece.</li>
	 *   <li>During the first turn, the player can place their piece anywhere, so all cells are highlighted.</li>
	 *   <li>Non-highlighted cells either contain game pieces or remain empty.</li>
	 * </ul>
	 */
	public void refresh(){
		// A set to avoid duplicate highlights
		Set<String> highlightedSet = new HashSet<>();
		
		// Control variables
		boolean firstMove = gameData.isFirstMove();
		boolean showHighLight = gameData.getSelected() != null && gameData.isMyTurn();
		
		// Determine which coordinates to highlight, except for the first move (when all can be highlighted)
		if(!firstMove && showHighLight)
			highlightedSet = convertCoordinatesToAshSet(gameData.getNextMoves());
		
		// Iterate through all spots on the game board and update their state
		for(Spot spot : spots){
			int y = spot.getY();
			int x = spot.findVirtualX();
			
			boolean highlightSpot =
				// We can highlight
				showHighLight && (
					// In the first move we have to highlight every cell
					firstMove ||
						// For subsequent moves, highlight specific coordinates based on the set
						highlightedSet.contains(stringCoordinates(x, y, gameData.getFirstZ(x, y)))
				);
			
			spot.setHighlight(highlightSpot);
			spot.refreshImage();
		}
	}
	
	/**
	 * Resizes the game board to adapt to the movement of pieces.
	 * <p>
	 * This method recalculates the dimensions of the game board based on the current state of the hive, <br>
	 * adjusts the position of cells relative to the game's coordinate system, <br>
	 * and regenerates the entire board with updated alignments and margins.
	 * </p>
	 */
	private void resizeTable(){
		/*
		 * Calculate the new size of the table
		 * If these aren't change, then don't resize the table.
		 */
		int newFirstY, newFirstX;
		int newRowsNumber, newColumnsNumber;
		boolean sameStartPoint;
		
		newFirstY = Math.min(gameData.getHive().getMinY() - NUM_OFFSET, firstY);
		sameStartPoint = firstY == newFirstY;
		firstY = newFirstY;
		
		newFirstX = Math.min(findExtremeValueLeft() - NUM_OFFSET, firstX);
		sameStartPoint = sameStartPoint && firstX == newFirstX;
		firstX = newFirstX;
		
		// Calculate the new dimensions of the game board, the methods needs 'firstX' and 'firstY' already set
		newColumnsNumber = newNumCols();
		newRowsNumber = newNumsRows();
		
		// If the size is the same showed, then change nothing
		if(sameStartPoint && nCols == newColumnsNumber && nRows == newRowsNumber)
			return;
		
		// Update the status
		nCols = newColumnsNumber;
		nRows = newRowsNumber;
		
		// Clear the current game board
		spots.clear();
		table.getChildren().clear();
		
		// Define the left and right margin for each cell
		int marginCell = SPACE_BETWEEN_CELL / 2;
		
		// Build the game board row by row
		for(int y = firstY; y < (nRows + firstY); y++){
			HBox row = new HBox();
			
			// Populate each row with cells (Spot objects), initializing them with appropriate configurations
			for(int x = firstX; x < (nCols + firstX); x++){
				Spot spot = new Spot(x, y);
				spot.setFirstY(firstY);
				spot.setGameData(gameData);
				
				HBox.setMargin(spot, new Insets(0, marginCell, 0, marginCell));
				
				spots.add(spot);
				row.getChildren().add(spot);
			}
			
			int absoluteY = y - firstY;
			
			// Shift each row downward by a value calculated using the constant SHIFT_SIZE
			int marginTop = absoluteY * SHIFT_SIZE;
			
			// Odd rows must be shifted right by half a cell to align the hexagons
			int marginLeft = absoluteY % 2 == 0 ? 0 : Spot.SIZE / 2 + marginCell;
			
			StackPane.setMargin(row, new Insets(marginTop, 0, 0, marginLeft));
			
			// Add the row to the game table
			table.getChildren().add(row);
		}
	}
	
	/**
	 * This method forces a resize of the game board at the next update. <br>
	 * This ensures the minimum number of empty cells possible in the user's view.
	 */
	private void forceResize(){
		firstY = gameData.getHive().getMinY() - NUM_OFFSET - 5;
		firstX = findExtremeValue(false) - NUM_OFFSET;
		
		nRows = nCols = 0;
	}
	
	/**
	 * This method first adjusts the dimensions of the game board to reflect the current state, <br>
	 * and then updates the visual representation of the board, including highlighted cells and pieces.
	 */
	private void resizeAndRefresh(){
		log("Updating the view table");
		resizeTable();
		refresh();
	}
	
	@Override
	public void update(){
		Platform.runLater(this::resizeAndRefresh);
	}
	
	@Override
	public void callEvent(Event e){
		String code = e.getCode();
		
		if(ClientEvent.getByCode(code) == RESIZE){
			forceResize();
			update();
		}
	}
}