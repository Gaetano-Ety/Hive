package hive.model.animals;

import hive.model.Hive;
import hive.model.Piece;

import java.util.ArrayList;
import java.util.List;

import static hive.client.view.console.Logger.log;
import static hive.model.animals.AnimalsUtils.Step;
import static hive.model.animals.AnimalsUtils.containsStep;

public class Ladybug implements Behavior {
    private Hive hive;

    /**
     * Finds all possible next cells the ladybug can move to, following its movement constraints:
     * it can move across other pieces for up to two steps, and then must move to an empty cell
     * on the third step.
     *
     * @param hive  The game hive containing the cells and pieces.
     * @param start The starting piece from which the ladybug begins its movement.
     * @return A list of coordinates representing possible destination cells after completing
     * the movement sequence.
     */
    @Override
    public List<int[]> findNextCells(Hive hive, Piece start) {
        log("Start of Ladybug behavior");
        final int GOAL_DIST = 2;
        this.hive = hive;
        int[] startCoordinate = start.getPosition();

        // Find all positions on top of other pieces within a distance of 2 or less
        List<Step> steps = walk(startCoordinate, GOAL_DIST);

        // The ladybug can move one step to a free cell after the second step over other pieces
        List<Step> finalSteps = new ArrayList<>();

        for (Step step : steps) {
            if (step.dist != GOAL_DIST) continue;

            int[] coo = step.coordinate;

            // For each coordinate near the second step, check if it can be a possible third step
            // by verifying the cell is free, then add it if not already present in the list
            hive.findNearCoordinates(coo[0], coo[1])
                    .forEach(cell -> {
                        if (hive.isCellFree(cell[0], cell[1])) {
                            Step finalStep = new Step(cell, GOAL_DIST + 1);

                            if (!containsStep(finalSteps, finalStep))
                                finalSteps.add(finalStep);
                        }
                    });
        }

        log("End of Ladybug behavior");

        // Return all coordinates in the finalSteps list
        return finalSteps.stream()
                .map(s -> s.coordinate)
                .filter(c -> c[0] != start.getX() || c[1] != start.getY())  // Ensure to remove the starting coordinates from the output
                .map(arr -> new int[]{arr[0], arr[1], 0})                   // Make the 3rd coordinate Z to 0
                .toList();
    }

    /**
     * This method allows the ladybug to move across other cells while tracking the distance traveled
     * as it steps on other pieces. <br />
     * It begins from a starting position and collects each valid step
     * within a specified maximum distance. <br />
     * <p>
     * Tracking is done like this: <br />
     * All pieces reachable with a "goalDist" distance are mapped, even when this involves moving back and forth.
     *
     * @param start    The initial position coordinates of the ladybug.
     * @param goalDist The maximum distance the ladybug can travel across cells.
     * @return A list of steps taken by the ladybug, each step containing coordinates and distance.
     */
    @SuppressWarnings("All")
    private List<Step> walk(int[] start, int goalDist) {
        int distance = 0;

        List<Step> steps = new ArrayList<>();
        steps.add(new Step(start, distance));

        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);

            // The current distance is the same as the last step's distance
            // This indicate the max distance beetwen the start and that piece, not the min
            distance = step.dist;
            if (distance >= goalDist) continue;

            int[] coo = step.coordinate;

            // Retrieve coordinates of pieces in neighboring cells
            List<int[]> nearCells = hive.findNearPieces(coo[0], coo[1])
                    .stream()
                    .map(Piece::getPosition)
                    .toList();

            for (int[] cell : nearCells) {

                // The ladybug moves on top of other pieces, so no additional conditions are needed
                // to validate the cell coordinates.

                Step nextStep = new Step(cell, distance + 1);
                boolean alreadyPresent = containsStep(steps, nextStep);

                steps.add(nextStep);
            }
        }

        return steps;
    }
}
