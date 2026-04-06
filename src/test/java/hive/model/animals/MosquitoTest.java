package hive.model.animals;

import hive.client.view.console.Printer;
import hive.model.Hive;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static hive.client.view.console.Logger.log;
import static hive.client.view.console.Printer.printSegments;
import static hive.commons.Utils.toArray;
import static hive.utils.TestUtils.areListOfArrEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MosquitoTest {
	static final String[] hives;
	
	static{
		hives = new String[]{
			"m",
			"MB",
			"   q / sBQ / M   ",
			"   q / sBQ / M   ;     /     / m   ",
			"   q / sLQ / M   ",
			"   q / sLQ / M   / M   "
		};
	}
	
	private static Hive getHive(int idx){
		return switch(idx){
			case 0, 1 -> new Hive(hives[idx]);
			case 2, 3, 4, 5 -> new Hive(hives[idx], new int[]{1, 0});
			default -> null;
		};
	}
	
	@ParameterizedTest
	@MethodSource("mosquitoTestData")
	public void mosquitoTest(int nHive, int[] coo, List<int[]> expected){
		Hive hive = getHive(nHive);
		assertNotNull(hive);
		
		Printer.println(hive);
		printSegments();
		
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], coo[2]);
		
		log("Actual:   ", actual);
		log("Expected: ", expected);
		log("");
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
	
	static Stream<Arguments> mosquitoTestData(){
		return Stream.of(
			Arguments.of(
				0,
				toArray(0, 0, 0),
				List.of()
			),
			Arguments.of(
				1,
				toArray(0, 0, 0),
				List.of(
					toArray(1, 0, 1),
					toArray(1, -1, 0),
					toArray(0, 1, 0)
				)
			),
			Arguments.of(
				2,
				toArray(1, 2, 0),
				List.of(
					toArray(1, 0, 0),
					toArray(1, 1, 1),
					toArray(2, 1, 1),
					toArray(4, 1, 0),
					toArray(0, 2, 0),
					toArray(2, 2, 0)
				)
			),
			Arguments.of(
				3,
				toArray(1, 2, 0),
				List.of()
			),
			Arguments.of(
				3,
				toArray(1, 2, 1),
				List.of(
					toArray(1, 1, 1),
					toArray(2, 1, 1),
					toArray(0, 2, 0),
					toArray(2, 2, 0),
					toArray(1, 3, 0),
					toArray(0, 3, 0)
				)
			),
			Arguments.of(
				4,
				toArray(1, 2, 0),
				List.of(
					toArray(3, -1, 0),
					toArray(4, -1, 0),
					toArray(1, 0, 0),
					toArray(2, 0, 0),
					toArray(4, 0, 0),
					toArray(4, 1, 0),
					toArray(0, 1, 0),
					toArray(0, 2, 0),
					toArray(2, 2, 0),
					toArray(3, 2, 0)
				)
			),
			Arguments.of(
				5,
				toArray(1, 3, 0),
				List.of()
			)
		);
	}
}