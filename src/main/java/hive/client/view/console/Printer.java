package hive.client.view.console;

import hive.model.Hive;

import java.util.Arrays;
import java.util.List;

/**
 * Utility class for printing various types of data to the console.
 */
public class Printer {
	
	/**
	 * Prints an object to the console.
	 *
	 * @param obj The object to print.
	 */
	public static void print(Object obj){
		System.out.print(obj);
	}
	
	public static void print(Object[] objs){
		boolean first = true;
		boolean isString = objs.length < 1 || objs[0] instanceof String;
		
		print("[");
		for(Object obj : objs){
			if(!first)
				print(", ");
			
			print(
				isString ? "\"" + obj + "\"" : obj
			);
		}
		print("]");
	}
	
	/**
	 * Prints an object followed by a new line.
	 *
	 * @param obj The object to print.
	 */
	public static void println(Object obj){
		System.out.println(obj);
	}
	
	/**
	 * Prints an empty line.
	 */
	public static void println(){
		System.out.println();
	}
	
	/**
	 * Prints a line separator.
	 */
	public static void printSegments(){
		System.out.println("-------------------------------------------------------");
	}
	
	/**
	 * Prints a visual representation of a Hive object, separating different planes with dashes.
	 *
	 * <p>
	 * The method splits the Hive's `toString()` output into different planes and prints each one
	 * in a readable format.
	 * </p>
	 *
	 * @param hive The Hive object to print.
	 */
	public static void println(Hive hive){
		String hiveToString = hive.toString();
		String[] planes = hiveToString.split(";");
		
		if(planes.length == 0){
			println("Empty Hive");
		}else if(planes.length == 1){
			Arrays.stream(planes[0].split("/"))
				.forEach(Printer::println);
		}else{
			int z = 0;
			for(String table : planes){
				println("- Z = %d - ".formatted(z));
				Arrays.stream(table.split("/"))
					.forEach(Printer::println);
				println("- - - - - - - - - - ");
				z++;
			}
		}
	}
	
	/**
	 * Prints a list of int arrays, useful for displaying multiple coordinates.
	 *
	 * @param list The list of int arrays to print.
	 */
	public static void println(List<int[]> list){
		if(list == null){
			println("null");
			return;
		}
		
		print("[");
		for(int i = 0; i < list.size(); i++){
			print(Arrays.toString(list.get(i)));
			if(i < list.size() - 1)
				print(", ");
		}
		println("]");
	}
	
	/**
	 * Prints an array of integers.
	 *
	 * @param arr The array of integers to print.
	 */
	public static void println(int[] arr){
		System.out.println(Arrays.toString(arr));
	}
}