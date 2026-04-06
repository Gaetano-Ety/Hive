package hive.model.animals;

import hive.commons.mapper.Mapper;
import hive.model.Hive;
import hive.model.Piece;
import hive.model.enums.Animal;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static hive.client.view.console.Logger.log;
import static hive.commons.mapper.Mapper.stringCoordinates;
import static hive.model.enums.Animal.BEETLE;
import static hive.model.enums.Animal.MOSQUITO;

public class Mosquito implements Behavior {
	
	/**
	 * Describes the movement behavior of the mosquito piece. <br />
	 * The mosquito moves by copying the movement behavior of any adjacent pieces. <br/>
	 * If the mosquito is on top of other pieces, it can move ONLY like a beetle
	 * (even if there is no beetle adjacent). <br />
	 * The mosquito can't copy other mosquitoes.
	 *
	 * @param hive  The game hive containing the pieces and cells.
	 * @param start The starting piece from which the mosquito begins its movement.
	 * @return A list of unique coordinates representing the cells the mosquito can move to,
	 * after copying behaviors from neighboring pieces.
	 */
	@Override
	public List<int[]> findNextCells(Hive hive, Piece start){
		log("Start of Mosquito behavior");
		
		Set<Animal> animals = new HashSet<>(6);
		
		// Find types of animals near the starting piece
		// If the mosquito is on top of other piece, it can move ONLY like a Beetle
		if(start.getZ() > 0)
			animals.add(BEETLE);
		else{
			animals = hive.findNearPieces(start.getX(), start.getY())
				.stream()
				.map(Piece::getAnimal)
				.collect(Collectors.toSet());
			
			// Make sure there no other mosquito in the set
			animals.remove(MOSQUITO);
		}
		
		Set<String> coordinates = new HashSet<>();
		
		// For each type of animal, assume its movement behavior and find reachable cells
		for(Animal animal : animals){
			Behavior behavior = Behavior.findBehavior(animal);
			List<int[]> specificCoordinates = behavior.findNextCells(hive, start);
			
			for(int[] cell : specificCoordinates){
				if(cell.length == 3)
					coordinates.add(stringCoordinates(cell[0], cell[1], cell[2]));
				else
					coordinates.add(stringCoordinates(cell[0], cell[1], 0));
			}
		}
		
		log("End of Mosquito behavior");
		
		// After collecting all coordinates, return the unique set without duplicates
		return coordinates
			.stream()
			.map(Mapper::restoreCoordinates)
			.toList();
	}
}
