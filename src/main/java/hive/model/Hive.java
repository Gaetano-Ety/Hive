package hive.model;

import hive.model.animals.Behavior;
import hive.model.enums.Animal;
import hive.model.enums.Color;

import java.util.*;

import static hive.client.view.console.Logger.log;
import static hive.commons.Constants.*;
import static hive.commons.mapper.Mapper.stringCoordinates;
import static hive.model.enums.Color.BLACK;
import static hive.model.enums.Color.WHITE;

public class Hive {
	private final HashMap<String, Piece> hive;
	private int maxZ;
	private int maxX, minX;
	private int maxY, minY;
	
	{
		hive = new HashMap<>(MAX_PIECE_NUMBER);
	}
	
	// Constructors and restoring methods
	
	public Hive(){
	}
	
	/**
	 * This constructor is a wrapper for the constructor {@link #Hive(String, int[])} with a default offset of X = 0 and Y = 0.
	 *
	 * @param hiveString the string representation of the Hive
	 */
	public Hive(String hiveString){
		this(hiveString, new int[]{0, 0});
	}
	
	/**
	 * Constructs a Hive object by transforming the input string into the appropriate format.
	 * <p>
	 * The input string should represent a combination of valid {@link Table} objects, separated by ";" to denote distinct planes.
	 * Each character in the string will be mapped to its corresponding {@link Color} and {@link Animal},
	 * and these will be positioned within the Hive at the designated coordinates.
	 * The positioning takes into account the provided offsets.
	 * </p>
	 * <p>
	 * Blank color characters will be ignored and not added to the Hive.
	 * </p>
	 *
	 * @param hiveString the string representation of the Hive
	 * @param offsets    an array representing the X and Y offset values. The format is [offset X, offset Y],
	 *                   where offset X and offset Y indicate how much to shift the minimum X and Y coordinates, respectively.
	 *                   The Z-axis does not use an offset.
	 * @throws RuntimeException if the string contains invalid characters that do not represent
	 *                          a valid {@link Animal} or {@link Color}, or if the string does not represent a valid table.
	 */
	public Hive(String hiveString, int[] offsets){
		if(!isValidStringHive(hiveString))
			throw new RuntimeException(INVALID_HIVE);
		
		restoreHive(hiveString, offsets);
		updateStatusVariable();
	}
	
	/**
	 * Restores the Hive from the provided string representation.
	 * <p>
	 * Precondition: The hive string must be valid, as no validation is performed in this method.
	 * </p>
	 *
	 * @param hiveString the string representation of the Hive
	 */
	private void restoreHive(String hiveString, int[] offsets){
		hive.clear();
		
		int offX = offsets[0];
		int offY = offsets[1];
		
		/* Resize hive string removing the useless rows and columns */
		hiveString = resizeHiveString(hiveString);
		
		String[] planes = hiveString.split(";");
		
		for(int z = 0; z < planes.length; z++){
			Table table = new Table(planes[z]);
			
			char[][] tableMatrix = table.getTable();
			
			int nRows = tableMatrix.length;
			int nCols = nRows > 0 ? tableMatrix[0].length : 0;
			
			for(int y = 0; y < nRows; y++)
				for(int x = 0; x < nCols; x++){
					char c = tableMatrix[y][x];
					
					if(c == ' ') continue;
					Color color = Color.getFromLetter(c);
					
					Animal animal = Animal.getFromLetter(c);
					Piece piece = new Piece(x + offX, y + offY, z, color, animal);
					hive.put(piece.getCoordinatesAsString(), piece);
				}
		}
	}
	
	// Getter/Setter
	
	public int getMinX(){
		return minX;
	}
	
	public int getMinY(){
		return minY;
	}
	
	public int getMaxX(){
		return maxX;
	}
	
	public int getMaxY(){
		return maxY;
	}
	
	public Collection<Piece> getPieceCollection(){
		return hive.values();
	}
	
	// Methods to change the hive //
	
