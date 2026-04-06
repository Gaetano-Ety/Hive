package hive.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static hive.client.view.console.Printer.println;
import static hive.commons.Constants.INVALID_TABLE;
import static org.junit.jupiter.api.Assertions.*;

public class TableTest {
	
	@Nested
	class FirstTableTests {
		final String START = "AAA/BBB";
		
		@Test
		public void emptyTableTest(){
			Table table = new Table("");
			assertEquals("", table.toString());
			println(table);
		}
		
		@Test
		public void tableWithInitialData(){
			Table table = new Table(START);
			println(table);
			assertEquals(START, table.toString());
		}
	}
	
	@ParameterizedTest
	@MethodSource("tableResizeTestData")
	void tableResizeTest(String input, String expectedTable, int[] expectedSize){
		Table table = new Table(input);
		table.resizeTable();
		
		assertEquals(expectedTable, table.toString());
		assertEquals(expectedSize[0], table.getNRows());
		assertEquals(expectedSize[1], table.getNCols());
	}
	
	static Stream<Arguments> tableResizeTestData(){
		return Stream.of(
			Arguments.of("", "", new int[]{0, 0}),
			Arguments.of("  A/A  ", "  A/A  ", new int[]{2, 3}),
			Arguments.of("  F/  t", "F/t", new int[]{2, 1}),
			Arguments.of("/", "", new int[]{0, 0}),
			Arguments.of("  F/  t/   ", "F/t", new int[]{2, 1}),
			Arguments.of("  F/   /  A", "F/ /A", new int[]{3, 1}),
			Arguments.of("A F/   /A A", "A F/   /A A", new int[]{3, 3}),
			Arguments.of("   /   /   ", "", new int[]{0, 0}),
			Arguments.of("   ", "", new int[]{0, 0}),
			Arguments.of("///", "", new int[]{0, 0})
		);
	}
	
	@Nested
	class ValidationTest {
		
		@ParameterizedTest
		@MethodSource("validationData")
		void isValidTest(String input, boolean expected){
			assertEquals(expected, Table.isValidTable(input));
		}
		
		@ParameterizedTest
		@MethodSource("validationData")
		void validationExceptionTest(String input, boolean valid){
			if(!valid)
				assertThrows(RuntimeException.class, () -> new Table(input), INVALID_TABLE);
			else assertDoesNotThrow(() -> new Table(input));
		}
		
		static Stream<Arguments> validationData(){
			return Stream.of(
				Arguments.of("", true),
				Arguments.of("///", true),
				Arguments.of("A/A/A/A", true),
				Arguments.of("//A/", false),
				Arguments.of("//A/", false),
				Arguments.of("Abz/Aas/Aws/Atr", true),
				Arguments.of("          ", true),
				Arguments.of("       -  ", false),
				Arguments.of("   .       ", false),
				Arguments.of("      /      ", true),
				Arguments.of("      /      /     A", true),
				Arguments.of("      /      /      /", false),
				Arguments.of("/      /      /      ", false),
				Arguments.of("/      /      /      /", false),
				Arguments.of("Awqwef////", false),
				Arguments.of("Awqwef////Awqwef", false),
				Arguments.of("Awqwef///      //      ", false)
			);
		}
	}
}