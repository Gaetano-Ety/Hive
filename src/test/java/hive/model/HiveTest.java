package hive.model;

import hive.model.enums.Color;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static hive.client.view.console.Logger.log;
import static hive.client.view.console.Printer.printSegments;
import static hive.client.view.console.Printer.println;
import static hive.commons.Constants.INVALID_HIVE;
import static hive.commons.Constants.PIECE_TEMPLATE;
import static hive.commons.Utils.toArray;
import static hive.model.enums.Animal.*;
import static hive.model.enums.Color.BLACK;
import static hive.model.enums.Color.WHITE;
import static hive.utils.TestUtils.areListOfArrEquals;
import static org.junit.jupiter.api.Assertions.*;

public class HiveTest {
	@Nested
	public class HiveCreatingTest {
		@Test
		public void hiveTest1(){
			Hive myHive = new Hive();
			
			myHive.addPieces(
				new Piece(0, 0, BLACK, BEETLE),
				new Piece(1, 1, BLACK, ANT),
				new Piece(1, 2, WHITE, LADYBUG)
			);
			
			assertEquals("b / a/ L", myHive.toString());
		}
		
		@Test
		public void hiveTest1_v2(){
			Hive myHive = new Hive();
			
			myHive.addPieces(
				new Piece(0, 0, BLACK, BEETLE),
				new Piece(1, 1, BLACK, ANT),
				new Piece(1, 2, WHITE, LADYBUG),
				new Piece(1, 2, 1, BLACK, QUEEN)
			);
			
			assertEquals("b / a/ L;  /  / q", myHive.toString());
		}
		
		@Test
		public void hiveTest2(){
			Hive myHive = new Hive();
			
			myHive.addPieces(
				new Piece(0, 0, BLACK, BEETLE),
				new Piece(1, 1, BLACK, ANT),
				new Piece(1, 2, WHITE, LADYBUG),
				new Piece(1, 2, 1, BLACK, QUEEN)
			);
			
			assertEquals(PIECE_TEMPLATE.formatted(BLACK, BEETLE, 0, 0, 0), myHive.getPiece(0, 0, 0).toString());
			assertEquals(PIECE_TEMPLATE.formatted(BLACK, QUEEN, 1, 2, 1), myHive.getPiece(1, 2, 1).toString());
			assertNull(myHive.getPiece(0, 1, 0));
		}
		
		@Test
		public void hiveTest3(){
			Hive myHive = new Hive();
			
			assertEquals("", myHive.toString());
		}
		
		@ParameterizedTest
		@MethodSource("restoreFromStringData")
		public void restoreFromStringTest(String input, String expected){
			assertEquals(expected, new Hive(input).toString());
		}
		
		static Stream<Arguments> restoreFromStringData(){
			return Stream.of(
				Arguments.of("", ""),
				Arguments.of("  A/A  ", "  A/A  "),
				Arguments.of("  L/  l", "L/l"),
				Arguments.of("/", ""),
				Arguments.of("  B/  m/   ", "B/m"),
				Arguments.of("  A/   /  A", "A/ /A"),
				Arguments.of("A G/   /A A", "A G/   /A A"),
				Arguments.of("///", ""),
				Arguments.of("A G/   /A A;   /   /   ", "A G/   /A A"),
				Arguments.of("A G/   /A A;  G/   /   ", "A G/   /A A;  G/   /   ")
			);
		}
		
		@Test
		public void printHiveTest(){
			Hive hive = HivesData.getHive1();
			
			println(hive);
			
			assertTrue(true);
		}
		
		
	}
	
	@Nested
	public class CellFindingTest {
		@ParameterizedTest
		@MethodSource("adjacentsTest")
		public void findNearPiecesTest(int[] coordinates, List<int[]> idsExpected){
			Hive myHive = HivesData.getHive2();
			
			int x = coordinates[0];
			int y = coordinates[1];
			
			List<Piece> adjs = myHive.findNearPieces(myHive.getPiece(x, y, 0));
			List<int[]> idsAdjs = adjs.stream().map(Piece::getPosition).toList();
			
			assertTrue(areListOfArrEquals(idsExpected, idsAdjs));
		}
		
