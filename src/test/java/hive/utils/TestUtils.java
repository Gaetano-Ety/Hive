package hive.utils;

import java.util.Arrays;
import java.util.List;

public class TestUtils {
	public static boolean areListOfArrEquals(List<int[]> x, List<int[]> y){
		if(x == null && y == null) return true;
		if(x == null || y == null) return false;
		if(x.size() != y.size()) return false;
		
		// All array in x must be in y
		for(int[] e : x)
			if(y.stream().filter(a -> (Arrays.equals(a, e))).findAny().isEmpty()) return false;
		
		// All array in y must be in x
		for(int[] e : y)
			if(x.stream().filter(a -> (Arrays.equals(a, e))).findAny().isEmpty()) return false;
		
		return true;
	}
}
