package hive.model.animals;

import hive.model.Hive;
import hive.model.Piece;

import java.util.ArrayList;
import java.util.List;

import static hive.client.view.console.Logger.log;
import static hive.model.animals.AnimalsUtils.Direction;

public class Grasshopper implements Behavior {
	Hive hive;
	Piece start;
	
	/**
	 * This method finds all the possible cells the Grasshopper can move to.					<br />
	 * The Grasshopper can jump over any number of adjacent pieces, but must jump at least one.
	 *
	 * @param hive  The hive where the pieces are located.
	 * @param start The starting piece from which the Grasshopper will jump.
	 * @return A list of int[] representing the coordinates of the first free cells the Grasshopper can jump to.
	 */
	@Override
	public List<int[]> findNextCells(Hive hive, Piece start){
		log("Start of Grasshopper behavior");
		
		this.hive = hive;
		this.start = start;
		
		// Step 1: Determine the possible directions where the Grasshopper can jump.
		Direction direction = findDirections();
		
		log("End of Grasshopper behavior");
		
		// Step 2: In each direction, find the first free cell after jumping over at least one piece.
		return findFirstFree(direction);
	}
	
	/**
	 * Determines the directions where the Grasshopper can jump.			<br />
	 * The Grasshopper must jump over at least one adjacent piece,
	 * so it can only move in the direction where other adjacent pieces are located.
	 *
	 * @return A Direction object containing boolean values indicating the valid directions for jumping.
	 */
	private Direction findDirections(){
		int x = start.getX();
		int y = start.getY();
		
		Direction direction = new Direction();
		
		// Note: In the hive, the Y-coordinate is inverted.
		
		// Check the adjacent cells in each direction to see if there are pieces.
		direction.top = !hive.isCellFree(x, y - 1);                  // Check above the current position
		direction.bottom = !hive.isCellFree(x, y + 1);               // Check below the current position
		direction.right = !hive.isCellFree(x + 1, y);                // Check to the right of the current position
		direction.left = !hive.isCellFree(x - 1, y);                 // Check to the left of the current position
		direction.topRight = !hive.isCellFree(x + 1, y - 1);      // Check diagonally (top-right)
		direction.bottomLeft = !hive.isCellFree(x - 1, y + 1);    // Check diagonally (bottom-left)
		
		return direction;
	}
	
	/**
	 * Finds the first free cell in each direction where the Grasshopper can jump.	<br />
	 * It starts from the current position and moves in each direction,
	 * until it finds the first free cell after jumping over at least one piece.
	 *
	 * @param direction A Direction object indicating which directions have valid moves.
	 * @return A list of int[] where each array represents the coordinates (x, y) of the first free cell in a valid direction.
	 */
	private List<int[]> findFirstFree(Direction direction){
		int x = start.getX();
		int y = start.getY();
		int z = 0;

		List<int[]> destinations = new ArrayList<>();
		
		// Variable to track the offset for movement
		int i;
		
		// Move in the "top" direction (upwards on the board)
		i = 1;
		while(direction.top){
			if(hive.isCellFree(x, y - i)){
				destinations.add(new int[]{x, y - i, z});
				direction.top = false;
			}else{
				i++;
			}
		}
		
		// Move in the "bottom" direction (downwards on the board)
		i = 1;
		while(direction.bottom){
			if(hive.isCellFree(x, y + i)){
				destinations.add(new int[]{x, y + i, z});
				direction.bottom = false;
			}else{
				i++;
			}
		}
		
		// Move in the "right" direction
		i = 1;
		while(direction.right){
			if(hive.isCellFree(x + i, y)){
				destinations.add(new int[]{x + i, y, z});
				direction.right = false;
			}else{
				i++;
			}
		}
		
		// Move in the "left" direction
		i = 1;
		while(direction.left){
			if(hive.isCellFree(x - i, y)){
				destinations.add(new int[]{x - i, y, z});
				direction.left = false;
			}else{
				i++;
			}
		}
		
		// Move in the "top-right" diagonal direction
		i = 1;
		while(direction.topRight){
			if(hive.isCellFree(x + i, y - i)){
				destinations.add(new int[]{x + i, y - i, z});
				direction.topRight = false;
			}else{
				i++;
			}
		}
		
		// Move in the "bottom-left" diagonal direction
		i = 1;
		while(direction.bottomLeft){
			if(hive.isCellFree(x - i, y + i)){
				destinations.add(new int[]{x - i, y + i, z});
				direction.bottomLeft = false;
			}else{
				i++;
			}
		}
		
		return destinations;
	}
}