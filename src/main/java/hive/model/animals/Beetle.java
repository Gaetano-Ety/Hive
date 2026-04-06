package hive.model.animals;

import hive.model.Hive;
import hive.model.Piece;

import java.util.ArrayList;
import java.util.List;

import static hive.client.view.console.Logger.log;

public class Beetle implements Behavior {
	/**
	 * Method that returns the coordinates where the beetle can move from its current position. <br />
	 * The Z coordinate of the destination will be equal to the number of pieces already present
	 * at those coordinates (x, y). <br />
	 * To resolve an ambiguity in the game rules, it has been decided that the beetle can also move
	 * to cells on the same level where sliding is not allowed.
	 *
	 * @param hive  The current state of the hive.
	 * @param start The piece representing the beetle's starting position.
	 * @return A list of coordinates where the beetle can move.
	 */
	@Override
	public List<int[]> findNextCells(Hive hive, Piece start){
		log("Start of Beetle behavior");
		// Get the neighboring coordinates around the beetle's current position.
		List<int[]> neighbours = hive.findNearCoordinates(start.getX(), start.getY());
		List<int[]> possibleSpots = new ArrayList<>();
		
		for(int[] neighbour : neighbours){
			
			// The Z coordinate will be set to the number of pieces already stacked at that position.
			// If the z-coordinate is 0
			// 		The beetle can move only to positions that have neighboring pieces.
			// Otherwise, he can jump on top of the piece.
			// The beetle can move even if sliding is not possible, as it jumps.
			
			boolean hasNeighbors = hive.hasNeighbors(neighbour[0], neighbour[1]);
			int stackSize = hive.getStack(neighbour[0], neighbour[1]).size();
			
			// The beetle can have a non-zero Z coordinate!
			int[] spot = new int[]{neighbour[0], neighbour[1], stackSize};
			
			if(hasNeighbors || stackSize > 0)
				possibleSpots.add(spot);
		}
		
		log("End of Beetle behavior");
		return possibleSpots;
	}
}