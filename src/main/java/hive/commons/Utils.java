package hive.commons;

import hive.model.enums.Animal;
import hive.model.enums.Color;

import java.util.HashSet;
import java.util.List;

import static hive.commons.Constants.NOT_IMPLEMENTED;
import static hive.commons.mapper.Mapper.stringCoordinates;

/**
 * Utility class containing various helper methods for working with arrays, lists, strings, and enums.
 */
public class Utils {
	
	/**
	 * Converts a variable number of integers into an array.
	 *
	 * @param numbers the integers to convert
	 * @return an array containing the given integers
	 */
	public static int[] toArray(int... numbers){
		return numbers;
	}
	
	/**
	 * Checks if a given list contains a specific array of integers.
	 *
	 * @param list the list to search in
	 * @param arr  the array to search for in the list
	 * @return true if the list contains the specified array, false otherwise
	 */
	public static boolean listContainsArr(List<int[]> list, int[] arr){
		for(int[] e : list){
			boolean equals = true;
			
			if(e.length != arr.length) continue;
			
			for(int i = 0; i < e.length; i++)
				if(e[i] != arr[i]){
					equals = false;
					break;
				}
			
			if(equals) return true;
		}
		
		return false;
	}
	
	/**
	 * Formats a string by converting the first character to uppercase and the rest to lowercase. \n
	 * All eventually leading whitespace will be removed.
	 *
	 * @param str the string to format
	 * @return the formatted string
	 */
	public static String formatName(String str){
		if(isEmpty(str))
			return "";
		
		// Remove all leading whitespace
		String out;
		out = str.replaceFirst("^\\s+", "");
		
		String c = String.valueOf(out.charAt(0)).toUpperCase();
		
		out = out.toLowerCase();
		out = out.substring(1);
		
		return c + out;
	}
	
	/**
	 * Generates a description string for a given animal and its associated color.
	 *
	 * @param animal the animal to describe
	 * @param color  the color associated with the animal
	 * @return a string combining the color and animal description
	 */
	public static String getAnimalDescription(Animal animal, Color color){
		return formatName(color.name()) + " " + formatName(animal.name());
	}
	
	/**
	 * Converts a list of integer arrays into a HashSet of coordinate strings.
	 * The coordinate strings represent (x, y, z) or (x, y) coordinates.
	 *
	 * @param list the list of integer arrays to convert
	 * @return a HashSet containing coordinate strings
	 * @throws RuntimeException if the input arrays have lengths other than 2 or 3, as this is not implemented
	 */
	public static HashSet<String> convertCoordinatesToAshSet(List<int[]> list){
		if(isEmpty(list))
			return new HashSet<>();
		
		int size = list.size();
		HashSet<String> out = new HashSet<>(size);
		
		for(int[] coo : list)
			if(coo.length == 2)
				out.add(stringCoordinates(coo[0], coo[1], 0));
			else if(coo.length == 3)
				out.add(stringCoordinates(coo[0], coo[1], coo[2]));
			else
				throw new RuntimeException(NOT_IMPLEMENTED);
		
		return out;
	}
	
	/**
	 * Checks if a string is null or empty.
	 *
	 * @param str the string to check
	 * @return true if the string is null or empty, false otherwise
	 */
	public static boolean isEmpty(String str){
		return str == null || str.isEmpty();
	}
	
	/**
	 * Checks if a list is null or empty.
	 *
	 * @param list the list to check
	 * @return true if the list is null or empty, false otherwise
	 */
	public static boolean isEmpty(List<?> list){
		return list == null || list.isEmpty();
	}
}