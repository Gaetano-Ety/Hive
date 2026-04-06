package hive.model.animals;

import hive.model.Hive;
import hive.model.Piece;

import java.util.ArrayList;
import java.util.List;

import static hive.client.view.console.Logger.log;
import static hive.model.animals.AnimalsUtils.Step;
import static hive.model.animals.AnimalsUtils.containsStep;

public class Spider implements Behavior {
    private Hive hive;

    /**
     * Returns the cells where the spider can move, specifically all free cells
     * at exactly a distance of 3.
     *
     * @param hive  the hive containing the game state and pieces
     * @param start the starting piece from which to calculate movements
     * @return a list of coordinates for cells exactly 3 units away from the starting position
     */
    @Override
    public List<int[]> findNextCells(Hive hive, Piece start) {
        log("Start of Spider behavior");

        final int MAX_DIST = 3;
        this.hive = hive;
        int[] startCoordinate = start.getPosition();

        // Find all pieces within a distance of 3 or less
        List<Step> steps = walk(startCoordinate, MAX_DIST);

        log("End of Spider behavior");

        // Return coordinates of cells at exactly 3 units distance
        return steps.stream()
                .filter(s -> s.dist == 3)
                .map(s -> s.coordinate)
                .map(arr -> new int[]{arr[0], arr[1], 0})   // Make the 3rd coordinate Z to 0
                .toList();
    }

    /**
     * Starting from the start coordinates, finds all coordinates within a maximum distance of n.
     *
     * @param start   the starting coordinates
     * @param maxDist the maximum distance to explore
     * @return a list of steps representing cells up to maxDist away from the start
     */
    @SuppressWarnings("All")
    private List<Step> walk(int[] start, int maxDist) {
        int distance = 0;

        List<Step> steps = new ArrayList<>();
        steps.add(new Step(start, distance));

        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);

            // The distance until now is the same as the last step
            distance = step.dist;
            if (distance >= maxDist) continue;

            int[] coo = step.coordinate;
            List<int[]> nearCells = hive.findNearCoordinates(coo[0], coo[1]);

            for (int[] cell : nearCells) {
                // The spider can move through a free cell only if it has exactly one shared neighbor
                // Note: Having exactly one shared piece between neighboring cells implies:
                // 		- the destination cell has neighbors
                // 		- movement to the destination cell is possible
                boolean hasOneInCommon = (hive.findSharedNeighbors(cell, coo).size() == 1);
                boolean isFree = hive.isCellFree(cell[0], cell[1]);

                if (hasOneInCommon && isFree) {
                    Step nextStep = new Step(cell, distance + 1);
                    boolean alreadyPresent = containsStep(steps, nextStep);

                    // I'll be aware to don't add the same coordinates twice
	                if(!alreadyPresent)
                        steps.add(nextStep);
                }
            }
        }

        return steps;
    }
}