package hive.commons;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static hive.commons.Constants.NOT_IMPLEMENTED;
import static hive.commons.mapper.Mapper.stringCoordinates;
import static org.junit.jupiter.api.Assertions.*;

public class UtilsTest {
	@Nested
	class CoordinatesTest {
		@Test
		public void testConvertCoordinatesEmptyList(){
			List<int[]> emptyList = new ArrayList<>();
			HashSet<String> result = Utils.convertCoordinatesToAshSet(emptyList);
			assertTrue(result.isEmpty());
		}
		
		@Test
		public void testConvertCoordinatesWith2DPoints(){
			List<int[]> coordinates = new ArrayList<>();
			coordinates.add(new int[]{1, 2});
			coordinates.add(new int[]{3, 4});
			
			HashSet<String> result = Utils.convertCoordinatesToAshSet(coordinates);
			
			assertEquals(2, result.size());
			assertTrue(result.contains(stringCoordinates(1, 2, 0)));
			assertTrue(result.contains(stringCoordinates(3, 4, 0)));
		}
		
		@Test
		public void testConvertCoordinatesWith3DPoints(){
			List<int[]> coordinates = new ArrayList<>();
			coordinates.add(new int[]{1, 2, 3});
			coordinates.add(new int[]{4, 5, 6});
			
			HashSet<String> result = Utils.convertCoordinatesToAshSet(coordinates);
			
			assertEquals(2, result.size());
			assertTrue(result.contains(stringCoordinates(1, 2, 3)));
			assertTrue(result.contains(stringCoordinates(4, 5, 6)));
		}
		
		@Test
		public void testConvertCoordinatesMixed2DAnd3DPoints(){
			List<int[]> coordinates = new ArrayList<>();
			coordinates.add(new int[]{1, 2});
			coordinates.add(new int[]{3, 4, 5});
			
			HashSet<String> result = Utils.convertCoordinatesToAshSet(coordinates);
			
			assertEquals(2, result.size());
			assertTrue(result.contains(stringCoordinates(1, 2, 0)));
			assertTrue(result.contains(stringCoordinates(3, 4, 5)));
		}
		
		@Test
		public void testConvertCoordinatesWithInvalidPoint(){
			List<int[]> coordinates = new ArrayList<>();
			coordinates.add(new int[]{1, 2});
			coordinates.add(new int[]{3, 4, 5, 6});
			
			Exception exception = assertThrows(
				RuntimeException.class,
				() -> Utils.convertCoordinatesToAshSet(coordinates)
			);
			
			assertEquals(NOT_IMPLEMENTED, exception.getMessage());
		}
	}
	
	@Nested
	class FormatNameTest {
		@Test
		public void testNullInput(){
			assertEquals("", Utils.formatName(null));
		}
		
		@Test
		public void testEmptyString(){
			assertEquals("", Utils.formatName(""));
		}
		
		@Test
		public void testSingleCharacterLowercase(){
			assertEquals("A", Utils.formatName("a"));
		}
		
		@Test
		public void testSingleCharacterUppercase(){
			assertEquals("A", Utils.formatName("A"));
		}
		
		@Test
		public void testLowercaseWord(){
			assertEquals("Hello", Utils.formatName("hello"));
		}
		
		@Test
		public void testUppercaseWord(){
			assertEquals("Hello", Utils.formatName("HELLO"));
		}
		
		@Test
		public void testMixedCaseWord(){
			assertEquals("Hello", Utils.formatName("hElLo"));
		}
		
		@Test
		public void testWordWithLeadingSpaces(){
			assertEquals("Hello", Utils.formatName(" hello"));
		}
		
		@Test
		public void testWordWithTrailingSpaces(){
			assertEquals("Hello ", Utils.formatName("HELLO "));
		}
		
		@Test
		public void testWordWithSpacesAround(){
			assertEquals("Hello ", Utils.formatName(" hello "));
		}
	}
}