		static Stream<Arguments> adjacentsTest(){
			return Stream.of(
				Arguments.of(
					toArray(-1, -1),
					List.of()
				),
				Arguments.of(
					toArray(0, 0),
					List.of(
						toArray(0, 1, 0),
						toArray(1, 0, 0),
						toArray(1, -1, 0)
					)
				),
				Arguments.of(
					toArray(6, 6),
					List.of()
				),
				Arguments.of(
					toArray(1, 1),
					List.of(
						toArray(0, 2, 0),
						toArray(0, 1, 0),
						toArray(1, 0, 0)
					)
				),
				Arguments.of(
					toArray(5, -1),
					List.of(
						toArray(5, -2, 0),
						toArray(6, -2, 0),
						toArray(5, 0, 0),
						toArray(4, 0, 0)
					)
				)
			);
		}
		
		@ParameterizedTest
		@MethodSource("placingData")
		public void finPossiblePlacingTest(String hive, Color color, List<int[]> expected){
			Hive myHive = new Hive(hive);
			
			List<int[]> result = myHive.findPlacementOptions(color);
			
			log("Expected: ", expected);
			log("Actual: ", result);
			
			assertTrue(areListOfArrEquals(expected, result));
		}
		
		static Stream<Arguments> placingData(){
			return Stream.of(
				Arguments.of(
					"",
					BLACK,
					null
				),
				Arguments.of(
					"Q",
					BLACK,
					List.of(
						toArray(0, -1),
						toArray(1, -1),
						toArray(-1, 0),
						toArray(1, 0),
						toArray(-1, 1),
						toArray(0, 1)
					)
				),
				Arguments.of(
					"Q",
					WHITE,
					List.of(
						toArray(0, -1),
						toArray(1, -1),
						toArray(-1, 0),
						toArray(1, 0),
						toArray(-1, 1),
						toArray(0, 1)
					)
				),
				Arguments.of(
					"QQ",
					WHITE,
					List.of(
						toArray(0, -1),
						toArray(1, -1),
						toArray(2, -1),
						toArray(-1, 0),
						toArray(2, 0),
						toArray(-1, 1),
						toArray(0, 1),
						toArray(1, 1)
					)
				),
				Arguments.of(
					"qq",
					WHITE,
					List.of()
				),
				Arguments.of(
					"qq  ",
					WHITE,
					List.of()
				),
				Arguments.of(
					"qq A",
					WHITE,
					List.of(
						toArray(3, -1),
						toArray(4, -1),
						toArray(4, 0),
						toArray(2, 1),
						toArray(3, 1)
					)
				)
			);
		}
	}
	
	@Nested
	class ValidationTest {
		@ParameterizedTest
		@MethodSource("validationStringData")
		public void validationString(String hiveString, boolean valid){
			assertEquals(valid, Hive.isValidStringHive(hiveString));
		}
		
		static Stream<Arguments> validationStringData(){
			return Stream.of(
				Arguments.of("", true),
				Arguments.of("  A/A  ", true),
				Arguments.of("  L/  F", false),
				Arguments.of("/;/", true),
				Arguments.of("/; /", false),
				Arguments.of("  B/  m/   ", true),
				Arguments.of("  A/   /  A", true),
				Arguments.of("  A/;/  A", false),
				Arguments.of("A G/   /A A;", false),
				Arguments.of("//;//", true),
				Arguments.of(";;;", false),
				Arguments.of(" ; ;a", false),
				Arguments.of(" ; ; ", true),
				Arguments.of(";;/", false),
				Arguments.of(";//;//", false),
				Arguments.of("A G/   /A A;Q B/ G /A l", false),
				Arguments.of(";A G/   /A A;Q B/ G /A l", false),
				Arguments.of("  B/  m/   ;  B/  m/   ;  B/  m/   ", true),
				Arguments.of("  B/  m/   ;  B/   /   ;  B/  m/   ", false),
				Arguments.of("SM/BQ; A/  ; A/  ; A/  ; A/  ", true)
			);
		}
		
		@ParameterizedTest
		@MethodSource("validationHiveData")
		public void validationHive(String hiveString, boolean valid){
			println("Testing: '" + hiveString + "'");
			
			try{
				Hive myHive = new Hive(hiveString);
				assertEquals(valid, myHive.isValidHive());
			}catch(RuntimeException e){
				assertEquals(INVALID_HIVE, e.getMessage());
				assertFalse(valid);
			}
		}
		
