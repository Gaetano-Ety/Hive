package hive.model.animals;

import java.util.List;

public class AnimalsUtils {
	/**
	 * Represents a structure that assigns a unique string to each coordinate (x, y) and
	 * tracks the distance from the starting point.
	 */
	static class Step {
		int[] coordinate;
		String comparator;
		int dist;
		
		Step(int[] coordinate, int dist){
			this.coordinate = coordinate;
			this.dist = dist;
			this.comparator = "[" + coordinate[0] + "," + coordinate[1] + "]";
		}
	}
	
	/**
	 * Checks if the specified Step appears in the list.
	 *
	 * @param list the list of steps to check
	 * @param step the step to look for in the list
	 * @return true if the step is found in the list, false otherwise
	 */
	static boolean containsStep(List<Step> list, Step step){
		for(Step s : list)
			if(s.comparator.equals(step.comparator))
				return true;
		return false;
	}
	
	/**
	 * Support class for Grasshopper, to indicate the directions
	 */
	static class Direction {
		boolean left;
		boolean right;
		boolean top;
		boolean bottom;
		boolean topRight;
		boolean bottomLeft;
	}
}