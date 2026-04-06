package hive.model.animals;

import hive.model.Hive;
import hive.model.HiveTest;
import hive.model.Piece;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static hive.commons.Utils.toArray;
import static hive.commons.mapper.Mapper.stringCoordinates;
import static hive.model.enums.Animal.ANT;
import static hive.model.enums.Color.WHITE;
import static org.junit.jupiter.api.Assertions.*;

public class AntTest {
	static Set<String> expected1;
	
	@BeforeEach
	public void setUpExpected(){
		expected1 = new HashSet<>(Set.of(
			stringCoordinates(0, 3, 0),
			stringCoordinates(0, 4, 0),
			stringCoordinates(0, 5, 0),
			stringCoordinates(0, 6, 0),
			stringCoordinates(1, 2, 0),
			stringCoordinates(1, 6, 0),
			stringCoordinates(2, 1, 0),
			stringCoordinates(2, 6, 0),
			stringCoordinates(3, 1, 0),
			stringCoordinates(3, 5, 0),
			stringCoordinates(4, 0, 0),
			stringCoordinates(4, 5, 0),
			stringCoordinates(5, 0, 0),
			stringCoordinates(5, 2, 0),
			stringCoordinates(5, 3, 0),
			stringCoordinates(5, 4, 0),
			stringCoordinates(6, 0, 0),
			stringCoordinates(6, 1, 0)
		));
	}
	
	@ParameterizedTest
	@MethodSource("findSlidingCellsData")
	public void findSlidingCells1(int[] coo, int c){
		Hive hive = HiveTest.HivesData.getHive1();
		
		hive.addPieces(new Piece(coo[0], coo[1], WHITE, ANT));
		
		List<String> actualList = hive.findNextSteps(coo[0], coo[1], 0)
			.stream()
			.map(
				coords ->
					stringCoordinates(
						coords[0],
						coords[1],
						coords[2]
					)
			)
			.toList();
		
		Set<String> actual = new HashSet<>(actualList);
		
		if(c == 1){
			expected1.remove(stringCoordinates(coo[0], coo[1], 0));
			
			assertEquals(expected1.size(), actualList.size());
			assertTrue(actual.containsAll(expected1));
			assertTrue(expected1.containsAll(actual));
		}
		
		if(c == 3){
			assertEquals(0, actualList.size());
			assertTrue(actual.isEmpty());
		}
		
		assertFalse(actual.contains(stringCoordinates(coo[0], coo[1], 0)));
	}
	
	static Stream<Arguments> findSlidingCellsData(){
		return Stream.of(
			Arguments.of(toArray(1, 2), 1),
			Arguments.of(toArray(6, 0), 1),
			Arguments.of(toArray(0, 6), 1),
			Arguments.of(toArray(5, 2), 1),
			Arguments.of(toArray(6, 2), 3)
		);
	}
	
}