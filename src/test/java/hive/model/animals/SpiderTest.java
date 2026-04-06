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
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SpiderTest {
	static final String[] hives;
	
	static{
		hives = new String[]{
			"S",
			"    s /  B S / a  Q /q  B  /GgA   ",
			" QQ/QSQ/AA "
		};
	}
	
	@ParameterizedTest
	@MethodSource("spiderTestData")
	public void spiderTest(int nHive, int[] coo, List<int[]> expected){
		Hive hive = new Hive(hives[nHive]);
		Printer.println(hive);
		printSegments();
		
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], 0);
		
		log("Actual: ", actual);
		log("Expected: ", expected);
		log("");
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
	
	static Stream<Arguments> spiderTestData(){
		return Stream.of(
			Arguments.of(
				0,
				toArray(0, 0),
				List.of()
			),
			Arguments.of(
				2,
				toArray(1, 1),
				List.of()
			),
			Arguments.of(
				1,
				toArray(4, 0),
				List.of(
					toArray(2, 0, 0),
					toArray(1, 3, 0),
					toArray(2, 3, 0),
					toArray(5, 2, 0)
				)
			)
		);
	}
}