		static Stream<Arguments> validationHiveData(){
			return Stream.of(
				Arguments.of("A", true),
				Arguments.of("A/Q", true),
				Arguments.of("A/Q; / ", true),
				Arguments.of(" / ; / ", true),
				Arguments.of(" / ; /B", false),
				Arguments.of("A    /    A", false),
				Arguments.of("A    /A   B", false),
				Arguments.of("A    /A    ;A    /A    ", true),
				Arguments.of("A    /     ;A    /A    ", false),
				Arguments.of("  A/ B ", true),
				Arguments.of("", true),
				Arguments.of("SM/BQ; A/  ; A/  ; A/  ; A/  ", true)
			);
		}
		
		@ParameterizedTest
		@MethodSource("validationStackData")
		public void validationStack(int[] zCoordinates, boolean valid){
			List<Piece> stack = new ArrayList<>();
			
			for(int z : zCoordinates)
				stack.add(new Piece(0, 0, z, WHITE, QUEEN));
			
			assertEquals(valid, Hive.isValidStack(stack));
		}
		
		static Stream<Arguments> validationStackData(){
			return Stream.of(
				Arguments.of(new int[]{}, true),
				Arguments.of(new int[]{0}, true),
				Arguments.of(new int[]{1, 2}, false),
				Arguments.of(new int[]{0, 2}, false),
				Arguments.of(new int[]{0, 1, 2, 6}, false),
				Arguments.of(new int[]{0, 1, 2, 3, 4, 5}, true)
			);
		}
		
		@ParameterizedTest
		@MethodSource("slidingData")
		public void sliding(int[] coos, boolean valid){
			
			Hive hive = HivesData.getHive1();
			println(hive);
			println("Start: {" + coos[0] + "," + coos[1] + "}");
			println("Target: {" + coos[2] + "," + coos[3] + "}");
			printSegments();
			
			assertEquals(valid, hive.isPossibleSliding(coos[0], coos[1], coos[2], coos[3]));
		}
		
		static Stream<Arguments> slidingData(){
			return Stream.of(
				Arguments.of(new int[]{0, 3, 0, 4}, true),
				Arguments.of(new int[]{0, 3, 1, 2}, true),
				Arguments.of(new int[]{3, 1, 4, 0}, true),
				Arguments.of(new int[]{3, 5, 3, 4}, false),
				Arguments.of(new int[]{3, 4, 3, 5}, false),
				Arguments.of(new int[]{5, 2, 4, 2}, false),
				Arguments.of(new int[]{1, 6, 0, 6}, true)
			);
		}
		
		@ParameterizedTest
		@MethodSource("winningTest")
		public void sliding(String hiveString, int expected){
			Hive hive = new Hive(hiveString);
			log("Hive: ", hive);
			
			assertEquals(expected, hive.whoWon());
		}
		
		static Stream<Arguments> winningTest(){
			return Stream.of(
				Arguments.of("", -1),
				Arguments.of("QQQ", -1),
				Arguments.of("qqq", -1),
				Arguments.of("qqq/qqq/qqq", 0),
				Arguments.of("QQQ/QQQ/QQQ", 1),
				Arguments.of("AAA/AQA/AAA", 1),
				Arguments.of("AAA/AQ /AAA", -1),
				Arguments.of(" AAmm/AQAqm/AAmm ", 2)
			);
		}
	}
	
	// Data for test
	
	public static class HivesData {
		public static Hive getHive1(){
			return new Hive("      /    QQ/  QQ  / QQQQ / Q QQ / QQ   ", new int[]{1, 1});
		}
		
		// This hive incliude some negative coordinate
		public static Hive getHive2(){
			Hive myHive = new Hive();
			myHive.addPieces(
				new Piece(0, 0, BLACK, QUEEN),
				new Piece(1, 1, BLACK, QUEEN),
				new Piece(0, 1, BLACK, QUEEN),
				new Piece(1, 0, BLACK, QUEEN),
				new Piece(1, -1, BLACK, QUEEN),
				new Piece(0, 2, BLACK, QUEEN),
				new Piece(5, 5, BLACK, QUEEN),
				new Piece(6, 6, BLACK, QUEEN),
				new Piece(8, 8, BLACK, QUEEN),
				new Piece(-1, -1, BLACK, QUEEN),
				new Piece(5, -1, BLACK, QUEEN),
				new Piece(5, 0, BLACK, QUEEN),
				new Piece(5, -2, BLACK, QUEEN),
				new Piece(6, -2, BLACK, QUEEN),
				new Piece(4, 0, BLACK, QUEEN)
			);
			
			return myHive;
		}
	}
}