	/**
	 * Inserts the pieces into the hive from the given list.
	 *
	 * @param pieces a list of pieces to be added to the hive
	 * @see #addPieces(Piece...)
	 */
	public void addPieces(List<Piece> pieces){
		for(Piece piece : pieces)
			hive.put(piece.getCoordinatesAsString(), piece);
		
		updateStatusVariable();
	}
	
	/**
	 * Insert the pieces into the hive.				<br />
	 * Preconditions:								<br />
	 * - Each piece has to be non-void color		<br />
	 * - Each piece has to be not-null				<br />
	 * - Do not exist pieces with same coordinates
	 */
	public void addPieces(Piece... pieces){
		addPieces(Arrays.asList(pieces));
	}
	
	/**
	 * Ensures the state params of the hive are consistent. <br>
	 * If there is no piece, the settings will be all 0.
	 */
	public void updateStatusVariable(){
		maxZ = 0;
		maxX = minX = 0;
		maxY = minY = 0;
		
		if(hive.isEmpty())
			return;
		
		boolean first = true;
		
		for(Piece piece : hive.values()){
			int x = piece.getX();
			int y = piece.getY();
			int z = piece.getZ();
			
			if(first){
				maxZ = z;
				maxX = minX = x;
				maxY = minY = y;
				
				first = false;
				continue;
			}
			
			if(x < minX) minX = x;
			if(x > maxX) maxX = x;
			
			if(y < minY) minY = y;
			if(y > maxY) maxY = y;
			
			if(z > maxZ) maxZ = z;
		}
	}
	
	/**
	 * Retrieves the {@link Piece} located at the specified coordinates in the Hive.
	 * <p>
	 * This method searches through the Hive for a cell that matches the given coordinates. <br />
	 * If a matching cell is found, it is returned; otherwise, the method returns {@code null}.
	 * </p>
	 *
	 * @param x the x-coordinate of the cell to retrieve
	 * @param y the y-coordinate of the cell to retrieve
	 * @param z the z-coordinate of the cell to retrieve
	 * @return the {@link Piece} at the specified coordinates,
	 * or {@code null} if no such cell exists in the Hive
	 */
	public Piece getPiece(int x, int y, int z){
		String coordinates = stringCoordinates(x, y, z);
		return hive.get(coordinates);
	}
	
	/**
	 * Removes the {@link Piece} located at the specified coordinates in the Hive.
	 * <p>
	 * This method searches for a cell in the Hive that matches the given coordinates
	 * and removes the associated {@link Piece} if it exists. <br />
	 * If a matching cell is found, the {@link Piece} is removed and returned;
	 * otherwise, the method returns {@code null}.
	 * </p>
	 *
	 * @param x the x-coordinate of the cell to remove
	 * @param y the y-coordinate of the cell to remove
	 * @param z the z-coordinate of the cell to remove
	 */
	public void removePiece(int x, int y, int z){
		String coordinates = stringCoordinates(x, y, z);
		hive.remove(coordinates);
	}
	
	/**
	 * Returns a list of pieces located at the specified (x, y) coordinates.
	 * <p>
	 * This method collects all pieces positioned at the given coordinates in the hive.
	 *
	 * @param x The X coordinate to search for.
	 * @param y The Y coordinate to search for.
	 * @return A list of {@link Piece} objects at the specified (x, y) coordinates.
	 */
	public List<Piece> getStack(int x, int y){
		List<Piece> stack = new ArrayList<>();
		
		for(int z = 0; z <= maxZ; z++){
			Piece piece = getPiece(x, y, z);
			
			if(piece != null)
				stack.add(piece);
			else break;
		}
		
		return stack;
	}
	
