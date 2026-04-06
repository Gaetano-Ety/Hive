package hive.model.enums;

import static hive.commons.Constants.INVALID_COLOR;

public enum Color {
	WHITE(0),
	BLACK(1);
	
	public final int id;
	
	Color(int id){
		this.id = id;
	}
	
	public final static Color B = BLACK;
	public final static Color W = WHITE;
	
	/**
	 * Determines the {@link Color} based on the provided character.
	 * <p>
	 * The mapping is defined as follows:
	 * <ul>
	 *   <li>If the character is an uppercase letter, the color will be {@link Color#WHITE}.</li>
	 *   <li>If the character is a lowercase letter, the color will be {@link Color#BLACK}.</li>
	 * </ul>
	 * </p>
	 *
	 * @param c the character from which to derive the color
	 * @return the corresponding {@link Color}
	 * @throws RuntimeException if the character is not an uppercase or lowercase letter
	 */
	public static Color getFromLetter(char c){
		if(Character.isUpperCase(c)) return WHITE;
		if(Character.isLowerCase(c)) return BLACK;
		
		throw new RuntimeException(INVALID_COLOR);
	}
	
	public static Color getById(int id){
		for(Color color : Color.values())
			if(color.id == id)
				return color;
		
		throw new IllegalArgumentException(INVALID_COLOR);
	}
}