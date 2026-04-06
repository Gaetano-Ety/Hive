package hive.model.animals;

import hive.commons.mapper.Mapper;
import hive.model.Hive;
import hive.model.Piece;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static hive.client.view.console.Logger.log;
import static hive.commons.mapper.Mapper.stringCoordinates;

public class Ant implements Behavior {
	private Hive hive;
	
	@Override
	public List<int[]> findNextCells(Hive hive, Piece start){
		log("Start of Ant behavior");
		this.hive = hive;
		
		Set<String> possibleSteps = findSlidingCells(
			start.getX(),
			start.getY()
		);
		
		String startString = stringCoordinates(start.getX(), start.getY(), 0);
		
		log("End of Ant behavior");
		return possibleSteps
			.stream()
			.filter(x -> !Objects.equals(x, startString))
			.map(Mapper::restoreCoordinates)
			.toList();
	}
	
	/**
	 * Finds all sliding cells that can be reached from the specified free cell (x, y).
	 * <p>
	 * This method checks if the specified cell is free and has neighbors, then initializes the sliding
	 * process by adding the cell's coordinates to the sliding cells list and recursively finding all
	 * adjacent cells where sliding is possible.
	 * </p>
	 *
	 * @param x The x-coordinate of the starting cell.
	 * @param y The y-coordinate of the starting cell.
	 * @return A list of sliding cell coordinates as strings in the format indicated by {@link Mapper#stringCoordinates(int, int, int)}.
	 * @see #findSlidingCells(int[], int[], HashSet)
	 */
	private Set<String> findSlidingCells(int x, int y){
		HashSet<String> slidingCells = new HashSet<>();
		
		if(!hive.isCellFree(x, y))
			return slidingCells;
		
		if(!hive.hasNeighbors(x, y))
			return slidingCells;
		
		String coordinates = stringCoordinates(x, y, 0);
		slidingCells.add(coordinates);
		
		List<int[]> nears = hive.findNearCoordinates(x, y);
		int[] startCoordinates = new int[]{x, y};
		
		// I check for all the chain of adjacents if a piece can slide until there
		for(int[] near : nears)
			findSlidingCells(startCoordinates, near, slidingCells);
		
		return slidingCells;
	}
	
	/**
	 * Recursively finds all the cells where a piece can slide to,				<br />
	 * starting from a given cell and adds them to the list of sliding cells.
	 * <p>
	 * A cell is added to the list of sliding cells if it meets the following conditions:
	 * <ul>
	 *   <li>It is not already in the list of sliding cells;</li>
	 *   <li>It does not contain a piece;</li>
	 *   <li>It has adjacent pieces;</li>
	 *   <li>It can be reached by sliding from the previous cell.</li>
	 * </ul>
	 *
	 * @param start        The starting cell coordinates [x, y].
	 * @param target       The target cell coordinates [x, y] to check for sliding.
	 * @param slidingCells The list of cells where sliding is possible, represented as strings in the format indicated by {@link Mapper#stringCoordinates(int, int, int)}.
	 */
	private void findSlidingCells(int[] start, int[] target, HashSet<String> slidingCells){
		String coordinates = stringCoordinates(target[0], target[1], 0);
		
		/*
		 * This cell should not be added in the sliding list in the following cases:
		 * - It already belongs to the sliding list;
		 * - It contains a piece;
		 * - The cell has no adjacent pieces;
		 * - Cannot be reached sliding from the previous cell
		 */
		
		if(slidingCells.contains(coordinates)) return;
		if(!hive.isCellFree(target[0], target[1])) return;
		if(!hive.hasNeighbors(target[0], target[1])) return;
		if(!hive.isPossibleSliding(target[0], target[1], start[0], start[1])) return;
		
		slidingCells.add(coordinates);
		
		List<int[]> nears = hive.findNearCoordinates(target[0], target[1]);
		
		// I check for all the chain of adjacents if a piece can slide until there
		// The actual target become the new start and the neighbour become the new target
		for(int[] near : nears)
			findSlidingCells(target, near, slidingCells);
	}
}