	/**
	 * Retrieves the topmost piece in the stack at the specified (x, y) coordinates.
	 *
	 * @param x The X coordinate of the desired location.
	 * @param y The Y coordinate of the desired location.
	 * @return The piece with the highest Z-coordinate at (x, y), or null if no pieces are found.
	 */
	public Piece getTopPiece(int x, int y){
		List<Piece> stack = getStack(x, y);
		
		if(stack.isEmpty()) return null;
		
		// I return the last piece because I add them in asc order
		return stack.getLast();
	}
	
	// Validation Methods //
	
	/**
	 * Checks the validity of the hive structure.
	 * <p>
	 * A hive is considered valid if the following conditions are met:
	 * <ul>
	 *   <li>All pieces must be adjacent to each other.</li>
	 *   <li>Pieces in higher planes must be positioned directly above pieces
	 *       with the same X and Y coordinates in lower planes.</li>
	 * </ul>
	 * <p>
	 * An empty hive is also considered valid.
	 *
	 * @return True if the hive is valid, false otherwise.
	 */
	public boolean isValidHive(){
		// Empty hive is a valid Hive
		if(hive.isEmpty()) return true;
		
		// A list of the piece that are presents at this moment
		List<Piece> existing = new ArrayList<>(hive.values());
		
		// The hive has to be only a big cluster
		List<Piece> cluster = new ArrayList<>();
		Stack<Piece> toCheck = new Stack<>();
		List<Piece> columnStack;
		
		// I have to include in the cluster even the stacks of more pieces
		// For each stack of pieces in hive, I have to check that is a valid stack
		columnStack = getStack(existing.getFirst().getX(), existing.getFirst().getY());
		if(!isValidStack(columnStack)) return false;
		
		toCheck.addAll(columnStack);
		
		while(!toCheck.isEmpty()){
			Piece actual = toCheck.pop();
			
			// In this way I ensure to not check the same piece twice
			if(cluster.contains(actual))
				continue;
			
			// Check if this stack of piece is valid
			columnStack = getStack(actual.getX(), actual.getY());
			if(!isValidStack(columnStack))
				return false;
			
			// If this stack of piece is valid I add it to already checked list, after removed the piece I already checked
			cluster.addAll(columnStack);
			
			// I continue to add piece to the cluster jumping by near pieces
			toCheck.addAll(findNearPieces(actual));
		}
		
		// The hive is valid if the cluster I find IS the hive
		return new HashSet<>(cluster).containsAll(existing);
	}
	
	/**
	 * This method checks if a stack of pieces is valid.		<br />
	 * A stack of pieces is considered valid if and only if:
	 * <ul>
	 *   <li>The Z-coordinates of the pieces are distinct.</li>
	 *   <li>At least one piece has a Z-coordinate of 0.</li>
	 *   <li>For every Z-coordinate that is not 0, another piece in the stack has Z-coordinate of Z - 1.</li>
	 * </ul>
	 */
	public static boolean isValidStack(List<Piece> stack){
		if(stack.isEmpty()) return true;
		
		List<Integer> zetas = stack.stream()
			.map(Piece::getZ)
			.sorted()
			.toList();
		
		for(int z = 0; z < zetas.size(); z++)
			if(z != zetas.get(z)) return false;
		
		return true;
	}
	
