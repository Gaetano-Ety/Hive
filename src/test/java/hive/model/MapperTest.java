package hive.model;

import hive.commons.mapper.Mapper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static hive.commons.Constants.COORDINATES_TEMPLATE;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MapperTest {
	
	@Nested
	class coordinates {
		@Test
		public void toStringTest(){
			assertEquals("{x: 1, y: 2, z: 3}", Mapper.stringCoordinates(1, 2, 3));
			assertEquals("{x: 5, y: -4565, z: -3}", Mapper.stringCoordinates(5, -4565, -3));
			assertEquals("{x: 2, y: -212, z: 3}", Mapper.stringCoordinates(2, -212, 3));
		}
		
		@Test
		public void restore(){
			assertEquals("{x: 1, y: 2, z: 3}", Mapper.stringCoordinates(1, 2, 3));
			assertEquals("{x: 5, y: -4565, z: -3}", Mapper.stringCoordinates(5, -4565, -3));
			assertEquals("{x: 2, y: -212, z: 3}", Mapper.stringCoordinates(2, -212, 3));
		}
		
		@ParameterizedTest
		@MethodSource("restoreData")
		public void restoreTest(String input, int[] expected){
			int[] restored = Mapper.restoreCoordinates(input);
			
			assertEquals(expected.length, restored.length);
			for(int i = 0; i < restored.length; i++)
				assertEquals(expected[i], restored[i]);
		}
		
		static Stream<Arguments> restoreData(){
			return Stream.of(
				Arguments.of(COORDINATES_TEMPLATE.formatted(3, 5, -7), new int[]{3, 5, -7}),
				Arguments.of(COORDINATES_TEMPLATE.formatted(8, -1, 4), new int[]{8, -1, 4}),
				Arguments.of(COORDINATES_TEMPLATE.formatted(6, 2, 9), new int[]{6, 2, 9}),
				Arguments.of(COORDINATES_TEMPLATE.formatted(4, -7, 0), new int[]{4, -7, 0}),
				Arguments.of(COORDINATES_TEMPLATE.formatted(9, 3, 2), new int[]{9, 3, 2}),
				Arguments.of(COORDINATES_TEMPLATE.formatted(-5, 6, 1), new int[]{-5, 6, 1})

			);
		}
	}
}
