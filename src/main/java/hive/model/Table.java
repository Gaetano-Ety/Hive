package hive.model;

import java.util.HashSet;
import java.util.Set;

import static hive.commons.Constants.INVALID_TABLE;

public class Table {
	private char[][] table;
	private int nCols, nRows;
	
	public Table(int nRows, int nCols){
		if(nRows < 0 || nCols < 0) throw new RuntimeException(INVALID_TABLE);
		
		this.nRows = nRows;
		this.nCols = nCols;
		
		table = new char[nRows][nCols];
		
		for(int row = 0; row < nRows; row++)
			for(int col = 0; col < nCols; col++)
				table[row][col] = ' ';
	}
	
	public Table(String tableString){
		if(!isValidTable(tableString)) throw new RuntimeException(INVALID_TABLE);
		
		String[] rows = tableString.split("/");
		
		nRows = tableString.isEmpty() ? 0 : rows.length;
		nCols = nRows > 0 ? rows[0].length() : 0;
		
		table = new char[nRows][nCols];
		
		for(int row = 0; row < nRows; row++)
			for(int col = 0; col < nCols; col++)
				table[row][col] = rows[row].charAt(col);
	}
	
	// Getters
	
	public char[][] getTable(){
		return cloneTable();
	}
	
	public int getNCols(){
		return nCols;
	}
	
	public int getNRows(){
		return nRows;
	}
	
	// My Methods
	
	/**
	 * Precondition:
	 * nRows > y
	 * nCols > x
	 */
	public void insertInTable(char letter, int x, int y){
		table[y][x] = letter;
	}
	
	/**
	 * This method removes empty rows and columns between external
	 */
	public void resizeTable(){
		removeEmptyRows(findInvalidRows());
		removeEmptyColumns(findInvalidColumns());
	}
	
	/**
	 * This method removes empty rows and columns between external
	 */
	public void resizeTable(Set<Integer> invalidRows, Set<Integer> invalidColumns){
		removeEmptyRows(invalidRows);
		removeEmptyColumns(invalidColumns);
	}
	
	public Set<Integer> findInvalidColumns(){
		// Counter of columns deleted
		Set<Integer> invalidColumns = new HashSet<>();
		
		// Invalidate the left columns
		for(int c = 0; c < nCols; c++){
			boolean isEmpty = isColumnEmpty(c);
			
			if(isEmpty)
				invalidColumns.add(c);
			else break;
		}
		
		// Invalidate the right empty columns
		for(int c = nCols - 1; c >= 0; c--){
			boolean isEmpty = isColumnEmpty(c);
			
			if(isEmpty)
				invalidColumns.add(c);
			else break;
		}
		
		return invalidColumns;
	}
	
	public Set<Integer> findInvalidRows(){
		// Index of the rows that are not valid
		Set<Integer> invalidRows = new HashSet<>();
		
		// Invalidate the up rows
		for(int idx = 0; idx < nRows; idx++){
			boolean isEmpty = isRowEmpty(idx);
			
			// If there are some character in the row, then we can stop to invalidate them
			if(isEmpty)
				invalidRows.add(idx);
			else break;
		}
		
		// Invalidate the bottom rows
		for(int idx = nRows - 1; idx >= 0; idx--){
			boolean isEmpty = isRowEmpty(idx);
			
			// If there are some character in the row, then we can stop to invalidate them
			if(isEmpty)
				invalidRows.add(idx);
			else break;
		}
		
		return invalidRows;
	}
	
	/**
	 * Removes empty columns from both the left and right sides of the table.	<br />
	 * This method processes the table by identifying and invalidating columns
	 * that consist entirely of empty spaces.									<br />
	 * Afterward, a new table is build without empty columns.
	 */
	private void removeEmptyColumns(Set<Integer> invalidColumns){
		// Rebuild the table
		
		if(nCols == 0)
			return;
		
		int newNCols = nCols - invalidColumns.size();
		char[][] newTable = new char[nRows][newNCols];
		
		for(int r = 0; r < nRows; r++)
			for(int c1 = 0, c2 = 0; c1 < nCols; c1++)
				if(!invalidColumns.contains(c1)){
					newTable[r][c2] = table[r][c1];
					c2++;
				}
		
		nCols = newNCols;
		table = newTable;
	}
	