	/**
	 * Validates if a given string represents a valid hive structure.
	 * <p>
	 * A hive is a structure that consists of multiple planes (layers) where:
	 * <ul>
	 *   <li>Each plane must be a valid table.</li>
	 *   <li>All planes must have the same size.</li>
	 *   <li>The planes are concatenated by semicolons (';'), but the string cannot end with a semicolon.</li>
	 *   <li>The string must only contain characters defined in VALID_HIVE_CHARS.</li>
	 *   <li>The upper planes cannot be floating, each stack has to be a valid stack.</li>
	 * </ul>
	 *
	 * @param stringHive The string representation of the hive.
	 * @return True if the string represents a valid hive, false otherwise.
	 */
	public static boolean isValidStringHive(String stringHive){
		// An empty string is considered a valid hive
		if(stringHive.isEmpty())
			return true;
		
		// A hive must contain only characters specified in VALID_HIVE_CHARS
		if(!stringHive.matches(VALID_HIVE_CHARS))
			return false;
		
		// A stringHive consists of planes concatenated with ";", but cannot have ";" at the end
		if(stringHive.charAt(stringHive.length() - 1) == ';')
			return false;
		
		// Split the string into planes based on the ";" separator
		String[] planes = stringHive.split(";");
		int planeSize = planes[0].length();  // Store the size of the first plane
		
		for(int z = 0; z < planes.length; z++){
			String plane = planes[z];
			
			// Each plane must be a valid table
			if(!Table.isValidTable(plane))
				return false;
			
			// All planes must have the same size
			if(plane.length() != planeSize)
				return false;
			
			// Ensure that in a multi-layered structure, all characters in planes above the base layer (z > 0)
			// are supported by a corresponding non-space character (' ') in the plane directly below.
			// For each plane:
			// - For each character in the plane that is not a space (' '),
			//   the corresponding position in the plane below must also contain the same non-space character.
			// If any non-space character in a plane lacks this support from the plane below, return false.
			if(z > 0)
				for(int c = 0; c < planeSize; c++)
					if(plane.charAt(c) != ' ' && planes[z - 1].charAt(c) == ' ')
						return false;
		}
		
		// If all conditions are met, the stringHive is valid
		return true;
	}
	
	/**
	 * Check if not exist a piece in the cell with x, y coordinates
	 */
	public boolean isCellFree(int x, int y){
		return Objects.isNull(getPiece(x, y, 0));
	}
	
	/**
	 * Check if the cell with (x, y) coordinates has some Piece as neighbors
	 */
	public boolean hasNeighbors(int x, int y){
		return !findNearPieces(x, y).isEmpty();
	}
	
	/**
	 * @return true if the hive contains no pieces
	 */
	public boolean isEmpty(){
		return hive.isEmpty();
	}
	
	/**
	 * Returns true if it is possible to slide from the cell at (startX, startY) to the cell at (targetX, targetY).
	 * <p>
	 * The implementation checks whether sliding is possible by ensuring that the number of neighboring cells
	 * shared by both the start and target cells is less than 2.
	 * </p>
	 * <p>
	 * Preconditions:
	 * <ul>
	 *   <li>(startX, startY) and (targetX, targetY) must be adjacent cells.</li>
	 *   <li>Both (startX, startY) and (targetX, targetY) must be free of pieces.</li>
	 * </ul>
	 * </p>
	 *
	 * @param targetX The X coordinate of the target cell.
	 * @param targetY The Y coordinate of the target cell.
	 * @param startX  The X coordinate of the starting cell.
	 * @param startY  The Y coordinate of the starting cell.
	 * @return True if sliding is possible, false otherwise.
	 */
	public boolean isPossibleSliding(int targetX, int targetY, int startX, int startY){
		int[] start = new int[]{startX, startY};
		int[] target = new int[]{targetX, targetY};
		
		return findSharedNeighbors(start, target).size() < 2;
	}
	
	// Methods for features //
	
	/**
	 * Finds and returns a list of pieces that are neighboring both specified cells.
	 * Each cell is represented by its x and y coordinates.
	 *
	 * @param cell1 an array of two integers representing the x and y coordinates of the first cell
	 * @param cell2 an array of two integers representing the x and y coordinates of the second cell
	 * @return a list of pieces that are neighbors to both cell1 and cell2
	 */
	public List<Piece> findSharedNeighbors(int[] cell1, int[] cell2){
		// Find neighboring pieces for each cell
		List<Piece> nearCell1 = findNearPieces(cell1[0], cell1[1]);
		List<Piece> nearCell2 = findNearPieces(cell2[0], cell2[1]);
		
		// Find the pieces shared between the two neighboring lists
		List<Piece> sharedNeighbors = new ArrayList<>();
		for(Piece piece : nearCell1)
			if(nearCell2.contains(piece)) sharedNeighbors.add(piece);
		
		return sharedNeighbors;
	}
	
