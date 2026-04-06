package hive.model;

import hive.model.animals.Behavior;
import hive.model.enums.Animal;
import hive.model.enums.Color;

import static hive.commons.Constants.PIECE_TEMPLATE;
import static hive.commons.mapper.Mapper.stringCoordinates;
import static hive.model.animals.Behavior.findBehavior;
import static hive.model.enums.Color.BLACK;

public class Piece {
	private final Color color;
	private final Animal animal;
	
	// Coordinates
	// X, Y may be negative
	// Z must be positive
	private int x, y, z;
	
	public Piece(int x, int y, Color color, Animal animal){
		this.x = x;
		this.y = y;
		this.color = color;
		this.animal = animal;
		z = 0;
	}
	
	public Piece(int x, int y, int z, Color color, Animal animal){
		this.x = x;
		this.y = y;
		this.color = color;
		this.animal = animal;
		this.z = z;
	}
	
	// Getter and Setters
	
	public Color getColor(){
		return color;
	}
	
	public Animal getAnimal(){
		return animal;
	}
	
	public int getX(){
		return x;
	}
	
	public void setX(int x){
		this.x = x;
	}
	
	public int getY(){
		return y;
	}
	
	public void setY(int y){
		this.y = y;
	}
	
	public int getZ(){
		return z;
	}
	
	public void setZ(int z){
		this.z = z;
	}
	
	// My methods
	
	/**
	 * A cell is represented as a letter from the letter associated with its animal.	<br/>
	 * Cells with a white color will be represented by an uppercase letter, 			<br/>
	 * while black cells will be represented by a lowercase letter.
	 */
	public char toLetter(){
		return color == BLACK ?
			Character.toLowerCase(animal.getLetter())
			: Character.toUpperCase(animal.getLetter());
	}
	
	public String getCoordinatesAsString(){
		return stringCoordinates(x, y, z);
	}
	
	/**
	 * @return coordinates like an array [x, y, z]
	 */
	public int[] getPosition(){
		return new int[]{x, y, z};
	}
	
	/**
	 * Returns the behavior associated with the specific type of animal in the game.
	 * Each animal type has its own movement behavior, which is instantiated and returned.
	 *
	 * @return An instance of the Behavior corresponding to the current animal type.
	 * @throws RuntimeException if the animal type is invalid.
	 */
	public Behavior getBehavior(){
		return findBehavior(animal);
	}
	
	/**
	 * Compares two pieces to determine if they are equal.
	 * <p>
	 * Two pieces are considered equal if:
	 * <ul>
	 *   <li>Both pieces are {@code null}, or</li>
	 *   <li>Both pieces have the same color and represent the same animal,</li>
	 *   <li>and both pieces have the same x, y, and z coordinates.</li>
	 * </ul>
	 * </p>
	 * <p><b>Note:</b> This method performs checks on the color, animal type, and coordinates (x, y, z).</p>
	 *
	 * @param a the first piece to compare; can be {@code null}.
	 * @param b the second piece to compare; can be {@code null}.
	 * @return {@code true} if the pieces are equal according to the criteria above;
	 * {@code false} otherwise.
	 */
	public static boolean equals(Piece a, Piece b){
		if(a == null && b == null)
			return true;
		
		if(a == null || b == null)
			return false;
		
		if(a.getColor() != b.getColor())
			return false;
		
		if(a.getAnimal() != b.getAnimal())
			return false;
		
		if(a.getX() != b.getX())
			return false;
		
		if(a.getY() != b.getY())
			return false;
		
		if(a.getZ() != b.getZ())
			return false;
		
		return true;
	}
	
	public boolean equals(Piece piece){
		return Piece.equals(this, piece);
	}
	
	@Override
	public String toString(){
		return PIECE_TEMPLATE.formatted(color, animal, x, y, z);
	}
}