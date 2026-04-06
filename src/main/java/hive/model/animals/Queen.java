package hive.model.animals;

import hive.model.Hive;
import hive.model.Piece;

import java.util.ArrayList;
import java.util.List;

import static hive.client.view.console.Logger.log;

public class Queen implements Behavior {
    /**
     * Finds the valid cells the Queen can move to. <br />
     * The Queen moves one step to an adjacent free cell, which must also have
     * neighboring pieces and the possibility to slides there.
     *
     * @param hive  the current state of the board
     * @param start the Queen piece being evaluated
     * @return a list of coordinates (int[]) for valid moves
     */
    @Override
    public List<int[]> findNextCells(Hive hive, Piece start) {
		log("Start of Queen behavior");

        List<int[]> neighbours = hive.findNearCoordinates(start.getX(), start.getY());
        List<int[]> possibleSpots = new ArrayList<>();

        for (int[] neighbour : neighbours) {
            boolean isFree = hive.isCellFree(neighbour[0], neighbour[1]);
            boolean hasNeighbors = hive.hasNeighbors(neighbour[0], neighbour[1]);
            boolean canSlides = hive.isPossibleSliding(neighbour[0], neighbour[1], start.getX(), start.getY());

            if (isFree && hasNeighbors && canSlides)
                possibleSpots.add(new int[]{neighbour[0], neighbour[1], 0});
        }
		
		log("End of Queen behavior");
        
        return possibleSpots;
    }
}