	/**
	 * Finds the neighboring cells around a given hexagonal cell.
	 * <p>
	 * In a hexagonal grid, each cell has up to six adjacent cells:
	 * <ul>
	 *   <li>Left</li>
	 *   <li>Right</li>
	 *   <li>Top</li>
	 *   <li>Bottom</li>
	 *   <li>Top-right</li>
	 *   <li>Bottom-left</li>
	 * </ul>
	 * <p>
	 * Note: <br/>
	 * - The Y coordinate is inverted, meaning that smaller Y values correspond to higher vertical positions on the grid. 	<br />
	 * - If the pieces are stacked each other, the adjacent is the piece on the top.										<br />
	 *
	 * @param x The X coordinate of the current cell.
	 * @param y The Y coordinate of the current cell (inverted axis).
	 * @return A list of adjacent {@link Piece} (non-null neighbors).
	 */
	public List<Piece> findNearPieces(int x, int y){
		List<Piece> nears = new ArrayList<>();
		List<int[]> coordinates = findNearCoordinates(x, y);
		
		// Adding non-null cells to the list of neighbors
		for(int[] coordinate : coordinates){
			Piece c = getTopPiece(coordinate[0], coordinate[1]);
			
			if(c != null)
				nears.add(c);
		}
		
		return nears;
	}
	
	/**
	 * Finds the neighboring cells around the given piece in a hexagonal grid.
	 *
	 * @param piece The {@link Piece} whose neighboring cells are to be found.
	 * @return A list of adjacent {@link Piece} (non-null neighbors).
	 * @see #findNearPieces(int x, int y)
	 */
	public List<Piece> findNearPieces(Piece piece){
		int x = piece.getX();
		int y = piece.getY();
		return findNearPieces(x, y);
	}
	
	/**
	 * Finds the x, y coordinates of the available spaces where a tile of a given color can be placed.
	 * <br>
	 * The rules are as follows: <br>
	 * - A tile cannot be placed adjacent to another of a different color, except for the second tile placed. <br>
	 * - Every placed tile, except the first, must touch at least one other tile. <br>
	 * - The first tile can be placed in every coordinate - in that case the method will return null.
	 *
	 * @param color The color of the tile to be placed.
	 * @return A list of coordinates where the tile can be placed.
	 */
	public List<int[]> findPlacementOptions(Color color){
		log("Find placement options for color " + color);
		
		// If the hive is empty, the method return null because there is no way to represent EVERY coordinates
		if(hive.isEmpty())
			return null;
		
		List<int[]> placementOptions = new LinkedList<>();
		
		// This hashset is used to not include quickly the duplicates
		Set<String> presents = new HashSet<>();
		
		// If there is only one piece, the second tile can be placed anywhere adjacent to it
		if(hive.size() == 1){
			Piece piece = hive.values().iterator().next();
			return findNearCoordinates(piece.getX(), piece.getY());
		}
		
		// Find all free spaces adjacent to pieces of different colors
		
		// Collect all coordinates adjacent to other pieces
		for(Piece piece : hive.values()){
			List<int[]> adjs = findNearCoordinates(piece.getX(), piece.getY());
			
			// Add coordinates to the list if they are not already included
			for(int[] coo : adjs){
				
				// The cell must be free
				if(!isCellFree(coo[0], coo[1]))
					continue;
				
				// The cell must have no near piece of opposite color
				{
					boolean valid = true;
					for(Piece p : findNearPieces(coo[0], coo[1]))
						if(p.getColor() != color){
							valid = false;
							break;
						}
					
					if(!valid)
						continue;
				}
				
				// Use the string and the hashset to check if I already included that cell
				{
					String coos = stringCoordinates(coo[0], coo[1], 0);
					
					if(!presents.contains(coos)){
						placementOptions.add(coo);
						presents.add(coos);
					}
				}
			}
		}
		
		return placementOptions;
	}
	
