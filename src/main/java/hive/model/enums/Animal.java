package hive.model.enums;

import static hive.commons.Constants.INVALID_ANIMAL;

public enum Animal {
	QUEEN,
	BEETLE,
	GRASSHOPPER,
	SPIDER,
	ANT,
	LADYBUG,
	MOSQUITO;
	
	static public final Animal Q = QUEEN;
	static public final Animal B = BEETLE;
	static public final Animal G = GRASSHOPPER;
	static public final Animal S = SPIDER;
	static public final Animal A = ANT;
	static public final Animal L = LADYBUG;
	static public final Animal M = MOSQUITO;
	
	/**
	 * Return the first letter of the name
	 */
	public char getLetter(){
		return name().charAt(0);
	}
	
	public static Animal getFromWord(String name){
		return getFromLetter(name.charAt(0));
	}
	
	public static Animal getFromWord(char name){
		return getFromLetter(name);
	}
	
	public static Animal getFromLetter(char name){
		return switch(Character.toUpperCase(name)){
			case 'Q' -> QUEEN;
			case 'B' -> BEETLE;
			case 'G' -> GRASSHOPPER;
			case 'S' -> SPIDER;
			case 'A' -> ANT;
			case 'L' -> LADYBUG;
			case 'M' -> MOSQUITO;
			default -> throw new RuntimeException(INVALID_ANIMAL);
		};
	}
}