	/**
	 * Checks if the specified column in the table is empty,
	 * meaning it consists entirely of space characters (' ').
	 *
	 * @param col the index of the column to check
	 * @return true if the column is empty (contains only spaces), false otherwise
	 */
	private boolean isColumnEmpty(int col){
		// Check if the right column is empty
		for(int row = 0; row < nRows; row++)
			if(table[row][col] != ' ')
				return false;
		
		return true;
	}
	
	/**
	 * Removes empty rows from the top and bottom of the table.
	 * The method converts the table into a 2D matrix, invalidates rows that contain only spaces,
	 * and then rebuilds the table excluding those rows.
	 */
	private void removeEmptyRows(Set<Integer> invalidRows){
		
		if(nRows == 0)
			return;
		
		// Rebuild the table skipping the invalid rows
		int newNRows = nRows - invalidRows.size();
		
		if(newNRows == 0){
			nCols = 0;
			nRows = 0;
			table = new char[0][0];
			return;
		}
		
		char[][] newTable = new char[newNRows][nCols];
		
		for(int r1 = 0, r2 = 0; r1 < nRows; r1++)
			if(!invalidRows.contains(r1)){
				System.arraycopy(table[r1], 0, newTable[r2], 0, nCols);
				r2++;
			}
		
		table = newTable;
		nRows = newNRows;
	}
	
	/**
	 * Checks if the specified row in the table is empty,
	 * meaning it consists entirely of space characters (' ').
	 *
	 * @param row the index of the row to check
	 * @return true if the row is empty (contains only spaces), false otherwise
	 */
	private boolean isRowEmpty(int row){
		for(int col = 0; col < table[row].length; col++)
			if(table[row][col] != ' ')
				return false;
		
		return true;
	}
	
	/**
	 * Validates the given table represented as a string.
	 * <p>
	 * The validation checks the following conditions:
	 * <ul>
	 *     <li>Each row is separated by a "/"</li>
	 *     <li>An empty string is considered a valid table representation.</li>
	 *     <li>Each row in the table must have the same number of columns.</li>
	 *     <li>The table must contain only alphabetic characters, spaces, and the '/' character.</li>
	 * </ul>
	 *
	 * @param table the string representation of the table to validate
	 * @return {@code true} if the table is valid; {@code false} otherwise
	 */
	public static boolean isValidTable(String table){
		// Empty String is a valid representation of a table
		if(table.isEmpty()) return true;
		
		// Each row has to be of the same size
		String[] rows = table.split("/");
		
		// The string contains only "/" <=> rows has size 0
		if(rows.length == 0) return true;
		
		// The last character must not be "/" (the split delete it eventually)
		if(table.charAt(table.length() - 1) == '/') return false;
		
		int nCols = rows[0].length();
		for(String row : rows)
			if(row.length() != nCols) return false;
		
		// The table must contain only alphabetic character, spaces and "/"
		return table.matches("^[ a-zA-Z/]*$");
	}
	
	/**
	 * The table is represented in a String where each row is separated by a '/'
	 */
	@Override
	public String toString(){
		String[] rows = new String[nRows];
		
		for(int r = 0; r < nRows; r++)
			rows[r] = new String(table[r]);
		
		return String.join("/", rows);
	}
	
	/**
	 * Create a clone of the table
	 */
	private char[][] cloneTable(){
		char[][] clone = new char[nRows][nCols];
		
		for(int r = 0; r < nRows; r++)
			System.arraycopy(table[r], 0, clone[r], 0, nCols);
		
		return clone;
	}
}