	/**
	 * Generates a table representation of the specified plane (z-level) of the hive.
	 * <p>
	 * This method extracts all the pieces that belong to the specified z-plane from the hive and
	 * creates a {@link Table} object representing that plane.															<br />
	 * The table's dimensions are determined by the minimum and maximum X and Y coordinates of the hive.				<br />
	 * The pieces are then inserted into their respective positions in the table, with their letter representations.
	 * </p>
	 *
	 * @param z The z-plane (height level) for which the table representation is generated.
	 * @return A {@link Table} object representing the pieces on the specified z-plane, or an empty
	 * table if there are no pieces at that level.
	 */
	public Table getPlanAsTable(int z){
		if(hive.isEmpty())
			return new Table(0, 0);
		
		// All the piece of that plane
		List<Piece> plane = hive.values().stream()
			.filter(piece -> piece.getZ() == z)
			.toList();
		
		// Creating the string representation of the plane
		
		int nRows = maxY - minY + 1;
		int nCols = maxX - minX + 1;
		Table table = new Table(nRows, nCols);
		
		if(plane.isEmpty())
			return table;
		
		// Assigning the value
		for(Piece piece : plane)
			table.insertInTable(piece.toLetter(), piece.getX() - minX, piece.getY() - minY);
		
		return table;
	}
	
	
	/**
	 * Resizes the Hive string by removing invalid rows and columns from all planes.
	 * The first plane is used to determine which rows and columns are invalid for all planes.
	 *
	 * @param hiveString the string representation of the Hive
	 * @return a resized Hive string with invalid rows and columns removed
	 */
	private static String resizeHiveString(String hiveString){
		StringBuilder out = new StringBuilder();
		
		// Split the string into separate planes
		String[] planes = hiveString.split(";");
		
		// If there are no planes, return an empty string
		if(planes.length == 0)
			return "";
		
		Set<Integer> invalidColumns = null;
		Set<Integer> invalidRows = null;
		
		for(int z = 0; z < planes.length; z++){
			Table table = new Table(planes[z]);
			
			// The first plane determines which rows and columns are invalid for all planes
			if(z == 0){
				invalidColumns = table.findInvalidColumns();
				invalidRows = table.findInvalidRows();
			}
			
			// Once the invalid rows and columns are identified, remove them from all planes
			table.resizeTable(invalidRows, invalidColumns);
			
			// Append the resized plane, separated by a semicolon for all but the first plane
			if(z > 0)
				out.append(";");
			
			out.append(table);
		}
		
		return out.toString();
	}
	
	/**
	 * This method returns a list of possible coordinates where the piece at coordinates (x, y, z) can move.				<br />
	 * Since each piece moves differently, the Strategy pattern is used to determine the behavior of that specific piece.	<br />
	 * During this process, the piece is temporarily removed from the hive, and if its removal makes the hive invalid,
	 * an empty list will be returned.
	 * <p>
	 * The return list is a list of 3-length arrays, like the coordinates.
	 *
	 * @param x The x-coordinate of the piece.
	 * @param y The y-coordinate of the piece.
	 * @param z The z-coordinate of the piece.
	 * @return A list of possible next steps as arrays of coordinates (int[]).
	 *
	 * @throws RuntimeException if the piece does not exist.
	 */
	public List<int[]> findNextSteps(int x, int y, int z){
		Piece piece = getPiece(x, y, z);
		
		// A null piece does not exist and cannot be moved
		if(piece == null)
			throw new RuntimeException(NOT_A_PIECE);
		
		// Temporarily remove the piece from the hive
		hive.remove(piece.getCoordinatesAsString());
		
		// Check the validity of the hive after the piece has been removed
		if(!isValidHive()){
			// If is not more valid, I can re-add the piece to the hive and return an empty list (the piece can't move)
			addPieces(piece);
			return new ArrayList<>();
		}
		
		// Find the possible coordinates the piece can move to
		List<int[]> coordinates;
		Behavior behavior = piece.getBehavior();
		coordinates = behavior.findNextCells(this, piece);
		
		// Add the piece back to the hive
		addPieces(piece);
		
		return coordinates;
	}
	
