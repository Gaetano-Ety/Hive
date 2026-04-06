package hive.model.animals;

import hive.model.Hive;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static hive.client.view.console.Logger.log;
import static hive.client.view.console.Printer.printSegments;
import static hive.client.view.console.Printer.println;
import static hive.commons.Utils.toArray;
import static hive.utils.TestUtils.areListOfArrEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BeetleTest {
	static final String[] hives;
	
	static{
		hives = new String[]{
			"SM/BQ",
			"SM/BQ; A/  ",
			"SM/BQ; A/  ; A/  ; A/  ; A/  ",
			" SM /s bm/Q   ;    /  B /    ",
			"QBS",
			"QBS; B ",
			"BA"
		};
	}
	
	@ParameterizedTest
	@MethodSource("beetleTest")
	public void beetleTest1(int nHive, int[] coo, List<int[]> expected){
		Hive hive = new Hive(hives[nHive]);
		println(hive);
		printSegments();
		
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], coo[2]);
		
		log("Actual: ", actual);
		log("Expected: ", expected);
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
	
	static Stream<Arguments> beetleTest(){
		return Stream.of(
			Arguments.of(
				0,
				toArray(0, 1, 0),
				List.of(
					toArray(0, 0, 1),
					toArray(-1, 1, 0),
					toArray(0, 2, 0),
					toArray(1, 0, 1),
					toArray(1, 1, 1)
				)),
			Arguments.of(
				1,
				toArray(0, 1, 0),
				List.of(
					toArray(0, 0, 1),
					toArray(-1, 1, 0),
					toArray(0, 2, 0),
					toArray(1, 0, 2),
					toArray(1, 1, 1)
				)),
			Arguments.of(
				3,
				toArray(2, 1, 1),
				List.of(
					toArray(1, 1, 0),
					toArray(2, 0, 1),
					toArray(3, 1, 1),
					toArray(3, 0, 0),
					toArray(1, 2, 0),
					toArray(2, 2, 0)
				)),
			Arguments.of(
				2,
				toArray(0, 1, 0),
				List.of(
					toArray(0, 0, 1),
					toArray(-1, 1, 0),
					toArray(0, 2, 0),
					toArray(1, 0, 5),
					toArray(1, 1, 1)
				)),
			Arguments.of(
				4,
				toArray(1, 0, 0),
				List.of()),
			Arguments.of(
				5,
				toArray(1, 0, 1),
				List.of(
					toArray(0, 0, 1),
					toArray(2, 0, 1),
					toArray(1, 1, 0),
					toArray(1, -1, 0),
					toArray(2, -1, 0),
					toArray(0, 1, 0)
				)),
			Arguments.of(
				6,
				toArray(0, 0, 0),
				List.of(
					toArray(1, 0, 1),
					toArray(1, -1, 0),
					toArray(0, 1, 0)
				)
			)
		);
	}
}