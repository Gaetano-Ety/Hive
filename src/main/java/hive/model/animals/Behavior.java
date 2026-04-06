package hive.model.animals;

import hive.model.Hive;
import hive.model.Piece;
import hive.model.enums.Animal;

import java.util.List;

public interface Behavior {
	List<int[]> findNextCells(Hive hive, Piece start);
	
	/**
	 * Returns the behavior associated with the specific type of animal in the game.
	 * Each animal type has its own movement behavior, which is instantiated and returned.
	 *
	 * @return An instance of the Behavior corresponding to the current animal type.
	 * @throws RuntimeException if the animal type is invalid.
	 */
	static Behavior findBehavior(Animal animal){
		return switch(animal){
			case QUEEN -> new Queen();
			case BEETLE -> new Beetle();
			case GRASSHOPPER -> new Grasshopper();
			case SPIDER -> new Spider();
			case ANT -> new Ant();
			case LADYBUG -> new Ladybug();
			case MOSQUITO -> new Mosquito();
		};
	}
}