	/**
	 * Return a list of possible moves of a piece.
	 *
	 * @param piece the piece that has to move
	 * @see #findNextSteps(int, int, int)
	 */
	public List<int[]> findNextSteps(Piece piece){
		return findNextSteps(piece.getX(), piece.getY(), piece.getZ());
	}
	
	/**
	 * Finds all queen pieces currently in the game.
	 *
	 * @return A list of queen pieces present in the game.
	 */
	public List<Piece> findQueens(){
		List<Piece> list = new ArrayList<>();
		for(Piece piece : hive.values())
			if(piece.getAnimal() == Animal.QUEEN)
				list.add(piece);
		
		return list;
	}
	
	/**
	 * Determines the outcome of the game based on the status of the queen pieces.
	 * <p>
	 * The method checks if either queen is surrounded by six or more pieces, indicating a win
	 * for the opposing color. The possible outcomes are:
	 * <ul>
	 *   <li><b>-1</b> - Nobody won</li>
	 *   <li><b>0</b>  - White won</li>
	 *   <li><b>1</b>  - Black won</li>
	 *   <li><b>2</b>  - It's a draw (both queens are surrounded)</li>
	 * </ul>
	 * </p>
	 *
	 * @return an integer representing the game outcome.
	 */
	public int whoWon(){
		List<Piece> queens = findQueens();
		boolean whiteWon = false;
		boolean blackWon = false;
		
		// Check if each queen is surrounded by six or more pieces
		for(Piece piece : queens)
			if(findNearPieces(piece).size() >= 6){
				if(piece.getColor() == BLACK) whiteWon = true;
				if(piece.getColor() == WHITE) blackWon = true;
			}
		
		// Determine the game outcome based on queen status
		if(whiteWon && blackWon)
			return 2;           // Both queens are surrounded -> draw
		
		if(whiteWon)
			return 0;           // Only black queen is surrounded -> white wins
		
		if(blackWon)
			return 1;           // Only white queen is surrounded -> black wins
		
		return -1;               // No queen is fully surrounded -> game continues
	}
	
	/**
	 * Converts the hive into a string representation where each z-plane (level) is represented by a valid table.
	 * <p>
	 * The string representation of the hive is constructed by concatenating the string representations
	 * of all the planes from the lowest to the highest z-plane. <br>
	 * Each table is formatted as: "&lt;row&gt;/&lt;row&gt;/...", like the {@link Table} <br>
	 * Each plane are separated by a semicolon (';').
	 * </p>
	 *
	 * @return A string representing the entire hive, with each z-plane separated by a semicolon.
	 */
	@Override
	public String toString(){
		StringBuilder hiveBuilder = new StringBuilder();
		
		for(int z = 0; z <= maxZ; z++)
			hiveBuilder
				.append(getPlanAsTable(z).toString())
				.append(";");
		
		// Deleting last ";"
		hiveBuilder.deleteCharAt(hiveBuilder.length() - 1);
		
		String out = hiveBuilder.toString();
		return resizeHiveString(out);
	}
	
	// Supports  //
	
	/**
	 * Given two-dimensional coordinates, calculate the coordinates of adjacent cells. <br />
	 * N.B.: the Y coordinate is inverted.
	 */
	public List<int[]> findNearCoordinates(int x, int y){
		return List.of(
			new int[]{x, y + 1},        // Bottom
			new int[]{x, y - 1},        // Top
			new int[]{x + 1, y},        // Right
			new int[]{x - 1, y},        // Left
			new int[]{x + 1, y - 1},    // Top-Right
			new int[]{x - 1, y + 1}    // Bottom-Left
		);
	}
}