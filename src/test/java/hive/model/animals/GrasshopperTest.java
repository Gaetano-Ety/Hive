package hive.model.animals;

import hive.client.view.console.Printer;
import hive.model.Hive;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static hive.client.view.console.Printer.printSegments;
import static hive.commons.Utils.toArray;
import static hive.utils.TestUtils.areListOfArrEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GrasshopperTest {
	
	@ParameterizedTest
	@MethodSource("test1")
	public void grasshopper1(int[] coo, List<int[]> expected){
		Hive hive = new Hive("  B G /gmaL  /A a   /qbGG  ");
		Printer.println(hive);
		printSegments();
		
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], coo[2]);
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
	
	static Stream<Arguments> test1(){
		return Stream.of(
			Arguments.of(
				toArray(4, 0, 0),
				List.of(
					toArray(0, 4, 0)
				)),
			Arguments.of(
				toArray(0, 1, 0),
				List.of(
					toArray(4, 1, 0),
					toArray(0, 4, 0)
				)),
			Arguments.of(
				toArray(3, 3, 0),
				List.of(
					toArray(-1, 3, 0)
				)),
			Arguments.of(
				toArray(2, 3, 0),
				List.of()
			)
		);
	}
	
	@ParameterizedTest
	@MethodSource("test2")
	public void grasshopper2(int[] coo, List<int[]> expected){
		Hive hive = new Hive("  B G /gmaL  /A a   /qbG   / G    ");
		Printer.println(hive);
		printSegments();
		
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], coo[2]);
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
	
	static Stream<Arguments> test2(){
		return Stream.of(
			Arguments.of(
				new int[]{1, 4, 0},
				List.of(
					toArray(1, 2, 0),
					toArray(3, 2, 0)
				))
		);
	}
	
	@ParameterizedTest
	@MethodSource("test3")
	public void grasshopper3(int[] coo, List<int[]> expected){
		Hive hive = new Hive(" sm/Lga/BS ;   /  B/   ");
		Printer.println(hive);
		printSegments();
		
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], coo[2]);
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
	
	static Stream<Arguments> test3(){
		return Stream.of(
			Arguments.of(
				toArray(1, 1, 0),
				List.of(
					toArray(1, -1, 0),
					toArray(3, -1, 0),
					toArray(-1, 1, 0),
					toArray(3, 1, 0),
					toArray(-1, 3, 0),
					toArray(1, 3, 0)
				)
			)
		);
	}
	
}