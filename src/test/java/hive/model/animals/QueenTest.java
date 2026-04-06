package hive.model.animals;

import hive.model.Hive;
import org.junit.jupiter.api.Test;

import java.util.List;

import static hive.commons.Utils.toArray;
import static hive.utils.TestUtils.areListOfArrEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class QueenTest {
	@Test
	public void queenTes1(){
		int[] coo = toArray(1, 1, 0);
		List<int[]> expected = List.of();
		
		Hive hive = new Hive(" sm/Lqa/BS ;   /  B/   ");
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], coo[2]);
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
	
	@Test
	public void queenTes2(){
		int[] coo = toArray(1, 1, 0);
		List<int[]> expected = List.of();
		
		Hive hive = new Hive(" sm/ qa/BS ;   /  B/   ");
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], coo[2]);
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
	
	@Test
	public void queenTes3(){
		int[] coo = new int[]{1, 1, 0};
		List<int[]> expected = List.of(
			toArray(1, 0, 0),
			toArray(0, 1, 0)
		);
		
		Hive hive = new Hive("  m/ qa/BS ;   /  B/   ");
		assertTrue(hive.isValidHive());
		
		List<int[]> actual = hive.findNextSteps(coo[0], coo[1], coo[2]);
		
		assertTrue(areListOfArrEquals(actual, expected));
	}
}
